package com.eslam.privguard

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.eslam.privguard.data.AppDatabase
import com.eslam.privguard.data.AuditedAppEntity
import com.eslam.privguard.ui.AppRiskCard
import com.eslam.privguard.ui.ProminentDisclosureDialog
import com.eslam.privguard.ui.PrivGuardColors
import com.eslam.privguard.ui.PrivGuardTheme
import com.eslam.privguard.ui.SecuritySummaryHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* تم التعامل مع النتيجة */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // طلب إذن الإشعارات في أندرويد 13 فأعلى
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val isArabic = AppLanguage.current(this) == "ar"
        setContent {
            PrivGuardTheme {
                CompositionLocalProvider(
                    LocalLayoutDirection provides
                        if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = PrivGuardColors.Bg
                    ) {
                        MainAppFlow()
                    }
                }
            }
        }
    }
}

@Composable
fun MainAppFlow() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("privacy_prefs", Context.MODE_PRIVATE) }
    var isDisclosureAccepted by remember { mutableStateOf(prefs.getBoolean("disclosure_accepted", false)) }
    var hasUsagePermission by remember { mutableStateOf(hasUsageStatsPermission(context)) }

    // تحديث حالة صلاحية الاستخدام عند عودة المستخدم من إعدادات النظام
    val activity = context as? ComponentActivity
    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasUsagePermission = hasUsageStatsPermission(context)
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }

    if (!isDisclosureAccepted) {
        ProminentDisclosureDialog(
            onAccept = {
                prefs.edit().putBoolean("disclosure_accepted", true).apply()
                isDisclosureAccepted = true
            },
            onDecline = {
                // إغلاق التطبيق في حال رفض الإفصاح الأساسي
                (context as? ComponentActivity)?.finish()
            },
            onSwitchLanguage = {
                AppLanguage.toggle(context)
                (context as? ComponentActivity)?.recreate()
            }
        )
    } else {
        FullDashboardScreen(
            hasUsagePermission = hasUsagePermission,
            onRequestUsagePermission = {
                requestUsageStatsPermission(context)
            },
            onRefreshPermissionCheck = {
                hasUsagePermission = hasUsageStatsPermission(context)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullDashboardScreen(
    hasUsagePermission: Boolean,
    onRequestUsagePermission: () -> Unit,
    onRefreshPermissionCheck: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scanner = remember { SecurityScanner(context) }
    val db = remember { AppDatabase.getDatabase(context) }

    var allResults by remember { mutableStateOf<List<AppAuditResult>>(emptyList()) }
    var isScanning by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(0) }
    val filterLabels = listOf(
        stringResource(R.string.filter_all),
        stringResource(R.string.filter_high_risk),
        stringResource(R.string.filter_abandoned),
        stringResource(R.string.filter_camera_mic)
    )

    // دالة الفحص وحفظ النتائج في قاعدة البيانات
    fun runScan() {
        scope.launch {
            isScanning = true
            onRefreshPermissionCheck()
            val results = withContext(Dispatchers.IO) {
                val scanned = scanner.performFullAudit()
                // حفظ النسخة في Room مع اكتشاف تغيير الصلاحيات منذ آخر فحص
                scanned.map { app ->
                    val previous = db.auditDao().getAppByPackage(app.packageName)
                    val snapshot = app.permissionCodes.joinToString(", ")
                    val permissionsChanged = previous != null &&
                        previous.permissionsSnapshot != snapshot
                    val keepAlert = (previous?.isNewAlert == true) || permissionsChanged
                    db.auditDao().insertOrUpdate(
                        AuditedAppEntity(
                            packageName = app.packageName,
                            appName = app.appName,
                            riskScore = app.riskScore,
                            permissionsSnapshot = snapshot,
                            lastScannedTime = System.currentTimeMillis(),
                            isNewAlert = keepAlert
                        )
                    )
                    app.copy(isNewAlert = keepAlert)
                }
            }
            allResults = results
            isScanning = false
        }
    }

    LaunchedEffect(Unit) {
        runScan()
    }

    // إعادة الفحص تلقائيًا عند تفعيل صلاحية سجل الاستخدام والعودة للتطبيق
    LaunchedEffect(hasUsagePermission) {
        if (hasUsagePermission && allResults.isNotEmpty()) {
            runScan()
        }
    }

    // حساب الإحصائيات للواجهة العلوية
    val highRiskCount = allResults.count { it.riskScore >= 70 }
    val abandonedCount = allResults.count { it.daysUnused >= 30 }
    val overallSafety = if (allResults.isEmpty()) 100 else {
        val avgRisk = allResults.map { it.riskScore }.average().toInt()
        (100 - avgRisk).coerceIn(10, 100)
    }

    val filteredResults = remember(allResults, searchQuery, selectedFilter) {
        allResults.filter { app ->
            val matchesSearch = app.appName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                1 -> app.riskScore >= 70
                2 -> app.daysUnused >= 30
                3 -> app.permissionCodes.any {
                    it == Manifest.permission.CAMERA ||
                        it == Manifest.permission.RECORD_AUDIO
                }
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    val versionName = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    Scaffold(
        containerColor = PrivGuardColors.Bg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrivGuardColors.Surface,
                    titleContentColor = PrivGuardColors.Text,
                    actionIconContentColor = PrivGuardColors.Cyan
                ),
                title = {
                    Column {
                        Text(
                            stringResource(R.string.dashboard_title),
                            fontWeight = FontWeight.Bold,
                            color = PrivGuardColors.Cyan
                        )
                        Text(
                            stringResource(R.string.dashboard_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = PrivGuardColors.Muted
                        )
                    }
                },
                actions = {
                    TextButton(onClick = {
                        AppLanguage.toggle(context)
                        (context as? ComponentActivity)?.recreate()
                    }) {
                        Text(
                            stringResource(R.string.language_switch),
                            color = PrivGuardColors.Green,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(onClick = { runScan() }) {
                        Text(stringResource(R.string.rescan_btn), color = PrivGuardColors.Cyan)
                    }
                    if (filteredResults.isNotEmpty()) {
                        TextButton(onClick = { ReportExporter.exportAndShareReport(context, filteredResults) }) {
                            Text(
                                stringResource(R.string.export_btn),
                                fontWeight = FontWeight.Bold,
                                color = PrivGuardColors.Cyan
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            // فوتر ظاهر دائمًا: اسم المطوّر ورقم النسخة الحقيقي من البناء
            Surface(color = PrivGuardColors.Surface) {
                Text(
                    stringResource(R.string.footer_line, versionName),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = PrivGuardColors.Muted
                )
            }
        }
    ) { padding ->
        if (isScanning) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = PrivGuardColors.Cyan)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(stringResource(R.string.scanning), color = PrivGuardColors.Muted)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // 1. مؤشر الأمان الدائري والإحصائيات
                item {
                    SecuritySummaryHeader(
                        overallSafetyScore = overallSafety,
                        highRiskCount = highRiskCount,
                        abandonedCount = abandonedCount
                    )
                }

                // 2. تنبيه صلاحية سجل الاستخدام (إن لم تكن مفعلة)
                // الفحص الأساسي يعمل طبيعيًا بدونها، والبطاقة تنبّه فقط.
                if (!hasUsagePermission) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PrivGuardColors.CardHigh),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(stringResource(R.string.usage_card_title), fontWeight = FontWeight.Bold, color = PrivGuardColors.Warning)
                                Text(
                                    stringResource(R.string.usage_card_body),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PrivGuardColors.Muted
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = onRequestUsagePermission,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrivGuardColors.Cyan,
                                        contentColor = PrivGuardColors.OnCyan
                                    )
                                ) {
                                    Text(
                                        stringResource(R.string.usage_enable_btn),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. شريط البحث وأزرار الفلترة
                item {
                    Column {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    stringResource(R.string.search_hint),
                                    color = PrivGuardColors.Muted
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PrivGuardColors.Text,
                                unfocusedTextColor = PrivGuardColors.Text,
                                focusedBorderColor = PrivGuardColors.Cyan,
                                unfocusedBorderColor = PrivGuardColors.Outline,
                                focusedContainerColor = PrivGuardColors.Surface,
                                unfocusedContainerColor = PrivGuardColors.Surface,
                                cursorColor = PrivGuardColors.Cyan
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            filterLabels.forEachIndexed { index, label ->
                                FilterChip(
                                    selected = selectedFilter == index,
                                    onClick = { selectedFilter = index },
                                    label = {
                                        Text(label, style = MaterialTheme.typography.labelSmall)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = PrivGuardColors.Surface,
                                        labelColor = PrivGuardColors.Muted,
                                        selectedContainerColor = PrivGuardColors.Cyan,
                                        selectedLabelColor = PrivGuardColors.OnCyan
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selectedFilter == index,
                                        borderColor = PrivGuardColors.Outline,
                                        selectedBorderColor = PrivGuardColors.Cyan
                                    )
                                )
                            }
                        }
                    }
                }

                // 4. قائمة التطبيقات
                items(filteredResults, key = { it.packageName }) { app ->
                    AppRiskCard(
                        app = app,
                        onRevokeClick = { openAppSettings(context, app.packageName) },
                        onDismissAlert = {
                            scope.launch(Dispatchers.IO) {
                                db.auditDao().dismissAlert(app.packageName)
                            }
                            allResults = allResults.map {
                                if (it.packageName == app.packageName) it.copy(isNewAlert = false) else it
                            }
                        }
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            stringResource(R.string.developer_line),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrivGuardColors.Cyan
                        )
                        Text(
                            stringResource(R.string.version_line, versionName),
                            style = MaterialTheme.typography.bodySmall,
                            color = PrivGuardColors.Muted
                        )
                    }
                }

                if (filteredResults.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.empty_results),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PrivGuardColors.Green
                        )
                    }
                }
            }
        }
    }
}

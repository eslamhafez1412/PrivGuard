package com.eslam.privguard

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.lifecycle.ViewModelProvider
import com.eslam.privguard.data.ConsentGate
import com.eslam.privguard.ui.AppRiskCard
import com.eslam.privguard.ui.ProminentDisclosureDialog
import com.eslam.privguard.ui.PrivGuardColors
import com.eslam.privguard.ui.PrivGuardLogo
import com.eslam.privguard.ui.PrivGuardTheme
import com.eslam.privguard.ui.AuditViewModel
import com.eslam.privguard.ui.SecuritySummaryHeader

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
    val activity = context as? ComponentActivity
    // بوابة موافقة موحدة: لا فحص واجهة ولا خلفية قبل الموافقة
    var isDisclosureAccepted by remember { mutableStateOf(ConsentGate.isAccepted(context)) }
    val viewModel = remember(activity) {
        activity?.let { ViewModelProvider(it)[AuditViewModel::class.java] }
    }

    // تحديث حالة صلاحية الاستخدام عند عودة المستخدم من إعدادات النظام
    DisposableEffect(activity, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel?.refreshUsagePermission()
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }

    if (!isDisclosureAccepted || viewModel == null) {
        ProminentDisclosureDialog(
            onAccept = {
                ConsentGate.accept(context)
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
        FullDashboardScreen(viewModel = viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullDashboardScreen(viewModel: AuditViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val hasUsagePermission = uiState.hasUsagePermission
    val isScanning = uiState.isScanning
    val searchQuery = uiState.searchQuery
    val selectedFilter = uiState.selectedFilter
    val filterLabels = listOf(
        stringResource(R.string.filter_all),
        stringResource(R.string.filter_high_risk),
        stringResource(R.string.filter_abandoned),
        stringResource(R.string.filter_camera_mic)
    )

    // الفحص وحالته في AuditViewModel/AuditRepository، لا في الواجهة
    LaunchedEffect(Unit) {
        if (uiState.results.isEmpty()) viewModel.runScan()
    }

    val highRiskCount = uiState.highRiskCount
    val abandonedCount = uiState.abandonedCount
    val auditIndex = uiState.auditIndex
    val filteredResults = uiState.filteredResults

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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PrivGuardLogo(size = 36.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                stringResource(R.string.dashboard_title),
                                fontWeight = FontWeight.Bold,
                                color = PrivGuardColors.Cyan,
                                maxLines = 1
                            )
                            Text(
                                stringResource(R.string.dashboard_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = PrivGuardColors.Muted,
                                maxLines = 1
                            )
                        }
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
                    TextButton(onClick = { viewModel.runScan() }) {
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
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PrivGuardColors.Surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(stringResource(R.string.update_title), fontWeight = FontWeight.Bold, color = PrivGuardColors.Cyan)
                            Text(stringResource(R.string.update_hint), style = MaterialTheme.typography.bodySmall, color = PrivGuardColors.Muted)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/eslamhafez1412/PrivGuard/releases/latest")))
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrivGuardColors.Cyan,
                                    contentColor = PrivGuardColors.OnCyan
                                )
                            ) {
                                Text(stringResource(R.string.update_open_btn), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 1. مؤشر الأمان الدائري والإحصائيات
                item {
                    SecuritySummaryHeader(
                        auditIndex = auditIndex,
                        highRiskCount = highRiskCount,
                        abandonedCount = abandonedCount
                    )
                }

                // بطاقة آخر تنبيه + إشعار تجريبي لتشخيص التنبيه على الجهاز
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PrivGuardColors.Surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(stringResource(R.string.alert_card_title), fontWeight = FontWeight.Bold, color = PrivGuardColors.Cyan)
                            if (uiState.newlyInstalled.isNotEmpty()) {
                                Text(
                                    stringResource(
                                        R.string.alert_new_apps,
                                        uiState.newlyInstalled.joinToString { it.appName }
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PrivGuardColors.Warning
                                )
                            }
                            Text(
                                uiState.lastAlertEvent.ifEmpty { stringResource(R.string.alert_none_yet) },
                                style = MaterialTheme.typography.bodySmall,
                                color = PrivGuardColors.Muted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.sendTestNotification() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrivGuardColors.Cyan,
                                    contentColor = PrivGuardColors.OnCyan
                                )
                            ) {
                                Text(stringResource(R.string.alert_test_btn), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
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
                                    onClick = { requestUsageStatsPermission(context) },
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
                            onValueChange = { viewModel.setSearchQuery(it) },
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
                                    onClick = { viewModel.setSelectedFilter(index) },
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
                        onDismissAlert = { viewModel.dismissAlert(app.packageName) }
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

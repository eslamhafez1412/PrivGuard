package com.eslam.privguard.ui

import android.Manifest
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eslam.privguard.AppAuditResult
import com.eslam.privguard.AuditIndex
import com.eslam.privguard.UsageState
import com.eslam.privguard.InstallNotifier
import com.eslam.privguard.computeAuditIndex
import com.eslam.privguard.data.AlertDiagnostics
import com.eslam.privguard.data.AuditRepository
import com.eslam.privguard.hasUsageStatsPermission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** حالة شاشة لوحة الفحص كما تراها الواجهة. */
data class AuditUiState(
    val results: List<AppAuditResult> = emptyList(),
    val isScanning: Boolean = true,
    val searchQuery: String = "",
    val selectedFilter: Int = 0,
    val hasUsagePermission: Boolean = false,
    val newlyInstalled: List<AppAuditResult> = emptyList(),
    val lastAlertEvent: String = ""
) {
    val filteredResults: List<AppAuditResult>
        get() = results.filter { app ->
            val matchesSearch = app.appName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                1 -> app.riskScore >= 70
                2 -> app.usageState == UsageState.ABANDONED
                3 -> app.permissionCodes.any {
                    it == Manifest.permission.CAMERA ||
                        it == Manifest.permission.RECORD_AUDIO
                }
                else -> true
            }
            matchesSearch && matchesFilter
        }

    val highRiskCount: Int get() = results.count { it.riskScore >= 70 }
    val abandonedCount: Int get() = results.count { it.usageState == UsageState.ABANDONED }
    val auditIndex: AuditIndex get() = computeAuditIndex(results, hasUsagePermission)
}

/**
 * مسؤولية حالة الفحص والبحث والفلترة، منفصلة عن MainActivity
 * التي أصبحت تستضيف الواجهة فقط.
 */
class AuditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuditRepository(application)
    private val _uiState = MutableStateFlow(
        AuditUiState(hasUsagePermission = hasUsageStatsPermission(application))
    )
    val uiState: StateFlow<AuditUiState> = _uiState.asStateFlow()

    private var initialScanDone = false
    private var scanRunning = false

    fun runScan() {
        if (scanRunning) return
        scanRunning = true
        viewModelScope.launch {
          try {
            _uiState.update {
                it.copy(
                    isScanning = true,
                    hasUsagePermission = hasUsageStatsPermission(getApplication())
                )
            }
            val outcome = repository.scanAndPersist()
            initialScanDone = true
            // مسار احتياطي: إشعار بما اكتُشف حديث التثبيت عند الفتح، مرة واحدة لكل تثبيت
            outcome.newlyInstalled.forEach { app ->
                if (AlertDiagnostics.markNotifiedIfNew(getApplication(), app.packageName, app.firstInstallTime)) {
                    InstallNotifier.notifyNewInstall(getApplication(), app)
                }
            }
            _uiState.update {
                it.copy(
                    results = outcome.results,
                    newlyInstalled = outcome.newlyInstalled,
                    lastAlertEvent = AlertDiagnostics.lastEvent(getApplication()),
                    isScanning = false
                )
            }
          } finally {
            scanRunning = false
          }
        }
    }

    fun sendTestNotification() {
        InstallNotifier.notifyTest(getApplication())
        _uiState.update { it.copy(lastAlertEvent = AlertDiagnostics.lastEvent(getApplication())) }
    }

    /** عند العودة من إعدادات النظام: حدّث الصلاحية، وأعد الفحص إن فُعّلت حديثًا. */
    fun refreshUsagePermission() {
        val granted = hasUsageStatsPermission(getApplication())
        val wasGranted = _uiState.value.hasUsagePermission
        _uiState.update { it.copy(hasUsagePermission = granted) }
        // كل عودة للتطبيق: فحص جديد لاكتشاف ما ثُبّت أثناء الغياب
        // (قبل كده الرجوع للواجهة ما كانش بيعيد الفحص فالاحتياطي ما يشتغلش)
        if (initialScanDone) runScan()
    }

    fun setSearchQuery(query: String) = _uiState.update { it.copy(searchQuery = query) }

    fun setSelectedFilter(filter: Int) = _uiState.update { it.copy(selectedFilter = filter) }

    fun dismissAlert(packageName: String) {
        viewModelScope.launch { repository.dismissAlert(packageName) }
        _uiState.update { state ->
            state.copy(
                results = state.results.map {
                    if (it.packageName == packageName) it.copy(isNewAlert = false) else it
                }
            )
        }
    }
}

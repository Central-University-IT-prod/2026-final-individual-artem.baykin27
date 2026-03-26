package com.example.loanhub.ui.applications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loanhub.data.local.ApplicationSerializer
import com.example.loanhub.data.repository.ApplicationsRepository
import com.example.loanhub.domain.model.LoanApplication
import com.example.loanhub.domain.model.LoanType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.InputStreamReader

data class ApplicationsUiState(
    val isLoading: Boolean = false,
    val filterType: LoanType? = null,
    val sortByDate: Boolean = true
)

class ApplicationsViewModel : ViewModel() {

    val applications: StateFlow<List<LoanApplication>> = ApplicationsRepository.applications

    private val _uiState = MutableStateFlow(ApplicationsUiState())
    val uiState: StateFlow<ApplicationsUiState> = _uiState.asStateFlow()

    val filteredApplications: StateFlow<List<LoanApplication>> = combine(
        applications,
        _uiState
    ) { apps: List<LoanApplication>, state: ApplicationsUiState ->
        val filtered = state.filterType?.let { filter -> apps.filter { it.loanType == filter } }
            ?: apps
        if (state.sortByDate) filtered.sortedByDescending { it.createdAt }
        else filtered.sortedBy { it.displayName }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(loanType: LoanType?) {
        _uiState.value = _uiState.value.copy(filterType = loanType)
    }

    fun setSortByDate(sortByDate: Boolean) {
        _uiState.value = _uiState.value.copy(sortByDate = sortByDate)
    }

    fun importFromJson(context: android.content.Context, uri: android.net.Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val json = InputStreamReader(stream).readText()
                    val apps = ApplicationSerializer.fromJson(json)
                    ApplicationsRepository.addApplications(apps)
                }
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun importFromCsv(context: android.content.Context, uri: android.net.Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val csv = InputStreamReader(stream).readText()
                    val apps = ApplicationSerializer.fromCsv(csv)
                    ApplicationsRepository.addApplications(apps)
                }
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun exportToJsonFile(context: android.content.Context): android.net.Uri? {
        val apps = ApplicationsRepository.applications.value
        if (apps.isEmpty()) return null
        val json = ApplicationSerializer.toJson(apps)
        val file = java.io.File(context.cacheDir, "loanhub_export_${System.currentTimeMillis()}.json").apply {
            writeText(json, Charsets.UTF_8)
        }
        return androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun exportToCsvFile(context: android.content.Context): android.net.Uri? {
        val apps = ApplicationsRepository.applications.value
        if (apps.isEmpty()) return null
        val csv = ApplicationSerializer.toCsv(apps)
        val file = java.io.File(context.cacheDir, "loanhub_export_${System.currentTimeMillis()}.csv").apply {
            writeText(csv, Charsets.UTF_8)
        }
        return androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun deleteApplication(id: String) {
        ApplicationsRepository.removeApplication(id)
    }
}

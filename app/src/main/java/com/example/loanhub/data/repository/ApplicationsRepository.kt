package com.example.loanhub.data.repository

import android.content.Context
import com.example.loanhub.data.local.ApplicationSerializer
import com.example.loanhub.data.local.DraftSerializer
import com.example.loanhub.domain.model.Draft
import com.example.loanhub.domain.model.LoanApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Хранилище заявок. Без DI — используется как синглтон.
 * Сохраняет данные в SharedPreferences при каждом изменении.
 */
object ApplicationsRepository {

    private val _applications = MutableStateFlow<List<LoanApplication>>(emptyList())
    val applications: StateFlow<List<LoanApplication>> = _applications.asStateFlow()

    private val _drafts = MutableStateFlow<List<Draft>>(emptyList())
    val drafts: StateFlow<List<Draft>> = _drafts.asStateFlow()

    /** Черновик заявки для перехода форма -> предпросмотр */
    private val _currentDraft = MutableStateFlow<LoanApplication?>(null)
    val currentDraft: StateFlow<LoanApplication?> = _currentDraft.asStateFlow()

    /** ID черновика, из которого создана заявка — удаляется при подтверждении */
    private var currentDraftId: String? = null

    /** ID заявки при редактировании — обновляется вместо добавления */
    private var editingApplicationId: String? = null

    private var persistenceContext: Context? = null

    fun initWithLoaded(applications: List<LoanApplication>) {
        _applications.value = applications
    }

    fun setPersistence(context: Context) {
        persistenceContext = context.applicationContext
        loadDrafts()
    }

    private fun loadDrafts() {
        persistenceContext?.getSharedPreferences("loanhub", Context.MODE_PRIVATE)
            ?.getString("drafts", "")?.let { json ->
                _drafts.value = DraftSerializer.fromJson(json)
            }
    }

    private fun saveToPreferences() {
        persistenceContext?.getSharedPreferences("loanhub", Context.MODE_PRIVATE)
            ?.edit()
            ?.putString("applications", ApplicationSerializer.toJson(_applications.value))
            ?.apply()
    }

    private fun saveDraftsToPreferences() {
        persistenceContext?.getSharedPreferences("loanhub", Context.MODE_PRIVATE)
            ?.edit()
            ?.putString("drafts", DraftSerializer.toJson(_drafts.value))
            ?.apply()
    }

    fun saveDraft(draft: Draft) {
        val list = _drafts.value.filter { it.id != draft.id } + draft
        _drafts.value = list.sortedByDescending { it.createdAt }
        saveDraftsToPreferences()
    }

    fun removeDraft(id: String) {
        _drafts.value = _drafts.value.filter { it.id != id }
        saveDraftsToPreferences()
    }

    fun getDraft(id: String): Draft? = _drafts.value.find { it.id == id }

    fun addApplication(application: LoanApplication) {
        _applications.value = _applications.value + application
        saveToPreferences()
    }

    fun updateApplication(id: String, application: LoanApplication) {
        _applications.value = _applications.value.map {
            if (it.id == id) application.copy(id = id, createdAt = it.createdAt) else it
        }
        saveToPreferences()
    }

    fun addApplications(applications: List<LoanApplication>) {
        _applications.value = _applications.value + applications
        saveToPreferences()
    }

    fun removeApplication(id: String) {
        _applications.value = _applications.value.filter { it.id != id }
        saveToPreferences()
    }

    fun getApplication(id: String): LoanApplication? =
        _applications.value.find { it.id == id }

    fun setCurrentDraft(application: LoanApplication?, fromDraftId: String? = null, editingId: String? = null) {
        _currentDraft.value = application
        currentDraftId = fromDraftId
        editingApplicationId = editingId
    }

    fun confirmDraft() {
        _currentDraft.value?.let { app ->
            editingApplicationId?.let { id ->
                updateApplication(id, app.copy(id = id))
            } ?: addApplication(app)
            _currentDraft.value = null
        }
        editingApplicationId = null
        currentDraftId?.let { removeDraft(it) }
        currentDraftId = null
    }

    fun getApplicationsByType(loanType: com.example.loanhub.domain.model.LoanType): List<LoanApplication> =
        _applications.value.filter { it.loanType == loanType }
}

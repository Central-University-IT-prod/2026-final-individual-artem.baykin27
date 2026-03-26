package com.example.loanhub.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.loanhub.data.repository.ApplicationsRepository
import com.example.loanhub.domain.model.LoanApplication
import com.example.loanhub.domain.model.LoanType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanFormScreen(
    loanType: LoanType,
    draftId: String? = null,
    applicationId: String? = null,
    onComplete: (LoanApplication) -> Unit,
    onBack: () -> Unit
) {
    val viewModel: LoanFormViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return LoanFormViewModel(loanType, draftId, applicationId) as T
            }
        }
    )
    val state by viewModel.state.collectAsState()

    fun handleBack() {
        viewModel.createDraft()?.let { ApplicationsRepository.saveDraft(it) }
        onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (applicationId != null) "Редактирование: ${loanType.displayName}" else loanType.displayName) },
                navigationIcon = {
                    IconButton(onClick = { handleBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        val onNextOrSubmit: () -> Unit = {
            if (viewModel.nextStep()) {
                // moved to next step
            } else {
                val app = viewModel.buildApplication()
                ApplicationsRepository.setCurrentDraft(app, viewModel.draftIdForConfirm, viewModel.editingApplicationId)
                onComplete(app)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(viewModel.totalSteps) { index ->
                        LinearProgressIndicator(
                            progress = { if (index <= state.currentStep) 1f else 0f },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Шаг ${state.currentStep + 1} из ${viewModel.totalSteps}",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(16.dp))
                when (state.currentStep) {
                    0 -> FormStep0(
                        state = state,
                        loanType = loanType,
                        onUpdate = viewModel::updateField,
                        onSubmit = onNextOrSubmit,
                        onValidateField = viewModel::validateFieldOnBlur
                    )
                    1 -> FormStep1(
                        state = state,
                        loanType = loanType,
                        onUpdate = viewModel::updateField,
                        onSubmit = onNextOrSubmit,
                        onValidateField = viewModel::validateFieldOnBlur
                    )
                    2 -> FormStep2(
                        state = state,
                        loanType = loanType,
                        onUpdate = viewModel::updateField,
                        onCurrencyChange = viewModel::updateCurrency,
                        onSubmit = onNextOrSubmit,
                        onValidateField = viewModel::validateFieldOnBlur
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (state.currentStep > 0) {
                    Button(
                        onClick = { viewModel.prevStep() }
                    ) {
                        Text("Назад")
                    }
                }
                Button(
                    onClick = onNextOrSubmit,
                    modifier = (if (state.currentStep > 0) Modifier.wrapContentWidth() else Modifier.fillMaxWidth()).testTag("button_next"),
                    enabled = viewModel.isCurrentStepComplete()
                ) {
                    Text(if (state.currentStep == viewModel.totalSteps - 1) "К предпросмотру" else "Далее")
                }
            }
        }
    }
}

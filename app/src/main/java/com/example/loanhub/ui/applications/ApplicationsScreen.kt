package com.example.loanhub.ui.applications

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.loanhub.data.repository.ApplicationsRepository
import com.example.loanhub.domain.model.Draft
import com.example.loanhub.domain.model.LoanApplication
import com.example.loanhub.domain.model.LoanType

@Composable
fun ApplicationsScreen(
    onApplicationClick: (LoanApplication) -> Unit,
    onDraftContinue: (Draft) -> Unit = {}
) {
    val viewModel: ApplicationsViewModel = viewModel()
    val applications by viewModel.filteredApplications.collectAsState()
    val drafts by ApplicationsRepository.drafts.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var deleteTarget by remember { mutableStateOf<LoanApplication?>(null) }
    var deleteDraftTarget by remember { mutableStateOf<Draft?>(null) }

    val jsonPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.importFromJson(context, it) }
    }
    val csvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.importFromCsv(context, it) }
    }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Удалить заявку?") },
            text = { Text("Заявка будет удалена безвозвратно.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget?.let { viewModel.deleteApplication(it.id) }
                    deleteTarget = null
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Отмена") } }
        )
    }
    if (deleteDraftTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteDraftTarget = null },
            title = { Text("Удалить черновик?") },
            text = { Text("Черновик будет удалён безвозвратно.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteDraftTarget?.let { ApplicationsRepository.removeDraft(it.id) }
                    deleteDraftTarget = null
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteDraftTarget = null }) { Text("Отмена") } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Мои заявки",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { jsonPicker.launch(arrayOf("application/json")) }
            ) {
                Icon(Icons.Default.Add, contentDescription = null, Modifier.padding(end = 4.dp))
                Text("Загрузить JSON")
            }
            OutlinedButton(
                onClick = { csvPicker.launch(arrayOf("text/csv", "text/plain")) }
            ) {
                Icon(Icons.Default.Add, contentDescription = null, Modifier.padding(end = 4.dp))
                Text("Загрузить CSV")
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                enabled = applications.isNotEmpty(),
                onClick = {
                    scope.launch(Dispatchers.IO) {
                        viewModel.exportToJsonFile(context)?.let { uri ->
                            withContext(Dispatchers.Main) {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Экспорт JSON"))
                            }
                        }
                    }
                }
            ) {
                Icon(Icons.Default.Share, contentDescription = null, Modifier.padding(end = 4.dp))
                Text("Выгрузить JSON")
            }
            Button(
                enabled = applications.isNotEmpty(),
                onClick = {
                    scope.launch(Dispatchers.IO) {
                        viewModel.exportToCsvFile(context)?.let { uri ->
                            withContext(Dispatchers.Main) {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Экспорт CSV"))
                            }
                        }
                    }
                }
            ) {
                Icon(Icons.Default.Share, contentDescription = null, Modifier.padding(end = 4.dp))
                Text("Выгрузить CSV")
            }
        }
        if (uiState.isLoading && applications.isEmpty() && drafts.isEmpty()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(5) {
                    ShimmerSkeletonCard()
                }
            }
        } else if (applications.isEmpty() && drafts.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Нет оформленных заявок",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Перейдите в раздел «Кредиты» для оформления",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (drafts.isNotEmpty()) {
                    item {
                        Text(
                            text = "Черновики",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(drafts) { draft ->
                        DraftCard(
                            draft = draft,
                            onContinue = { onDraftContinue(draft) },
                            onDelete = { deleteDraftTarget = draft }
                        )
                    }
                }
                if (applications.isNotEmpty()) {
                    item {
                        Text(
                            text = "Оформленные заявки",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = if (drafts.isNotEmpty()) 16.dp else 8.dp)
                        )
                    }
                    items(applications) { app ->
                        ApplicationCard(
                            application = app,
                            onClick = { onApplicationClick(app) },
                            onLongClick = { deleteTarget = app }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShimmerSkeletonCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .background(
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            RoundedCornerShape(4.dp)
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(16.dp)
                        .background(
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            RoundedCornerShape(4.dp)
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DraftCard(
    draft: Draft,
    onContinue: () -> Unit,
    onDelete: () -> Unit
) {
    val loanTypeName = try {
        LoanType.valueOf(draft.loanType).displayName
    } catch (_: Exception) { draft.loanType }
    val stepLabel = when (draft.currentStep) {
        0 -> "Шаг 1: Паспортные данные"
        1 -> "Шаг 2: Контакты"
        else -> "Шаг ${draft.currentStep + 1}"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = loanTypeName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stepLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(onClick = onContinue) {
                Text("Продолжить")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить черновик")
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ApplicationCard(
    application: LoanApplication,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = application.loanType.displayName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = application.fio.ifBlank { "-" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

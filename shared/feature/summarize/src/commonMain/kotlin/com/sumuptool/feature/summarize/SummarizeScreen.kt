package com.sumuptool.feature.summarize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.sumuptool.core.common.navigation.Routes
import com.sumuptool.domain.model.SummaryType
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class, ExperimentalLayoutApi::class)
@Composable
fun SummarizeScreen(
    navController: NavHostController,
    initialSource: String
) {
    val viewModel: SummarizeViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialSource) {
        if (initialSource.isNotEmpty()) viewModel.setSource(initialSource)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Summarize") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.source,
                onValueChange = viewModel::setSource,
                label = { Text("URL or text") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            SummaryTypeChips(
                selected = state.summaryType,
                onSelect = viewModel::setSummaryType
            )

            ProviderAndModel(state, viewModel, onManageProviders = { navController.navigate(Routes.Providers) })

            state.error?.let { Text(it.message, color = MaterialTheme.colorScheme.error) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.running) {
                    Button(onClick = { viewModel.stop() }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Pause, contentDescription = null); Text(" Stop")
                    }
                } else {
                    Button(onClick = { viewModel.run() }, modifier = Modifier.weight(1f), enabled = state.selectedProviderId != null) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null); Text(" Summarize")
                    }
                    IconButton(onClick = { viewModel.reset() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Reset")
                    }
                }
            }

            state.progress?.let { p ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(progress = { p.percent })
                    Text("${p.phase.name.lowercase().replaceFirstChar { it.titlecase() }}…", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (state.finishedSummary != null || state.streamed.isNotEmpty()) {
                HorizontalDivider()
                Text("Result", style = MaterialTheme.typography.titleMedium)
                val text = state.finishedSummary?.summaryText ?: state.streamed
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(text, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryTypeChips(selected: SummaryType, onSelect: (SummaryType) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(SummaryType.SHORT, SummaryType.NORMAL, SummaryType.DETAILED, SummaryType.BULLETS, SummaryType.ELI5, SummaryType.TECHNICAL).forEach { t ->
            AssistChip(
                onClick = { onSelect(t) },
                label = { Text(t.label) },
                leadingIcon = if (selected == t) ({ Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) }) else null
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProviderAndModel(
    state: SummarizeViewModel.UiState,
    viewModel: SummarizeViewModel,
    onManageProviders: () -> Unit
) {
    var providerExpanded by remember { mutableStateOf(false) }
    var modelExpanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExposedDropdownMenuBox(
                expanded = providerExpanded,
                onExpandedChange = { providerExpanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = state.providers.firstOrNull { it.id == state.selectedProviderId }?.name ?: "Provider",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Provider") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = providerExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = providerExpanded, onDismissRequest = { providerExpanded = false }) {
                    state.providers.forEach { p ->
                        DropdownMenuItem(text = { Text(p.name) }, onClick = { viewModel.setProvider(p.id); providerExpanded = false })
                    }
                }
            }
            ExposedDropdownMenuBox(
                expanded = modelExpanded,
                onExpandedChange = { modelExpanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = state.selectedModel ?: "Model",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Model") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = modelExpanded, onDismissRequest = { modelExpanded = false }) {
                    state.models.forEach { m ->
                        DropdownMenuItem(text = { Text(m.displayName ?: m.id) }, onClick = { viewModel.setModel(m.id); modelExpanded = false })
                    }
                }
            }
        }
        if (state.providers.isEmpty()) {
            TextButton(onClick = onManageProviders, modifier = Modifier.fillMaxWidth()) {
                Text("Add an AI provider (API Key) to start")
            }
        } else {
            TextButton(onClick = onManageProviders) {
                Text("Manage Providers")
            }
        }
    }
}

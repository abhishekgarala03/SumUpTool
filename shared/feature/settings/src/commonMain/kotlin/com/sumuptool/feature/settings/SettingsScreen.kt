package com.sumuptool.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.sumuptool.core.designsystem.theme.SumUpFontScale
import com.sumuptool.core.datastore.PreferencesRepository
import com.sumuptool.domain.model.SummaryType
import com.sumuptool.domain.usecase.PreferencesRepository as DomainPrefs
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

class SettingsViewModel(
    private val prefs: DomainPrefs,
    private val corePrefs: PreferencesRepository
) : ViewModel() {

    data class UiState(
        val theme: String = "system",
        val streaming: Boolean = true,
        val defaultSummaryType: SummaryType = SummaryType.NORMAL,
        val fontScale: SumUpFontScale = SumUpFontScale.Default,
        val autoSave: Boolean = true,
        val analyticsEnabled: Boolean = false
    )

    val state: StateFlow<UiState> = combine(
        prefs.observeTheme(),
        prefs.observeStreamingEnabled(),
        prefs.observeDefaultSummaryType(),
        prefs.observeFontScale(),
        prefs.observeAnalyticsEnabled()
    ) { theme, streaming, type, fontScale, analytics ->
        UiState(
            theme = theme,
            streaming = streaming,
            defaultSummaryType = type,
            fontScale = SumUpFontScale.fromMultiplier(fontScale),
            analyticsEnabled = analytics
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState())

    fun setTheme(theme: String) = viewModelScope.launch { prefs.setTheme(theme) }
    fun setStreaming(v: Boolean) = viewModelScope.launch { prefs.setStreamingEnabled(v) }
    fun setDefaultType(t: SummaryType) = viewModelScope.launch { prefs.setDefaultSummaryType(t) }
    fun setFontScale(scale: SumUpFontScale) = viewModelScope.launch { prefs.setFontScale(scale.multiplier) }
    fun setAnalyticsEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setAnalyticsEnabled(enabled) }
    
    fun clearHistory() = viewModelScope.launch {
        corePrefs.putBoolean("history_cleared", true)
    }
    fun clearCache() = viewModelScope.launch { }
    fun exportSettings() = viewModelScope.launch { }
}

@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(navController: NavHostController) {
    val vm: SettingsViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(topBar = {
        TopAppBar(title = { Text("Settings") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, contentDescription = null) }
        })
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Section("Appearance") {
                Text("Theme: ${state.theme.replaceFirstChar { it.titlecase() }}", style = MaterialTheme.typography.bodyMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("system", "light", "dark").forEach { t ->
                        FilterChip(t.replaceFirstChar { it.titlecase() }, state.theme == t) { vm.setTheme(t) }
                    }
                }
                Text("Font size", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SumUpFontScale.entries.forEach { scale ->
                        FilterChip(scale.name, state.fontScale == scale) { vm.setFontScale(scale) }
                    }
                }
            }
            HorizontalDivider()
            Section("Generation") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Streaming responses", modifier = Modifier.weight(1f))
                    Switch(checked = state.streaming, onCheckedChange = vm::setStreaming)
                }
                Text("Default summary type", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryType.entries.take(8).forEach { t ->
                        FilterChip(t.label, state.defaultSummaryType == t) { vm.setDefaultType(t) }
                    }
                }
            }
            HorizontalDivider()
            Section("Privacy") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Analytics (anonymous)", modifier = Modifier.weight(1f))
                    Switch(checked = state.analyticsEnabled, onCheckedChange = vm::setAnalyticsEnabled)
                }
                Text("API keys are stored encrypted on-device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()
            Section("Data") {
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) { 
                    Text("Clear cache", modifier = Modifier.weight(1f)); Text("Run", color = MaterialTheme.colorScheme.primary) 
                }
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) { 
                    Text("Clear history", modifier = Modifier.weight(1f)); Text("Run", color = MaterialTheme.colorScheme.primary) 
                }
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) { 
                    Text("Export settings", modifier = Modifier.weight(1f)); Text("Run", color = MaterialTheme.colorScheme.primary) 
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) }
    )
}

package com.sumuptool.feature.providers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.sumuptool.domain.model.Provider
import com.sumuptool.domain.model.SummaryType
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun ProviderEditScreen(
    navController: NavHostController,
    providerId: String?
) {
    val viewModel: ProvidersViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val existing = state.providers.firstOrNull { it.id == providerId }

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var baseUrl by remember { mutableStateOf(existing?.baseUrl ?: "https://api.openai.com/v1") }
    var apiKey by remember { mutableStateOf("") }
    var defaultModel by remember { mutableStateOf(existing?.defaultModel ?: "gpt-4o-mini") }
    var temperature by remember { mutableStateOf(existing?.temperature?.toString() ?: "0.3") }
    var maxTokens by remember { mutableStateOf(existing?.maxTokens?.toString() ?: "2048") }
    var systemPrompt by remember { mutableStateOf(existing?.systemPrompt ?: "") }
    var enabled by remember { mutableStateOf(existing?.enabled ?: true) }
    var presetExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(providerId) {
        if (providerId != null) {
            val cfg = viewModel.loadConfig(providerId)
            if (cfg != null) {
                apiKey = cfg.apiKey
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (providerId == null) "Add Provider" else "Edit Provider") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.testConnection(providerId ?: "")
                    }) { Text("Test") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Base URL") }, modifier = Modifier.fillMaxWidth())

            // Preset chips
            ExposedDropdownMenuBox(expanded = presetExpanded, onExpandedChange = { presetExpanded = it }) {
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("Preset") },
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = presetExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = presetExpanded, onDismissRequest = { presetExpanded = false }) {
                    listOf(
                        "OpenAI" to "https://api.openai.com/v1",
                        "OpenRouter" to "https://openrouter.ai/api/v1",
                        "Groq" to "https://api.groq.com/openai/v1",
                        "Together AI" to "https://api.together.xyz/v1",
                        "DeepSeek" to "https://api.deepseek.com/v1",
                        "Mistral" to "https://api.mistral.ai/v1",
                        "Fireworks" to "https://api.fireworks.ai/inference/v1",
                        "Ollama" to "http://localhost:11434/v1",
                        "LM Studio" to "http://localhost:1234/v1"
                    ).forEach { (label, url) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = { baseUrl = url; presetExpanded = false }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = apiKey, onValueChange = { apiKey = it },
                label = { Text("API Key") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(value = defaultModel, onValueChange = { defaultModel = it }, label = { Text("Default Model") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = temperature, onValueChange = { temperature = it }, label = { Text("Temperature (0.0–1.0)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = maxTokens, onValueChange = { maxTokens = it }, label = { Text("Max Tokens") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = systemPrompt, onValueChange = { systemPrompt = it }, label = { Text("System Prompt") }, minLines = 3, modifier = Modifier.fillMaxWidth())

            state.error?.let { msg ->
                Text(msg, color = MaterialTheme.colorScheme.error)
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val id = existing?.id ?: Random.nextLong().toString(36)
                    val p = Provider(
                        id = id,
                        name = name.ifBlank { "Provider" },
                        baseUrl = baseUrl,
                        enabled = enabled,
                        defaultModel = defaultModel,
                        temperature = temperature.toDoubleOrNull() ?: 0.3,
                        maxTokens = maxTokens.toIntOrNull() ?: 2048,
                        systemPrompt = systemPrompt.ifBlank { null },
                        isFavorite = existing?.isFavorite ?: false,
                        position = existing?.position ?: state.providers.size,
                        notes = existing?.notes
                    )
                    if (existing != null) viewModel.updateProvider(p, apiKey) else viewModel.addProvider(p, apiKey)
                    navController.popBackStack()
                }
            ) { Text(if (existing != null) "Save" else "Add") }
        }
    }
}
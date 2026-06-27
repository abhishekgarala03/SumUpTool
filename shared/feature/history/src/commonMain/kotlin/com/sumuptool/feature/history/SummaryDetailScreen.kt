package com.sumuptool.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.sumuptool.domain.model.Summary
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun SummaryDetailScreen(navController: NavHostController, id: String) {
    val viewModel: SummaryDetailViewModel = koinViewModel()
    LaunchedEffect(id) { viewModel.load(id) }
    val s: Summary? by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(s?.title ?: "Summary") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    s?.let {
                        IconButton(onClick = { viewModel.setPinned(id, !it.isPinned) }) {
                            Icon(Icons.Filled.PushPin, contentDescription = "Pin", tint = if (it.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = { viewModel.setFavorite(id, !it.isFavorite) }) {
                            Icon(if (it.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder, contentDescription = "Favorite")
                        }
                        IconButton(onClick = {}) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                        IconButton(onClick = {}) { Icon(Icons.Filled.Share, contentDescription = "Share") }
                        IconButton(onClick = { viewModel.delete(id); navController.popBackStack() }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { padding ->
        s?.let { sum ->
            Column(modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(sum.summaryText, style = MaterialTheme.typography.bodyLarge)
                sum.cleanedText?.let { cleaned ->
                    Text("Source", style = MaterialTheme.typography.titleMedium)
                    Text(cleaned, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Tokens in: ${sum.inputTokens} • out: ${sum.outputTokens} • est. cost: $${"%.4f".format(sum.costUsd)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } ?: Text("Loading…", modifier = Modifier.padding(padding).padding(24.dp))
    }
}
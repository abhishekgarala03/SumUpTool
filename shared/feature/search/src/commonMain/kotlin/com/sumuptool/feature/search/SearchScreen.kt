package com.sumuptool.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.sumuptool.core.designsystem.components.EmptyState
import com.sumuptool.core.designsystem.components.SumUpCard
import com.sumuptool.domain.model.Summary
import com.sumuptool.domain.usecase.SummaryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

class SearchViewModel(private val repo: SummaryRepository) : ViewModel() {
    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()
    private var debounce: Job? = null

    fun onQueryChanged(q: String) {
        _state.value = _state.value.copy(query = q)
        debounce?.cancel()
        debounce = viewModelScope.launch {
            delay(300)
            if (q.isBlank()) { _state.value = _state.value.copy(results = emptyList()); return@launch }
            val results = repo.fullTextSearch(q).ifEmpty { repo.search(q) }
            _state.value = _state.value.copy(results = results)
        }
    }
}

data class SearchUiState(val query: String = "", val results: List<Summary> = emptyList())

@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun SearchScreen(navController: NavHostController) {
    val vm: SearchViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf(state.query) }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Search") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, contentDescription = null) }
        })
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = query, onValueChange = { query = it; vm.onQueryChanged(it) },
                placeholder = { Text("Search titles, summaries, URLs, tags…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            if (state.query.isBlank()) {
                EmptyState("Type to search", "Find any summary by title, content, source URL, or tags.", Modifier.fillMaxSize())
            } else if (state.results.isEmpty()) {
                EmptyState("No results", "Try different keywords.", Modifier.fillMaxSize())
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.results, key = { it.id }) { s ->
                        SumUpCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(s.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text(s.summaryText, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                s.sourceUrl?.let { url ->
                                    if (url.isNotBlank()) {
                                        Text(url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
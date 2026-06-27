package com.sumuptool.feature.collections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.sumuptool.core.designsystem.components.EmptyState
import com.sumuptool.core.designsystem.components.SumUpCard
import com.sumuptool.domain.model.Summary
import com.sumuptool.domain.model.SummaryCollection
import com.sumuptool.domain.usecase.CollectionRepository
import com.sumuptool.domain.usecase.SummaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

class CollectionsViewModel(
    private val collections: CollectionRepository,
    private val summaries: SummaryRepository
) : ViewModel() {
    data class UiState(val collections: List<SummaryCollection> = emptyList(), val counts: Map<String, Int> = emptyMap())
    val state: StateFlow<UiState> = combine(collections.observe(), summaries.observeAll()) { c, s ->
        UiState(collections = c, counts = s.groupingBy { it.collectionId ?: "" }.eachCount())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState())

    fun add(name: String) = viewModelScope.launch {
        collections.upsert(
            SummaryCollection(
                id = kotlin.random.Random.nextLong().toString(36),
                name = name, description = null, icon = "folder", color = null,
                isSmart = false, smartQuery = null, parentId = null, position = 0,
                createdAt = 0, updatedAt = 0
            )
        )
    }
}

class CollectionDetailViewModel(private val summaries: SummaryRepository) : ViewModel() {
    private val _state = MutableStateFlow<List<Summary>>(emptyList())
    val state: StateFlow<List<Summary>> = _state.asStateFlow()
    fun load(id: String) {
        viewModelScope.launch { summaries.observeCollection(id).collect { _state.value = it } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionsScreen(navController: NavHostController) {
    val vm: CollectionsViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    Scaffold(topBar = {
        TopAppBar(title = { Text("Collections") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, contentDescription = null) }
        })
    }, floatingActionButton = {
        ExtendedFloatingActionButton(onClick = { vm.add("New collection") }, icon = { Icon(Icons.Filled.Add, contentDescription = null) }, text = { Text("New") })
    }) { padding ->
        if (state.collections.isEmpty()) {
            EmptyState("No collections", "Create collections to organize summaries into Work, School, Research…", Modifier.padding(padding))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.collections, key = { it.id }) { c ->
                    SumUpCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(c.name, style = MaterialTheme.typography.titleMedium)
                            Text("${state.counts[c.id] ?: 0} summaries", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionDetailScreen(navController: NavHostController, id: String) {
    val vm: CollectionDetailViewModel = koinViewModel()
    androidx.compose.runtime.LaunchedEffect(id) { vm.load(id) }
    val state by vm.state.collectAsStateWithLifecycle()
    Scaffold(topBar = {
        TopAppBar(title = { Text("Collection") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, contentDescription = null) }
        })
    }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state, key = { it.id }) { s ->
                SumUpCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(s.title, style = MaterialTheme.typography.titleMedium)
                        Text(s.summaryText, maxLines = 2)
                    }
                }
            }
        }
    }
}
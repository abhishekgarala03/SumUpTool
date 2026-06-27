package com.sumuptool.feature.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.sumuptool.domain.usecase.SummaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(navController: NavHostController) {
    val viewModel: FavoritesViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(topBar = {
        TopAppBar(title = { Text("Favorites") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, contentDescription = null) }
        })
    }) { padding ->
        if (state.isEmpty()) {
            EmptyState("No favorites", "Tap the star icon on any summary to add it here.", Modifier.padding(padding))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state, key = { it.id }) { s -> FavoriteRow(s) }
            }
        }
    }
}

@Composable
private fun FavoriteRow(s: Summary) {
    SumUpCard(modifier = Modifier.fillMaxSize().padding(0.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(s.title)
            Text(s.summaryText, maxLines = 2)
        }
    }
}

class FavoritesViewModel(repository: SummaryRepository) : ViewModel() {
    private val _state = MutableStateFlow<List<Summary>>(emptyList())
    val state: StateFlow<List<Summary>> = _state.asStateFlow()
    init {
        viewModelScope.launch { repository.observeFavorites().collect { _state.value = it } }
    }
}
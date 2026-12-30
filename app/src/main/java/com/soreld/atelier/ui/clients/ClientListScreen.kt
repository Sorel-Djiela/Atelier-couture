package com.soreld.atelier.ui.clients

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.soreld.atelier.R
import com.soreld.atelier.data.ClientRepository
import com.soreld.atelier.ui.EmptyState
import com.soreld.atelier.ui.RoundPhoto
import com.soreld.atelier.ui.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ClientListViewModel @Inject constructor(repository: ClientRepository) : ViewModel() {
    val query = MutableStateFlow("")
    val clients = query.flatMapLatest { repository.observe(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@Composable
fun ClientListScreen(
    onProfile: () -> Unit,
    onNewClient: () -> Unit,
    onOpen: (String) -> Unit,
    viewModel: ClientListViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val clients by viewModel.clients.collectAsStateWithLifecycle()

    Screen(
        title = stringResource(R.string.tab_clients),
        onProfile = onProfile,
        floatingButton = {
            ExtendedFloatingActionButton(
                onClick = onNewClient,
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text(stringResource(R.string.new_client)) },
            )
        },
    ) { modifier ->
        Column(modifier) {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.query.value = it },
                placeholder = { Text(stringResource(R.string.search_client)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            if (clients.isEmpty()) {
                EmptyState(stringResource(if (query.isBlank()) R.string.no_client else R.string.no_result))
            } else {
                LazyColumn {
                    items(clients, key = { it.id }) { client ->
                        ListItem(
                            leadingContent = { RoundPhoto(client.photoPath) },
                            headlineContent = { Text("${client.lastName} ${client.firstName}".trim()) },
                            supportingContent = { if (client.phone.isNotEmpty()) Text(client.phone) },
                            modifier = Modifier.clickable { onOpen(client.id) },
                        )
                    }
                }
            }
        }
    }
}

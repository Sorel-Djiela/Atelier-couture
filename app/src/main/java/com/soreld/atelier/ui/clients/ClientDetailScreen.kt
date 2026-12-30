package com.soreld.atelier.ui.clients

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.soreld.atelier.R
import com.soreld.atelier.data.ClientRepository
import com.soreld.atelier.data.ProfileRepository
import com.soreld.atelier.data.local.DashboardDao
import com.soreld.atelier.domain.formatFcfa
import com.soreld.atelier.ui.RoundPhoto
import com.soreld.atelier.ui.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ClientDetailViewModel @Inject constructor(
    private val repository: ClientRepository,
    profiles: ProfileRepository,
    dashboard: DashboardDao,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val id: String = checkNotNull(savedState["clientId"])
    private val sharing = SharingStarted.WhileSubscribed(5_000)

    val client = repository.observeById(id).stateIn(viewModelScope, sharing, null)
    val fields = repository.observeFields(id).stateIn(viewModelScope, sharing, emptyList())
    val dialCode = profiles.profile.map { it.dialCode }.stateIn(viewModelScope, sharing, "237")
    val due = dashboard.unpaidByClient()
        .map { list -> list.firstOrNull { it.clientId == id }?.due ?: 0L }
        .stateIn(viewModelScope, sharing, 0L)

    fun delete(onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(repository.delete(id)) }
    }
}

@Composable
fun ClientDetailScreen(onBack: () -> Unit, viewModel: ClientDetailViewModel = hiltViewModel()) {
    val client by viewModel.client.collectAsStateWithLifecycle()
    val fields by viewModel.fields.collectAsStateWithLifecycle()
    val dialCode by viewModel.dialCode.collectAsStateWithLifecycle()
    val due by viewModel.due.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val current = client ?: return

    // Numéro local : on ajoute l'indicatif de l'atelier.
    val international = if (current.phone.length > 9) current.phone else dialCode + current.phone

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_client_title)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete { done ->
                        if (done) onBack() else context.toast(R.string.delete_client_blocked)
                    }
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    Screen(title = "${current.lastName} ${current.firstName}".trim(), onBack = onBack) { modifier ->
        LazyColumn(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { RoundPhoto(current.photoPath, size = 96) }
            if (current.phone.isNotEmpty()) {
                item {
                    Text(current.phone, style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            context.open(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+$international")), R.string.no_dialer)
                        }) { Text(stringResource(R.string.call)) }
                        OutlinedButton(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$international"))
                                .setPackage("com.whatsapp")
                            context.open(intent, R.string.no_whatsapp)
                        }) { Text(stringResource(R.string.whatsapp)) }
                    }
                }
            }
            if (current.note.isNotEmpty()) item { Text(current.note) }
            item { Text(stringResource(R.string.total_due, formatFcfa(due))) }
            item {
                HorizontalDivider()
                Text(stringResource(R.string.client_measures), style = MaterialTheme.typography.titleMedium)
            }
            items(fields, key = { it.id }) { Text("${it.label} (${it.unit})", Modifier.padding(start = 8.dp)) }
            item { TextButton(onClick = { confirmDelete = true }) { Text(stringResource(R.string.delete)) } }
        }
    }
}

private fun Context.toast(message: Int) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

private fun Context.open(intent: Intent, failure: Int) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        toast(failure)
    }
}

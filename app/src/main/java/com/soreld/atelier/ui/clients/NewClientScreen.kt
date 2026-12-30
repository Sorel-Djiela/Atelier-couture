package com.soreld.atelier.ui.clients

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.soreld.atelier.R
import com.soreld.atelier.ui.Screen

@Composable
fun NewClientScreen(
    onBack: () -> Unit,
    onCreated: (String) -> Unit,
    viewModel: NewClientViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var extra by rememberSaveable { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.edit { copy(photo = uri) }
    }

    LaunchedEffect(state.createdId) { state.createdId?.let(onCreated) }

    if (state.duplicatePhone) {
        AlertDialog(
            onDismissRequest = { viewModel.edit { copy(duplicatePhone = false) } },
            text = { Text(stringResource(R.string.duplicate_phone)) },
            confirmButton = {
                TextButton(onClick = { viewModel.save(ignoreDuplicate = true) }) {
                    Text(stringResource(R.string.save_anyway))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.edit { copy(duplicatePhone = false) } }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    Screen(title = stringResource(R.string.new_client), onBack = onBack) { modifier ->
        LazyColumn(
            modifier.imePadding().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Field(state.lastName, R.string.last_name) { viewModel.edit { copy(lastName = it) } }
                Field(state.firstName, R.string.first_name) { viewModel.edit { copy(firstName = it) } }
                Field(state.phone, R.string.phone, KeyboardType.Phone) { viewModel.edit { copy(phone = it) } }
                Field(state.note, R.string.note) { viewModel.edit { copy(note = it) } }
            }
            item {
                OutlinedButton(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text(stringResource(R.string.choose_photo)) }
                state.photo?.let { AsyncImage(it, contentDescription = null, Modifier.fillMaxWidth(0.4f)) }
            }
            item {
                Text(stringResource(R.string.client_measures), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.client_measures_hint), style = MaterialTheme.typography.bodySmall)
            }
            itemsIndexed(state.measures, key = { _, m -> m.label }) { index, measure ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = measure.checked, onCheckedChange = { viewModel.toggle(index) })
                    Text(measure.label, Modifier.weight(1f))
                    IconButton(onClick = { viewModel.move(index, -1) }, enabled = index > 0) {
                        Icon(Icons.Default.KeyboardArrowUp, stringResource(R.string.move_up))
                    }
                    IconButton(onClick = { viewModel.move(index, 1) }, enabled = index < state.measures.lastIndex) {
                        Icon(Icons.Default.KeyboardArrowDown, stringResource(R.string.move_down))
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = extra,
                        onValueChange = { extra = it },
                        label = { Text(stringResource(R.string.new_measure)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = {
                        viewModel.addMeasure(extra)
                        extra = ""
                    }) { Text(stringResource(R.string.add)) }
                }
            }
            item {
                Button(
                    onClick = { viewModel.save() },
                    enabled = state.lastName.isNotBlank() && !state.saving,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                ) { Text(stringResource(R.string.save)) }
            }
        }
    }
}

@Composable
private fun Field(
    value: String,
    label: Int,
    keyboard: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

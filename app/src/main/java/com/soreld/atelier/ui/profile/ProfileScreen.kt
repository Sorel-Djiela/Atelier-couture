package com.soreld.atelier.ui.profile

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.soreld.atelier.R
import com.soreld.atelier.data.ProfileRepository
import com.soreld.atelier.data.WorkshopProfile
import com.soreld.atelier.ui.RoundPhoto
import com.soreld.atelier.ui.Screen
import com.soreld.atelier.ui.onboarding.DialCodePicker
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(private val repository: ProfileRepository) : ViewModel() {
    val profile = repository.profile.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun save(profile: WorkshopProfile, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.save(profile)
            onDone()
        }
    }
}

@Composable
fun ProfileScreen(onBack: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val stored by viewModel.profile.collectAsStateWithLifecycle()
    Screen(title = stringResource(R.string.profile), onBack = onBack) { modifier ->
        stored?.let { ProfileForm(it, viewModel, modifier) }
    }
}

@Composable
private fun ProfileForm(profile: WorkshopProfile, viewModel: ProfileViewModel, modifier: Modifier) {
    var workshop by rememberSaveable { mutableStateOf(profile.workshopName) }
    var owner by rememberSaveable { mutableStateOf(profile.ownerName) }
    var dialCode by rememberSaveable { mutableStateOf(profile.dialCode) }
    var phone by rememberSaveable { mutableStateOf(profile.phone) }
    var measures by rememberSaveable { mutableStateOf(profile.defaultMeasures.joinToString("\n")) }
    val context = LocalContext.current

    Column(
        modifier.imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RoundPhoto(profile.logoPath, size = 96)
        OutlinedTextField(workshop, { workshop = it.take(50) }, Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.workshop_name)) }, singleLine = true)
        OutlinedTextField(owner, { owner = it }, Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.full_name)) }, singleLine = true)
        DialCodePicker(dialCode) { dialCode = it }
        OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.phone)) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        Text(stringResource(R.string.default_measures), style = MaterialTheme.typography.titleMedium)
        // Une mesure par ligne : simple à corriger et à réordonner.
        OutlinedTextField(measures, { measures = it }, Modifier.fillMaxWidth(), minLines = 6)
        Button(
            onClick = {
                val list = measures.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                viewModel.save(
                    profile.copy(
                        workshopName = workshop, ownerName = owner, dialCode = dialCode,
                        phone = phone, defaultMeasures = list,
                    ),
                ) { Toast.makeText(context, R.string.profile_saved, Toast.LENGTH_SHORT).show() }
            },
            enabled = workshop.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.save)) }
    }
}

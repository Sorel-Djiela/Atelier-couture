package com.soreld.atelier.ui.onboarding

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.soreld.atelier.R
import com.soreld.atelier.data.ImageStore
import com.soreld.atelier.data.ProfileRepository
import com.soreld.atelier.data.WorkshopProfile
import com.soreld.atelier.ui.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

private val DIAL_CODES = listOf(
    "237" to "Cameroun", "225" to "Côte d'Ivoire", "221" to "Sénégal", "241" to "Gabon",
    "242" to "Congo", "243" to "RD Congo", "229" to "Bénin", "228" to "Togo",
    "223" to "Mali", "226" to "Burkina Faso",
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val profiles: ProfileRepository,
    private val images: ImageStore,
) : ViewModel() {

    fun finish(profile: WorkshopProfile, logo: Uri?) {
        viewModelScope.launch {
            val logoPath = logo?.let { images.import(it) }
            profiles.save(profile.copy(logoPath = logoPath, onboarded = true))
        }
    }
}

/** Deux écrans seulement. Les mesures se choisissent à la création de chaque client. */
@Composable
fun OnboardingScreen(viewModel: OnboardingViewModel = hiltViewModel()) {
    var step by rememberSaveable { mutableStateOf(0) }
    var workshop by rememberSaveable { mutableStateOf("") }
    var logo by rememberSaveable { mutableStateOf<String?>(null) }
    var owner by rememberSaveable { mutableStateOf("") }
    var dialCode by rememberSaveable { mutableStateOf("237") }
    var phone by rememberSaveable { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { logo = it.toString() }
    }
    BackHandler(enabled = step == 1) { step = 0 }

    Screen(
        title = stringResource(if (step == 0) R.string.onboarding_workshop_title else R.string.onboarding_owner_title),
        onBack = if (step == 1) ({ step = 0 }) else null,
    ) { modifier ->
        Column(
            modifier.imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (step == 0) {
                OutlinedTextField(
                    value = workshop,
                    onValueChange = { workshop = it.take(50) },
                    label = { Text(stringResource(R.string.workshop_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text(stringResource(R.string.logo_optional)) }
                if (logo != null) AsyncImage(Uri.parse(logo), null, Modifier.fillMaxWidth(0.4f))
                Button(
                    onClick = { step = 1 },
                    enabled = workshop.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.next)) }
            } else {
                OutlinedTextField(
                    value = owner,
                    onValueChange = { owner = it },
                    label = { Text(stringResource(R.string.full_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                DialCodePicker(dialCode) { dialCode = it }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(stringResource(R.string.phone)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        viewModel.finish(
                            WorkshopProfile(workshop, owner, dialCode, phone),
                            logo?.let(Uri::parse),
                        )
                    },
                    enabled = owner.isNotBlank() && phone.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.finish)) }
            }
        }
    }
}

@Composable
fun DialCodePicker(selected: String, onSelect: (String) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box(contentAlignment = Alignment.CenterStart) {
        OutlinedButton(onClick = { open = true }) {
            Text("${stringResource(R.string.country_code)} +$selected")
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DIAL_CODES.forEach { (code, country) ->
                DropdownMenuItem(
                    text = { Text("$country (+$code)") },
                    onClick = {
                        onSelect(code)
                        open = false
                    },
                )
            }
        }
    }
}

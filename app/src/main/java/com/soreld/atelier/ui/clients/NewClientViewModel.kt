package com.soreld.atelier.ui.clients

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soreld.atelier.data.ClientRepository
import com.soreld.atelier.data.ImageStore
import com.soreld.atelier.data.NewClient
import com.soreld.atelier.data.ProfileRepository
import com.soreld.atelier.domain.searchKey
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MeasureChoice(val label: String, val checked: Boolean = true)

data class NewClientState(
    val lastName: String = "",
    val firstName: String = "",
    val phone: String = "",
    val note: String = "",
    val photo: Uri? = null,
    val measures: List<MeasureChoice> = emptyList(),
    val duplicatePhone: Boolean = false,
    val saving: Boolean = false,
    val createdId: String? = null,
)

@HiltViewModel
class NewClientViewModel @Inject constructor(
    private val clients: ClientRepository,
    private val images: ImageStore,
    profiles: ProfileRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(NewClientState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // La liste par défaut est copiée : la modifier ici ne touche personne d'autre.
            val defaults = profiles.profile.first().defaultMeasures.map { MeasureChoice(it) }
            _state.update { it.copy(measures = defaults) }
        }
    }

    fun edit(change: NewClientState.() -> NewClientState) = _state.update { it.change() }

    fun toggle(index: Int) = edit {
        copy(measures = measures.mapIndexed { i, m -> if (i == index) m.copy(checked = !m.checked) else m })
    }

    fun move(index: Int, offset: Int) = edit {
        val target = index + offset
        if (target !in measures.indices) return@edit this
        copy(measures = measures.toMutableList().apply { add(target, removeAt(index)) })
    }

    fun addMeasure(label: String) = edit {
        val clean = label.trim()
        if (clean.isEmpty() || measures.any { searchKey(it.label) == searchKey(clean) }) this
        else copy(measures = measures + MeasureChoice(clean))
    }

    fun save(ignoreDuplicate: Boolean = false) {
        val form = _state.value
        if (form.saving || form.lastName.isBlank()) return
        edit { copy(saving = true, duplicatePhone = false) }
        viewModelScope.launch {
            if (!ignoreDuplicate && clients.phoneExists(form.phone)) {
                edit { copy(saving = false, duplicatePhone = true) }
                return@launch
            }
            val id = clients.create(
                NewClient(
                    lastName = form.lastName,
                    firstName = form.firstName,
                    phone = form.phone,
                    note = form.note,
                    photoPath = form.photo?.let { images.import(it) },
                    measures = form.measures.filter { it.checked }.map { it.label },
                ),
            )
            edit { copy(createdId = id) }
        }
    }
}

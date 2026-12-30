package com.soreld.atelier.data

import androidx.room.withTransaction
import com.soreld.atelier.data.local.AtelierDatabase
import com.soreld.atelier.data.local.ClientEntity
import com.soreld.atelier.data.local.MeasurementFieldEntity
import com.soreld.atelier.domain.digitsOnly
import com.soreld.atelier.domain.searchKey
import javax.inject.Inject

data class NewClient(
    val lastName: String,
    val firstName: String,
    val phone: String,
    val note: String,
    val photoPath: String?,
    val measures: List<String>,
)

class ClientRepository @Inject constructor(private val db: AtelierDatabase) {
    private val dao = db.clientDao()

    fun observe(query: String) = dao.observe(searchKey(query))
    fun observeById(id: String) = dao.observeById(id)
    fun observeFields(clientId: String) = dao.observeFields(clientId)

    suspend fun phoneExists(phone: String): Boolean {
        val digits = digitsOnly(phone)
        return digits.isNotEmpty() && dao.countByPhone(digits) > 0
    }

    /** Le client et son modèle de mesures sont créés ensemble, ou pas du tout. */
    suspend fun create(input: NewClient): String {
        val phone = digitsOnly(input.phone)
        val client = ClientEntity(
            lastName = input.lastName.trim(),
            firstName = input.firstName.trim(),
            phone = phone,
            note = input.note.trim(),
            photoPath = input.photoPath,
            searchKey = searchKey(input.lastName, input.firstName, phone),
        )
        db.withTransaction {
            dao.insert(client)
            dao.insertFields(
                input.measures.mapIndexed { index, label ->
                    MeasurementFieldEntity(clientId = client.id, label = label, position = index)
                },
            )
        }
        return client.id
    }

    /** Refusé tant que le client a des commandes non archivées. */
    suspend fun delete(id: String): Boolean = db.withTransaction {
        if (dao.openOrderCount(id) > 0) {
            false
        } else {
            dao.softDelete(id, System.currentTimeMillis())
            true
        }
    }
}

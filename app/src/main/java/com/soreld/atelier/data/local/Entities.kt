package com.soreld.atelier.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.soreld.atelier.domain.OrderStatus
import java.util.UUID

/*
 * Schéma complet de la V1. Chaque table porte un UUID et les colonnes de suivi,
 * pour pouvoir ajouter la synchronisation en V2 sans casser les données.
 * Les dates « métier » sont stockées en jours depuis 1970 (epochDay).
 */

data class SyncColumns(
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val deletedAt: Long? = null,
)

fun newId(): String = UUID.randomUUID().toString()

@Entity(tableName = "client", indices = [Index("searchKey"), Index("phone")])
data class ClientEntity(
    @PrimaryKey val id: String = newId(),
    val lastName: String,
    val firstName: String = "",
    val phone: String = "",
    val note: String = "",
    val photoPath: String? = null,
    /** Nom, prénom et téléphone normalisés, voir domain.searchKey. */
    val searchKey: String,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

/** Modèle de mesures propre à un client. Un champ retiré est masqué, jamais supprimé. */
@Entity(
    tableName = "measurement_field",
    foreignKeys = [ForeignKey(ClientEntity::class, ["id"], ["clientId"])],
    indices = [Index("clientId")],
)
data class MeasurementFieldEntity(
    @PrimaryKey val id: String = newId(),
    val clientId: String,
    val label: String,
    val position: Int,
    val unit: String = "cm",
    val hidden: Boolean = false,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(
    tableName = "measurement_set",
    foreignKeys = [ForeignKey(ClientEntity::class, ["id"], ["clientId"])],
    indices = [Index("clientId")],
)
data class MeasurementSetEntity(
    @PrimaryKey val id: String = newId(),
    val clientId: String,
    val takenOn: Long,
    val note: String = "",
    val garmentTypeId: String? = null,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(
    tableName = "measurement_value",
    foreignKeys = [
        ForeignKey(MeasurementSetEntity::class, ["id"], ["setId"]),
        ForeignKey(MeasurementFieldEntity::class, ["id"], ["fieldId"]),
    ],
    indices = [Index("setId"), Index("fieldId")],
)
data class MeasurementValueEntity(
    @PrimaryKey val id: String = newId(),
    val setId: String,
    val fieldId: String,
    val value: Double,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "garment_type")
data class GarmentTypeEntity(
    @PrimaryKey val id: String = newId(),
    val name: String,
    val position: Int,
    val minPrice: Long? = null,
    val maxPrice: Long? = null,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "price_extra")
data class PriceExtraEntity(
    @PrimaryKey val id: String = newId(),
    val label: String,
    val amount: Long,
    val garmentTypeId: String? = null,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(
    tableName = "orders",
    foreignKeys = [ForeignKey(ClientEntity::class, ["id"], ["clientId"])],
    indices = [Index("clientId"), Index("status", "dueOn")],
)
data class OrderEntity(
    @PrimaryKey val id: String = newId(),
    val clientId: String,
    val status: OrderStatus = OrderStatus.DEVIS,
    val receivedOn: Long,
    val fittingOn: Long? = null,
    val dueOn: Long,
    val deliveredOn: Long? = null,
    val estimateMin: Long? = null,
    val estimateMax: Long? = null,
    val agreedPrice: Long? = null,
    val archivedAt: Long? = null,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(
    tableName = "order_item",
    foreignKeys = [ForeignKey(OrderEntity::class, ["id"], ["orderId"])],
    indices = [Index("orderId")],
)
data class OrderItemEntity(
    @PrimaryKey val id: String = newId(),
    val orderId: String,
    val fabric: String = "",
    val price: Long? = null,
    val garmentTypeId: String? = null,
    val modelId: String? = null,
    val measurementSetId: String? = null,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "order_item_photo", indices = [Index("itemId")])
data class OrderItemPhotoEntity(
    @PrimaryKey val id: String = newId(),
    val itemId: String,
    val path: String,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(
    tableName = "payment",
    foreignKeys = [ForeignKey(OrderEntity::class, ["id"], ["orderId"])],
    indices = [Index("orderId"), Index("paidOn")],
)
data class PaymentEntity(
    @PrimaryKey val id: String = newId(),
    val orderId: String,
    val amount: Long,
    val paidOn: Long,
    val note: String = "",
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "feedback", indices = [Index("orderId")])
data class FeedbackEntity(
    @PrimaryKey val id: String = newId(),
    val orderId: String,
    val satisfaction: String? = null,
    val audioPath: String? = null,
    val durationMs: Long = 0,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "alteration", indices = [Index("feedbackId")])
data class AlterationEntity(
    @PrimaryKey val id: String = newId(),
    val feedbackId: String,
    val description: String,
    val done: Boolean = false,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "task", indices = [Index("dueOn"), Index("orderId")])
data class TaskEntity(
    @PrimaryKey val id: String = newId(),
    val title: String,
    val dueOn: Long,
    val done: Boolean = false,
    /** FREE, STEP ou ALTERATION. */
    val origin: String = "FREE",
    val orderId: String? = null,
    val alterationId: String? = null,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "model")
data class ModelEntity(
    @PrimaryKey val id: String = newId(),
    val title: String,
    val referencePrice: Long? = null,
    val note: String = "",
    val garmentTypeId: String? = null,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "model_photo", indices = [Index("modelId")])
data class ModelPhotoEntity(
    @PrimaryKey val id: String = newId(),
    val modelId: String,
    val path: String,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "tag")
data class TagEntity(
    @PrimaryKey val id: String = newId(),
    val name: String,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "model_tag", primaryKeys = ["modelId", "tagId"], indices = [Index("tagId")])
data class ModelTagEntity(
    val modelId: String,
    val tagId: String,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

@Entity(tableName = "expense", indices = [Index("spentOn")])
data class ExpenseEntity(
    @PrimaryKey val id: String = newId(),
    val label: String,
    val amount: Long,
    val spentOn: Long,
    val receiptPath: String? = null,
    val orderId: String? = null,
    @Embedded val sync: SyncColumns = SyncColumns(),
)

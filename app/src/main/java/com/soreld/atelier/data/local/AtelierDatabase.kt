package com.soreld.atelier.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ClientEntity::class, MeasurementFieldEntity::class, MeasurementSetEntity::class,
        MeasurementValueEntity::class, GarmentTypeEntity::class, PriceExtraEntity::class,
        OrderEntity::class, OrderItemEntity::class, OrderItemPhotoEntity::class,
        PaymentEntity::class, FeedbackEntity::class, AlterationEntity::class, TaskEntity::class,
        ModelEntity::class, ModelPhotoEntity::class, TagEntity::class, ModelTagEntity::class,
        ExpenseEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AtelierDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun dashboardDao(): DashboardDao
}

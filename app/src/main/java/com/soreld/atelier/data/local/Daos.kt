package com.soreld.atelier.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.soreld.atelier.domain.OrderStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {
    /** [query] doit déjà être normalisée avec domain.searchKey. */
    @Query(
        """SELECT * FROM client
           WHERE deletedAt IS NULL AND instr(searchKey, :query) > 0
           ORDER BY searchKey""",
    )
    fun observe(query: String): Flow<List<ClientEntity>>

    @Query("SELECT * FROM client WHERE id = :id AND deletedAt IS NULL")
    fun observeById(id: String): Flow<ClientEntity?>

    @Query(
        """SELECT * FROM measurement_field
           WHERE clientId = :clientId AND hidden = 0 AND deletedAt IS NULL
           ORDER BY position""",
    )
    fun observeFields(clientId: String): Flow<List<MeasurementFieldEntity>>

    @Query("SELECT COUNT(*) FROM client WHERE deletedAt IS NULL AND phone = :phone")
    suspend fun countByPhone(phone: String): Int

    @Insert
    suspend fun insert(client: ClientEntity)

    @Insert
    suspend fun insertFields(fields: List<MeasurementFieldEntity>)

    @Query("SELECT COUNT(*) FROM orders WHERE clientId = :id AND archivedAt IS NULL AND deletedAt IS NULL")
    suspend fun openOrderCount(id: String): Int

    /** Suppression logique : la ligne reste pour la future synchronisation. */
    @Query("UPDATE client SET deletedAt = :now, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)
}

data class StatusCount(val status: OrderStatus, val total: Int)

data class ClientDue(val clientId: String, val lastName: String, val firstName: String, val due: Long)

@Dao
interface DashboardDao {
    @Query(
        """SELECT COALESCE(SUM(amount), 0) FROM payment
           WHERE deletedAt IS NULL AND paidOn BETWEEN :from AND :to""",
    )
    fun collectedBetween(from: Long, to: Long): Flow<Long>

    @Query("SELECT status, COUNT(*) AS total FROM orders WHERE deletedAt IS NULL GROUP BY status")
    fun countByStatus(): Flow<List<StatusCount>>

    /** Seuls les soldes positifs comptent : un trop-perçu ne compense pas une dette. */
    @Query(
        """SELECT c.id AS clientId, c.lastName, c.firstName, SUM(o.agreedPrice - COALESCE(p.paid, 0)) AS due
           FROM orders o
           JOIN client c ON c.id = o.clientId
           LEFT JOIN (SELECT orderId, SUM(amount) AS paid FROM payment
                      WHERE deletedAt IS NULL GROUP BY orderId) p ON p.orderId = o.id
           WHERE o.deletedAt IS NULL AND o.status != 'ANNULEE' AND o.agreedPrice IS NOT NULL
                 AND o.agreedPrice > COALESCE(p.paid, 0)
           GROUP BY c.id
           ORDER BY due DESC""",
    )
    fun unpaidByClient(): Flow<List<ClientDue>>

    @Query(
        """SELECT COUNT(*) FROM orders
           WHERE deletedAt IS NULL AND status NOT IN ('LIVREE', 'ANNULEE') AND dueOn < :today""",
    )
    fun lateCount(today: Long): Flow<Int>

    @Query(
        """SELECT COUNT(*) FROM orders
           WHERE deletedAt IS NULL AND status NOT IN ('LIVREE', 'ANNULEE')
                 AND (dueOn BETWEEN :today AND :end OR fittingOn BETWEEN :today AND :end)""",
    )
    fun upcomingCount(today: Long, end: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM task WHERE deletedAt IS NULL AND done = 0 AND dueOn = :today")
    fun tasksDueCount(today: Long): Flow<Int>
}

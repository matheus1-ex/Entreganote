package com.delivery.entreganote.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.delivery.entreganote.data.EntregaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EntregaDao {

    @Query("SELECT * FROM entregas ORDER BY id DESC")
    fun observarEntregas(): Flow<List<EntregaEntity>>

    @Query("SELECT COALESCE(SUM(valor), 0.0) FROM entregas")
    fun observarTotalDia(): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(entrega: EntregaEntity): Long

    @Update
    suspend fun atualizar(entrega: EntregaEntity)

    @Delete
    suspend fun deletar(entrega: EntregaEntity)
}

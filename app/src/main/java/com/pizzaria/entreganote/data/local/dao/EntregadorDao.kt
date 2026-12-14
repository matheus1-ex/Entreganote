package com.pizzaria.entreganote.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pizzaria.entreganote.data.EntregadorEntity
import com.pizzaria.entreganote.model.Disponivel
import com.pizzaria.entreganote.model.StatusPedido
import kotlinx.coroutines.flow.Flow

@Dao
interface EntregadorDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserir(entregador: EntregadorEntity)

    @Update
    suspend fun atualizar(entregador: EntregadorEntity)

    @Query("SELECT * FROM entregadores WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): EntregadorEntity?

    @Query("SELECT * FROM entregadores WHERE id = :id LIMIT 1")
    fun observarPorId(id: Int): Flow<EntregadorEntity?>

    @Query("SELECT * FROM entregadores ORDER BY Nome ASC")
    fun observarTodos(): Flow<List<EntregadorEntity>>

    @Query(
        """
        UPDATE entregadores
        SET disponibilidade = :disponibilidade,
            ultimaSincronizacaoMillis = :sincronizadoEm
        WHERE id = :id
        """
    )
    suspend fun atualizarDisponibilidade(
        id: Int,
        disponibilidade: Disponivel,
        sincronizadoEm: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE entregadores
        SET statusPedido = :statusPedido,
            ultimaSincronizacaoMillis = :sincronizadoEm
        WHERE id = :id
        """
    )
    suspend fun atualizarStatusPedido(
        id: Int,
        statusPedido: StatusPedido,
        sincronizadoEm: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE entregadores
        SET disponibilidade = :disponibilidade,
            statusPedido = :statusPedido,
            ultimaSincronizacaoMillis = :sincronizadoEm
        WHERE id = :id
        """
    )
    suspend fun sincronizarSituacao(
        id: Int,
        disponibilidade: Disponivel,
        statusPedido: StatusPedido,
        sincronizadoEm: Long = System.currentTimeMillis()
    )
}
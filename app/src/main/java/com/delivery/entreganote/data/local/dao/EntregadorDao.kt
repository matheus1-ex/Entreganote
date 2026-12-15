package com.delivery.entreganote.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.delivery.entreganote.data.EntregadorEntity

@Dao
interface EntregadorDao {

    // Salva um novo entregador no cadastro (substitui se o mesmo ID já existir)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(entregador: EntregadorEntity)

    // Atualiza os dados do entregador (caso edite algo no painel depois)
    @Update
    suspend fun atualizar(entregador: EntregadorEntity)

    // Busca o entregador pelo ID para checar ID duplicado ou carregar na MainActivity
    @Query("SELECT * FROM entregadores WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): EntregadorEntity?

    // Valida o login na LoginActivity pela senha cadastrada
    @Query("SELECT * FROM entregadores WHERE Senha = :senha LIMIT 1")
    suspend fun buscarPorSenha(senha: String): EntregadorEntity?
}
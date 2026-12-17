package com.delivery.entreganote.data.local

import androidx.room.TypeConverter
import com.delivery.entreganote.model.StatusEntrega
import com.delivery.entreganote.model.TipoEncomenda

class Converters {

    @TypeConverter
    fun deStatusEntrega(valor: StatusEntrega): String = valor.name

    @TypeConverter
    fun paraStatusEntrega(nome: String): StatusEntrega =
        runCatching { StatusEntrega.valueOf(nome) }.getOrDefault(StatusEntrega.PENDENTE)

    @TypeConverter
    fun deTipoEncomenda(valor: TipoEncomenda): String = valor.name

    @TypeConverter
    fun paraTipoEncomenda(nome: String): TipoEncomenda =
        runCatching { TipoEncomenda.valueOf(nome) }.getOrDefault(TipoEncomenda.ENCOMENDA)
}

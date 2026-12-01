package pe.edu.upeu.panandino.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PedidoRequestDto(
    val producto: String,
    val cantidad: Int,
    @SerialName("fecha_entrega") val fechaEntrega: String,
    val turno: String,
    val cliente: String
)

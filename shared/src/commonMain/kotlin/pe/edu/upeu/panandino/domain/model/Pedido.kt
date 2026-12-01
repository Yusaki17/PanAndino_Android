package pe.edu.upeu.panandino.domain.model

data class Pedido(
    val id: Long? = null,
    val producto: String,
    val cantidad: Int,
    val fechaEntrega: String,
    val turno: String,
    val cliente: String,
    val estado: String = "PENDIENTE"
)

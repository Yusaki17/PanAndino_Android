package pe.edu.upeu.panandino.presentation.pedido

import pe.edu.upeu.panandino.domain.model.Pedido

internal sealed interface ListaPedidos {
    data object Cargando : ListaPedidos
    data object Vacia : ListaPedidos
    data class Datos(val pedidos: List<Pedido>) : ListaPedidos
    data class Error(val mensaje: String) : ListaPedidos
}

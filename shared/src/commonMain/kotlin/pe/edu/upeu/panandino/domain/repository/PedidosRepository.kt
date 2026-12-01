package pe.edu.upeu.panandino.domain.repository

import pe.edu.upeu.panandino.domain.model.Pedido

interface PedidosRepository {
    suspend fun cargar(fecha: String): List<Pedido>
    suspend fun guardar(pedido: Pedido): Pedido
    suspend fun eliminar(id: Long)
    suspend fun sincronizar()
}

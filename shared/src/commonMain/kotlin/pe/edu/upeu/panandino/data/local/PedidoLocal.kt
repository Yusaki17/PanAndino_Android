package pe.edu.upeu.panandino.data.local

import pe.edu.upeu.panandino.db.PanAndinoDb
import pe.edu.upeu.panandino.db.Pedidos
import pe.edu.upeu.panandino.domain.model.Pedido

internal class PedidoLocal(private val db: PanAndinoDb) {
    private val consultas = db.pedidoQueries

    fun listar(fecha: String) = consultas.listar(fecha).executeAsList().map { it.aDominio() }

    fun reemplazarServidor(fecha: String, pedidos: List<Pedido>) = db.transaction {
        consultas.borrarCache(fecha)
        pedidos.forEach { pedido ->
            if (consultas.porServidor(pedido.id).executeAsOneOrNull() == null) {
                insertar(pedido, null)
            }
        }
    }

    fun guardar(pedido: Pedido, operacion: String) = db.transaction {
        val id = pedido.id
        val localId = when {
            id == null -> null
            id < 0 -> -id
            else -> consultas.porServidor(id).executeAsOneOrNull()?.local_id
        }
        if (localId == null) {
            insertar(pedido, operacion)
        } else {
            consultas.actualizar(
                pedido.producto, pedido.cantidad.toLong(), pedido.fechaEntrega, pedido.turno,
                pedido.cliente, pedido.estado, operacion, localId
            )
        }
    }

    fun pendientes() = consultas.pendientes().executeAsList().map { fila ->
        Triple(fila.local_id, checkNotNull(fila.operacion), fila.aDominio())
    }

    fun marcarBorrado(id: Long) {
        if (id < 0) consultas.quitarLocal(-id) else consultas.marcarBorrado(id)
    }

    fun quitarServidor(id: Long) = consultas.quitarServidor(id)

    fun confirmar(localId: Long, nuevoId: Long? = null) {
        if (nuevoId == null) consultas.quitarLocal(localId)
        else consultas.confirmar(nuevoId, localId)
    }

    private fun insertar(pedido: Pedido, operacion: String?) {
        consultas.insertar(
            pedido.id?.takeIf { it > 0 }, pedido.producto, pedido.cantidad.toLong(),
            pedido.fechaEntrega, pedido.turno, pedido.cliente, pedido.estado, operacion
        )
    }
}

private fun Pedidos.aDominio() =
    Pedido(server_id ?: -local_id, producto, cantidad.toInt(), fecha, turno, cliente, estado)

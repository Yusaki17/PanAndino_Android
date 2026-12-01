package pe.edu.upeu.panandino.data.repository

import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.CancellationException
import pe.edu.upeu.panandino.data.local.PedidoLocal
import pe.edu.upeu.panandino.data.remote.PedidoApi
import pe.edu.upeu.panandino.domain.model.Pedido
import pe.edu.upeu.panandino.domain.repository.PedidosRepository

internal class PedidosRepositorioOffline(
    private val api: PedidoApi,
    private val local: PedidoLocal,
    private val hayConexion: () -> Boolean
) : PedidosRepository {
    override suspend fun cargar(fecha: String): List<Pedido> {
        if (!hayConexion()) return local.listar(fecha)
        sincronizar()
        return try {
            local.reemplazarServidor(fecha, api.listar(fecha))
            local.listar(fecha)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            local.listar(fecha).ifEmpty { throw e }
        }
    }

    override suspend fun guardar(pedido: Pedido): Pedido {
        val id = pedido.id
        if (id != null && id < 0) {
            local.guardar(pedido, "POST")
            return pedido
        }
        val operacion = if (id == null) "POST" else "PUT"
        if (!hayConexion()) {
            local.guardar(pedido, operacion)
            return pedido
        }
        return try {
            if (id == null) api.crear(pedido) else api.actualizar(id, pedido)
        } catch (e: IOException) {
            local.guardar(pedido, operacion)
            pedido
        }
    }

    override suspend fun eliminar(id: Long) {
        if (!hayConexion()) {
            local.marcarBorrado(id)
            return
        }
        try {
            if (id > 0) api.eliminar(id)
        } catch (e: IOException) {
            local.marcarBorrado(id)
            return
        }
        if (id < 0) local.marcarBorrado(id) else local.quitarServidor(id)
    }

    override suspend fun sincronizar() {
        if (!hayConexion()) return
        for ((localId, operacion, pedido) in local.pendientes()) {
            try {
                when (operacion) {
                    "POST" -> local.confirmar(localId, api.crear(pedido).id)
                    "PUT" -> { api.actualizar(pedido.id ?: continue, pedido); local.confirmar(localId, pedido.id) }
                    "DELETE" -> { api.eliminar(pedido.id ?: continue); local.confirmar(localId) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                return
            }
        }
    }
}

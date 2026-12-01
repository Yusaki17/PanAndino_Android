package pe.edu.upeu.panandino.presentation.pedido

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.edu.upeu.panandino.domain.model.Pedido
import pe.edu.upeu.panandino.domain.repository.PedidosRepository
import pe.edu.upeu.panandino.domain.usecase.*

internal class PedidosViewModel(repositorio: PedidosRepository) : ViewModel() {
    private val listar = ListarPedidosUseCase(repositorio)
    private val guardar = GuardarPedidoUseCase(repositorio)
    private val eliminar = EliminarPedidoUseCase(repositorio)
    private val lista = MutableStateFlow<ListaPedidos>(ListaPedidos.Cargando)
    val estado = lista.asStateFlow()

    fun cargar(fecha: String) = viewModelScope.launch {
        lista.value = ListaPedidos.Cargando
        lista.value = try {
            val pedidos = listar(fecha)
            if (pedidos.isEmpty()) ListaPedidos.Vacia else ListaPedidos.Datos(pedidos)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ListaPedidos.Error("No se pudo cargar la lista.")
        }
    }

    suspend fun guardarPedido(pedido: Pedido) = guardar(pedido)

    suspend fun eliminarPedido(id: Long) = eliminar(id)
}

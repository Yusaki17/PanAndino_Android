package pe.edu.upeu.panandino.domain.usecase

import pe.edu.upeu.panandino.domain.model.Pedido
import pe.edu.upeu.panandino.domain.repository.PedidosRepository

class GuardarPedidoUseCase(private val repositorio: PedidosRepository) {
    suspend operator fun invoke(pedido: Pedido) = repositorio.guardar(pedido)
}

package pe.edu.upeu.panandino.domain.usecase

import pe.edu.upeu.panandino.domain.repository.PedidosRepository

class EliminarPedidoUseCase(private val repositorio: PedidosRepository) {
    suspend operator fun invoke(id: Long) = repositorio.eliminar(id)
}

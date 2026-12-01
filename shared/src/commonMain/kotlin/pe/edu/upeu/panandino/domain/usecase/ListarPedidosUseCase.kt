package pe.edu.upeu.panandino.domain.usecase

import pe.edu.upeu.panandino.domain.repository.PedidosRepository

class ListarPedidosUseCase(private val repositorio: PedidosRepository) {
    suspend operator fun invoke(fecha: String) = repositorio.cargar(fecha)
}

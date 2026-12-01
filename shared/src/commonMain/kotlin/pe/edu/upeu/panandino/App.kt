package pe.edu.upeu.panandino

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.upeu.panandino.domain.repository.PedidosRepository
import pe.edu.upeu.panandino.presentation.pedido.PedidosScreen
import pe.edu.upeu.panandino.presentation.pedido.PedidosViewModel
import pe.edu.upeu.panandino.theme.PanAndinoTheme

@Composable
fun App(repositorio: PedidosRepository) {
    val pedidos: PedidosViewModel = viewModel { PedidosViewModel(repositorio) }
    PanAndinoTheme { PedidosScreen(pedidos) }
}

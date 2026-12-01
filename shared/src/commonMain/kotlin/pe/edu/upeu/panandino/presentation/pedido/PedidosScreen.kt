package pe.edu.upeu.panandino.presentation.pedido

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import pe.edu.upeu.panandino.domain.model.Pedido

@Composable
internal fun PedidosScreen(viewModel: PedidosViewModel) {
    val alcance = rememberCoroutineScope()
    val fechaActual = remember { Clock.System.todayIn(TimeZone.currentSystemDefault()).toString() }
    val lista by viewModel.estado.collectAsState()
    var guardando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var producto by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }
    var cliente by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(fechaActual) }
    var turno by remember { mutableStateOf("Mañana") }
    var pedidoEditando by remember { mutableStateOf<Pedido?>(null) }
    var pedidoEliminar by remember { mutableStateOf<Pedido?>(null) }

    fun cargar() { viewModel.cargar(fecha) }
    LaunchedEffect(viewModel) { cargar() }

    Scaffold { relleno ->
        Column(
            Modifier.fillMaxSize().padding(relleno).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Pedidos de PanAndino", style = MaterialTheme.typography.headlineSmall)
            Text("Pedidos para el $fecha")
            OutlinedButton(onClick = { cargar() }, enabled = lista != ListaPedidos.Cargando && !guardando) {
                Text("Actualizar y sincronizar")
            }
            OutlinedTextField(producto, { producto = it }, label = { Text("Producto") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(cantidad, { cantidad = it.filter(Char::isDigit).take(2) }, label = { Text("Cantidad (máximo 50)") })
            OutlinedTextField(cliente, { cliente = it }, label = { Text("Cliente") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(fecha, { fecha = it }, label = { Text("Fecha (AAAA-MM-DD)") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Mañana", "Tarde").forEach { opcion ->
                    FilterChip(selected = turno == opcion, onClick = { turno = opcion }, label = { Text(opcion) })
                }
            }
            Button(onClick = {
                val unidades = cantidad.toIntOrNull()
                val fechaPedido = runCatching { LocalDate.parse(fecha) }.getOrNull()
                if (producto.isBlank() || cliente.isBlank() || unidades == null || unidades !in 1..50 ||
                    fechaPedido == null || fechaPedido.toString() < fechaActual) {
                    error = "Completa los datos. La cantidad debe ser de 1 a 50 y la fecha de hoy o posterior."
                } else alcance.launch {
                    error = null
                    guardando = true
                    try {
                        val pedido = Pedido(
                            id = pedidoEditando?.id,
                            producto = producto.trim(), cantidad = unidades, fechaEntrega = fecha,
                            turno = turno, cliente = cliente.trim(), estado = pedidoEditando?.estado ?: "PENDIENTE"
                        )
                        viewModel.guardarPedido(pedido)
                        pedidoEditando = null
                        producto = ""; cantidad = "1"; cliente = ""
                        cargar()
                    } catch (e: Exception) { error = e.message ?: "No se pudo guardar el pedido." }
                    finally { guardando = false }
                }
            }, enabled = !guardando) {
                Text(when {
                    guardando -> "Guardando…"
                    pedidoEditando != null -> "Guardar cambios"
                    else -> "Registrar pedido"
                })
            }
            if (pedidoEditando != null) TextButton(onClick = {
                pedidoEditando = null; producto = ""; cantidad = "1"; cliente = ""
            }) { Text("Cancelar edición") }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            when (val estado = lista) {
                ListaPedidos.Cargando -> LinearProgressIndicator(Modifier.fillMaxWidth())
                ListaPedidos.Vacia -> Text("No hay pedidos para esta fecha.")
                is ListaPedidos.Error -> Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
                is ListaPedidos.Datos -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(estado.pedidos, key = { it.id ?: it.hashCode().toLong() }) { pedido ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("${pedido.producto} · ${pedido.cantidad} unidades", style = MaterialTheme.typography.titleMedium)
                                Text("${pedido.turno} · ${pedido.cliente} · ${pedido.estado}")
                                if (pedido.estado != "EN_HORNO") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = {
                                            pedidoEditando = pedido
                                            producto = pedido.producto; cantidad = pedido.cantidad.toString()
                                            cliente = pedido.cliente; fecha = pedido.fechaEntrega; turno = pedido.turno
                                        }) { Text("Editar") }
                                        TextButton(onClick = { pedidoEliminar = pedido }) { Text("Eliminar") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pedidoEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoEliminar = null },
            title = { Text("Eliminar pedido") },
            text = { Text("¿Eliminar ${pedido.producto} (${pedido.cantidad} unidades)?") },
            confirmButton = {
                TextButton(onClick = {
                    pedidoEliminar = null
                    pedido.id?.let { id -> alcance.launch {
                        try { viewModel.eliminarPedido(id); cargar() }
                        catch (e: Exception) { error = e.message ?: "No se pudo eliminar el pedido." }
                    } }
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { pedidoEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

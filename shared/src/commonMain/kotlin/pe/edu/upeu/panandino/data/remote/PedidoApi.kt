package pe.edu.upeu.panandino.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import pe.edu.upeu.panandino.data.mapper.aDominio
import pe.edu.upeu.panandino.data.mapper.aDto
import pe.edu.upeu.panandino.data.remote.dto.PedidoResponseDto
import pe.edu.upeu.panandino.domain.model.Pedido

internal class PedidoApi(private val http: HttpClient, urlBase: String) {
    private val ruta = urlBase.trimEnd('/') + "/api/pedidos"

    suspend fun listar(fecha: String): List<Pedido> =
        http.get(ruta) { parameter("fecha", fecha) }
            .body<List<PedidoResponseDto>>().map { it.aDominio() }

    suspend fun crear(pedido: Pedido): Pedido = http.post(ruta) {
        contentType(ContentType.Application.Json)
        setBody(pedido.aDto())
    }.body<PedidoResponseDto>().aDominio()

    suspend fun actualizar(id: Long, pedido: Pedido): Pedido = http.put("$ruta/$id") {
        contentType(ContentType.Application.Json)
        setBody(pedido.aDto())
    }.body<PedidoResponseDto>().aDominio()

    suspend fun eliminar(id: Long) {
        http.delete("$ruta/$id")
    }
}

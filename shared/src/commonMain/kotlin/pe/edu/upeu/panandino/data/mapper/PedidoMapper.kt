package pe.edu.upeu.panandino.data.mapper

import pe.edu.upeu.panandino.data.remote.dto.PedidoRequestDto
import pe.edu.upeu.panandino.data.remote.dto.PedidoResponseDto
import pe.edu.upeu.panandino.domain.model.Pedido

internal fun Pedido.aDto() = PedidoRequestDto(producto, cantidad, fechaEntrega, turno, cliente)

internal fun PedidoResponseDto.aDominio() =
    Pedido(id, producto, cantidad, fechaEntrega, turno, cliente, estado)

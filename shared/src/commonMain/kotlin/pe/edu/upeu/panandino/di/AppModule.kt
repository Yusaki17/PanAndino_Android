package pe.edu.upeu.panandino.di

import pe.edu.upeu.panandino.data.local.PedidoLocal
import pe.edu.upeu.panandino.data.remote.PedidoApi
import pe.edu.upeu.panandino.data.remote.crearHttpClient
import pe.edu.upeu.panandino.data.repository.PedidosRepositorioOffline
import pe.edu.upeu.panandino.db.PanAndinoDb

internal fun crearRepositorio(urlBase: String, plataforma: DependenciasPlataforma) =
    PedidosRepositorioOffline(
        api = PedidoApi(crearHttpClient(plataforma.motorHttp), urlBase),
        local = PedidoLocal(PanAndinoDb(plataforma.driver)),
        hayConexion = plataforma.hayConexion
    )

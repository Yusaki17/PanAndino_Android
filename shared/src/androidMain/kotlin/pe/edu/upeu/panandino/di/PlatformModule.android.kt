package pe.edu.upeu.panandino.di

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import io.ktor.client.engine.android.Android
import pe.edu.upeu.panandino.data.local.CreadorDeDriverAndroid
import pe.edu.upeu.panandino.domain.repository.PedidosRepository

fun crearRepositorioAndroid(contexto: Context, urlBase: String): PedidosRepository {
    val app = contexto.applicationContext
    val conexion = app.getSystemService(ConnectivityManager::class.java)
    return crearRepositorio(urlBase, DependenciasPlataforma(
        motorHttp = Android.create {},
        driver = CreadorDeDriverAndroid(app).crear(),
        hayConexion = {
            val capacidades = conexion?.let { gestor ->
                gestor.activeNetwork?.let(gestor::getNetworkCapabilities)
            }
            capacidades?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        }
    ))
}

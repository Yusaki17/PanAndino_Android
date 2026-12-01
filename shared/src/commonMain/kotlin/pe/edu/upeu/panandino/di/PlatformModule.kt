package pe.edu.upeu.panandino.di

import app.cash.sqldelight.db.SqlDriver
import io.ktor.client.engine.HttpClientEngine

internal class DependenciasPlataforma(
    val motorHttp: HttpClientEngine,
    val driver: SqlDriver,
    val hayConexion: () -> Boolean
)

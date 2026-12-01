package pe.edu.upeu.panandino.data.local

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import pe.edu.upeu.panandino.db.PanAndinoDb

internal class CreadorDeDriverAndroid(private val contexto: Context) {
    fun crear() = AndroidSqliteDriver(PanAndinoDb.Schema, contexto, "panandino.db")
}

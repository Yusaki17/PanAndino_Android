package pe.edu.upeu.panandino.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
internal fun PanAndinoTheme(contenido: @Composable () -> Unit) {
    MaterialTheme(content = contenido)
}

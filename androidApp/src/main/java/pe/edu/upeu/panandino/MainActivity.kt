package pe.edu.upeu.panandino

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import pe.edu.upeu.panandino.di.crearRepositorioAndroid

class MainActivity : ComponentActivity() {
    private val repositorio by lazy {
        crearRepositorioAndroid(applicationContext, BuildConfig.URL_API)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            App(repositorio)
        }
    }
}

package ec.edu.puce.calmajoven

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import ec.edu.puce.calmajoven.ui.navigation.CalmaJovenNavGraph
import ec.edu.puce.calmajoven.ui.theme.CalmaJovenTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalmaJovenTheme {
                // Se recalcula al rotar o al cambiar el tamaño de la ventana (multiventana, plegables).
                CalmaJovenNavGraph(anchoVentana = calculateWindowSizeClass(this).widthSizeClass)
            }
        }
    }
}

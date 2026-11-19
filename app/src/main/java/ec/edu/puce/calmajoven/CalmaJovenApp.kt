package ec.edu.puce.calmajoven

import android.app.Application
import ec.edu.puce.calmajoven.di.AppContainer

class CalmaJovenApp : Application() {
    /** Se crea al primer uso: la base de datos y Retrofit no retrasan el arranque. */
    val contenedor: AppContainer by lazy { AppContainer(this) }
}

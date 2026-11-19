package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import ec.edu.puce.calmajoven.CalmaJovenApp
import ec.edu.puce.calmajoven.di.AppContainer

/** Acceso al contenedor de dependencias desde las fábricas de ViewModel. */
internal fun CreationExtras.contenedor(): AppContainer =
    (checkNotNull(this[APPLICATION_KEY]) as CalmaJovenApp).contenedor

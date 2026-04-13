package com.example.metroaccesible.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.metroaccesible.data.repository.EstacionesRepository

class SolicitarViajeViewModel : ViewModel() {

    private val _mensajeError = MutableLiveData<String?>()
    val mensajeError: LiveData<String?> = _mensajeError

    fun obtenerNombresEstaciones(): List<String> {
        return EstacionesRepository.obtenerNombres()
    }

    fun validarSolicitud(
        origenNombre: String,
        destinoNombre: String,
        apoyos: ArrayList<String>
    ): Boolean {
        when {
            origenNombre.isEmpty() -> {
                _mensajeError.value = "Selecciona estación de inicio"
                return false
            }

            destinoNombre.isEmpty() -> {
                _mensajeError.value = "Selecciona estación de destino"
                return false
            }

            origenNombre.equals(destinoNombre, ignoreCase = true) -> {
                _mensajeError.value = "Origen y destino no pueden ser iguales"
                return false
            }

            apoyos.isEmpty() -> {
                _mensajeError.value = "Selecciona al menos un tipo de apoyo"
                return false
            }
        }

        _mensajeError.value = null
        return true
    }
}
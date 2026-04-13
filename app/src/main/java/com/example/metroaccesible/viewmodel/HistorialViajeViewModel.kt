package com.example.metroaccesible.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.metroaccesible.data.model.HistorialViaje
import com.example.metroaccesible.data.repository.HistorialViajeRepository

class HistorialViajeViewModel : ViewModel() {

    private val repository = HistorialViajeRepository()

    private val _estadoGuardado = MutableLiveData<Result<String>>()
    val estadoGuardado: LiveData<Result<String>> = _estadoGuardado

    private val _estadoTerminado = MutableLiveData<Result<String>>()
    val estadoTerminado: LiveData<Result<String>> = _estadoTerminado

    fun guardarHistorial(historial: HistorialViaje) {
        repository.guardarHistorial(
            historial = historial,
            onSuccess = { historialId ->
                _estadoGuardado.value = Result.success(historialId)
            },
            onError = { mensaje ->
                _estadoGuardado.value = Result.failure(Exception(mensaje))
            }
        )
    }

    fun terminarViaje(historialId: String) {
        repository.terminarViaje(
            historialId = historialId,
            onSuccess = {
                _estadoTerminado.value = Result.success("Viaje terminado correctamente")
            },
            onError = { mensaje ->
                _estadoTerminado.value = Result.failure(Exception(mensaje))
            }
        )
    }
}
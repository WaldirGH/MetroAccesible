package com.example.metroaccesible.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.metroaccesible.data.repository.AuthRepository

class LoginViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    private val _errorTelefono = MutableLiveData<String?>()
    val errorTelefono: LiveData<String?> = _errorTelefono

    private val _errorPassword = MutableLiveData<String?>()
    val errorPassword: LiveData<String?> = _errorPassword

    private val _estadoLogin = MutableLiveData<Result<String>>()
    val estadoLogin: LiveData<Result<String>> = _estadoLogin

    fun loginConTelefono(telefono: String, password: String) {
        if (telefono.length != 9 || !telefono.all { it.isDigit() }) {
            _errorTelefono.value = "Número no válido"
            return
        } else {
            _errorTelefono.value = null
        }

        if (password.isEmpty()) {
            _errorPassword.value = "Ingresa tu contraseña"
            return
        } else {
            _errorPassword.value = null
        }

        authRepository.loginConTelefono(
            telefono = telefono,
            password = password,
            onSuccess = {
                _estadoLogin.value = Result.success("Bienvenido")
            },
            onError = { error ->
                _estadoLogin.value = Result.failure(Exception(error))
            }
        )
    }
}
package com.example.metroaccesible.viewmodel

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.metroaccesible.data.repository.AuthRepository

class RegisterViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    private val _errorNombre = MutableLiveData<String?>()
    val errorNombre: LiveData<String?> = _errorNombre

    private val _errorCorreo = MutableLiveData<String?>()
    val errorCorreo: LiveData<String?> = _errorCorreo

    private val _errorTelefono = MutableLiveData<String?>()
    val errorTelefono: LiveData<String?> = _errorTelefono

    private val _errorPassword = MutableLiveData<String?>()
    val errorPassword: LiveData<String?> = _errorPassword

    private val _errorConfirmPassword = MutableLiveData<String?>()
    val errorConfirmPassword: LiveData<String?> = _errorConfirmPassword

    private val _estadoRegistro = MutableLiveData<Result<String>>()
    val estadoRegistro: LiveData<Result<String>> = _estadoRegistro

    fun registrarUsuario(
        nombre: String,
        correo: String,
        telefono: String,
        password: String,
        confirmPassword: String
    ) {
        var esValido = true

        if (nombre.isEmpty()) {
            _errorNombre.value = "Ingresa tu nombre"
            esValido = false
        } else {
            _errorNombre.value = null
        }

        if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            _errorCorreo.value = "Correo no válido"
            esValido = false
        } else {
            _errorCorreo.value = null
        }

        if (telefono.length != 9 || !telefono.all { it.isDigit() }) {
            _errorTelefono.value = "Número no válido"
            esValido = false
        } else {
            _errorTelefono.value = null
        }

        if (password.length < 6) {
            _errorPassword.value = "Mínimo 6 caracteres"
            esValido = false
        } else {
            _errorPassword.value = null
        }

        if (password != confirmPassword) {
            _errorConfirmPassword.value = "Las contraseñas no coinciden"
            esValido = false
        } else {
            _errorConfirmPassword.value = null
        }

        if (!esValido) return

        authRepository.registrarUsuario(
            nombre = nombre,
            correo = correo,
            telefono = telefono,
            password = password,
            onSuccess = {
                _estadoRegistro.value = Result.success("Registro exitoso")
            },
            onError = { error ->
                _estadoRegistro.value = Result.failure(Exception(error))
            }
        )
    }
}
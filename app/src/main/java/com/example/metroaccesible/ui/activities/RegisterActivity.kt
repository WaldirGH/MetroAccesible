package com.example.metroaccesible.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.metroaccesible.R
import com.example.metroaccesible.viewmodel.RegisterViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class RegisterActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etCorreo: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var btnRegistrar: MaterialButton
    private lateinit var tvIrLogin: TextView

    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        configurarInsets()
        inicializarVistas()
        configurarClicks()
        observarViewModel()
    }

    private fun configurarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun inicializarVistas() {
        etNombre = findViewById(R.id.etNombre)
        etCorreo = findViewById(R.id.etCorreo)
        etTelefono = findViewById(R.id.etTelefono)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        tvIrLogin = findViewById(R.id.tvIrLogin)
    }

    private fun configurarClicks() {
        btnRegistrar.setOnClickListener {
            iniciarRegistro()
        }

        tvIrLogin.setOnClickListener {
            finish()
        }
    }

    private fun iniciarRegistro() {
        val nombre = etNombre.text.toString().trim()
        val correo = etCorreo.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        btnRegistrar.isEnabled = false
        btnRegistrar.text = "Registrando..."

        viewModel.registrarUsuario(
            nombre = nombre,
            correo = correo,
            telefono = telefono,
            password = password,
            confirmPassword = confirmPassword
        )
    }

    private fun observarViewModel() {
        viewModel.errorNombre.observe(this) { error ->
            etNombre.error = error
            if (error != null) restaurarBoton()
        }

        viewModel.errorCorreo.observe(this) { error ->
            etCorreo.error = error
            if (error != null) restaurarBoton()
        }

        viewModel.errorTelefono.observe(this) { error ->
            etTelefono.error = error
            if (error != null) restaurarBoton()
        }

        viewModel.errorPassword.observe(this) { error ->
            etPassword.error = error
            if (error != null) restaurarBoton()
        }

        viewModel.errorConfirmPassword.observe(this) { error ->
            etConfirmPassword.error = error
            if (error != null) restaurarBoton()
        }

        viewModel.estadoRegistro.observe(this) { result ->
            result.onSuccess { mensaje ->
                restaurarBoton()
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }

            result.onFailure { error ->
                restaurarBoton()
                Toast.makeText(this, error.message ?: "Error al registrar usuario", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun restaurarBoton() {
        btnRegistrar.isEnabled = true
        btnRegistrar.text = "Registrarme"
    }
}
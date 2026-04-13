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
import com.example.metroaccesible.viewmodel.LoginViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    private lateinit var etTelefonoLogin: TextInputEditText
    private lateinit var etPasswordLogin: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var btnGoogle: MaterialButton
    private lateinit var tvIrRegistro: TextView

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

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
        etTelefonoLogin = findViewById(R.id.etTelefonoLogin)
        etPasswordLogin = findViewById(R.id.etPasswordLogin)
        btnLogin = findViewById(R.id.btnLogin)
        btnGoogle = findViewById(R.id.btnGoogle)
        tvIrRegistro = findViewById(R.id.tvIrRegistro)
    }

    private fun configurarClicks() {
        btnLogin.setOnClickListener {
            iniciarLogin()
        }

        tvIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnGoogle.setOnClickListener {
            Toast.makeText(this, "Luego conectamos Google", Toast.LENGTH_SHORT).show()
        }
    }

    private fun iniciarLogin() {
        val telefono = etTelefonoLogin.text.toString().trim()
        val password = etPasswordLogin.text.toString().trim()

        btnLogin.isEnabled = false
        btnLogin.text = "Ingresando..."

        viewModel.loginConTelefono(telefono, password)
    }

    private fun observarViewModel() {
        viewModel.errorTelefono.observe(this) { error ->
            etTelefonoLogin.error = error
            if (error != null) {
                restaurarBotonLogin()
            }
        }

        viewModel.errorPassword.observe(this) { error ->
            etPasswordLogin.error = error
            if (error != null) {
                restaurarBotonLogin()
            }
        }

        viewModel.estadoLogin.observe(this) { result ->
            result.onSuccess { mensaje ->
                restaurarBotonLogin()
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }

            result.onFailure { error ->
                restaurarBotonLogin()
                Toast.makeText(this, error.message ?: "Error al iniciar sesión", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun restaurarBotonLogin() {
        btnLogin.isEnabled = true
        btnLogin.text = "Iniciar sesión"
    }
}
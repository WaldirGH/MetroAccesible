package com.example.metroaccesible.data.repository

import com.example.metroaccesible.data.model.Usuario
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun registrarUsuario(
        nombre: String,
        correo: String,
        telefono: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(correo, password)
            .addOnCompleteListener { authTask ->
                if (!authTask.isSuccessful) {
                    onError(authTask.exception?.message ?: "Error al registrar")
                    return@addOnCompleteListener
                }

                val userId = auth.currentUser?.uid
                if (userId.isNullOrEmpty()) {
                    onError("No se pudo obtener el UID del usuario")
                    return@addOnCompleteListener
                }

                val usuario = Usuario(
                    uid = userId,
                    nombre = nombre,
                    correo = correo,
                    telefono = telefono,
                    rol = "cliente"
                )

                onSuccess()

                db.collection("usuarios")
                    .document(userId)
                    .set(usuario)
            }
    }

    fun loginConTelefono(
        telefono: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("usuarios")
            .whereEqualTo("telefono", telefono)
            .limit(1)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    val correo = result.documents[0].getString("correo")

                    if (correo.isNullOrEmpty()) {
                        onError("No se encontró el correo del usuario")
                        return@addOnSuccessListener
                    }

                    auth.signInWithEmailAndPassword(correo, password)
                        .addOnSuccessListener { onSuccess() }
                        .addOnFailureListener { e ->
                            onError(e.message ?: "Credenciales incorrectas")
                        }
                } else {
                    onError("Número no registrado")
                }
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Error al iniciar sesión")
            }
    }
}
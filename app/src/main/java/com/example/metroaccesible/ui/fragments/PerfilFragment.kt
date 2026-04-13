package com.example.metroaccesible.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.metroaccesible.R
import com.example.metroaccesible.data.model.Usuario
import com.example.metroaccesible.ui.activities.LoginActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PerfilFragment : Fragment() {

    private lateinit var tvNombrePerfil: TextView
    private lateinit var tvCorreoPerfil: TextView
    private lateinit var tvTelefonoPerfil: TextView

    private lateinit var btnCerrarSesion: MaterialButton

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_perfil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvNombrePerfil = view.findViewById(R.id.tvNombrePerfil)
        tvCorreoPerfil = view.findViewById(R.id.tvCorreoPerfil)
        tvTelefonoPerfil = view.findViewById(R.id.tvTelefonoPerfil)
        btnCerrarSesion = view.findViewById(R.id.btnCerrarSesion)

        cargarPerfil()

        btnCerrarSesion.setOnClickListener {
            auth.signOut()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
    }

    private fun cargarPerfil() {
        val usuarioActual = auth.currentUser

        if (usuarioActual == null) {
            Toast.makeText(requireContext(), "No hay sesión activa", Toast.LENGTH_SHORT).show()
            return
        }

        firestore.collection("usuarios")
            .document(usuarioActual.uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val usuario = document.toObject(Usuario::class.java)

                    tvNombrePerfil.text = usuario?.nombre ?: "-"
                    tvCorreoPerfil.text = usuario?.correo ?: "-"
                    tvTelefonoPerfil.text = usuario?.telefono ?: "-"
                } else {
                    Toast.makeText(requireContext(), "No se encontró el perfil", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), e.message ?: "Error al cargar perfil", Toast.LENGTH_SHORT).show()
            }
    }
}
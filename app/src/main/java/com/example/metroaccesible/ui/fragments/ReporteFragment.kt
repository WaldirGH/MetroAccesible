package com.example.metroaccesible.ui.fragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.metroaccesible.R
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class ReporteFragment : Fragment() {

    private lateinit var etDescripcion: EditText
    private lateinit var btnSeleccionar: MaterialButton
    private lateinit var btnEnviar: MaterialButton
    private lateinit var ivPreview: ImageView

    private var imageUri: Uri? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_reporte, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etDescripcion = view.findViewById(R.id.etDescripcion)
        btnSeleccionar = view.findViewById(R.id.btnSeleccionar)
        btnEnviar = view.findViewById(R.id.btnEnviar)
        ivPreview = view.findViewById(R.id.ivPreview)

        btnSeleccionar.setOnClickListener {
            seleccionarImagen()
        }

        btnEnviar.setOnClickListener {
            subirReporte()
        }
    }

    private fun seleccionarImagen() {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == Activity.RESULT_OK) {
            imageUri = data?.data
            ivPreview.setImageURI(imageUri)
        }
    }

    private fun subirReporte() {
        val descripcion = etDescripcion.text.toString().trim()
        val user = FirebaseAuth.getInstance().currentUser

        if (user == null) {
            Toast.makeText(requireContext(), "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
            return
        }

        if (descripcion.isEmpty()) {
            Toast.makeText(requireContext(), "Escribe una descripción", Toast.LENGTH_SHORT).show()
            return
        }

        if (imageUri == null) {
            Toast.makeText(requireContext(), "Selecciona una imagen", Toast.LENGTH_SHORT).show()
            return
        }

        btnEnviar.isEnabled = false
        btnEnviar.text = "Enviando..."

        val storageRef = FirebaseStorage.getInstance()
            .reference
            .child("reportes/${UUID.randomUUID()}.jpg")

        storageRef.putFile(imageUri!!)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Error al subir imagen")
                }
                storageRef.downloadUrl
            }
            .addOnSuccessListener { uri ->
                val reporte = hashMapOf(
                    "uid" to user.uid,
                    "descripcion" to descripcion,
                    "imagenUrl" to uri.toString(),
                    "fecha" to System.currentTimeMillis()
                )

                FirebaseFirestore.getInstance()
                    .collection("reportes")
                    .add(reporte)
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Reporte enviado", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.popBackStack()
                    }
                    .addOnFailureListener {
                        btnEnviar.isEnabled = true
                        btnEnviar.text = "Enviar reporte"
                        Toast.makeText(requireContext(), "Error al guardar reporte", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                btnEnviar.isEnabled = true
                btnEnviar.text = "Enviar reporte"
                Toast.makeText(requireContext(), "Error al subir imagen", Toast.LENGTH_SHORT).show()
            }
    }
}
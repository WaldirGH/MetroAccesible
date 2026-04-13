package com.example.metroaccesible.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.metroaccesible.R
import com.example.metroaccesible.data.repository.HistorialViajeRepository
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class HomeFragment : Fragment() {

    private val repo = HistorialViajeRepository()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        val btnQuieroViajar = view.findViewById<MaterialButton>(R.id.btnQuieroViajar)
        val btnReportar = view.findViewById<MaterialButton>(R.id.btnReportar)

        btnReportar.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, ReporteFragment())
                .addToBackStack(null)
                .commit()
        }

        val user = FirebaseAuth.getInstance().currentUser

        if (user == null) {
            btnQuieroViajar.isEnabled = false
            return view
        }

        repo.obtenerViajeEnProgreso(
            user.uid,
            onSuccess = { viaje ->
                if (viaje != null) {
                    btnQuieroViajar.isEnabled = false
                    btnQuieroViajar.text = "Ya tienes un viaje en progreso"
                } else {
                    btnQuieroViajar.isEnabled = true
                    btnQuieroViajar.text = "Solicitar viaje"

                    btnQuieroViajar.setOnClickListener {
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.nav_host_fragment, SolicitarViajeFragment())
                            .addToBackStack(null)
                            .commit()
                    }
                }
            },
            onError = {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        )

        return view
    }
}
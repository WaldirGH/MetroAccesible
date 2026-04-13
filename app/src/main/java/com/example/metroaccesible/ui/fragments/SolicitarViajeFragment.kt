package com.example.metroaccesible.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.CheckBox
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.metroaccesible.R
import com.example.metroaccesible.data.model.HistorialViaje
import com.example.metroaccesible.data.repository.EstacionesRepository
import com.example.metroaccesible.data.repository.HistorialViajeRepository
import com.example.metroaccesible.viewmodel.SolicitarViajeViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class SolicitarViajeFragment : Fragment() {

    private lateinit var actOrigen: AutoCompleteTextView
    private lateinit var actDestino: AutoCompleteTextView
    private lateinit var etObservaciones: TextInputEditText
    private lateinit var btnContinuar: MaterialButton

    private lateinit var cbSilla: CheckBox
    private lateinit var cbAcompanamiento: CheckBox
    private lateinit var cbSubirBajar: CheckBox
    private lateinit var cbPrioridad: CheckBox
    private lateinit var cbVisual: CheckBox

    private val viewModel: SolicitarViajeViewModel by viewModels()
    private val historialRepo = HistorialViajeRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_solicitar_viaje, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        inicializarVistas(view)
        configurarEstaciones()
        configurarBoton()
        observarViewModel()
    }

    private fun inicializarVistas(view: View) {
        actOrigen = view.findViewById(R.id.actOrigen)
        actDestino = view.findViewById(R.id.actDestino)
        etObservaciones = view.findViewById(R.id.etObservaciones)
        btnContinuar = view.findViewById(R.id.btnContinuar)

        cbSilla = view.findViewById(R.id.cbSilla)
        cbAcompanamiento = view.findViewById(R.id.cbAcompanamiento)
        cbSubirBajar = view.findViewById(R.id.cbSubirBajar)
        cbPrioridad = view.findViewById(R.id.cbPrioridad)
        cbVisual = view.findViewById(R.id.cbVisual)
    }

    private fun configurarEstaciones() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            viewModel.obtenerNombresEstaciones()
        )

        actOrigen.setAdapter(adapter)
        actDestino.setAdapter(adapter)

        actOrigen.setOnClickListener { actOrigen.showDropDown() }
        actDestino.setOnClickListener { actDestino.showDropDown() }
    }

    private fun obtenerTiposApoyo(): ArrayList<String> {
        val apoyos = arrayListOf<String>()
        if (cbSilla.isChecked) apoyos.add("Silla de ruedas")
        if (cbAcompanamiento.isChecked) apoyos.add("Acompañamiento")
        if (cbSubirBajar.isChecked) apoyos.add("Apoyo para subir o bajar")
        if (cbPrioridad.isChecked) apoyos.add("Prioridad de atención")
        if (cbVisual.isChecked) apoyos.add("Asistencia visual o auditiva")
        return apoyos
    }

    private fun configurarBoton() {
        btnContinuar.setOnClickListener {
            registrarYContinuar()
        }
    }

    private fun registrarYContinuar() {
        val origen = actOrigen.text.toString().trim()
        val destino = actDestino.text.toString().trim()
        val observaciones = etObservaciones.text.toString().trim()
        val apoyos = obtenerTiposApoyo()

        if (!viewModel.validarSolicitud(origen, destino, apoyos)) return

        val estOrigen = EstacionesRepository.obtenerPorNombre(origen)
        val estDestino = EstacionesRepository.obtenerPorNombre(destino)

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(requireContext(), "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
            return
        }

        val historial = HistorialViaje(
            uid = user.uid,
            origen = origen,
            destino = destino,
            apoyos = apoyos.joinToString(", "),
            observaciones = observaciones,
            origenLat = estOrigen?.latitud ?: 0.0,
            origenLng = estOrigen?.longitud ?: 0.0,
            destinoLat = estDestino?.latitud ?: 0.0,
            destinoLng = estDestino?.longitud ?: 0.0
        )

        btnContinuar.isEnabled = false
        btnContinuar.text = "Guardando..."

        historialRepo.guardarHistorial(
            historial,
            onSuccess = { id ->
                val fragment = DetalleRutaFragment().apply {
                    arguments = Bundle().apply {
                        putString("historialId", id)
                        putString("origen", origen)
                        putDouble("origenLat", historial.origenLat)
                        putDouble("origenLng", historial.origenLng)
                        putString("destino", destino)
                        putDouble("destinoLat", historial.destinoLat)
                        putDouble("destinoLng", historial.destinoLng)
                        putString("apoyos", historial.apoyos)
                        putString("observaciones", observaciones)
                    }
                }

                parentFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment, fragment)
                    .addToBackStack(null)
                    .commit()
            },
            onError = {
                btnContinuar.isEnabled = true
                btnContinuar.text = "Continuar"
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun observarViewModel() {
        viewModel.mensajeError.observe(viewLifecycleOwner) { mensaje ->
            mensaje ?: return@observe
            when (mensaje) {
                "Selecciona estación de inicio" -> actOrigen.error = mensaje
                "Selecciona estación de destino" -> actDestino.error = mensaje
                else -> Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
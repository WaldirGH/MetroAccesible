package com.example.metroaccesible.ui.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.metroaccesible.R
import com.example.metroaccesible.data.repository.HistorialViajeRepository
import com.example.metroaccesible.viewmodel.DetalleRutaViewModel
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class DetalleRutaFragment : Fragment(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var btnTerminar: MaterialButton

    private val viewModel: DetalleRutaViewModel by viewModels()
    private val repo = HistorialViajeRepository()

    private var origenNombre = ""
    private var destinoNombre = ""
    private var apoyosTexto = ""

    private var origenLat = 0.0
    private var origenLng = 0.0
    private var destinoLat = 0.0
    private var destinoLng = 0.0

    private var historialId = ""

    private var marcadorUsuario: Marker? = null
    private var marcadorOrigen: Marker? = null
    private var marcadorDestino: Marker? = null
    private var primeraUbicacion = true

    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        historialId = arguments?.getString("historialId").orEmpty()

        origenNombre = arguments?.getString("origen").orEmpty()
        destinoNombre = arguments?.getString("destino").orEmpty()

        origenLat = arguments?.getDouble("origenLat") ?: 0.0
        origenLng = arguments?.getDouble("origenLng") ?: 0.0
        destinoLat = arguments?.getDouble("destinoLat") ?: 0.0
        destinoLng = arguments?.getDouble("destinoLng") ?: 0.0

        apoyosTexto = arguments?.getString("apoyos").orEmpty()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            3000L
        ).build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                actualizarUbicacionUsuario(location.latitude, location.longitude)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_detalle_ruta, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        val tvOrigen = view.findViewById<TextView>(R.id.tvOrigen)
        val tvDestino = view.findViewById<TextView>(R.id.tvDestino)
        val tvApoyo = view.findViewById<TextView>(R.id.tvApoyo)

        tvOrigen.text = "Origen: $origenNombre"
        tvDestino.text = "Destino: $destinoNombre"
        tvApoyo.text = "Apoyo: $apoyosTexto"

        btnTerminar = view.findViewById(R.id.btnTerminar)

        btnTerminar.setOnClickListener {
            terminarViaje()
        }

        observarViewModel()

        // 🔥 CARGAR DESDE FIREBASE SI VIENE DESDE NAVBAR
        if (historialId.isEmpty()) {
            val user = FirebaseAuth.getInstance().currentUser ?: return

            repo.obtenerViajeEnProgreso(
                user.uid,
                onSuccess = { viaje ->
                    viaje?.let {

                        historialId = it.id
                        origenNombre = it.origen
                        destinoNombre = it.destino
                        apoyosTexto = it.apoyos

                        origenLat = it.origenLat
                        origenLng = it.origenLng
                        destinoLat = it.destinoLat
                        destinoLng = it.destinoLng

                        // 🔥 ACTUALIZA TEXTO
                        tvOrigen.text = "Origen: ${it.origen}"
                        tvDestino.text = "Destino: ${it.destino}"
                        tvApoyo.text = "Apoyo: ${it.apoyos}"

                        // 🔥 ACTUALIZA MAPA
                        if (::googleMap.isInitialized) {
                            mostrarMapaInicial()
                        }
                    }
                },
                onError = {
                    Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun observarViewModel() {
        viewModel.estadoTerminado.observe(viewLifecycleOwner) {
            btnTerminar.isEnabled = false
            btnTerminar.text = "Viaje terminado"
            Toast.makeText(requireContext(), "Viaje finalizado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        mostrarMapaInicial()
        iniciarSeguimientoUbicacion()
    }

    private fun mostrarMapaInicial() {
        val origen = LatLng(origenLat, origenLng)
        val destino = LatLng(destinoLat, destinoLng)

        googleMap.clear()

        marcadorOrigen = googleMap.addMarker(
            MarkerOptions().position(origen).title("Origen")
        )

        marcadorDestino = googleMap.addMarker(
            MarkerOptions().position(destino).title("Destino")
        )

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(origen, 15f))
    }

    @SuppressLint("MissingPermission")
    private fun iniciarSeguimientoUbicacion() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
            return
        }

        googleMap.isMyLocationEnabled = true

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private fun actualizarUbicacionUsuario(lat: Double, lng: Double) {
        val usuario = LatLng(lat, lng)
        val destino = LatLng(destinoLat, destinoLng)

        if (marcadorUsuario == null) {
            marcadorUsuario = googleMap.addMarker(
                MarkerOptions().position(usuario).title("Tu ubicación")
            )
        } else {
            marcadorUsuario?.position = usuario
        }

        if (primeraUbicacion) {
            val bounds = LatLngBounds.Builder()
                .include(usuario)
                .include(destino)
                .build()

            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150))
            primeraUbicacion = false
        }
    }

    private fun terminarViaje() {
        if (historialId.isEmpty()) {
            Toast.makeText(requireContext(), "No hay viaje activo", Toast.LENGTH_SHORT).show()
            return
        }

        btnTerminar.isEnabled = false
        btnTerminar.text = "Terminando..."

        viewModel.terminarViaje(historialId)
    }

    override fun onPause() {
        super.onPause()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}
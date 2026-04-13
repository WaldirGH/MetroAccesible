package com.example.metroaccesible.data.repository

import com.example.metroaccesible.data.model.HistorialViaje
import com.google.firebase.firestore.FirebaseFirestore

class HistorialViajeRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("historial_viajes")

    fun guardarHistorial(
        historial: HistorialViaje,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val docRef = collection.document()
        val historialConId = historial.copy(
            id = docRef.id,
            estado = "en_progreso"
        )

        docRef.set(historialConId)
            .addOnSuccessListener {
                onSuccess(docRef.id)
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Error al guardar el historial")
            }
    }

    fun terminarViaje(
        historialId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        collection.document(historialId)
            .update("estado", "terminado")
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Error al terminar el viaje")
            }
    }

    fun obtenerViajeEnProgreso(
        uid: String,
        onSuccess: (HistorialViaje?) -> Unit,
        onError: (String) -> Unit
    ) {
        collection
            .whereEqualTo("uid", uid)
            .whereEqualTo("estado", "en_progreso")
            .limit(1)
            .get()
            .addOnSuccessListener { result ->
                val viaje = result.documents.firstOrNull()?.toObject(HistorialViaje::class.java)
                onSuccess(viaje)
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Error al obtener el viaje en progreso")
            }
    }
}
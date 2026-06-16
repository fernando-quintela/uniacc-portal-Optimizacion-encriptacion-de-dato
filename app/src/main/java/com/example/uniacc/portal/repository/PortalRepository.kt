package com.example.uniacc.portal.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.example.uniacc.portal.model.Student
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose

class PortalRepository {
    private val db = FirebaseFirestore.getInstance()

    //  SOLUCIÓN ÓPTIMA: Snapshot Listener (Reactivo)
    // Solo consume red cuando la información en la base de datos realmente cambia.
    fun getStudentGradesEfficiently(studentId: String): Flow<Student> = callbackFlow {

        val documentRef = db.collection("students").document(studentId)

        // Colocamos un "oyente"
        val listenerRegistration = documentRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val student = Student(
                    name = snapshot.getString("name") ?: "",
                    grade = snapshot.getString("grade") ?: ""
                )
                trySend(student) // Enviamos el dato al ViewModel
            }
        }

        // awaitClose se ejecuta automáticamente cuando la corrutina (o la pantalla) se destruye,
        // cerrando la conexión y ahorrando batería.
        awaitClose {
            listenerRegistration.remove()
        }
    }
}
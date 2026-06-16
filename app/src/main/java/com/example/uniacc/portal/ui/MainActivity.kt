package com.example.uniacc.portal.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.example.uniacc.portal.R
import com.example.uniacc.portal.viewmodel.PortalViewModel
import com.google.firebase.analytics.FirebaseAnalytics
import kotlinx.coroutines.launch
import android.widget.Switch


class MainActivity : AppCompatActivity() {

    // Variables de clase
    private val viewModel: PortalViewModel by viewModels()
    private lateinit var analytics: FirebaseAnalytics

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Inicializamos Analytics
        analytics = FirebaseAnalytics.getInstance(this)

        // 2. Enlazamos la interfaz
        val etStudentId = findViewById<EditText>(R.id.etStudentId)
        val btnLoadData = findViewById<Button>(R.id.btnLoadData)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val switchTheme = findViewById<Switch>(R.id.switchTheme)

        // 3. Lógica para cambiar el tema y reportar a Firebase
        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            val themeSelected = if (isChecked) "oscuro" else "claro"

            // Enviamos el reporte estadístico a Firebase Analytics
            val params = Bundle()
            params.putString("tema_elegido", themeSelected)
            analytics.logEvent("cambio_de_tema_ux", params)

            // Cambiamos la interfaz físicamente en el celular
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        // 4. Lógica de tu botón de consultar notas
        btnLoadData.setOnClickListener {
            val studentId = etStudentId.text.toString()

            val params = Bundle()
            params.putLong("student_id_length", studentId.length.toLong())
            analytics.logEvent("click_consultar_notas", params)

            if (studentId.isNotEmpty()) {
                tvResult.text = "Cargando..."
                viewModel.loadStudentData(studentId)
            } else {
                tvResult.text = "Por favor, ingresa un ID."
            }
        }

        // 5. Observamos el ViewModel
        lifecycleScope.launch {
            viewModel.studentData.collect { student ->
                if (student.name.isNotEmpty()) {
                    tvResult.text = "Alumno: ${student.name}\nEstado: ${student.grade}"
                }
            }
        }
    }



}
package com.example.uniacc.portal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uniacc.portal.model.Student
import com.example.uniacc.portal.repository.PortalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PortalViewModel : ViewModel() {
    private val repository = PortalRepository()

    private val _studentData = MutableStateFlow(Student())
    val studentData: StateFlow<Student> = _studentData

    fun loadStudentData(studentId: String) {
        viewModelScope.launch {
            // Llama al método eficiente del repositorio
            repository.getStudentGradesEfficiently(studentId).collect { data ->
                _studentData.value = data
            }
        }
    }
}
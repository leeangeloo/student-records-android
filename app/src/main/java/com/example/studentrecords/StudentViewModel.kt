package com.example.studentrecords

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentrecords.data.AppDatabase
import com.example.studentrecords.data.Student
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
class StudentViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).studentDao()
    // The list screen writes the search box text here.
    val searchText = MutableStateFlow("")
    // Always holds the students that match the current search.
    @OptIn(ExperimentalCoroutinesApi::class)
    val students: StateFlow<List<Student>> = searchText
        .flatMapLatest { dao.search(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun addStudent(student: Student) = viewModelScope.launch { dao.insert(student) }
    fun updateStudent(student: Student) = viewModelScope.launch { dao.update(student)
    }
    fun deleteStudent(student: Student) = viewModelScope.launch { dao.delete(student)
    }
    suspend fun getStudent(id: Int): Student? = dao.getById(id)
}
package com.example.studentrecords.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student
import com.example.studentrecords.ui.theme.StudentRecordsTheme
import com.example.studentrecords.util.validateStudent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStudentScreen(
    viewModel: StudentViewModel,
    studentId: Int,
    onDone: () -> Unit
) {
    var student by remember(studentId) { mutableStateOf<Student?>(null) }
    var loaded by remember(studentId) { mutableStateOf(false) }
    var fieldsInitialized by rememberSaveable(studentId) { mutableStateOf(false) }
    var name by rememberSaveable(studentId) { mutableStateOf("") }
    var course by rememberSaveable(studentId) { mutableStateOf("") }
    var yearText by rememberSaveable(studentId) { mutableStateOf("") }
    var errorMessage by rememberSaveable(studentId) { mutableStateOf<String?>(null) }
    var showDeleteDialog by rememberSaveable(studentId) { mutableStateOf(false) }

    LaunchedEffect(studentId) {
        val record = viewModel.getStudent(studentId)
        student = record
        if (record != null && !fieldsInitialized) {
            name = record.name
            course = record.course
            yearText = record.yearLevel.toString()
            fieldsInitialized = true
        }
        loaded = true
    }

    val currentStudent = student

    EditStudentContent(
        loaded = loaded,
        studentFound = currentStudent != null,
        name = name,
        course = course,
        yearText = yearText,
        errorMessage = errorMessage,
        onNameChange = {
            name = it
            errorMessage = null
        },
        onCourseChange = {
            course = it
            errorMessage = null
        },
        onYearChange = {
            yearText = it
            errorMessage = null
        },
        onSaveClick = {
            val target = currentStudent ?: return@EditStudentContent
            val validationError = validateStudent(name, course, yearText)
            if (validationError != null) {
                errorMessage = validationError
                return@EditStudentContent
            }
            // Guard against non-numeric input while Validation.kt stays a placeholder.
            val parsedYear = yearText.trim().toIntOrNull()
            if (parsedYear == null) {
                errorMessage = "Year level must be a number."
                return@EditStudentContent
            }
            viewModel.updateStudent(
                target.copy(
                    name = name.trim(),
                    course = course.trim(),
                    yearLevel = parsedYear
                )
            )
            onDone()
        },
        onDeleteClick = { showDeleteDialog = true },
        onCancelClick = onDone
    )

    if (showDeleteDialog && currentStudent != null) {
        DeleteConfirmDialog(
            studentName = currentStudent.name,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteStudent(currentStudent)
                onDone()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditStudentContent(
    loaded: Boolean,
    studentFound: Boolean,
    name: String,
    course: String,
    yearText: String,
    errorMessage: String?,
    onNameChange: (String) -> Unit,
    onCourseChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Edit Student") })
        }
    ) { innerPadding ->
        when {
            !loaded -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            !studentFound -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Student record not found.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(onClick = onCancelClick) {
                        Text("Cancel")
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = course,
                        onValueChange = onCourseChange,
                        label = { Text("Course") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = yearText,
                        onValueChange = onYearChange,
                        label = { Text("Year Level") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancelClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = onSaveClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save")
                        }
                    }

                    OutlinedButton(
                        onClick = onDeleteClick,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditStudentScreenPreview() {
    StudentRecordsTheme {
        EditStudentContent(
            loaded = true,
            studentFound = true,
            name = "Juan Dela Cruz",
            course = "BSIT",
            yearText = "3",
            errorMessage = null,
            onNameChange = {},
            onCourseChange = {},
            onYearChange = {},
            onSaveClick = {},
            onDeleteClick = {},
            onCancelClick = {}
        )
    }
}

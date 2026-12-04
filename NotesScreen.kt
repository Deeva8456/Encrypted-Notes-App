package com.example.encryptedappp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.encryptedappp.viewmodel.NoteViewModel
import com.example.encryptedappp.utils.EncryptionHelper
import com.example.encryptedappp.data.local.Note
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Add
@Composable
fun NotesScreen(
    viewModel: NoteViewModel,
    onLogout: () -> Unit
) {

    val notes by viewModel.notes.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newContent by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var currentNote by remember { mutableStateOf<Note?>(null) }
    var editedText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        // 🔹 TITLE
        Text(
            text = "My Secure Notes",
            style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF0D47A1)
        )

        Spacer(modifier = Modifier.height(16.dp))

        //  ADD NOTE BUTTON
        Button(
            onClick = {
                showAddDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1976D2)

            )
        ) {
            Row {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Note", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        if (notes.isEmpty()) {
            Text(
                text = "No notes yet",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        // 🔹 NOTES LIST
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(notes) { note ->

                val decryptedText = try {
                    EncryptionHelper.decrypt(note.content)
                } catch (e: Exception) {
                    "Decryption error"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        // Title
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Content
                        Text(
                            text = decryptedText,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Buttons row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Button(
                                onClick = {
                                    currentNote = note
                                    editedText = decryptedText
                                    showDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF388E3C)
                                )
                            ) {

                                Row {
                                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit", color = Color.White)
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.deleteNote(note)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFC62828)
                                )
                            ) {
                                Row {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Delete", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 🔹 LOGOUT BUTTON (BOTTOM)
        Button(
            onClick = { onLogout() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Gray
            )
        ) {
            Text("Logout", color = Color.White)
        }
    }

    // 🔹 EDIT DIALOG
    if (showDialog && currentNote != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateNote(
                        currentNote!!.copy(
                            content = EncryptionHelper.encrypt(editedText)
                        )
                    )
                    showDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Edit Note") },
            text = {
                TextField(
                    value = editedText,
                    onValueChange = { editedText = it },
                    label = { Text("Edit content") }
                )
            }
        )
    }
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            confirmButton = {
                Button(onClick = {
                    if (newTitle.isNotBlank() && newContent.isNotBlank()) {
                        viewModel.addNote(newTitle, newContent)
                        newTitle = ""
                        newContent = ""
                        showAddDialog = false
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                Button(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Add New Note") },
            text = {
                Column {
                    TextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextField(
                        value = newContent,
                        onValueChange = { newContent = it },
                        label = { Text("Content") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp) //
                    )
                }
            }
        )
    }
}

package com.example.notesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState // Import yang dibutuhkan
import androidx.compose.runtime.getValue
// import androidx.compose.runtime.mutableStateListOf // Hapus ini
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
// import androidx.lifecycle.ViewModel // Hapus ini
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notesapp.ui.theme.NotesAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotesAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // NotesScreen akan otomatis menggunakan NotesViewModel dari file terpisah
                    NotesScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Hapus definisi Data class Note dan Class NotesViewModel dari sini.
// Keduanya sudah ada di file Note.kt dan NotesViewModel.kt.

@Composable
fun NotesScreen(vm: NotesViewModel = viewModel(factory = NotesViewModel.Factory), modifier: Modifier = Modifier) {
    // Ambil data notes menggunakan collectAsState untuk mengamati StateFlow dari Room
    val notes by vm.notes.collectAsState() // Perubahan di sini!
    var input by rememberSaveable { mutableStateOf("") }

    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingText by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                label = { Text("Catatan baru") }
            )

            Button(onClick = {
                vm.addNote(input)
                input = ""
            }) {
                Text("Tambah")
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn {
            items(notes, key = { it.id }) { note ->
                val isEditing = editingId == note.id

                if (isEditing) {
                    NoteRowEditing(
                        text = editingText,
                        onTextChange = { editingText = it },
                        onSave = {
                            val newText = editingText.trim()
                            if (newText.isNotEmpty()) {
                                vm.updateNote(note.copy(title = newText))
                            }
                            editingId = null
                        },
                        onCancel = { editingId = null }
                    )
                } else {
                    NoteRowEditable(
                        note = note,
                        onEdit = {
                            editingId = note.id
                            editingText = note.title
                        },
                        onDelete = { vm.deleteNote(note) }
                    )
                }

                Divider()
            }
        }
    }
}

// NoteRowEditable dan NoteRowEditing tetap sama, tidak perlu diubah.
@Composable
fun NoteRowEditable(
    note: Note,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ListItem(
        headlineContent = { Text(note.title) },
        trailingContent = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus")
                }
            }
        }
    )
}

@Composable
fun NoteRowEditing(
    text: String,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            label = { Text("Ubah catatan") }
        )

        IconButton(onClick = onSave) {
            Icon(Icons.Filled.Done, contentDescription = "Simpan")
        }

        IconButton(onClick = onCancel) {
            Icon(Icons.Filled.Close, contentDescription = "Batal")
        }
    }
}

// Preview
@Preview(showBackground = true)
@Composable
fun NotesScreenPreview() {
    NotesAppTheme {
        // Karena NotesViewModel memerlukan Application, preview sederhana mungkin gagal.
        // Untuk preview yang berfungsi, biasanya menggunakan ViewModel yang dimock
        // atau tidak menggunakan viewModel() bawaan yang memerlukan Factory.
        // Anda bisa membiarkannya seperti ini dan fokus pada NotesScreen saja jika perlu.
        NotesScreen()
    }
}
package ba.untz.weatherapproom.ui

import android.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesSection(
    state: NotesUiState,
    onAdd: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
){
    var text by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("My notes", style = MaterialTheme.typography.titleMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("What's the weather like?") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { onAdd(text); text = "" },
                enabled = text.isNotBlank(),
                modifier = Modifier.padding(start = 8.dp)
            ) { Text("Add") }
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Column(Modifier.verticalScroll(rememberScrollState())) {
            state.notes.forEach { note ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(note.text)
                        Text(noteTime(note.createdAt), style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onDelete(note.id) }) { Text("Delete") }
                }
            }
        }
    }


}

fun noteTime(millis: Long): String =
    SimpleDateFormat("dd.MM. HH:mm", Locale.getDefault()).format(Date(millis))
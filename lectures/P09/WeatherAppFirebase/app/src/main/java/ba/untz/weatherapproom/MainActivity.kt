package ba.untz.weatherapproom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.untz.weatherapproom.ui.AuthViewModel
import ba.untz.weatherapproom.ui.LoginScreen
import ba.untz.weatherapproom.ui.NotesSection
import ba.untz.weatherapproom.ui.WeatherScreen
import ba.untz.weatherapproom.ui.theme.WeatherAppRoomTheme
import ba.untz.weatherapproom.ui.NotesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppRoomTheme {
                val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
                val authState by authViewModel.uiState.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val email = authState.email
                    if (email == null) {
                        LoginScreen(
                            state = authState,
                            onSignIn = authViewModel::signIn,
                            onRegister = authViewModel::register,
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        Column(Modifier.padding(innerPadding)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(email, style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = authViewModel::signOut) { Text("Sign out") }
                            }
                            WeatherScreen(modifier = Modifier.weight(1f))
                            val notesViewModel: NotesViewModel =
                                viewModel(key = email, factory = NotesViewModel.Factory)
                            val notesState by notesViewModel.uiState.collectAsState()
                            NotesSection(
                                state = notesState,
                                onAdd = notesViewModel::addNote,
                                onDelete = notesViewModel::deleteNote,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}


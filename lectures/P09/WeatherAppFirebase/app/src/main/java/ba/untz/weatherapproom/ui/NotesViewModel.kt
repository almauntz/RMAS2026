package ba.untz.weatherapproom.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ba.untz.weatherapproom.WeatherApplication
import ba.untz.weatherapproom.data.Note
import ba.untz.weatherapproom.data.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY


data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val error: String? = null
)

class NotesViewModel (private val repository: NotesRepository): ViewModel(){

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    init{
        viewModelScope.launch {
            repository.observeNotes()
                .catch { e -> _uiState.update { it.copy(error = e.message) } }
                .collect { notes -> _uiState.update { it.copy(notes = notes, error = null) } }
        }
    }

    fun addNote(text: String){
        if (text.isBlank()) return
        viewModelScope.launch {
            try {
                repository.addNote(text.trim())
            }
            catch (e: Exception){
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun deleteNote(id: String){
        viewModelScope.launch {
            try {
                repository.deleteNote(id)
            }
            catch (e: Exception){
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as WeatherApplication
                NotesViewModel(app.container.notesRepository)
            }
        }
    }
}
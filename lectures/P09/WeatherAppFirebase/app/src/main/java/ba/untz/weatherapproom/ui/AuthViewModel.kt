package ba.untz.weatherapproom.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ba.untz.weatherapproom.WeatherApplication
import ba.untz.weatherapproom.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY

data class AuthUiState(
    val email: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val repository: AuthRepository): ViewModel(){

    private val _uiState = MutableStateFlow(AuthUiState(email = repository.currentEmail))
    val uiState : StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String){
        authenticate {repository.signIn(email, password)}
    }

    private fun authenticate(action: suspend () -> String?){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null)}
                val error = action()
                _uiState.value = AuthUiState(email = repository.currentEmail,error = error)
            }
        }

    fun register(email: String, password: String){
        authenticate { repository.register(email,password) }
    }

    fun signOut(){
        repository.signOut()
        _uiState.value = AuthUiState()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as WeatherApplication
                AuthViewModel(app.container.authRepository)
            }
        }
    }
    }

package com.example.chat.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chat.Resource
import com.example.chat.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun onEvent(event: AuthEvent) {
        when(event){
            is AuthEvent.NameChanged->{
                _state.value = _state.value.copy(name = event.name)
            }
            is AuthEvent.EmailChanged -> {
                _state.value = _state.value.copy(email = event.email)
            }
            is AuthEvent.PasswordChanged -> {
                _state.value = _state.value.copy(password = event.password)
            }
            AuthEvent.OnErrorShow -> {
                _state.value =_state.value.copy(errorMessage = null)
            }
            is AuthEvent.SignUpClick -> {
                signUp()
            }
            is AuthEvent.LoginInClick -> {
                login()
            }
            is AuthEvent.OnNavigate -> {
                _state.value=_state.value.copy(errorMessage = null, isLoading = false)
            }
        }
    }
    private fun signUp() {
        viewModelScope.launch {
            if (_state.value.name.isNotEmpty() && _state.value.email.isNotEmpty() && _state.value.password.isNotEmpty()) {
                _state.value = _state.value.copy(isLoading = true)
                val result = authRepository.signUp(_state.value.name,_state.value.email, _state.value.password)
                when (result) {
                    is Resource.Error -> {
                        _state.value =
                            _state.value.copy(errorMessage = result.message, isLoading = false)
                    }
                    is Resource.Success -> {
                        val userId = firebaseAuth.currentUser?.uid
                        if (userId != null) {
                            authRepository.saveFcmToken(userId)
                        }
                        _state.value = _state.value.copy(
                            isLoggedIn = true,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                return@launch
            }
            _state.value = _state.value.copy(errorMessage = "Please fill all fields")
        }
    }
    private fun login() {
            viewModelScope.launch {
                if (_state.value.email.isNotEmpty() && _state.value.password.isNotEmpty()) {
                    _state.value = _state.value.copy(isLoading = true)
                    val result = authRepository.logIn(_state.value.email, _state.value.password)
                    when (result) {
                        is Resource.Error -> {
                            _state.value =
                                _state.value.copy(errorMessage = result.message, isLoading = false)
                        }

                        is Resource.Success -> {
                            val userId = firebaseAuth.currentUser?.uid
                            if (userId != null) {
                                authRepository.saveFcmToken(userId)
                            }

                            _state.value = _state.value.copy(
                                isLoggedIn = true,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    }
                    return@launch
                }
                _state.value = _state.value.copy(errorMessage = "Please fill all fields")
            }
        }
    }


package com.kienvo.jettrivia.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kienvo.jettrivia.data.local.UserDao
import com.kienvo.jettrivia.data.local.UserEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.kienvo.jettrivia.util.SessionManager
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    fun login(username: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val user = userDao.getUserByUsername(username)
            if (user != null && user.passwordHash == pass) {
                sessionManager.saveUserId(user.id)
                _authState.value = AuthState.Success
            } else {
                _authState.value = AuthState.Error("Sai tên đăng nhập hoặc mật khẩu!")
            }
        }
    }

    fun register(username: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val existingUser = userDao.getUserByUsername(username)
            if (existingUser != null) {
                _authState.value = AuthState.Error("Tài khoản đã tồn tại!")
            } else {
                val newId = userDao.registerUser(UserEntity(username = username, passwordHash = pass))
                sessionManager.saveUserId(newId.toInt())
                _authState.value = AuthState.Success
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}

sealed interface AuthState {
    object Idle : AuthState
    object Loading : AuthState
    object Success : AuthState
    data class Error(val message: String) : AuthState
}

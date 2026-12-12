package com.example.qrmaster.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.qrmaster.data.local.QrActionType
import com.example.qrmaster.data.local.QrCodeEntity
import com.example.qrmaster.data.local.UserEntity
import com.example.qrmaster.data.repository.QrRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val repository: QrRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    val history: StateFlow<List<QrCodeEntity>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user -> repository.observeHistory(user.id) }
        .combine(_searchQuery) { list, query ->
            if (query.isBlank()) list
            else list.filter { it.content.contains(query, ignoreCase = true) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val user = repository.ensureDefaultUser()
            _currentUser.value = user
            if (!user.isBiometricEnabled) {
                _isUnlocked.value = true
            }
            repository.observeUser().collect { updated ->
                if (updated != null) _currentUser.value = updated
            }
        }
    }

    fun unlockApp() {
        _isUnlocked.value = true
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun saveScannedQr(content: String) {
        val userId = _currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.saveQrCode(userId, content, QrActionType.SCANNED)
        }
    }

    fun saveGeneratedQr(content: String, isProtected: Boolean) {
        val userId = _currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.saveQrCode(userId, content, QrActionType.GENERATED, isProtected)
        }
    }

    fun toggleFavorite(qr: QrCodeEntity) {
        viewModelScope.launch { repository.toggleFavorite(qr) }
    }

    fun deleteQr(qr: QrCodeEntity) {
        viewModelScope.launch { repository.deleteQr(qr) }
    }

    fun clearHistory() {
        val userId = _currentUser.value?.id ?: return
        viewModelScope.launch { repository.clearHistory(userId) }
    }

    fun updateUserProfile(username: String, email: String, biometricEnabled: Boolean) {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            repository.updateUser(
                current.copy(
                    username = username.trim(),
                    email = email.trim(),
                    isBiometricEnabled = biometricEnabled
                )
            )
        }
    }

    class Factory(private val repository: QrRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
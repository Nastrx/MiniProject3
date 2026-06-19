package com.mghyf.traveljournal.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mghyf.traveljournal.data.AppContainer
import com.mghyf.traveljournal.database.JournalEntity
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TravelViewModel(
    private val container: AppContainer,
    private val context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(TravelUiState())
    val uiState: StateFlow<TravelUiState> = _uiState.asStateFlow()

    private var journalJob: Job? = null

    init {
        viewModelScope.launch {
            container.preferencesRepository.useGrid.collectLatest { value ->
                _uiState.update { it.copy(useGrid = value) }
            }
        }
        viewModelScope.launch {
            container.preferencesRepository.user.collectLatest { user ->
                _uiState.update { it.copy(user = user, journals = if (user == null) emptyList() else it.journals) }
                journalJob?.cancel()
                if (user != null) {
                    observeJournal(user.email)
                    refreshJournals(user.email)
                }
            }
        }
    }

    fun signIn() {
        viewModelScope.launch {
            runCatching {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                container.authRepository.signIn(context)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "Login Google dibatalkan atau gagal.")
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun completeGoogleSignIn(account: GoogleSignInAccount) {
        viewModelScope.launch {
            runCatching {
                container.authRepository.saveGoogleUser(
                    name = account.displayName,
                    email = account.email,
                    photoUrl = account.photoUrl?.toString(),
                    idToken = account.idToken
                )
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "Login Google gagal.")
                }
            }
        }
    }

    fun showLoginError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun signOut() {
        viewModelScope.launch {
            container.authRepository.signOut()
            _uiState.value = TravelUiState()
        }
    }

    private fun refreshJournals(email: String) {
        viewModelScope.launch {
            runCatching {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                val session = container.preferencesRepository.getSession()
                    ?: error("Sesi Supabase belum tersedia.")
                container.journalRepository.refresh(session, email)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "Data Supabase gagal dimuat.")
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun saveJournal(
        editingItem: JournalEntity?,
        title: String,
        note: String,
        destination: String,
        imageUri: String?
    ) {
        val email = _uiState.value.user?.email ?: return
        viewModelScope.launch {
            runCatching {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                val session = container.preferencesRepository.getSession()
                    ?: error("Silakan login kembali.")
                if (editingItem == null) {
                    container.journalRepository.addJournal(session, email, title, note, destination, imageUri)
                } else {
                    container.journalRepository.updateJournal(
                        session,
                        editingItem.copy(
                            title = title,
                            note = note,
                            destination = destination,
                            localImageUri = imageUri ?: editingItem.localImageUri,
                            isSynced = false
                        )
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "Catatan gagal disimpan.")
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun deleteJournal(item: JournalEntity) {
        viewModelScope.launch {
            runCatching {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                val session = container.preferencesRepository.getSession()
                    ?: error("Silakan login kembali.")
                container.journalRepository.deleteJournal(session, item)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "Catatan gagal dihapus.")
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun setUseGrid(value: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setUseGrid(value)
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun observeJournal(email: String) {
        journalJob = viewModelScope.launch {
            container.journalRepository.getJournal(email).collectLatest { list ->
                _uiState.update { it.copy(journals = list) }
            }
        }
    }
}

class TravelViewModelFactory(
    private val container: AppContainer,
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TravelViewModel(container, context) as T
    }
}

package com.companion.lol.ui.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.companion.lol.core.io.flow.persistedFlow
import com.companion.lol.domain.usecase.UpdateSession
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel
@Inject
constructor(private val updateSession: UpdateSession, savedStateHandle: SavedStateHandle) :
  ViewModel() {
  val state: StateFlow<LoginState>
    field = savedStateHandle.persistedFlow(key = "LoginState", LoginState())

  private var loginJob: Job? = null

  fun onEmailChanged(newEmail: String) {
    state.update { it.copy(email = newEmail.trim()) }
  }

  fun onLoginClicked() {
    val currentState = this.state.value
    // fail-safe
    if (
      !currentState.isEmailValid
      // updateSession never fail. so this is fine
      || loginJob != null
    )
      return

    loginJob = viewModelScope.launch {
      updateSession(emailAddress = currentState.email, autoSync = false)
    }
  }
}

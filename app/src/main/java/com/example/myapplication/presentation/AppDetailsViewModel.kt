package com.example.myapplication.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state: StateFlow<AppDetailsState> = _state.asStateFlow()

    private var installJob: Job? = null
    private var currentAppId: String? = null

    // Инициализация контента (вызывается из UI, когда приложение загружено)
    fun initContent(appId: String) {
        if (currentAppId == appId) return // Уже инициализировано
        currentAppId = appId

        // Запускаем подписку на изменения из БД
        observeAppDetails(appId)
    }

    private fun observeAppDetails(id: String) {
        viewModelScope.launch {
            repository.observeAppDetails(id)
                .catch { e ->
                    _state.value = AppDetailsState.Error("Ошибка: ${e.message}")
                }
                .collect { appDomain ->
                    _state.value = AppDetailsState.Content(
                        appDetails = appDomain,
                        installState = InstallState.NotInstalled // Сбрасываем установку при обновлении
                    )
                }
        }
    }

    // Переключение вишлиста
    fun toggleWishlist() {
        val id = currentAppId ?: return
        viewModelScope.launch {
            repository.toggleWishlist(id)
        }
    }

    // Логика установки (оставляем как была)
    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return

        if (current.installState is InstallState.Installing) {
            installJob?.cancel()
            installJob = null
            updateInstallState(InstallState.NotInstalled)
        } else {
            installJob = viewModelScope.launch {
                emulateInstall()
            }
        }
    }

    private fun updateInstallState(newState: InstallState) {
        _state.update { currentState ->
            if (currentState is AppDetailsState.Content) {
                currentState.copy(installState = newState)
            } else {
                currentState
            }
        }
    }

    private suspend fun emulateInstall() {
        for (progress in 0..100 step 5) {
            updateInstallState(InstallState.Installing(progress))
            delay(150)
        }
        updateInstallState(InstallState.Installed)
    }
}
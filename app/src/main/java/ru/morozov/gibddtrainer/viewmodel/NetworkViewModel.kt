package ru.morozov.gibddtrainer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.morozov.gibddtrainer.data.network.GibddApi
import ru.morozov.gibddtrainer.data.network.RemoteQuestion

// Состояния экрана (Загрузка, Успех, Ошибка)
sealed class NetworkState {
    object Loading : NetworkState()
    data class Success(val questions: List<RemoteQuestion>) : NetworkState()
    data class Error(val message: String) : NetworkState()
}

class NetworkViewModel : ViewModel() {
    private val api = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GibddApi::class.java)

    private val _state = MutableStateFlow<NetworkState>(NetworkState.Loading)
    val state: StateFlow<NetworkState> = _state

    init {
        loadQuestions()
    }

    fun loadQuestions() {
        _state.value = NetworkState.Loading
        viewModelScope.launch {
            try {
                val response = api.getRemoteQuestions()
                _state.value = NetworkState.Success(response)
            } catch (e: Exception) {
                _state.value = NetworkState.Error(e.message ?: "Ошибка подключения")
            }
        }
    }
}
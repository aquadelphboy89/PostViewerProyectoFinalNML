package com.itb.postviewer.viewmodels

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itb.postviewer.data.model.Post
import com.itb.postviewer.domain.usecase.GetPostByIdUseCase
import com.itb.postviewer.domain.usecase.RefreshPostByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
sealed interface DetailPostUiState{
    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    data class Error(val message: String): DetailPostUiState
    @Serializable
    object Loading: DetailPostUiState
    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    data class Success(val post: Post, val offline: Boolean = false): DetailPostUiState
}

class DetailPostViewModel(
    private val postId: Int,
    private val getPostByIdUseCase: GetPostByIdUseCase,
    private val refreshPostByIdUseCase: RefreshPostByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailPostUiState>(DetailPostUiState.Loading)
    val uiState: StateFlow<DetailPostUiState> = _uiState

    init {
        // 1. Corrutina para observar la base de datos
        viewModelScope.launch {
            getPostByIdUseCase(postId).collect { post ->
                if (post != null) {
                    val currentState = _uiState.value
                    val isOffline = if (currentState is DetailPostUiState.Success) currentState.offline else false
                    _uiState.value = DetailPostUiState.Success(post, isOffline)
                }
            }
        }

        // 2. Corrutina para refrescar desde la red
        viewModelScope.launch {
            val refreshSuccess = refreshPostByIdUseCase(postId)
            if (!refreshSuccess) {
                val currentState = _uiState.value
                if (currentState is DetailPostUiState.Success) {
                    _uiState.value = currentState.copy(offline = true)
                } else {
                    _uiState.value = DetailPostUiState.Error("Post no encontrado. Comprueba tu conexión.")
                }
            }
        }
    }

    // Permite a la UI pedir un refresco manual
    fun refreshbyId() {
        viewModelScope.launch {
            val refreshSuccess = refreshPostByIdUseCase(postId)
            if (!refreshSuccess) {
                val currentState = _uiState.value
                if (currentState is DetailPostUiState.Success) {
                    _uiState.value = currentState.copy(offline = true)
                }
            }
        }
    }
}

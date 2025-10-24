package com.itb.postviewer.viewmodels

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itb.postviewer.data.model.Post
import com.itb.postviewer.domain.usecase.GetPostsUseCase
import com.itb.postviewer.domain.usecase.RefreshPostsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
sealed interface PostListUiState{
    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    data class Error(val message: String): PostListUiState
    @Serializable
    object Loading: PostListUiState
    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    data class Success(val posts: List<Post>, val offline: Boolean = false): PostListUiState
}

class PostViewModel(
    private val getPostsUseCase: GetPostsUseCase,
    private val refreshPostsUseCase: RefreshPostsUseCase
): ViewModel() {
    private val _uiState = MutableStateFlow<PostListUiState>(PostListUiState.Loading)
    val uiState: StateFlow<PostListUiState> = _uiState

    init {
        // 1. Corrutina para observar la base de datos
        viewModelScope.launch {
            getPostsUseCase()
                .catch { e ->
                    _uiState.value = PostListUiState.Error(e.message ?: "Error desconocido")
                }
                .collect { posts ->
                    val currentState = _uiState.value
                    val isOffline = if (currentState is PostListUiState.Success) currentState.offline else false
                    _uiState.value = PostListUiState.Success(posts, offline = isOffline)
                }
        }

        // 2. Corrutina para refrescar desde la red
        viewModelScope.launch {
            val refreshSuccess = refreshPostsUseCase()
            if (!refreshSuccess) {
                val currentState = _uiState.value
                if (currentState is PostListUiState.Success) {
                    _uiState.value = currentState.copy(offline = true)
                }
            }
        }
    }

    // Permite a la UI pedir un refresco manual
    fun refresh() {
        viewModelScope.launch {
            val refreshSuccess = refreshPostsUseCase()
            if (!refreshSuccess) {
                val currentState = _uiState.value
                if (currentState is PostListUiState.Success) {
                    _uiState.value = currentState.copy(offline = true)
                }
            }
        }
    }
}

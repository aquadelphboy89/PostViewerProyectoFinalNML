package com.itb.postviewer.domain.usecase

import com.itb.postviewer.data.model.Post
import com.itb.postviewer.repository.PostRepository
import kotlinx.coroutines.flow.Flow


//Caso de uso para obtener la lista de posts desde el repositorio.

class GetPostsUseCase(private val repository: PostRepository) {
    operator fun invoke(): Flow<List<Post>> = repository.getPosts()
}


//Caso de uso para refrescar la lista de posts desde la red.

class RefreshPostsUseCase(private val repository: PostRepository) {
    suspend operator fun invoke(): Boolean = repository.refreshPosts()
}


 // Caso de uso para obtener un post específico por su ID.

class GetPostByIdUseCase(private val repository: PostRepository) {
    operator fun invoke(id: Int): Flow<Post?> = repository.getPostById(id)
}


// Caso de uso para refrescar un post específico por su ID desde la red.

class RefreshPostByIdUseCase(private val repository: PostRepository) {
    suspend operator fun invoke(id: Int): Boolean = repository.refreshPostById(id)
}

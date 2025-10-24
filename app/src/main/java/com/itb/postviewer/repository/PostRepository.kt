package com.itb.postviewer.repository

import com.itb.postviewer.data.model.Post
import com.itb.postviewer.data.model.PostDao
import com.itb.postviewer.data.model.PostEntity
import com.itb.postviewer.network.PostAPIService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// QUE: Interface
interface PostRepository {
    fun getPosts(): Flow<List<Post>>
    fun getPostById(id: Int): Flow<Post?>
    suspend fun refreshPosts(): Boolean
    suspend fun refreshPostById(id: Int): Boolean
}

// COMO: Implementación
class PostRepositoryImpl(
    private val postDao: PostDao,
    private val apiService: PostAPIService
) : PostRepository {

    // función para obtener todos los posts
    override fun getPosts(): Flow<List<Post>> = postDao.getAll().map {
        it.map(PostEntity::toPost)
    }

    // función para obtener un post por su id
    override fun getPostById(id: Int): Flow<Post?> = postDao.getById(id).map {
        it?.toPost() // Mapea la entidad a Post, si no es nula
    }

    // función para refrescar los posts desde la API
    override suspend fun refreshPosts(): Boolean {
        return try {
            val postsFromApi = apiService.getPosts()
            postDao.upsertAll(postsFromApi.map(Post::toEntity))
            if (postsFromApi.isNotEmpty()) {
                true
            } else {
                false
            }
        } catch (e: Exception) {
            println("Error al refrescar los posts desde la API: ${e.message}")
            false
        }
    }

    // función para refrescar un post por su id desde la API
    override suspend fun refreshPostById(id: Int): Boolean {
        return try {
            val postFromApi = apiService.getPostById(id)
            postDao.upsertAll(postFromApi.let { listOfNotNull(it?.toEntity()) })
            if (postFromApi != null) {
                true
            } else {
                false
            }
        } catch (e: Exception) {
            println("Error al refrescar los posts desde la API: ${e.message}")
            false
        }
    }
}

// --- Funciones de Mapeo ---

internal fun PostEntity.toPost(): Post = Post(
    id = id,
    title = title,
    body = body,
    userId = userId
)

internal fun Post.toEntity(): PostEntity = PostEntity(
    id = id,
    title = title,
    body = body,
    userId = userId
)

package com.itb.postviewer.network

import com.itb.postviewer.data.model.Post
import com.itb.postviewer.network.PostAPIService.Companion.BASE_URL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json


interface PostAPIService {
    suspend fun getPosts(): List<Post>
    suspend fun getPostById(id: Int): Post?

    companion object {
        internal const val BASE_URL = "https://jsonplaceholder.typicode.com"

        fun create(): PostAPIService {
            return PostsAPIServiceImpl(
                client = HttpClient(OkHttp) {
                    install(ContentNegotiation) {
                        json(Json {
                            prettyPrint = true
                            isLenient = true
                            ignoreUnknownKeys = true
                        })
                    }
                }

            )
        }
    }
}

class PostsAPIServiceImpl(private val client: HttpClient) : PostAPIService {
    override suspend fun getPosts(): List<Post> {
        return try {
            client.get("${BASE_URL}/posts").body()
        } catch (e: Exception) {
            println("Error en la peticion de posts: ${e.message}")
            emptyList()
        }
    }

    override suspend fun getPostById(id: Int): Post? {
        return try {
            client.get("${BASE_URL}/posts/${id}").body()
        } catch (e: Exception) {
            println("Error en la peticion del post ${id}: ${e.message}")
            null
        }
    }
}
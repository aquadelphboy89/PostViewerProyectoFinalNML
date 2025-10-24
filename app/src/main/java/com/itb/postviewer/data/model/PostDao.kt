package com.itb.postviewer.data.model

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    // funcion para obtener todos los posts
    @Query("SELECT * FROM posts")
    fun getAll(): Flow<List<PostEntity>>

    // funcion para obtener un post por su id
    @Query("SELECT * FROM posts WHERE id = :id")
    fun getById(id: Int): Flow<PostEntity?>

    // funcion para insertar o actualizar una lista de posts
    @Upsert
    suspend fun upsertAll(posts: List<PostEntity>)
}

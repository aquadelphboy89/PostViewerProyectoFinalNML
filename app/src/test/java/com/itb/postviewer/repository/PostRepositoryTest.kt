package com.itb.postviewer.repository

import com.itb.postviewer.data.model.Post
import com.itb.postviewer.data.model.PostDao
import com.itb.postviewer.data.model.PostEntity
import com.itb.postviewer.network.PostAPIService
import com.itb.postviewer.util.MainCoroutineRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Test unitario para PostRepositoryImpl.
 * Se ejecuta en la JVM local, sin necesidad de un emulador.
 * Ambas dependencias (DAO y API Service) están mockeadas.
 */
@ExperimentalCoroutinesApi
class PostRepositoryTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    // Ambas dependencias son mocks (objetos falsos)
    private val postDao: PostDao = mockk()
    private val apiService: PostAPIService = mockk()

    private lateinit var repository: PostRepository

    @Before
    fun setup() {
        // Creamos el repositorio con nuestros mocks
        repository = PostRepositoryImpl(postDao, apiService)
    }

    @Test
    fun `getPosts() devuelve un flow de Posts cuando el DAO emite PostEntity`() = runTest {
        // Given (Preparar)
        val localEntities = listOf(PostEntity(1, 1, "Local Title", "Local Body"))
        val expectedPosts = localEntities.map { it.toPost() }

        // Configuramos el mock del DAO para que emita las entidades falsas
        every { postDao.getAll() } returns flowOf(localEntities)

        // When (Actuar)
        val result = repository.getPosts().first()

        // Then (Verificar)
        assertEquals("El repositorio debe mapear las entidades a posts", expectedPosts, result)
    }


    @Test
    fun `refreshPosts() caso feliz - llama a la API y actualiza el DAO`() = runTest {
        // Given (Preparar)
        val remotePosts = listOf(Post(1, 1, "API Title", "API Body"))
        val expectedEntities = remotePosts.map { it.toEntity() }

        // Configuramos los mocks
        coEvery { apiService.getPosts() } returns remotePosts
        // Le decimos a MockK que espere una llamada a upsertAll y que no haga nada
        coEvery { postDao.upsertAll(any()) } returns Unit

        // When (Actuar)
        val result = repository.refreshPosts()

        // Then (Verificar)
        assertTrue("El refresco debe ser exitoso", result)
        // Verificamos que se llamó a la API para obtener los posts
        coVerify(exactly = 1) { apiService.getPosts() }
        // Verificamos que se llamó al DAO para guardar las entidades mapeadas
        coVerify(exactly = 1) { postDao.upsertAll(expectedEntities) }
    }

    @Test
    fun `refreshPosts() caso offline - la red falla y el DAO no se actualiza`() = runTest {
        // Given (Preparar)
        // Configuramos el mock de la API para que lance una excepción
        coEvery { apiService.getPosts() } throws Exception("Network Error")

        // When (Actuar)
        val result = repository.refreshPosts()

        // Then (Verificar)
        assertFalse("El refresco debe fallar", result)

        // Verificamos que el método para guardar en la base de datos NUNCA fue llamado
        coVerify(exactly = 0) { postDao.upsertAll(any()) }
    }
}
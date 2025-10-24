package com.itb.postviewer.viewmodels

import com.itb.postviewer.data.model.Post
import com.itb.postviewer.domain.usecase.GetPostsUseCase
import com.itb.postviewer.domain.usecase.RefreshPostsUseCase
import com.itb.postviewer.util.MainCoroutineRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class PostViewModelTest {

    // 1. Usamos la MainCoroutineRule para controlar los Dispatchers en los tests.
    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    // 2. Mocks para los casos de uso. No nos importa su implementación, solo su salida.
    private val getPostsUseCase: GetPostsUseCase = mockk()
    private val refreshPostsUseCase: RefreshPostsUseCase = mockk()

    // El objeto a testear
    private lateinit var viewModel: PostViewModel

    @Test
    fun `Estado inicial es Loading, luego Success con datos de la DB y el refresco de red es exitoso`() {
        // Given (Preparar)
        val fakePosts = listOf(Post(1, 1, "Fake Title", "Fake Body"))
        val postsFlow = flowOf(fakePosts)

        // Configuramos los mocks:
        // - Cuando se llame a getPostsUseCase, devolverá un flujo con nuestros posts falsos.
        every { getPostsUseCase() } returns postsFlow
        // - Cuando se llame a refreshPostsUseCase, simulará que la llamada de red fue exitosa.
        coEvery { refreshPostsUseCase() } returns true

        // When (Actuar)
        // Al crear el ViewModel, se ejecuta su bloque `init`.
        viewModel = PostViewModel(getPostsUseCase, refreshPostsUseCase)

        // Then (Verificar)
        // El estado del ViewModel debería ser Success
        val uiState = viewModel.uiState.value
        assertTrue("El estado debería ser Success", uiState is PostListUiState.Success)

        // Verificamos que los datos en el estado son los que esperábamos.
        val successState = uiState as PostListUiState.Success
        assertEquals("Los posts no coinciden", fakePosts, successState.posts)

        // Y como el refresco fue exitoso, el modo offline debería ser falso.
        assertFalse("No debería estar en modo offline", successState.offline)
    }

    @Test
    fun `Estado es Success con datos de la DB, pero el refresco de red falla y se activa el modo offline`() {
        // Given (Preparar)
        val localPosts = listOf(Post(1, 1, "Local Title", "Local Body"))
        val postsFlow = flowOf(localPosts)

        // Configuramos los mocks:
        every { getPostsUseCase() } returns postsFlow
        // La diferencia clave: simulamos que la llamada de red falló.
        coEvery { refreshPostsUseCase() } returns false

        // When (Actuar)
        viewModel = PostViewModel(getPostsUseCase, refreshPostsUseCase)

        // Then (Verificar)
        val uiState = viewModel.uiState.value
        assertTrue("El estado debería ser Success", uiState is PostListUiState.Success)

        // Verificamos que se muestran los datos locales.
        val successState = uiState as PostListUiState.Success
        assertEquals("Se deberían mostrar los posts locales", localPosts, successState.posts)

        // Y como el refresco falló, el modo offline debería ser verdadero.
        assertTrue("Debería estar en modo offline", successState.offline)
    }
}

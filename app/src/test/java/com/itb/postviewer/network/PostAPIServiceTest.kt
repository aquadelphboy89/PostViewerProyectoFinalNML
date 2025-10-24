package com.itb.postviewer.network

import com.itb.postviewer.data.model.Post
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteReadChannel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Test

class PostAPIServiceTest {

    @Test
    fun `getPosts() - deserialización exitosa de una lista de posts`() = runTest {
        // Given (Preparar)
        val mockJsonResponse = """
        [
            {
                "userId": 1,
                "id": 1,
                "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
                "body": "quia et suscipit..."
            },
            {
                "userId": 1,
                "id": 2,
                "title": "qui est esse",
                "body": "est rerum tempore vitae..."
            }
        ]
        """

        val mockEngine = MockEngine {
            respond(
                content = ByteReadChannel(mockJsonResponse.toByteArray(Charsets.UTF_8)),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val service = createMockedService(mockEngine)

        // When (Actuar)
        val posts = service.getPosts()

        // Then (Verificar)
        assertEquals(2, posts.size)
        assertEquals(1, posts[0].id)
        assertEquals("sunt aut facere repellat provident occaecati excepturi optio reprehenderit", posts[0].title)
        assertEquals("quia et suscipit...", posts[0].body)
        assertEquals(2, posts[1].id)
        assertEquals("qui est esse", posts[1].title)
        assertEquals("est rerum tempore vitae...", posts[1].body)
    }

    @Test
    fun `getPostById() - deserialización exitosa de un post individual`() = runTest {
        // Given (Preparar)
        val mockJsonResponse = """
        {
            "userId": 2,
            "id": 15,
            "title": "eveniet quod temporibus",
            "body": "veritatis labore ipsum..."
        }
        """

        val mockEngine = MockEngine {
            assertEquals("${PostAPIService.BASE_URL}/posts/15", it.url.toString())
            respond(
                content = ByteReadChannel(mockJsonResponse.toByteArray(Charsets.UTF_8)),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val service = createMockedService(mockEngine)

        // When (Actuar)
        val post = service.getPostById(15)

        // Then (Verificar)
        assertNotNull(post)
        assertEquals(15, post?.id)
        assertEquals(2, post?.userId)
        assertEquals("eveniet quod temporibus", post?.title)
        assertEquals("veritatis labore ipsum...", post?.body)
    }

    @Test
    fun `getPosts() - devuelve lista vacía si la red falla`() = runTest {
        // Given (Preparar)
        val mockEngine = MockEngine {
            // Simulamos un error de red
            respond(ByteReadChannel(""), status = HttpStatusCode.InternalServerError)
        }
        val service = createMockedService(mockEngine)

        // When (Actuar)
        val posts = service.getPosts()

        // Then (Verificar)
        assertEquals(0, posts.size)
    }

    @Test
    fun `getPostById() - devuelve null si el post no se encuentra (404)`() = runTest {
        // Given (Preparar)
        val mockEngine = MockEngine {
            // Simulamos un error 404 Not Found
            respond(ByteReadChannel("{}"), status = HttpStatusCode.NotFound)
        }
        val service = createMockedService(mockEngine)

        // When (Actuar)
        val post = service.getPostById(999)

        // Then (Verificar)
        assertNull(post)
    }


    /**
     * Función de utilidad para crear una instancia del servicio con un MockEngine.
     */
    private fun createMockedService(engine: MockEngine): PostAPIService {
        val mockClient = HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json {
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }
        }
        return PostsAPIServiceImpl(mockClient)
    }
}

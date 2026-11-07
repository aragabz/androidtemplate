package com.aragabz.androidtemplate.core.network.mock

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.system.measureTimeMillis

/**
 * Tests for MockInterceptor to verify:
 * 1. Simulated latency
 * 2. Integration with DebugMockRegistry
 * 3. Mock responses are returned correctly
 */
class MockInterceptorTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var mockInterceptor: MockInterceptor
    private lateinit var client: OkHttpClient

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        mockInterceptor = MockInterceptor()
        client =
            OkHttpClient
                .Builder()
                .addInterceptor(mockInterceptor)
                .build()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `mocked request is answered after a simulated delay`() {
        val request = Request
            .Builder()
            .url(mockWebServer.url("/users"))
            .get()
            .build()

        val elapsedTime = measureTimeMillis {
            client.newCall(request).execute().close()
        }

        assertTrue("Expected delay around 300ms, got ${elapsedTime}ms", elapsedTime in 250..700)
        assertEquals(0, mockWebServer.requestCount)
    }

    @Test
    fun `debug mock registry identifies mocked paths`() {
        assertTrue(DebugMockRegistry.isMocked("/users"))
        assertFalse(DebugMockRegistry.isMocked("/orders"))
        assertTrue(DebugMockRegistry.getAllMockedPaths().contains("/users"))
    }

    @Test
    fun `unmocked path reaches the server`() {
        mockWebServer.enqueue(MockResponse().setBody("real"))
        val request = Request
            .Builder()
            .url(mockWebServer.url("/orders"))
            .get()
            .build()

        val body = client.newCall(request).execute().use { it.body?.string() }

        assertEquals("real", body)
        assertEquals(1, mockWebServer.requestCount)
    }

    @Test
    fun `mock users returns array of users`() {
        val url = mockWebServer.url("/users")
        val request =
            Request
                .Builder()
                .url(url)
                .get()
                .build()

        val response = client.newCall(request).execute()
        val body = response.body?.string()

        assertEquals(200, response.code)
        assertTrue(body?.startsWith("[") == true)
        assertTrue(body?.contains("user-001") == true)
        assertTrue(body?.contains("user-002") == true)
    }
}

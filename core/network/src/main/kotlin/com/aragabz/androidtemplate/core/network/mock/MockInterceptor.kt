package com.aragabz.androidtemplate.core.network.mock

import com.aragabz.androidtemplate.core.network.BuildConfig
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import javax.inject.Inject

/**
 * Mock interceptor for development and testing.
 * In debug builds it answers the endpoints listed in DebugMockRegistry with canned responses.
 * Turn it off to hit the real backend with `-PmockApi=false` (or `mockApi=false` in gradle.properties).
 */
class MockInterceptor
    @Inject
    constructor() : Interceptor {
        companion object {
            private const val HTTP_OK = 200
            private const val DEFAULT_DELAY = 300L
        }

        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val path = request.url.encodedPath
            val method = request.method

            val mockingEnabled = BuildConfig.DEBUG && BuildConfig.ENABLE_MOCK_INTERCEPTOR
            if (!mockingEnabled || !DebugMockRegistry.isMocked(path)) {
                return chain.proceed(request)
            }

            // One branch per mocked route.
            return when {
                path.endsWith("/users") && method == "GET" -> mockGetUsersResponse(request)
                else -> chain.proceed(request)
            }
        }

        private fun mockGetUsersResponse(request: Request): Response {
            // Interceptors run on OkHttp's blocking worker threads, so sleeping here simulates latency.
            Thread.sleep(DEFAULT_DELAY)

            val json =
                """
                [
                    {
                        "id": "user-001",
                        "name": "John Doe",
                        "email": "john.doe@example.com"
                    },
                    {
                        "id": "user-002",
                        "name": "Jane Smith",
                        "email": "jane.smith@example.com"
                    }
                ]
                """.trimIndent()

            return buildJsonResponse(request, json)
        }

        private fun buildJsonResponse(
            request: Request,
            json: String,
        ): Response =
            Response
                .Builder()
                .code(HTTP_OK)
                .message("OK")
                .body(json.toResponseBody("application/json".toMediaType()))
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .build()
    }

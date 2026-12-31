package com.example.vehicles.data

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.concurrent.atomic.AtomicInteger

/** Fake server. Every 4th request fails so that error handling can be seen. */
class MockApiInterceptor : Interceptor {
    private val count = AtomicInteger()

    override fun intercept(chain: Interceptor.Chain): Response {
        Thread.sleep(600)
        val now = System.currentTimeMillis()
        val vehicles = mapOf(
            "1" to """{"id":"1","name":"City Rider","model":"S1","battery":82,"range":140,"online":true,"speed":32.5,"odometer":1520.4,"lastUpdated":$now}""",
            "2" to """{"id":"2","name":"Weekend","model":"S1 Pro","battery":14,"range":22,"online":false,"speed":0,"odometer":8310,"lastUpdated":${now - 86_400_000}}""",
            "3" to """{"id":"3","name":"New Scooter","model":"S2","online":true}""",
        )
        val last = chain.request().url.pathSegments.last()
        val body = if (last == "vehicles") vehicles.values.joinToString(",", "[", "]") else vehicles[last]
        val code = when {
            count.incrementAndGet() % 4 == 0 -> 503
            body == null -> 404
            else -> 200
        }
        return Response.Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("Mock")
            .body((body ?: "{}").toResponseBody("application/json".toMediaType()))
            .build()
    }
}

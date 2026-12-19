package com.example.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.TimeUnit

data class DiagnosticResult(
    val ok: Boolean,
    val label: String,
    val latencyMs: Long,
    val detail: String
)

object NetworkDiagnostics {
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .build()
    }

    suspend fun testDohEndpoint(providerName: String, endpointUrl: String): DiagnosticResult =
        withContext(Dispatchers.IO) {
            if (endpointUrl.isBlank()) {
                return@withContext DiagnosticResult(
                    ok = true,
                    label = providerName,
                    latencyMs = 0,
                    detail = "Using Android system default DNS resolver."
                )
            }
            val start = System.currentTimeMillis()
            try {
                val url = "$endpointUrl?name=example.com&type=A"
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/dns-json")
                    .build()
                client.newCall(request).execute().use { response ->
                    val latency = (System.currentTimeMillis() - start).coerceAtLeast(1)
                    if (response.isSuccessful) {
                        DiagnosticResult(
                            ok = true,
                            label = providerName,
                            latencyMs = latency,
                            detail = "HTTPS DoH query responded (${response.code}) in ${latency}ms."
                        )
                    } else {
                        DiagnosticResult(
                            ok = false,
                            label = providerName,
                            latencyMs = latency,
                            detail = "Resolver returned HTTP ${response.code}."
                        )
                    }
                }
            } catch (e: Exception) {
                val latency = (System.currentTimeMillis() - start).coerceAtLeast(1)
                DiagnosticResult(
                    ok = false,
                    label = providerName,
                    latencyMs = latency,
                    detail = e.localizedMessage ?: "Unable to reach DoH endpoint."
                )
            }
        }

    suspend fun testProxyReachability(host: String, port: Int, protocol: String): DiagnosticResult =
        withContext(Dispatchers.IO) {
            if (host.isBlank() || port !in 1..65535) {
                return@withContext DiagnosticResult(
                    ok = false,
                    label = "$protocol Proxy",
                    latencyMs = 0,
                    detail = "Enter a valid host and port (1–65535)."
                )
            }
            val start = System.currentTimeMillis()
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host.trim(), port), 4500)
                }
                val latency = (System.currentTimeMillis() - start).coerceAtLeast(1)
                DiagnosticResult(
                    ok = true,
                    label = "$protocol $host:$port",
                    latencyMs = latency,
                    detail = "TCP socket reachable in ${latency}ms."
                )
            } catch (e: Exception) {
                val latency = (System.currentTimeMillis() - start).coerceAtLeast(1)
                DiagnosticResult(
                    ok = false,
                    label = "$protocol $host:$port",
                    latencyMs = latency,
                    detail = e.localizedMessage ?: "Proxy host unreachable."
                )
            }
        }
}

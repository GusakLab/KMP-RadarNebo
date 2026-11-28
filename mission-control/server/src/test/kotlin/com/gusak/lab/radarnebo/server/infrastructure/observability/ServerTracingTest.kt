package com.gusak.lab.radarnebo.server.infrastructure.observability

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import io.opentelemetry.sdk.OpenTelemetrySdk
import io.opentelemetry.sdk.common.CompletableResultCode
import io.opentelemetry.sdk.trace.SdkTracerProvider
import io.opentelemetry.sdk.trace.data.SpanData
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor
import io.opentelemetry.sdk.trace.export.SpanExporter
import kotlin.test.Test
import kotlin.test.assertEquals

class ServerTracingTest {

    @Test
    fun aTracedRequestRecordsNoHeaders() {
        val exporter = CollectingSpanExporter()
        val provider = SdkTracerProvider.builder().addSpanProcessor(SimpleSpanProcessor.create(exporter)).build()
        val sdk = OpenTelemetrySdk.builder().setTracerProvider(provider).build()

        testApplication {
            application {
                installServerTracing(sdk)
                routing { get("/probe") { call.respondText("ok") } }
            }
            client.get("/probe") { header(HttpHeaders.Authorization, "Bearer trace-secret") }
        }
        sdk.close()

        assertEquals(1, exporter.spans.size)
        val keys = exporter.spans.single().attributes.asMap().keys.map { it.key }
        val headerKeys = keys.filter { it.startsWith("http.request.header.") || it.startsWith("http.response.header.") }
        assertEquals(emptyList(), headerKeys)
    }
}

private class CollectingSpanExporter : SpanExporter {
    val spans = mutableListOf<SpanData>()

    override fun export(spans: MutableCollection<SpanData>): CompletableResultCode {
        this.spans += spans
        return CompletableResultCode.ofSuccess()
    }

    override fun flush(): CompletableResultCode = CompletableResultCode.ofSuccess()

    override fun shutdown(): CompletableResultCode = CompletableResultCode.ofSuccess()
}

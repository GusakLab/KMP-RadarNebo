@file:OptIn(ExperimentalWasmJsInterop::class)

package com.gusak.lab.radarnebo

internal class WebPlatform : Platform {
    override val name: String = "Web: ${userAgent()}"
}

private fun userAgent(): String = js("navigator.userAgent")

internal actual fun getPlatform(): Platform = WebPlatform()

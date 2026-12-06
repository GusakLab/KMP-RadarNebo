package com.gusak.lab.radarnebo.web

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.gusak.lab.radarnebo.App
import com.gusak.lab.radarnebo.di.initKoin
import com.gusak.lab.radarnebo.di.webModule

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin(webModule())
    ComposeViewport("root") {
        App()
    }
}

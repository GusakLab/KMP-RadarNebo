package com.gusak.lab.radarnebo.di

import com.gusak.lab.radarnebo.LocalStorage
import com.gusak.lab.radarnebo.data.KeyValueStorage
import com.gusak.lab.radarnebo.data.ServerDefaults
import com.gusak.lab.radarnebo.ui.map.MapTiles
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.module

/** Web storage: the browser's localStorage; the deployed server by default. */
fun webModule(): Module = module {
    single<KeyValueStorage> { LocalStorage() }
    single { ServerDefaults() }
    single { MapTiles(HttpClient()) }
}

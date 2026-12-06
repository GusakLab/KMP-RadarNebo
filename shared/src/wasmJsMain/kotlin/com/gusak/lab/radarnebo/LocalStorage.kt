@file:OptIn(ExperimentalWasmJsInterop::class)

package com.gusak.lab.radarnebo

import com.gusak.lab.radarnebo.data.KeyValueStorage

/** Browser storage: the page origin's `localStorage`. Settings stay per browser and per site. */
internal class LocalStorage : KeyValueStorage {
    override fun getString(key: String): String? = localStorageGet(key)

    override fun putString(key: String, value: String?) {
        if (value == null) localStorageRemove(key) else localStorageSet(key, value)
    }
}

private fun localStorageGet(key: String): String? = js("window.localStorage.getItem(key)")

private fun localStorageSet(key: String, value: String) {
    js("window.localStorage.setItem(key, value)")
}

private fun localStorageRemove(key: String) {
    js("window.localStorage.removeItem(key)")
}

package com.localization.sdk.loccommon.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

public class CommonFlow<T>(private val origin: Flow<T>) : Flow<T> by origin {
    public fun observe(block: (T) -> Unit): AutoCloseable {
        val job = Job()

        onEach {
            block(it)
        }.launchIn(CoroutineScope(Dispatchers.Main + job))

        return object : AutoCloseable {
            override fun close() {
                job.cancel()
            }
        }
    }
}

internal fun <T> Flow<T>.asCommonFlow(): CommonFlow<T> = CommonFlow(this)

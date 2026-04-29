package my.id.tasius.tsmod.core.dispatcher

import kotlinx.coroutines.CoroutineDispatcher

interface DispatcherProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val network: CoroutineDispatcher
    val decode: CoroutineDispatcher
    fun requireMainThread(reason: String = "Minecraft client state access")
}

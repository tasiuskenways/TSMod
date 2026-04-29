package my.id.tasius.tsmod.core.dispatcher

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import net.minecraft.client.MinecraftClient
import kotlin.coroutines.CoroutineContext

class MinecraftDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher = MinecraftClientDispatcher()
    override val io: CoroutineDispatcher = Dispatchers.IO
    override val network: CoroutineDispatcher = Dispatchers.IO
    override val decode: CoroutineDispatcher = Dispatchers.Default

    override fun requireMainThread(reason: String) {
        check(MinecraftClient.getInstance().isOnThread) { "$reason must run on the Minecraft client thread" }
    }
}

private class MinecraftClientDispatcher : CoroutineDispatcher() {
    override fun isDispatchNeeded(context: CoroutineContext): Boolean {
        return !MinecraftClient.getInstance().isOnThread
    }

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        MinecraftClient.getInstance().execute(block)
    }
}

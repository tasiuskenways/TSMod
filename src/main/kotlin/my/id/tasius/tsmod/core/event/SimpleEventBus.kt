package my.id.tasius.tsmod.core.event

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.reflect.KClass

class SimpleEventBus : EventBus {
    private val handlers = ConcurrentHashMap<KClass<out GameEvent>, CopyOnWriteArrayList<(GameEvent) -> Unit>>()

    override fun publish(event: GameEvent) {
        handlers[event::class]?.forEach { it(event) }
    }

    override fun <T : GameEvent> subscribe(type: KClass<T>, handler: (T) -> Unit) {
        val entries = handlers.getOrPut(type) { CopyOnWriteArrayList() }
        entries += { event ->
            @Suppress("UNCHECKED_CAST")
            handler(event as T)
        }
    }
}

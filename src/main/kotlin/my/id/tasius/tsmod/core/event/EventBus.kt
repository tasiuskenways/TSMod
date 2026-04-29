package my.id.tasius.tsmod.core.event

import kotlin.reflect.KClass

interface EventBus {
    fun publish(event: GameEvent)
    fun <T : GameEvent> subscribe(type: KClass<T>, handler: (T) -> Unit)
}

inline fun <reified T : GameEvent> EventBus.subscribe(noinline handler: (T) -> Unit) {
    subscribe(T::class, handler)
}

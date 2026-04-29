package my.id.tasius.tsmod.core.model

data class SimpleResourcePool(
    override val type: ResourceType,
    override var current: Float,
    override val max: Float
) : ResourcePool {
    override fun modify(amount: Float, reason: ResourceReason): Boolean {
        val clamped = (current + amount).coerceIn(0f, max)
        if (clamped == current) {
            return false
        }
        current = clamped
        return true
    }
}

package my.id.tasius.tsmod.core.model

interface ResourcePool {
    val type: ResourceType
    var current: Float
    val max: Float

    fun modify(amount: Float, reason: ResourceReason): Boolean
}

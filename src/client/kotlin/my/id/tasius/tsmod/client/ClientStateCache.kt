package my.id.tasius.tsmod.client

import my.id.tasius.tsmod.feature.hud.ClientPlayerState
import my.id.tasius.tsmod.feature.hud.PlayerDisplayInfo
import my.id.tasius.tsmod.network.packet.SelectionOption
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object ClientStateCache {
    @Volatile
    var playerState: ClientPlayerState = ClientPlayerState.EMPTY

    @Volatile
    var selectionState: SelectionState? = null

    val displayInfo: MutableMap<UUID, PlayerDisplayInfo> = ConcurrentHashMap()
}

data class SelectionState(
    val classes: List<SelectionOption>,
    val races: List<SelectionOption>
)

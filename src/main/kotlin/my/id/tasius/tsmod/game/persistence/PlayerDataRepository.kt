package my.id.tasius.tsmod.game.persistence

import my.id.tasius.tsmod.core.model.PlayerContext
import java.util.*

interface PlayerDataRepository {
    fun load(uuid: UUID): PlayerContext
    fun save(context: PlayerContext)
}

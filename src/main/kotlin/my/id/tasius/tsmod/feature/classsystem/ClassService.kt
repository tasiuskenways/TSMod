package my.id.tasius.tsmod.feature.classsystem

import my.id.tasius.tsmod.config.ClassConfig
import my.id.tasius.tsmod.core.model.PlayerClass
import my.id.tasius.tsmod.core.model.PlayerContext

interface ClassService {
    fun assign(context: PlayerContext, classId: String)
    fun getAll(): List<PlayerClass>
    fun getById(classId: String): PlayerClass?
    fun updateConfig(classes: List<ClassConfig>)
}

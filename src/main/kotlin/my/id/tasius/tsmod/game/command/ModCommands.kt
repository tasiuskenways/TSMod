package my.id.tasius.tsmod.game.command

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.StringArgumentType
import my.id.tasius.tsmod.feature.classsystem.ClassService
import my.id.tasius.tsmod.game.lifecycle.PlayerLifecycleManager
import net.minecraft.command.argument.EntityArgumentType
import net.minecraft.server.command.CommandManager.argument
import net.minecraft.server.command.CommandManager.literal
import net.minecraft.server.command.ServerCommandSource
import net.minecraft.text.Text

object ModCommands {
    fun register(
        dispatcher: CommandDispatcher<ServerCommandSource>,
        classService: ClassService,
        lifecycleManager: PlayerLifecycleManager
    ) {
        dispatcher.register(
            literal("class")
                .requires { it.hasPermissionLevel(2) }
                .then(
                    literal("set")
                        .then(argument("player", EntityArgumentType.player())
                            .then(argument("class", StringArgumentType.word())
                                .executes { context ->
                                    val player = EntityArgumentType.getPlayer(context, "player")
                                    val classId = StringArgumentType.getString(context, "class")
                                    val playerContext = lifecycleManager.getContext(player)
                                        ?: error("Missing player context for ${player.nameForScoreboard}")
                                    classService.assign(playerContext, classId)
                                    lifecycleManager.sync(player)
                                    lifecycleManager.syncDisplayInfo(player)
                                    context.source.sendFeedback(
                                        { Text.literal("Set ${player.nameForScoreboard} class to $classId") },
                                        true
                                    )
                                    1
                                }))
                )
        )
    }
}

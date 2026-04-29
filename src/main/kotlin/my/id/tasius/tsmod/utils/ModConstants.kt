package my.id.tasius.tsmod.utils

import net.minecraft.util.Identifier

const val MOD_ID = "TSMod"

fun modId(path: String): Identifier = Identifier.of(MOD_ID, path)

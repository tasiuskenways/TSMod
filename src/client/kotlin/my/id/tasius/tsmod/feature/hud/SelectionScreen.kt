package my.id.tasius.tsmod.feature.hud

import my.id.tasius.tsmod.network.packet.SelectionOption
import my.id.tasius.tsmod.network.packet.SubmitSelectionPacket
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.gui.widget.ButtonWidget
import net.minecraft.text.Text

class SelectionScreen(
    private val classes: List<SelectionOption>,
    private val races: List<SelectionOption>
) : Screen(Text.literal("Choose Your RPG Profile")) {
    private var selectedClassId: String? = null
    private var selectedRaceId: String? = null
    private var submitted = false
    private lateinit var confirmButton: ButtonWidget

    override fun init() {
        clearChildren()
        val leftX = width / 2 - 155
        val rightX = width / 2 + 5
        val topY = height / 2 - 80

        classes.forEachIndexed { index, option ->
            addDrawableChild(
                ButtonWidget.builder(Text.literal(option.displayName)) {
                    selectedClassId = option.id
                    updateConfirm()
                }.dimensions(leftX, topY + index * 24, 150, 20).build()
            )
        }

        races.forEachIndexed { index, option ->
            addDrawableChild(
                ButtonWidget.builder(Text.literal(option.displayName)) {
                    selectedRaceId = option.id
                    updateConfirm()
                }.dimensions(rightX, topY + index * 24, 150, 20).build()
            )
        }

        confirmButton = addDrawableChild(
            ButtonWidget.builder(Text.literal("Confirm")) {
                val classId = selectedClassId ?: return@builder
                val raceId = selectedRaceId ?: return@builder
                submitted = true
                ClientPlayNetworking.send(SubmitSelectionPacket(classId, raceId))
                updateConfirm()
            }.dimensions(width / 2 - 60, topY + 100, 120, 20).build()
        )
        updateConfirm()
    }

    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        renderBackground(context, mouseX, mouseY, delta)
        context.fill(width / 2 - 175, height / 2 - 105, width / 2 + 175, height / 2 + 135, 0xCC101010.toInt())
        context.drawBorder(width / 2 - 175, height / 2 - 105, 350, 240, 0xFFFFFFFF.toInt())
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 92, 0xFFFFFF)
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Choose a class"), width / 2 - 80, height / 2 - 66, 0xFFAAAAAA.toInt())
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Choose a race"), width / 2 + 80, height / 2 - 66, 0xFFAAAAAA.toInt())
        context.drawCenteredTextWithShadow(
            textRenderer,
            Text.literal(statusText()),
            width / 2,
            height / 2 + 74,
            0xFFE0E0E0.toInt()
        )
        super.render(context, mouseX, mouseY, delta)
    }

    override fun shouldCloseOnEsc(): Boolean = false

    override fun close() {
        if (!submitted) {
            return
        }
        super.close()
    }

    fun closeAfterSelection() {
        super.close()
    }

    private fun updateConfirm() {
        if (::confirmButton.isInitialized) {
            confirmButton.active = !submitted && selectedClassId != null && selectedRaceId != null
        }
    }

    private fun statusText(): String {
        if (submitted) {
            return "Waiting for server confirmation..."
        }
        return buildString {
            append("Class: ")
            append(selectedClassId ?: "none")
            append("   Race: ")
            append(selectedRaceId ?: "none")
        }
    }
}

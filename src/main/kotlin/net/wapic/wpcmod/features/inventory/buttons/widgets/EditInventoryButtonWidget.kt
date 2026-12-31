package net.wapic.wpcmod.features.inventory.buttons.widgets

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.wapic.wpcmod.util.MC

class EditInventoryButtonWidget : AbstractWidget {

	private val buttonHighlightedIdentifier = Identifier.withDefaultNamespace("widget/button_highlighted")
	private val buttonIdentifier = Identifier.withDefaultNamespace("widget/button")
	private var button: InventoryButtonWidget? = null
	private val commandEditBox = EditBox(MC.font, 100, -80, Component.nullToEmpty(""))
	private val iconEditBox = EditBox(MC.font, 100, -80, Component.nullToEmpty(""))

	constructor(button: InventoryButtonWidget) : super(
		button.x, button.y,
		100, -80,
		Component.literal("Button Editor"),
	) {
		this.button = button
		this.setPosition(button.x, button.y)
		this.commandEditBox.value = button.message.string
		this.iconEditBox.value = button.item.toString()
	}

	override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
		button?.let { this.setPosition(it.x, it.y) }
		graphics.fill(x, y, x + this.width, y + this.height, ARGB.white(100))
		commandEditBox.extractRenderState(graphics, mouseX, mouseY, a)
		iconEditBox.extractRenderState(graphics, mouseX, mouseY, a)
	}

	override fun updateWidgetNarration(output: NarrationElementOutput) {
		output.add(NarratedElementType.TITLE, this.createNarrationMessage())
	}

	override fun setPosition(x: Int, y: Int) {
		iconEditBox.setPosition(x, y + 16)
		commandEditBox.setPosition(x, y)
		super.setPosition(x, y)
	}

}
package net.wapic.wpcmod.features.inventory.buttons.widgets

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.minecraft.world.item.Items
import net.wapic.wpcmod.util.MC
import kotlin.jvm.optionals.getOrNull

class EditInventoryButtonWidget : AbstractWidget {

	private val buttonHighlightedIdentifier = Identifier.withDefaultNamespace("widget/button_highlighted")
	private val buttonIdentifier = Identifier.withDefaultNamespace("widget/button")
	private var button: InventoryButtonWidget? = null
	private val commandEditBox = EditBox(MC.font, 80, 14, Component.nullToEmpty(""))
	private val iconEditBox = EditBox(MC.font, 80, 14, Component.nullToEmpty(""))
	private val deleteButton = Button.builder(Component.nullToEmpty("X")) { button: Button -> this.button?.delete() }.size(12, 28)
		.tooltip(Tooltip.create(Component.literal("Delete Inventory Button"))).build()

	constructor(button: InventoryButtonWidget) : super(
		button.x, button.y,
		98, -34,
		Component.literal("Button Editor"),
	) {
		this.button = button
		this.setPosition(button.x, button.y)

		this.commandEditBox.value = button.message.string
		this.commandEditBox.setResponder { button.message = Component.literal(it) }

		this.iconEditBox.value = button.item.toString()
		this.iconEditBox.setResponder {
			button.item = BuiltInRegistries.ITEM.get(Identifier.parse(it)).getOrNull()?.value() ?: Items.PAINTING
		}
	}

	fun children(): List<AbstractWidget> {
		return listOf(commandEditBox, iconEditBox, deleteButton)
	}

	override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
		button?.let { this.setPosition(it.x, it.y) }
		graphics.fill(x, y, x + this.width, y + this.height, ARGB.white(100))
	}

	override fun updateWidgetNarration(output: NarrationElementOutput) {
		output.add(NarratedElementType.TITLE, this.createNarrationMessage())
	}

	override fun setPosition(x: Int, y: Int) {
		iconEditBox.setPosition(x + 2, y - 16)
		commandEditBox.setPosition(x + 2, y - 32)
		deleteButton.setPosition(x + 84, y - 31)
		super.setPosition(x, y)
	}

}
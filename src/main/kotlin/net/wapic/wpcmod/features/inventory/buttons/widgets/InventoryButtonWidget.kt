package net.wapic.wpcmod.features.inventory.buttons.widgets

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.navigation.ScreenPosition
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.wapic.wpcmod.features.inventory.buttons.InventoryButtonsEditor
import net.wapic.wpcmod.features.inventory.buttons.InventoryButtonsManager
import net.wapic.wpcmod.mixin.accessors.AbstractContainerScreenAccessor
import net.wapic.wpcmod.util.MC
import net.wapic.wpcmod.util.Utils
import kotlin.jvm.optionals.getOrNull

class InventoryButtonWidget : Button {

	private val buttonHighlightedIdentifier = Identifier.withDefaultNamespace("widget/button_highlighted")
	private val buttonIdentifier = Identifier.withDefaultNamespace("widget/button")
	var item: Item
	var relativeX = 0
	var relativeY = 0
	var isEditing = false

	constructor(command: String, icon: Identifier, x: Int, y: Int) : super(
		x, y,
		18, 18,
		Component.literal(command),
		OnPress { },
		DEFAULT_NARRATION
	) {
		this.item = BuiltInRegistries.ITEM.get(icon).getOrNull()?.value() ?: Items.PAINTING
		this.setTooltip(Tooltip.create(this.message))
	}

	override fun extractContents(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
		this.isHovered = this.isMouseOver(mouseX.toDouble(), mouseY.toDouble())
		val pos = this.getRenderPosition()

		graphics.blitSprite(
			RenderPipelines.GUI_TEXTURED,
			if (this.isHoveredOrFocused) buttonHighlightedIdentifier else buttonIdentifier,
			pos.x, pos.y, this.width, this.height,
			ARGB.white(this.alpha)
		)
		graphics.item(this.item.defaultInstance, pos.x, pos.y)

	}

	fun delete() {
		InventoryButtonsManager.buttons.remove(this)
		(MC.screen as? InventoryButtonsEditor)?.refreshWidgets()
	}

	override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean {
		val screen = MC.screen ?: return false
		if (screen is InventoryButtonsEditor) {
			val newX = (event.x - dx).toInt()
			val newY = (event.y - dy).toInt()
			val bounds = ScreenRectangle(screen.leftPos - 17, screen.topPos - 17, screen.imageWidth + 17, screen.imageHeight + 17)
			if (bounds.containsPoint(newX, newY)) {
				return false
			}
			this.x = newX
			this.y = newY
			return true
		}
		return false
	}

	override fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
		val rect = ScreenRectangle(this.getRenderPosition(), this.width, this.height)
		return isActive && rect.containsPoint(mouseX.toInt(), mouseY.toInt())
	}

	private fun getRenderPosition(): ScreenPosition {
		(MC.screen as? AbstractContainerScreenAccessor)?.let {
			val wDiff = if (relativeX >= 176) it.wpcmod_getWidth() - this.relativeX else 0
			val hDiff = if (relativeY >= 166) it.wpcmod_getHeight() - this.relativeY else 0
			return ScreenPosition(it.wpcmod_getLeftPos() + this.relativeX + wDiff, it.wpcmod_getTopPos() + this.relativeY + hDiff)
		}
		return ScreenPosition(this.x, this.y)
	}

	override fun mouseReleased(event: MouseButtonEvent): Boolean {
		if (MC.screen !is InventoryButtonsEditor) {
			Utils.runCommand(this.message.string.removePrefix("/")) // onPress is final and this is a lazy workaround
		}
		return super.mouseReleased(event)
	}
}
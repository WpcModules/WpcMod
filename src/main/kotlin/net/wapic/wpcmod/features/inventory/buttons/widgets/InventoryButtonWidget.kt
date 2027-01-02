package net.wapic.wpcmod.features.inventory.buttons.widgets

import com.google.gson.annotations.Expose
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.minecraft.world.item.Items
import net.wapic.wpcmod.features.inventory.buttons.InventoryButtonsEditor
import net.wapic.wpcmod.features.inventory.buttons.InventoryButtonsManager
import net.wapic.wpcmod.util.MC
import net.wapic.wpcmod.util.Utils
import kotlin.jvm.optionals.getOrNull

class InventoryButtonWidget : Button {

	companion object {

		const val REFERENCE_IMAGE_WIDTH = 176
		const val REFERENCE_IMAGE_HEIGHT = 166
	}

	private val buttonHighlightedIdentifier = Identifier.withDefaultNamespace("widget/button_highlighted")
	private val buttonIdentifier = Identifier.withDefaultNamespace("widget/button")

	@Expose
	var command: String = ""

	@Expose
	var icon: String = ""

	@Expose
	var relativeX = 0

	@Expose
	var relativeY = 0

	var item = Items.PAINTING

	private var grabOffsetX = 0
	private var grabOffsetY = 0

	private val editBoxWidget by lazy { EditInventoryButtonWidget(this) }

	constructor(command: String, icon: String, x: Int, y: Int) : super(
		x, y,
		16, 16,
		Component.literal(command),
		OnPress { },
		DEFAULT_NARRATION
	) {
		tryUpdateItem(icon)
		this.command = command
		this.setTooltip(Tooltip.create(Component.literal(command)))
	}

	override fun extractContents(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
		this.isHovered = this.isMouseOver(mouseX.toDouble(), mouseY.toDouble())

		graphics.blitSprite(
			RenderPipelines.GUI_TEXTURED,
			if (this.isHoveredOrFocused) buttonHighlightedIdentifier else buttonIdentifier,
			this.x, this.y, this.width, this.height,
			ARGB.white(this.alpha)
		)

		graphics.item(item.defaultInstance, this.x, this.y)
	}

	fun captureRelativePosition(imageOriginX: Int, imageOriginY: Int) {
		this.relativeX = this.x - imageOriginX
		this.relativeY = this.y - imageOriginY
	}

	fun setPositionForImage(imageOriginX: Int, imageOriginY: Int, imageWidth: Int, imageHeight: Int) {
		val isRightAnchored = this.relativeX * 2 + this.width >= REFERENCE_IMAGE_WIDTH
		val isBottomAnchored = this.relativeY * 2 + this.height >= REFERENCE_IMAGE_HEIGHT
		val widthOffset = if (isRightAnchored) imageWidth - REFERENCE_IMAGE_WIDTH else 0
		val heightOffset = if (isBottomAnchored) imageHeight - REFERENCE_IMAGE_HEIGHT else 0

		this.setPosition(imageOriginX + this.relativeX + widthOffset, imageOriginY + this.relativeY + heightOffset)
	}

	fun tryUpdateItem(icon: String) {
		this.icon = icon
		item = runCatching { BuiltInRegistries.ITEM.get(Identifier.parse(this.icon)).getOrNull()?.value() }.getOrNull() ?: Items.PAINTING
	}

	fun delete() {
		InventoryButtonsManager.deleteButton(this)
	}

	fun getEditWidget(): EditInventoryButtonWidget {
		return editBoxWidget
	}

	override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean {
		val screen = MC.screen ?: return false
		if (screen is InventoryButtonsEditor) {
			val newX = (event.x - grabOffsetX).toInt()
			val newY = (event.y - grabOffsetY).toInt()
			val bounds = ScreenRectangle(screen.leftPos - 17, screen.topPos - 17, screen.imageWidth + 17, screen.imageHeight + 17)
			if (bounds.containsPoint(newX, newY)) {
				return false
			}
			this.x = newX
			this.y = newY
			this.captureRelativePosition(screen.leftPos, screen.topPos)
			return true
		}
		return false
	}

	override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
		grabOffsetX = (event.x - this.x).toInt()
		grabOffsetY = (event.y - this.y).toInt()
		return super.mouseClicked(event, doubleClick)
	}

	override fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
		val rect = ScreenRectangle(this.x, this.y, this.width, this.height)
		return isActive && rect.containsPoint(mouseX.toInt(), mouseY.toInt())
	}

	override fun mouseReleased(event: MouseButtonEvent): Boolean {
		if (MC.screen !is InventoryButtonsEditor) {
			Utils.runCommand(this.command.removePrefix("/")) // onPress is final and this is a lazy workaround
		}
		return super.mouseReleased(event)
	}
}
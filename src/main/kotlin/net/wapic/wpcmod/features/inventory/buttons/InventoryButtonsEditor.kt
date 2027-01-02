package net.wapic.wpcmod.features.inventory.buttons

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.wapic.wpcmod.features.inventory.buttons.widgets.InventoryButtonWidget
import java.util.*

class InventoryButtonsEditor : Screen(Component.literal("Inventory Buttons Editor")) {

	val imageWidth = InventoryButtonWidget.REFERENCE_IMAGE_WIDTH
	val imageHeight = InventoryButtonWidget.REFERENCE_IMAGE_HEIGHT
	var leftPos = 0
	var topPos = 0

	override fun init() {
		leftPos = (width - imageWidth) / 2
		topPos = (height - imageHeight) / 2

		InventoryButtonsManager.inventoryButtons.forEach {
			it.setPositionForImage(leftPos, topPos, imageWidth, imageHeight)
			it.getEditWidget().visible = false
			this.addRenderableWidget(it)
		}
	}

	override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
		val child: Optional<GuiEventListener> = this.getChildAt(event.x(), event.y())
		when (event.button()) {
			InputConstants.MOUSE_BUTTON_LEFT -> {
				if (child.isPresent) {
					if (child.get() !is InventoryButtonWidget) return super.mouseClicked(event, doubleClick)
					this.focused = child.get()
					this.isDragging = true
					return super.mouseClicked(event, doubleClick)
				} else {
					val button = InventoryButtonWidget("", "", event.x.toInt(), event.y.toInt())
					button.captureRelativePosition(leftPos, topPos)
					InventoryButtonsManager.inventoryButtons.add(button)
					this.rebuildWidgets()
				}
				return true
			}

			InputConstants.MOUSE_BUTTON_RIGHT -> {
				if (child.isPresent) {
					if (child.get() !is InventoryButtonWidget) return super.mouseClicked(event, doubleClick)
					val button = child.get() as? InventoryButtonWidget ?: return false
					if (!button.getEditWidget().visible) {
						button.getEditWidget().visible = true
						this.addRenderableWidget(button.getEditWidget())
						button.getEditWidget().children().forEach(::addRenderableWidget)
					} else {
						button.getEditWidget().visible = false
						button.getEditWidget().children().forEach(::removeWidget)
						this.removeWidget(button.getEditWidget())
					}
					return true
				}
				return false
			}
		}
		return false
	}

	override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
		super.extractBackground(graphics, mouseX, mouseY, a)
		graphics.blit(
			RenderPipelines.GUI_TEXTURED,
			AbstractContainerScreen.INVENTORY_LOCATION,
			this.leftPos, this.topPos,
			0.0f, 0.0f,
			this.imageWidth, this.imageHeight,
			256, 256
		)
	}

	fun refreshWidgets() = this.rebuildWidgets()

	override fun onClose() {
		InventoryButtonsManager.saveButtons()
		super.onClose()
	}
}

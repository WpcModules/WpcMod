package net.wapic.wpcmod.features.inventory.buttons

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.wapic.wpcmod.features.inventory.buttons.widgets.InventoryButtonWidget
import net.wapic.wpcmod.util.RunOnStartup

object InventoryButtonsManager {

	var buttons = mutableListOf<InventoryButtonWidget>()
		private set

	@RunOnStartup
	fun init() {
		ScreenEvents.AFTER_INIT.register { minecraft, screen, i, i1 ->
			if (screen is InventoryScreen || screen is AbstractContainerScreen<*>) {
				Screens.getWidgets(screen).addAll(buttons)
			}
		}
	}

	fun saveButtons() {

	}

	fun loadButtons() {

	}
}
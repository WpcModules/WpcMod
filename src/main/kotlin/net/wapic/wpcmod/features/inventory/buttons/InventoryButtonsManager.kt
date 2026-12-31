package net.wapic.wpcmod.features.inventory.buttons

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.resources.Identifier
import net.wapic.wpcmod.features.inventory.buttons.widgets.InventoryButtonWidget
import net.wapic.wpcmod.util.RunOnStartup

object InventoryButtonsManager {

	var buttons = mutableListOf<InventoryButtonWidget>()
		private set

	@RunOnStartup
	fun init() {
		buttons.add(InventoryButtonWidget("wardrobe", Identifier.parse("minecraft:armor_stand"), 24, 24))
		buttons.add(InventoryButtonWidget("pets", Identifier.parse("minecraft:bone"), 48, 48))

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
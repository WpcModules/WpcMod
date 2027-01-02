package net.wapic.wpcmod.features.inventory.buttons

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.wapic.wpcmod.WpcMod
import net.wapic.wpcmod.features.inventory.buttons.widgets.InventoryButtonWidget
import net.wapic.wpcmod.mixin.accessors.AbstractContainerScreenAccessor
import net.wapic.wpcmod.util.FileManager
import net.wapic.wpcmod.util.MC
import net.wapic.wpcmod.util.RunOnStartup
import java.io.File

object InventoryButtonsManager {

	private val file = File(WpcMod.configDir, "inventory-buttons.json")
	private val backupFile = File(file.parentFile, "${file.name}.bak")
	private val gson: Gson = GsonBuilder().excludeFieldsWithoutExposeAnnotation().setPrettyPrinting().create()
	val inventoryButtons = mutableListOf<InventoryButtonWidget>()

	@RunOnStartup
	fun init() {
		ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
			if (screen is AbstractContainerScreen<*>) {
				val accessor = screen as AbstractContainerScreenAccessor
				inventoryButtons.forEach {
					it.setPositionForImage(
						accessor.wpcmod_getLeftPos(),
						accessor.wpcmod_getTopPos(),
						accessor.wpcmod_getWidth(),
						accessor.wpcmod_getHeight()
					)
				}
				Screens.getWidgets(screen).addAll(inventoryButtons)
			}
		}
		loadButtons()

		ClientLifecycleEvents.CLIENT_STOPPING.register {
			saveButtons()
		}
	}

	fun openEditor() {
		MC.screen = InventoryButtonsEditor()
	}

	fun deleteButton(button: InventoryButtonWidget) {
		inventoryButtons.remove(button)
		(MC.screen as? InventoryButtonsEditor)?.refreshWidgets()
	}

	fun saveButtons() {
		val json = gson.toJson(inventoryButtons)
		FileManager.saveFile(json, file, backupFile)
	}

	fun loadButtons() {
		val loadedButtons =
			FileManager.loadFile<Array<InventoryButtonWidget>>(file, backupFile)?.toList() ?: return WpcMod.LOGGER.error("Failed to load inventory buttons")
		loadedButtons.forEach { loadedButton ->
			val button = InventoryButtonWidget(loadedButton.command, loadedButton.icon, loadedButton.relativeX, loadedButton.relativeY)
			button.relativeX = loadedButton.relativeX
			button.relativeY = loadedButton.relativeY
			inventoryButtons.add(button)
		}
	}
}
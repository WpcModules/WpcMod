package net.wapic.wpcmod.commands

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.wapic.wpcmod.features.inventory.buttons.InventoryButtonsManager

object ButtonsCommand : Command("buttons") {

	override fun executes(context: CommandContext<FabricClientCommandSource>): Int {
		InventoryButtonsManager.openEditor()
		return super.executes(context)
	}

	override fun getCommand(): LiteralArgumentBuilder<FabricClientCommandSource> {
		return this.command
	}
}
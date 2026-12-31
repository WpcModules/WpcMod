package net.wapic.wpcmod.mixin.accessors;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {

	@Accessor("leftPos")
	int wpcmod_getLeftPos();

	@Accessor("topPos")
	int wpcmod_getTopPos();

	@Accessor("imageWidth")
	int wpcmod_getWidth();

	@Accessor("imageHeight")
	int wpcmod_getHeight();
}

package com.mrcrayfish.furniture.refurbished.client.registration;

import com.mrcrayfish.furniture.refurbished.client.gui.overlay.IHudOverlay;
import net.minecraft.resources.ResourceLocation;

@FunctionalInterface
public interface HudOverlayRegister {
   void apply(ResourceLocation var1, IHudOverlay var2);
}

package com.railwayteam.railways.mixin.client;

import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.multiplayer.WarningScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = WarningScreen.class, remap = false)
public interface AccessorWarningScreen {
   @Accessor(value = "message", remap = false)
   MultiLineLabel getMessageText();

   @Accessor(value = "message", remap = false)
   void setMessageText(MultiLineLabel var1);
}

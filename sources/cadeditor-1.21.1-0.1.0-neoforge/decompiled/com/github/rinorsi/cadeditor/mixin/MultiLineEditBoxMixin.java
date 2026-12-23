package com.github.rinorsi.cadeditor.mixin;

import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultiLineEditBox.class)
public interface MultiLineEditBoxMixin {
   @Accessor("textField")
   @Mutable
   MultilineTextField getTextField();

   @Invoker("seekCursorScreen")
   void invokeSeekCursorScreen(double var1, double var3);
}

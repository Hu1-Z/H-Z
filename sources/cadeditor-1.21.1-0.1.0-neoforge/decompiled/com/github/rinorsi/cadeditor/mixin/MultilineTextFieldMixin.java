package com.github.rinorsi.cadeditor.mixin;

import net.minecraft.client.gui.components.MultilineTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultilineTextField.class)
public interface MultilineTextFieldMixin {
   @Accessor("value")
   void setRawValue(String var1);

   @Accessor("selectCursor")
   int getSelectCursor();

   @Accessor("width")
   void setWidth(int var1);

   @Invoker("reflowDisplayLines")
   void invokeReflowDisplayLines();
}

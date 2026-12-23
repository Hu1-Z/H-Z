package com.moulberry.axiom.mixin.render;

import net.minecraft.class_9799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(class_9799.class)
public class MixinByteBufferBuilder {
   @ModifyVariable(method = "method_60810", at = @At("HEAD"), index = 1, argsOnly = true)
   public int modifyCapacity(int value) {
      return value + 256;
   }
}

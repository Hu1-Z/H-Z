package com.moulberry.axiom.mixin.special_place;

import net.minecraft.class_1937;
import net.minecraft.class_5808;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_5808.class)
public class MixinSmallDripleafBlock {
   @Redirect(method = "method_9567", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1937;method_8608()Z"))
   public boolean setPlacedByIsClientSide(class_1937 instance) {
      return false;
   }
}

package com.moulberry.axiom.mixin.special_place;

import net.minecraft.class_1937;
import net.minecraft.class_2244;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_2244.class)
public class MixinBedBlock {
   @Redirect(method = "method_9567", at = @At(value = "FIELD", target = "Lnet/minecraft/class_1937;field_9236:Z", opcode = 180))
   public boolean setPlacedByIsClientSide(class_1937 instance) {
      return false;
   }
}

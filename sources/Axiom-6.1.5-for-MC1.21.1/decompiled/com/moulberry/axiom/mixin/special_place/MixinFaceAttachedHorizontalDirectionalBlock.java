package com.moulberry.axiom.mixin.special_place;

import com.moulberry.axiom.capabilities.SpecialPlace;
import net.minecraft.class_2338;
import net.minecraft.class_2341;
import net.minecraft.class_2680;
import net.minecraft.class_4538;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_2341.class)
public class MixinFaceAttachedHorizontalDirectionalBlock {
   @Redirect(
      method = "method_9605",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_2680;method_26184(Lnet/minecraft/class_4538;Lnet/minecraft/class_2338;)Z")
   )
   public boolean getStateForPlacementCanSurvive(class_2680 instance, class_4538 levelReader, class_2338 blockPos) {
      boolean canSurvive = instance.method_26184(levelReader, blockPos);
      return !canSurvive && SpecialPlace.isForcePlacing(levelReader) ? true : canSurvive;
   }
}

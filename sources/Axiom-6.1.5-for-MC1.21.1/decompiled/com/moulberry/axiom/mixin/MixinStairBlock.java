package com.moulberry.axiom.mixin;

import com.moulberry.axiom.utils.BlockHelper;
import net.minecraft.class_2350;
import net.minecraft.class_2383;
import net.minecraft.class_2415;
import net.minecraft.class_2470;
import net.minecraft.class_2510;
import net.minecraft.class_2680;
import net.minecraft.class_2754;
import net.minecraft.class_2778;
import net.minecraft.class_2350.class_2351;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_2510.class)
public class MixinStairBlock {
   @Shadow
   @Final
   public static class_2754<class_2778> field_11565;

   @Inject(method = "method_9569", at = @At("HEAD"), cancellable = true)
   public void mirror(class_2680 blockState, class_2415 mirror, CallbackInfoReturnable<class_2680> cir) {
      class_2350 direction = (class_2350)blockState.method_11654(class_2383.field_11177);
      class_2778 stairsShape = (class_2778)blockState.method_11654(field_11565);
      switch (mirror) {
         case field_11300:
            if (direction.method_10166() == class_2351.field_11051) {
               blockState = BlockHelper.rotateY(blockState, class_2470.field_11464);
            }
            blockState = (class_2680)blockState.method_11657(field_11565, switch (stairsShape) {
               case field_12712 -> class_2778.field_12713;
               case field_12713 -> class_2778.field_12712;
               case field_12708 -> class_2778.field_12709;
               case field_12709 -> class_2778.field_12708;
               case field_12710 -> class_2778.field_12710;
               default -> throw new IncompatibleClassChangeError();
            });
            cir.setReturnValue(blockState);
            break;
         case field_11301:
            if (direction.method_10166() == class_2351.field_11048) {
               blockState = BlockHelper.rotateY(blockState, class_2470.field_11464);
            }
            blockState = (class_2680)blockState.method_11657(field_11565, switch (stairsShape) {
               case field_12712 -> class_2778.field_12713;
               case field_12713 -> class_2778.field_12712;
               case field_12708 -> class_2778.field_12709;
               case field_12709 -> class_2778.field_12708;
               case field_12710 -> class_2778.field_12710;
               default -> throw new IncompatibleClassChangeError();
            });
            cir.setReturnValue(blockState);
      }
   }
}

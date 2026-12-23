package dev.rilith.swinginglanterns.mixin.client.fwa;

import dev.rilith.swinginglanterns.client.compat.fwa.FancyWorldAnimationsCompat;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "fr.madu59.fwa.utils.SwingingBlockHelper", remap = false)
public class FwaSwingingBlockHelperMixin {
   @Inject(method = "isActiveHangingLantern", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
   private static void swinginglanterns$chainBelongsToOurLantern(BlockState state, CallbackInfoReturnable<Boolean> cir) {
      if (FancyWorldAnimationsCompat.isHandedOver(state)) {
         cir.setReturnValue(true);
      }
   }
}

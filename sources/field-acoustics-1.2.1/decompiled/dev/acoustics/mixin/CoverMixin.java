package dev.acoustics.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tacz.guns.config.util.AmmoBlockConfigRead;
import dev.acoustics.Flyby;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = AmmoBlockConfigRead.class, remap = false)
abstract class CoverMixin {
   @ModifyReturnValue(method = "canPassThrough", at = @At("RETURN"))
   private static boolean acoustics$pass(boolean var0, BlockState var1) {
      return var0 || Boolean.TRUE.equals(Flyby.TRACING.get()) && Flyby.openwork(var1);
   }
}

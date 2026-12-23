package bin.cnpcplus.mixin.containers;

import net.minecraft.world.entity.player.Player;
import noppes.npcs.containers.ContainerNpcInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ContainerNpcInterface.class, remap = false)
public class MixinContainerNpcInterfaceDistance {
   @Shadow(remap = false)
   private int posX;
   @Shadow(remap = false)
   private int posZ;

   @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$distanceTolerance(Player player, CallbackInfoReturnable<Boolean> cir) {
      if (player.isRemoved()) {
         cir.setReturnValue(false);
      } else {
         double dx = player.getX() - this.posX;
         double dz = player.getZ() - this.posZ;
         cir.setReturnValue(dx * dx + dz * dz <= 64.0);
      }
   }
}

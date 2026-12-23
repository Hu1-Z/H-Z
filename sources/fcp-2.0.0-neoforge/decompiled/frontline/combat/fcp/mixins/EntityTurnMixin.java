package frontline.combat.fcp.mixins;

import frontline.combat.fcp.client.HimarsTvClient;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityTurnMixin {
   @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
   private void fcp$steerTvMissile(double yRot, double xRot, CallbackInfo ci) {
      if (HimarsTvClient.consumeTurn((Entity)this, yRot, xRot)) {
         ci.cancel();
      }
   }
}

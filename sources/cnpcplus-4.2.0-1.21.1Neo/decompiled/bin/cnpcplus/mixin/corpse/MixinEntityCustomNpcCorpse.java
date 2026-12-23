package bin.cnpcplus.mixin.corpse;

import bin.cnpcplus.corpse.CorpseHitbox;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityCustomNpc.class, remap = false)
public class MixinEntityCustomNpcCorpse {
   @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
   private void cnpcplus$corpseNoHitbox(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
      if (CorpseHitbox.isRestingCorpse((EntityNPCInterface)this)) {
         EntityDimensions size = (EntityDimensions)cir.getReturnValue();
         if (size != null) {
            cir.setReturnValue(EntityDimensions.scalable(1.0E-5F, size.height()));
         }
      }
   }
}

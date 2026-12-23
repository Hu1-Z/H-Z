package bin.cnpcplus.mixin.corpse;

import bin.cnpcplus.corpse.CorpseHitbox;
import net.minecraft.world.entity.Entity;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Entity.class, remap = false)
public class MixinEntityCorpsePickable {
   @Inject(method = "isPickable", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$corpseNotPickable(CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof EntityNPCInterface npc) {
         if (CorpseHitbox.isRestingCorpse(npc)) {
            cir.setReturnValue(false);
         }
      }
   }
}

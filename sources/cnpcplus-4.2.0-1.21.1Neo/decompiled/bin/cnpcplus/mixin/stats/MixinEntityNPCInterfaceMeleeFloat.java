package bin.cnpcplus.mixin.stats;

import bin.cnpcplus.accessor.MeleeFloatAccess;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCInterfaceMeleeFloat {
   @ModifyVariable(method = "doHurtTarget", at = @At("STORE"), ordinal = 0, require = 1)
   private float cnpcplus$useMeleeStrengthFloat(float originalStrength) {
      EntityNPCInterface self = (EntityNPCInterface)this;
      return ((MeleeFloatAccess)self.stats.melee).cnpcplus$getStrength();
   }
}

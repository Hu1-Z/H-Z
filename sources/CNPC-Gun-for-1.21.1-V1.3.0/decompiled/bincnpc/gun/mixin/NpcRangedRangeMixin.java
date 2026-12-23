package bincnpc.gun.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.data.DataRanged;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DataRanged.class, remap = false)
public abstract class NpcRangedRangeMixin {
   @Shadow
   private int rangedRange;

   @Inject(method = "setRange", at = @At("HEAD"), cancellable = true)
   private void cnpcgun$set(int range, CallbackInfo ci) {
      this.rangedRange = Math.max(0, Math.min(2048, range));
      ci.cancel();
   }

   @Inject(method = "load", at = @At("TAIL"))
   private void cnpcgun$load(CompoundTag tag, CallbackInfo ci) {
      this.rangedRange = Math.max(0, Math.min(2048, this.rangedRange));
   }
}

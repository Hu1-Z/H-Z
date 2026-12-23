package top.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.data.DataStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.stats.DeathFxStore;
import top.cnpcplus.stats.HideDelayStore;

@Mixin(value = DataStats.class, remap = false)
public class MixinDataStatsExtras {
   @Inject(method = "save", at = @At("RETURN"), remap = false)
   private void cnpcplus$saveExtras(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      compound = (CompoundTag)cir.getReturnValue();
      int delay = HideDelayStore.get((DataStats)this);
      if (delay != 5) {
         compound.putInt("CNPCPlusHideDelay", delay);
      }

      DeathFxStore.write((DataStats)this, compound);
   }

   @Inject(method = "readToNBT", at = @At("RETURN"), remap = false)
   private void cnpcplus$readExtras(CompoundTag compound, CallbackInfo ci) {
      DataStats stats = (DataStats)this;
      HideDelayStore.read(stats, compound);
      DeathFxStore.read(stats, compound);
   }
}

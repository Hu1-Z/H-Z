package top.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.data.DataRanged;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.ranged.RangedBuffStore;
import top.cnpcplus.ranged.RangedFxStore;
import top.cnpcplus.ranged.RangedSpinStore;

@Mixin(value = DataRanged.class, remap = false)
public class MixinDataRangedExtras {
   @Inject(method = "load", at = @At("RETURN"), remap = false)
   private void cnpcplus$readExtras(CompoundTag compound, CallbackInfo ci) {
      DataRanged self = (DataRanged)this;
      RangedBuffStore.read(self, compound);
      RangedFxStore.read(self, compound);
      RangedSpinStore.read(self, compound);
   }

   @Inject(method = "save", at = @At("RETURN"), remap = false)
   private void cnpcplus$writeExtras(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      DataRanged self = (DataRanged)this;
      CompoundTag out = (CompoundTag)cir.getReturnValue();
      CompoundTag target = out == null ? compound : out;
      RangedBuffStore.write(self, target);
      RangedFxStore.write(self, target);
      RangedSpinStore.write(self, target);
   }
}

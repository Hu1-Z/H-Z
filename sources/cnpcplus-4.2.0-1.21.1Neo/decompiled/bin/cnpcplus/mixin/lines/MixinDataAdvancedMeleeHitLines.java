package bin.cnpcplus.mixin.lines;

import bin.cnpcplus.lines.MeleeHitLinesAccess;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.Lines;
import noppes.npcs.entity.data.DataAdvanced;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DataAdvanced.class, remap = false)
public class MixinDataAdvancedMeleeHitLines implements MeleeHitLinesAccess {
   @Unique
   private final Lines cnpcplus$meleeHitLines = new Lines();

   @Inject(method = "save", at = @At("RETURN"), require = 1)
   private void cnpcplus$saveMeleeHitLines(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      ((CompoundTag)cir.getReturnValue()).put("CNPCPlusMeleeHitLines", this.cnpcplus$meleeHitLines.save());
   }

   @Inject(method = "readToNBT", at = @At("TAIL"), require = 1)
   private void cnpcplus$readMeleeHitLines(CompoundTag compound, CallbackInfo ci) {
      this.cnpcplus$meleeHitLines
         .readNBT(compound.getCompound(compound.contains("CNPCPlusMeleeHitLines", 10) ? "CNPCPlusMeleeHitLines" : "CNPCPlusMeleeLines"));
   }

   @Override
   public Lines cnpcplus$getMeleeHitLines() {
      return this.cnpcplus$meleeHitLines;
   }
}

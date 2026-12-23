package com.railwayteam.railways.mixin;

import com.railwayteam.railways.base.datafixerapi.DataFixesInternals;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StructureTemplate.class)
public abstract class StructureMixin {
   @Inject(method = "save", at = @At("TAIL"), cancellable = true)
   private void addModDataVersions(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag out = (CompoundTag)cir.getReturnValue();
      DataFixesInternals.get().addModDataVersions(out);
      cir.setReturnValue(out);
   }
}

package com.railwayteam.railways.mixin;

import com.railwayteam.railways.base.datafixerapi.DataFixesInternals;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerEntityMixin {
   @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
   public void addModDataVersions(CompoundTag compound, CallbackInfo ci) {
      DataFixesInternals.get().addModDataVersions(compound);
   }
}

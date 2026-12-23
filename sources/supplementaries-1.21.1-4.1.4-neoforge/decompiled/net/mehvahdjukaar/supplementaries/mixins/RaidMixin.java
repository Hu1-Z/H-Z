package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.Map;
import java.util.Set;
import net.mehvahdjukaar.supplementaries.common.entities.NavalRaidSpawner;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Raid.class)
public abstract class RaidMixin {
   @Shadow
   @Final
   private ServerLevel level;
   @Shadow
   @Final
   private Map<Integer, Set<Raider>> groupRaiderMap;

   @Shadow
   public abstract int getGroupsSpawned();

   @Shadow
   public abstract BlockPos getCenter();

   @ModifyReturnValue(method = "findRandomSpawnPos", at = @At("RETURN"))
   private BlockPos supp$spawnOnWaterWhenNoLand(BlockPos original, int offsetMultiplier, int maxTry) {
      return original == null && offsetMultiplier >= 3 && maxTry > 1 ? NavalRaidSpawner.findWaterSpawnPosWhenNoLand(this.level, this.getCenter()) : original;
   }

   @Inject(method = "spawnGroup", at = @At("TAIL"))
   private void supp$spawnNavalDivision(BlockPos pos, CallbackInfo ci) {
      int wave = this.getGroupsSpawned();
      NavalRaidSpawner.spawnNavalDivision(this.level, (Raid)this, wave, pos, this.groupRaiderMap.get(wave));
   }
}

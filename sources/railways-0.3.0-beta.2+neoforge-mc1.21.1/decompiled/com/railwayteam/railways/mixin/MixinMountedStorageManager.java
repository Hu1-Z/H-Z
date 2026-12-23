package com.railwayteam.railways.mixin;

import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.mixin_interfaces.IFuelInventory;
import com.railwayteam.railways.util.AbstractionUtils;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorage;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import com.simibubi.create.content.contraptions.MountedStorageManager;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MountedStorageManager.class)
public abstract class MixinMountedStorageManager implements IFuelInventory {
   @Unique
   private MountedFluidStorageWrapper railways$fluidFuels;

   @Shadow
   private static <K, V> ImmutableMap<K, V> subMap(Map<K, V> map, Predicate<V> predicate) {
      throw new AssertionError();
   }

   @Inject(
      method = "initialize",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/api/contraption/storage/fluid/MountedFluidStorageWrapper;<init>(Lcom/google/common/collect/ImmutableMap;)V"
      ),
      remap = false
   )
   private void railways$initFluidFuels(CallbackInfo ci, @Local(ordinal = 1) ImmutableMap<BlockPos, MountedFluidStorage> fluids) {
      ImmutableMap<BlockPos, MountedFluidStorage> fuelMap = subMap(fluids, s -> AbstractionUtils.isInstanceOfFuelTankMountedStorageType(s.type));
      this.railways$fluidFuels = fuelMap.isEmpty() ? null : new MountedFluidStorageWrapper(fuelMap);
   }

   @Override
   public MountedFluidStorageWrapper railways$getFluidFuels() {
      return this.railways$fluidFuels;
   }
}

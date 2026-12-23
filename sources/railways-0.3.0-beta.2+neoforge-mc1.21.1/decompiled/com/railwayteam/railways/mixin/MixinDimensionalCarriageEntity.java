package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.mixin_interfaces.IShadowTrain;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Carriage.DimensionalCarriageEntity;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DimensionalCarriageEntity.class)
public class MixinDimensionalCarriageEntity {
   @WrapOperation(
      method = "updatePassengerLoadout",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/entity/CarriageContraptionEntity;isLocalCoordWithin(Lnet/minecraft/core/BlockPos;II)Z"
      )
   )
   private boolean discardForShadow(CarriageContraptionEntity instance, BlockPos localPos, int min, int max, Operation<Boolean> original) {
      return ((IShadowTrain)instance.getCarriage().train).railways$isShadow() ? false : (Boolean)original.call(new Object[]{instance, localPos, min, max});
   }
}

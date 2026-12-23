package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.mixin_interfaces.IShadowTrain;
import com.railwayteam.railways.mixin_interfaces.RailwaySavedDataDuck;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.content.trains.RailwaySavedData;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import net.minecraft.core.RegistryAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GlobalRailwayManager.class)
public class MixinGlobalRailwayManager {
   @Shadow
   private RailwaySavedData savedData;

   @WrapOperation(method = "tickTrains", at = @At(value = "FIELD", target = "Lcom/simibubi/create/content/trains/entity/Train;invalid:Z", opcode = 180))
   private boolean removeShadowTrains(Train instance, Operation<Boolean> original) {
      if (instance instanceof IShadowTrain shadowTrain && shadowTrain.railways$isShadow()) {
         DimensionPalette dimensions = new DimensionPalette();

         for (Carriage carriage : instance.carriages) {
            carriage.write(dimensions, RegistryAccess.EMPTY);
         }

         ((RailwaySavedDataDuck)this.savedData).railway$getShadowTrains().put(instance.id, instance);
         ((RailwaySavedDataDuck)this.savedData).railways$getShadowKeys().put(shadowTrain.railways$getShadowKey(), instance.id);
         this.savedData.setDirty();
         return true;
      } else {
         return (Boolean)original.call(new Object[]{instance});
      }
   }
}

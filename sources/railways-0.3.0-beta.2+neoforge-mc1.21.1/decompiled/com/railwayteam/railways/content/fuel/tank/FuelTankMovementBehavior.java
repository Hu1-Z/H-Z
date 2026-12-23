package com.railwayteam.railways.content.fuel.tank;

import com.railwayteam.railways.mixin.AccessorContraption;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.createmod.catnip.animation.LerpedFloat;

public class FuelTankMovementBehavior implements MovementBehaviour {
   public boolean mustTickWhileDisabled() {
      return true;
   }

   public void tick(MovementContext context) {
      if (context.world.isClientSide) {
         if (context.contraption != null && context.localPos != null) {
            AbstractContraptionEntity entity = ((AccessorContraption)context.contraption).railways$getEntity();
            if (entity != null) {
               if (context.contraption.getOrCreateClientContraptionLazy().getBlockEntity(context.localPos) instanceof FuelTankBlockEntity fuelTank) {
                  LerpedFloat level = fuelTank.getFluidLevel();
                  if (level != null) {
                     level.tickChaser();
                  }
               }
            }
         }
      }
   }
}

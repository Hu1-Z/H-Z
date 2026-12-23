package dev.lopyluna.dndesires.content.blocks.logistics.bore_block;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.mounted.MountedContraption;
import com.simibubi.create.content.kinetics.base.BlockBreakingMovementBehaviour;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import net.minecraft.util.Mth;

public class BoreBlockMovementBehavior extends BlockBreakingMovementBehaviour {
   protected float getBlockBreakingSpeed(MovementContext context) {
      float lowerLimit = 0.0078125F;
      if (context.contraption instanceof MountedContraption) {
         lowerLimit = 1.0F;
      }

      if (context.contraption instanceof CarriageContraption) {
         lowerLimit = 2.0F;
      }

      return Mth.clamp(Math.abs(context.getAnimationSpeed()) / 350.0F, lowerLimit, 16.0F);
   }
}

package com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class MediumQuintupleWheelDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?>[] wheels;
   private final Affine<?>[] secondaryShafts;

   public MediumQuintupleWheelDisplay(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.MEDIUM_QUINTUPLE_WHEEL_FRAME);
      this.wheels = prov.create(CRBlockPartials.MEDIUM_SHARED_WHEELS, 5);
      this.secondaryShafts = prov.create(AllPartialModels.SHAFT, 4);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int side = 0; side < 4; side++) {
         ((Affine)((Affine)((Affine)((Affine)this.secondaryShafts[side].translate(-0.5, 0.31F, 1.8F + side * -1.5)).center())
                  .rotateTo(Direction.UP, Direction.SOUTH))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      this.frame.self();

      for (int side = -1; side < 4; side++) {
         ((Affine)((Affine)this.wheels[side + 1].translate(0.0, 0.8125, -1.5 + side * 1.5)).rotateXDegrees(wheelAngle)).translate(0.0F, -0.8125F, 0.0F);
      }
   }
}

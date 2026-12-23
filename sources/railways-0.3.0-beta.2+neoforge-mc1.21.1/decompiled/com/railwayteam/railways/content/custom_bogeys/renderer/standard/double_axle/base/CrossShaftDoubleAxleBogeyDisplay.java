package com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.base;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class CrossShaftDoubleAxleBogeyDisplay extends DoubleAxleBogeyDisplay {
   private final Affine<?>[] shafts;

   public CrossShaftDoubleAxleBogeyDisplay(ElementProvider<?> prov, PartialModel frame, PartialModel wheels, boolean recenterWheels) {
      super(prov, frame, wheels, recenterWheels);
      this.shafts = prov.create(AllPartialModels.SHAFT, 2);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      super.update(bogeyData, wheelAngle);

      for (int i : Iterate.zeroAndOne) {
         ((Affine)((Affine)((Affine)((Affine)this.shafts[i].translate(-0.5F, 0.25F, i * -1)).center()).rotateTo(Direction.UP, Direction.SOUTH))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }
   }
}

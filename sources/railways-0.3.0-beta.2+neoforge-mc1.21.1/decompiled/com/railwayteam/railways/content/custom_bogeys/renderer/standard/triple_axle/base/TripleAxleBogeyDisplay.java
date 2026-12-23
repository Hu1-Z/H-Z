package com.railwayteam.railways.content.custom_bogeys.renderer.standard.triple_axle.base;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class TripleAxleBogeyDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?>[] wheels;
   private final Affine<?>[] shafts;
   private final float finalTranslateY;

   public TripleAxleBogeyDisplay(ElementProvider<?> prov, PartialModel frame, PartialModel wheels, boolean recenterWheels) {
      this.frame = prov.create(frame);
      this.wheels = prov.create(wheels, 3);
      this.shafts = prov.create(AllPartialModels.SHAFT, 2);
      this.finalTranslateY = recenterWheels ? -0.75F : 0.0F;
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int i : Iterate.zeroAndOne) {
         ((Affine)((Affine)((Affine)((Affine)this.shafts[i].translate(-0.5F, 0.25F, 0.5F + i * -2)).center()).rotateTo(Direction.UP, Direction.SOUTH))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      this.frame.self();

      for (int side = -1; side <= 1; side++) {
         ((Affine)((Affine)this.wheels[side + 1].translate(0.0, 0.75, side * 1.5)).rotateXDegrees(wheelAngle)).translateY(this.finalTranslateY);
      }
   }
}

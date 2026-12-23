package com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.base;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.minecraft.nbt.CompoundTag;

public class DoubleAxleBogeyDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?>[] wheels;
   private final float finalTranslateY;

   public DoubleAxleBogeyDisplay(ElementProvider<?> prov, PartialModel frame, PartialModel wheels, boolean recenterWheels) {
      this.frame = prov.create(frame);
      this.wheels = prov.create(wheels, 2);
      this.finalTranslateY = recenterWheels ? -0.75F : 0.0F;
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      this.frame.self();

      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)this.wheels[(side + 1) / 2].translate(0.0F, 0.75F, side)).rotateXDegrees(wheelAngle)).translateY(this.finalTranslateY);
      }
   }
}

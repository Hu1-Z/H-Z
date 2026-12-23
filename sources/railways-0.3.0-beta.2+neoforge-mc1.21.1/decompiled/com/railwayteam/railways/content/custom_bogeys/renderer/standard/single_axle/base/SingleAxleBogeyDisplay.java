package com.railwayteam.railways.content.custom_bogeys.renderer.standard.single_axle.base;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.minecraft.nbt.CompoundTag;

public class SingleAxleBogeyDisplay implements BogeyDisplay {
   private final Affine<?> wheels;
   private final Affine<?> frame;

   public SingleAxleBogeyDisplay(ElementProvider<?> prov, PartialModel frame) {
      this.wheels = prov.create(AllPartialModels.SMALL_BOGEY_WHEELS);
      this.frame = prov.create(frame);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      this.frame.self();
      ((Affine)this.wheels.translate(0.0F, 0.75F, 0.0F)).rotateXDegrees(wheelAngle);
   }
}

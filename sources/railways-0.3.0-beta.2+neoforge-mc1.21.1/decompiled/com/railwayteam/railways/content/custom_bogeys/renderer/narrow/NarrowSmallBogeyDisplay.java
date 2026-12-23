package com.railwayteam.railways.content.custom_bogeys.renderer.narrow;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.minecraft.nbt.CompoundTag;

public class NarrowSmallBogeyDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?>[] wheels;
   private final Affine<?>[] shafts;

   public NarrowSmallBogeyDisplay(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.NARROW_FRAME);
      this.wheels = prov.create(CRBlockPartials.NARROW_WHEELS, 2);
      this.shafts = prov.create(AllPartialModels.SHAFT_HALF, 2);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int i : Iterate.zeroAndOne) {
         ((Affine)((Affine)((Affine)this.shafts[i].translate(-0.5, 0.0625, -1.125 + i * 12 / 16.0)).center()).rotateZDegrees(wheelAngle)).uncenter();
      }

      this.frame.translate(0.0F, 0.3125F, 0.0F);

      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)this.wheels[(side + 1) / 2].translate(0.0, 0.6875, side * 0.625)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.0F, 0.0F);
      }
   }
}

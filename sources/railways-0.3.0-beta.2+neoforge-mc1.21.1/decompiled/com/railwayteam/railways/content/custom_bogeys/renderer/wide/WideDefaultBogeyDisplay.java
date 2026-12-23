package com.railwayteam.railways.content.custom_bogeys.renderer.wide;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class WideDefaultBogeyDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?>[] wheels;
   private final Affine<?>[] shafts;

   public WideDefaultBogeyDisplay(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.WIDE_DEFAULT_FRAME);
      this.wheels = prov.create(CRBlockPartials.CR_WIDE_BOGEY_WHEELS, 2);
      this.shafts = prov.create(AllPartialModels.SHAFT, 2);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int i : Iterate.zeroAndOne) {
         ((Affine)((Affine)((Affine)((Affine)this.shafts[i].translate(-0.5, 0.375, 0.5 + i * -2)).center()).rotateTo(Direction.UP, Direction.SOUTH))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      this.frame.translate(0.0F, 0.3125F, 0.0F);

      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)this.wheels[(side + 1) / 2].translate(0.0, 0.875, side * 1.5)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.0F, 0.0F);
      }
   }
}

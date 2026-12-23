package com.railwayteam.railways.content.custom_bogeys.renderer.standard.medium;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class Medium404TrailingDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?>[] wheels;
   private final Affine<?>[] secondaryShafts;

   public Medium404TrailingDisplay(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.MEDIUM_4_0_4_TRAILING_FRAME);
      this.wheels = prov.create(CRBlockPartials.MEDIUM_SHARED_WHEELS, 2);
      this.secondaryShafts = prov.create(AllPartialModels.SHAFT, 2);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int i : Iterate.zeroAndOne) {
         ((Affine)((Affine)((Affine)((Affine)this.secondaryShafts[i].translate(-0.5F, 0.25F, i * -1)).center()).rotateTo(Direction.UP, Direction.SOUTH))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      this.frame.self();

      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)this.wheels[(side + 1) / 2].translate(0.0, 0.8125, side * 0.75)).rotateXDegrees(wheelAngle)).translate(0.0F, -0.8125F, 0.0F);
      }
   }
}

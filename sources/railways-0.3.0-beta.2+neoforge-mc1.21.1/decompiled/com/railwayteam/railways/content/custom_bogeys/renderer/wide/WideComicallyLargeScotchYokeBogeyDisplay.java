package com.railwayteam.railways.content.custom_bogeys.renderer.wide;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class WideComicallyLargeScotchYokeBogeyDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?> wheels;
   private final Affine<?> pins;
   private final Affine<?> pistons;
   private final Affine<?>[] primaryShafts = new Affine[2];
   private final Affine<?>[] secondaryShafts = new Affine[4];

   public WideComicallyLargeScotchYokeBogeyDisplay(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.WIDE_COMICALLY_LARGE_FRAME);
      this.wheels = prov.create(CRBlockPartials.WIDE_COMICALLY_LARGE_WHEELS);
      this.pins = prov.create(CRBlockPartials.WIDE_COMICALLY_LARGE_PINS);
      this.pistons = prov.create(CRBlockPartials.WIDE_COMICALLY_LARGE_PISTONS);
      prov.create(AllPartialModels.SHAFT, this.primaryShafts, this.secondaryShafts);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int i : Iterate.zeroAndOne) {
         ((Affine)((Affine)((Affine)((Affine)this.primaryShafts[i].translate(-0.5, 0.25, i * -1)).center()).rotateTo(Direction.UP, Direction.SOUTH))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      for (int i : Iterate.zeroAndOne) {
         for (int side : Iterate.zeroAndOne) {
            ((Affine)((Affine)((Affine)((Affine)this.secondaryShafts[i + side * 2].translate(-1 + side, 0.25, 0.625 + i * -2.25)).center())
                     .rotateTo(Direction.UP, Direction.EAST))
                  .rotateYDegrees(wheelAngle))
               .uncenter();
         }
      }

      this.frame.translate(0.0, 0.25, 0.0);
      this.pistons.translate(0.0, 1.5, 0.5625 * Math.sin(AngleHelper.rad(wheelAngle)));
      ((Affine)((Affine)this.wheels.translate(0.0, 1.5, 0.0)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.0F, 0.0F);
      ((Affine)((Affine)((Affine)this.pins.translate(0.0, 1.5, 0.0)).rotateXDegrees(wheelAngle)).translate(0.0, 0.5625, 0.0)).rotateXDegrees(-wheelAngle);
   }
}

package com.railwayteam.railways.content.custom_bogeys.renderer.narrow;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class NarrowScotchYokeBogeyDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?> wheels;
   private final Affine<?> pins;
   private final Affine<?> pistons;
   private final Affine<?>[] primaryShafts = new Affine[2];
   private final Affine<?>[] secondaryShafts = new Affine[2];

   public NarrowScotchYokeBogeyDisplay(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.NARROW_SCOTCH_FRAME);
      this.wheels = prov.create(CRBlockPartials.NARROW_SCOTCH_WHEELS);
      this.pins = prov.create(CRBlockPartials.NARROW_SCOTCH_WHEEL_PINS);
      this.pistons = prov.create(CRBlockPartials.NARROW_SCOTCH_PISTONS);
      prov.create(AllPartialModels.SHAFT, this.primaryShafts, this.secondaryShafts);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int i : Iterate.zeroAndOne) {
         ((Affine)((Affine)((Affine)((Affine)this.primaryShafts[i].translate(-0.5, 0.0625, i * -1)).center()).rotateTo(Direction.UP, Direction.SOUTH))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      for (int i : Iterate.zeroAndOne) {
         ((Affine)((Affine)((Affine)((Affine)this.secondaryShafts[i].translate(-0.5, 0.375, 0.375 + i * -1.75)).center())
                  .rotateTo(Direction.UP, Direction.EAST))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      this.frame.translate(0.0F, 0.3125F, 0.0F);
      this.pistons.translate(0.0, 0.3125, 0.25 * Math.sin(AngleHelper.rad(wheelAngle)));
      ((Affine)((Affine)this.wheels.translate(0.0, 0.875, 0.0)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.0F, 0.0F);
      ((Affine)((Affine)((Affine)this.pins.translate(0.0, 0.875, 0.0)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.25F, 0.0F)).rotateXDegrees(-wheelAngle);
   }
}

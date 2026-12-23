package com.railwayteam.railways.content.custom_bogeys.renderer.wide;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ScrollHandle;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllSpriteShifts;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class WideScotchYokeBogeyDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Pair<? extends Affine<?>, ScrollHandle> belt;
   private final Affine<?> wheels;
   private final Affine<?> pins;
   private final Affine<?> pistons;
   private final Affine<?>[] primaryShafts = new Affine[2];
   private final Affine<?>[] secondaryShafts = new Affine[4];

   public WideScotchYokeBogeyDisplay(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.WIDE_SCOTCH_FRAME);
      this.belt = prov.createScrolling(CRBlockPartials.WIDE_SCOTCH_BELT, AllSpriteShifts.BOGEY_BELT);
      this.wheels = prov.create(CRBlockPartials.WIDE_SCOTCH_WHEELS);
      this.pins = prov.create(CRBlockPartials.WIDE_SCOTCH_PINS);
      this.pistons = prov.create(CRBlockPartials.WIDE_SCOTCH_PISTONS);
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

      this.frame.self();
      ((ScrollHandle)this.belt.getSecond()).scroll(0.0054541538F * wheelAngle);
      this.pistons.translate(0.0, 1.0, 0.25 * Math.sin(AngleHelper.rad(wheelAngle)));
      ((Affine)((Affine)this.wheels.translate(0.0F, 1.0F, 0.0F)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.0F, 0.0F);
      ((Affine)((Affine)((Affine)this.pins.translate(0.0F, 1.0F, 0.0F)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.25F, 0.0F)).rotateXDegrees(-wheelAngle);
   }
}

package com.railwayteam.railways.content.custom_bogeys.renderer.standard.large;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class LargeCreateStyled0120Display implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?> piston;
   private final Affine<?>[] fullBlindWheels;
   private final Affine<?>[] semiBlindWheels;
   private final Affine<?>[] wheels;
   private final Affine<?>[] pins;
   private final Affine<?>[] secondaryShafts = new Affine[2];
   private final Affine<?>[] middleShafts = new Affine[6];

   public LargeCreateStyled0120Display(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.LARGE_CREATE_STYLED_0_12_0_FRAME);
      this.piston = prov.create(CRBlockPartials.LARGE_CREATE_STYLED_0_12_0_PISTON);
      this.fullBlindWheels = prov.create(CRBlockPartials.LC_STYLE_FULL_BLIND_WHEELS, 2);
      this.semiBlindWheels = prov.create(CRBlockPartials.LC_STYLE_SEMI_BLIND_WHEELS, 2);
      this.wheels = prov.create(AllPartialModels.LARGE_BOGEY_WHEELS, 2);
      this.pins = prov.create(AllPartialModels.BOGEY_PIN, 6);
      prov.create(AllPartialModels.SHAFT, this.secondaryShafts, this.middleShafts);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)((Affine)((Affine)this.secondaryShafts[(side + 1) / 2].translate(-0.5, 0.25, -0.5 + side * 5.364)).center())
                  .rotateTo(Direction.UP, Direction.EAST))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      for (int side = -3; side <= 3; side++) {
         if (side != 0) {
            int shaftNum = side > 0 ? side + 2 : side + 3;
            ((Affine)((Affine)((Affine)((Affine)this.middleShafts[shaftNum].translate(-0.5, 0.25, -0.5 + side * -1.7)).center())
                     .rotateTo(Direction.UP, Direction.SOUTH))
                  .rotateYDegrees(wheelAngle))
               .uncenter();
         }
      }

      this.frame.self();
      this.piston.translate(0.0, 0.0, 0.25 * Math.sin(AngleHelper.rad(wheelAngle)));

      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)this.fullBlindWheels[(side + 1) / 2].translate(0.0, 1.0, side * 0.8733)).rotateXDegrees(wheelAngle)).translate(0.0F, -1.0F, 0.0F);
         ((Affine)((Affine)this.semiBlindWheels[(side + 1) / 2].translate(0.0, 1.0, side * 2.62)).rotateXDegrees(wheelAngle)).translate(0.0F, -1.0F, 0.0F);
         ((Affine)this.wheels[(side + 1) / 2].translate(0.0, 1.0, side * 4.3665)).rotateXDegrees(wheelAngle);
      }

      for (int side = -3; side < 3; side++) {
         ((Affine)((Affine)((Affine)this.pins[side + 3].translate(0.0, 1.0, 0.8733F + side * 1.74657)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.25F, 0.0F))
            .rotateXDegrees(-wheelAngle);
      }
   }
}

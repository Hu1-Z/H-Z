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

public class LargeCreateStyled0100Display implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?> piston;
   private final Affine<?> fullBlindWheels;
   private final Affine<?>[] semiBlindWheels;
   private final Affine<?>[] wheels;
   private final Affine<?>[] pins;
   private final Affine<?>[] secondaryShafts = new Affine[2];
   private final Affine<?>[] middleShafts = new Affine[6];

   public LargeCreateStyled0100Display(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.LARGE_CREATE_STYLED_0_10_0_FRAME);
      this.piston = prov.create(CRBlockPartials.LARGE_CREATE_STYLED_0_10_0_PISTON);
      this.fullBlindWheels = prov.create(CRBlockPartials.LC_STYLE_FULL_BLIND_WHEELS);
      this.semiBlindWheels = prov.create(CRBlockPartials.LC_STYLE_SEMI_BLIND_WHEELS, 2);
      this.wheels = prov.create(AllPartialModels.LARGE_BOGEY_WHEELS, 2);
      this.pins = prov.create(AllPartialModels.BOGEY_PIN, 5);
      prov.create(AllPartialModels.SHAFT, this.secondaryShafts, this.middleShafts);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)((Affine)((Affine)this.secondaryShafts[(side + 1) / 2].translate(-0.5, 0.25, -0.5 + side * 4.3675)).center())
                  .rotateTo(Direction.UP, Direction.EAST))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      for (int side = -3; side <= 2; side++) {
         ((Affine)((Affine)((Affine)((Affine)this.middleShafts[side + 3].translate(-0.5, 0.25, -1.3F + side * -1.6)).center())
                  .rotateTo(Direction.UP, Direction.SOUTH))
               .rotateYDegrees(wheelAngle))
            .uncenter();
      }

      this.frame.self();
      this.piston.translate(0.0, 0.0, 0.25 * Math.sin(AngleHelper.rad(wheelAngle)));
      ((Affine)((Affine)this.fullBlindWheels.translate(0.0F, 1.0F, 0.0F)).rotateXDegrees(wheelAngle)).translate(0.0F, -1.0F, 0.0F);

      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)this.semiBlindWheels[(side + 1) / 2].translate(0.0, 1.0, side * 1.684)).rotateXDegrees(wheelAngle)).translate(0.0F, -1.0F, 0.0F);
         ((Affine)this.wheels[(side + 1) / 2].translate(0.0, 1.0, side * 3.3684)).rotateXDegrees(wheelAngle);
      }

      for (int side = -2; side < 3; side++) {
         ((Affine)((Affine)((Affine)this.pins[side + 2].translate(0.0, 1.0, side * 1.6842)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.25F, 0.0F))
            .rotateXDegrees(-wheelAngle);
      }
   }
}

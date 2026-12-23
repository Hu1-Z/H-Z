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

public class LargeCreateStyled040Display implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?> piston;
   private final Affine<?>[] wheels;
   private final Affine<?>[] pins;
   private final Affine<?>[] secondaryShafts = new Affine[2];
   private final Affine<?>[] middleShafts = new Affine[2];

   public LargeCreateStyled040Display(ElementProvider<?> prov) {
      this.frame = prov.create(CRBlockPartials.LARGE_CREATE_STYLED_0_4_0_FRAME);
      this.piston = prov.create(CRBlockPartials.LARGE_CREATE_STYLED_0_4_0_PISTON);
      this.wheels = prov.create(AllPartialModels.LARGE_BOGEY_WHEELS, 2);
      this.pins = prov.create(AllPartialModels.BOGEY_PIN, 2);
      prov.create(AllPartialModels.SHAFT, this.secondaryShafts, this.middleShafts);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)((Affine)((Affine)this.secondaryShafts[(side + 1) / 2].translate(-0.5, 0.25, -0.5 + side * 1.87)).center())
                  .rotateTo(Direction.UP, Direction.EAST))
               .rotateYDegrees(wheelAngle))
            .uncenter();
         ((Affine)((Affine)((Affine)((Affine)this.middleShafts[(side + 1) / 2].translate(-0.5, 0.25, -0.5 + side * 1.2)).center())
                  .rotateTo(Direction.UP, Direction.SOUTH))
               .rotateZDegrees(wheelAngle))
            .uncenter();
      }

      this.frame.self();
      this.piston.translate(0.0, 0.0, 0.25 * Math.sin(AngleHelper.rad(wheelAngle)));

      for (int side : Iterate.positiveAndNegative) {
         ((Affine)this.wheels[(side + 1) / 2].translate(0.0, 1.0, side * 0.8732)).rotateXDegrees(wheelAngle);
         ((Affine)((Affine)((Affine)this.pins[(side + 1) / 2].translate(0.0, 1.0, side * 0.8732)).rotateXDegrees(wheelAngle)).translate(0.0F, 0.25F, 0.0F))
            .rotateXDegrees(-wheelAngle);
      }
   }
}

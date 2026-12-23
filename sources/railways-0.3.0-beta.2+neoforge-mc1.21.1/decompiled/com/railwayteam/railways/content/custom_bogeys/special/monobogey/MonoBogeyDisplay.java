package com.railwayteam.railways.content.custom_bogeys.special.monobogey;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class MonoBogeyDisplay implements BogeyDisplay {
   private final Affine<?> frame;
   private final Affine<?>[] wheels;
   private final Affine<?>[] shafts;
   private final boolean inContraption;

   public MonoBogeyDisplay(ElementProvider<?> prov, boolean inContraption) {
      this.inContraption = inContraption;
      this.frame = prov.create(CRBlockPartials.MONOBOGEY_FRAME);
      this.wheels = prov.create(CRBlockPartials.MONOBOGEY_WHEEL, 4);
      this.shafts = prov.create(AllPartialModels.SHAFT, 4);
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      boolean upsideDown = bogeyData.getBoolean("UpsideDown");
      boolean specialUpsideDown = !this.inContraption && upsideDown;
      ((Affine)this.frame.rotateZDegrees(specialUpsideDown ? 180.0F : 0.0F)).translateY(specialUpsideDown ? -3.0F : 0.0F);

      for (boolean left : Iterate.trueAndFalse) {
         for (int front : Iterate.positiveAndNegative) {
            int i = (left ? 1 : 0) + front + 1;
            Affine<?> shaft = this.shafts[i];
            ((Affine)((Affine)((Affine)((Affine)shaft.translate(left ? -1.3125F : 0.3125F, specialUpsideDown ? 2.0F : 0.0F, -0.5F + front * 8 / 16.0F))
                        .center())
                     .rotateTo(Direction.UP, Direction.SOUTH))
                  .rotateYDegrees(left ? wheelAngle : -wheelAngle))
               .uncenter();
            Affine<?> wheel = this.wheels[i];
            ((Affine)((Affine)wheel.translate(left ? -0.8125F : 0.8125F, specialUpsideDown ? 2.0F : 0.0F, front * 16 / 16.0F))
                  .rotateYDegrees(left ? wheelAngle : -wheelAngle))
               .translate(0.8125F, 0.0F, 1.0F);
         }
      }
   }
}

package com.railwayteam.railways.content.custom_bogeys.renderer.standard;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.content.handcar.ik.DoubleArmIK;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Iterate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class HandcarBogeyDisplay implements BogeyDisplay.EntityAware {
   private final Affine<?>[] wheels;
   private final Affine<?> coupling;
   private final Affine<?> frame;
   private final Affine<?> handle;
   private final Affine<?> handleFirstPerson;
   private final Affine<?> largeCog;
   private final Affine<?> smallCog;
   private boolean firstPerson = false;

   public HandcarBogeyDisplay(ElementProvider<?> prov) {
      this.wheels = prov.create(CRBlockPartials.HANDCAR_WHEELS, 2);
      this.coupling = prov.create(CRBlockPartials.HANDCAR_COUPLING);
      this.frame = prov.create(CRBlockPartials.HANDCAR_FRAME);
      this.handle = prov.create(CRBlockPartials.HANDCAR_HANDLE);
      this.handleFirstPerson = prov.create(CRBlockPartials.HANDCAR_HANDLE_FIRST_PERSON);
      this.largeCog = prov.create(CRBlockPartials.HANDCAR_LARGE_COG);
      this.smallCog = prov.create(CRBlockPartials.HANDCAR_SMALL_COG);
   }

   @Override
   public void entityUpdate(CarriageContraptionEntity cce) {
      this.firstPerson = false;
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null && mc.options.getCameraType().isFirstPerson()) {
         this.firstPerson = player.getRootVehicle() == cce;
      }
   }

   @Override
   public void update(CompoundTag bogeyData, float wheelAngle) {
      wheelAngle *= 2.0F;
      this.frame.translate(0.0F, 0.3125F, 0.0F);
      double couple_r = 0.1875 * Mth.SQRT_OF_TWO;
      double couple_degrees = -wheelAngle / 2.0F - 22.5;
      float couple_radians = (float)(couple_degrees * (float) (Math.PI / 180.0));
      double couple_x = couple_r * Mth.sin(couple_radians);
      double couple_y = couple_r * Mth.cos(couple_radians);
      Vec3 coupling_pos = new Vec3(0.109375, 0.75 + couple_y, -0.21875 + couple_x);
      Vec2 upperVec2 = new Vec2(0.0F, 2.4375F);
      Vec2 couplingVec2 = new Vec2((float)coupling_pos.z, (float)coupling_pos.y);
      Vec2 hingeOffset = DoubleArmIK.calculateJointOffset(upperVec2, couplingVec2, 0.875, 1.125);
      Vec2 hingePos2 = hingeOffset.add(couplingVec2);
      double couplingAngle = Mth.atan2(hingeOffset.y, hingeOffset.x);
      Vec2 handle_offset = hingePos2.add(upperVec2.negated());
      double handleAngle = Mth.atan2(handle_offset.y, handle_offset.x);
      ((Affine)((Affine)((Affine)((Affine)this.handle.translateY(2.4375F)).rotateZDegrees(180.0F)).rotateX((float)(handleAngle - Math.toRadians(57.5))))
            .translateY(-2.125F))
         .scale(this.firstPerson ? 0.0F : 1.0F);
      ((Affine)((Affine)((Affine)((Affine)this.handleFirstPerson.translateY(2.4375F)).rotateZDegrees(180.0F))
               .rotateX((float)(handleAngle - Math.toRadians(57.5))))
            .translateY(-2.125F))
         .scale(this.firstPerson ? 1.0F : 0.0F);
      ((Affine)this.coupling.translate(coupling_pos)).rotateX((float)(-(couplingAngle - (float) (Math.PI / 2))));
      ((Affine)((Affine)((Affine)this.largeCog.translate(-0.5, 0.75, -0.21875)).rotateXDegrees(-wheelAngle / 2.0F + 22.5F)).rotateZDegrees(90.0F))
         .translate(0.0F, -0.4375F, 0.0F);
      ((Affine)((Affine)((Affine)this.smallCog.translate(-0.5F, 0.75F, -1.0F)).rotateXDegrees(wheelAngle)).rotateZDegrees(90.0F))
         .translate(0.0F, -0.4375F, 0.0F);

      for (int side : Iterate.positiveAndNegative) {
         ((Affine)((Affine)this.wheels[(side + 1) / 2].translate(0.0F, 0.75F, side)).rotateXDegrees(wheelAngle)).translate(0.0F, -0.75F, 0.0F);
      }
   }
}

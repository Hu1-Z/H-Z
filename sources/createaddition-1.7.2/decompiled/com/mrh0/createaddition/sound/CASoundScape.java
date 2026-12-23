package com.mrh0.createaddition.sound;

import com.simibubi.create.infrastructure.config.AllConfigs;
import java.util.ArrayList;
import java.util.List;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

class CASoundScape {
   List<CAContinuousSound> continuous;
   private final float pitch;
   private final CASoundScapes.AmbienceGroup group;
   private Vec3 meanPos;
   private final CASoundScapes.PitchGroup pitchGroup;

   public CASoundScape(float pitch, CASoundScapes.AmbienceGroup group) {
      this.pitchGroup = CASoundScapes.getGroupFromPitch(pitch);
      this.pitch = pitch;
      this.group = group;
      this.continuous = new ArrayList<>();
   }

   public CASoundScape continuous(SoundEvent sound, float relativeVolume, float relativePitch) {
      return this.add(new CAContinuousSound(sound, this, this.pitch * relativePitch, relativeVolume));
   }

   public CASoundScape add(CAContinuousSound continuousSound) {
      this.continuous.add(continuousSound);
      return this;
   }

   public void play() {
      this.continuous.forEach(Minecraft.getInstance().getSoundManager()::play);
   }

   public void tick() {
      if (AnimationTickHolder.getTicks() % 5 == 0) {
         this.meanPos = null;
      }
   }

   public void remove() {
      this.continuous.forEach(CAContinuousSound::remove);
   }

   public Vec3 getMeanPos() {
      return this.meanPos == null ? (this.meanPos = this.determineMeanPos()) : this.meanPos;
   }

   private Vec3 determineMeanPos() {
      this.meanPos = Vec3.ZERO;
      int amount = 0;

      for (BlockPos blockPos : CASoundScapes.getAllLocations(this.group, this.pitchGroup)) {
         this.meanPos = this.meanPos.add(VecHelper.getCenterOf(blockPos));
         amount++;
      }

      return amount == 0 ? this.meanPos : this.meanPos.scale(1.0F / amount);
   }

   public float getVolume() {
      Entity renderViewEntity = Minecraft.getInstance().cameraEntity;
      float distanceMultiplier = 0.0F;
      if (renderViewEntity != null) {
         double distanceTo = renderViewEntity.position().distanceTo(this.getMeanPos());
         distanceMultiplier = (float)Mth.lerp(distanceTo / 16.0, 2.0, 0.0);
      }

      int soundCount = CASoundScapes.getSoundCount(this.group, this.pitchGroup);
      float max = AllConfigs.client().ambientVolumeCap.getF();
      float argMax = 15.0F;
      return Mth.clamp(soundCount / (argMax * 10.0F), 0.025F, max) * distanceMultiplier;
   }
}

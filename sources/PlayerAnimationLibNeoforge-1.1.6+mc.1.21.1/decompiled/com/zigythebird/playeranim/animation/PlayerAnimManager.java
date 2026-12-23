package com.zigythebird.playeranim.animation;

import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.layered.AnimationStack;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import org.jetbrains.annotations.ApiStatus.Internal;

public class PlayerAnimManager extends AnimationStack {
   private final AbstractClientPlayer player;
   private float lastUpdateTime;
   private boolean isFirstTick = true;
   private float tickDelta;
   private float firstPersonTransitionProgress = 0.0F;
   private boolean firstPersonTransitioningToPAL;

   public PlayerAnimManager(AbstractClientPlayer player) {
      this.player = player;
   }

   public float getLastUpdateTime() {
      return this.lastUpdateTime;
   }

   public void updatedAt(float updateTime) {
      this.lastUpdateTime = updateTime;
   }

   public boolean isFirstTick() {
      return this.isFirstTick;
   }

   protected void finishFirstTick() {
      this.isFirstTick = false;
   }

   public float getTickDelta() {
      return this.tickDelta;
   }

   @Internal
   public void setTickDelta(float tickDelta) {
      this.tickDelta = tickDelta;
   }

   public AbstractClientPlayer getPlayer() {
      return this.player;
   }

   public float getFirstPersonTransitionProgress() {
      return this.firstPersonTransitionProgress;
   }

   public boolean isFirstPersonTransitioningToPAL() {
      return this.firstPersonTransitioningToPAL;
   }

   public void updatePart(ModelPart part, ModelPart secondLayer, PlayerAnimBone bone) {
      PartPose initialPose = part.getInitialPose();
      bone = this.get3DTransform(bone);
      RenderUtil.translatePartToBone(part, bone, initialPose);
      RenderUtil.translatePartToBone(secondLayer, bone, initialPose);
   }

   @Override
   public void tick(AnimationData state) {
      super.tick(state);
      int firstPersonTransitionLength = this.getFirstPersonTransitionLength();
      float target = this.getFirstPersonMode() == FirstPersonMode.THIRD_PERSON_MODEL ? 1.0F : 0.0F;
      if (firstPersonTransitionLength <= 0) {
         this.firstPersonTransitionProgress = target;
      } else {
         float step = 1.0F / firstPersonTransitionLength;
         if (this.firstPersonTransitionProgress < target) {
            this.firstPersonTransitionProgress += step;
            this.firstPersonTransitioningToPAL = true;
            if (this.firstPersonTransitionProgress > target) {
               this.firstPersonTransitionProgress = target;
            }
         } else if (this.firstPersonTransitionProgress > target) {
            this.firstPersonTransitionProgress -= step;
            this.firstPersonTransitioningToPAL = false;
            if (this.firstPersonTransitionProgress < target) {
               this.firstPersonTransitionProgress = target;
            }
         }
      }
   }
}

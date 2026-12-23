package com.tacz.guns.client.animation.third;

import com.tacz.guns.compat.playeranimator.PlayerAnimatorCompat;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.world.entity.HumanoidArm;

public final class PlayerModelRenderState implements AutoCloseable {
   private final PlayerModel<?> model;
   private final List<PlayerModelRenderState.PartState> parts;
   private final float attackTime;
   private final float swimAmount;
   private final boolean crouching;
   private final boolean riding;
   private final boolean young;
   private final ArmPose leftArmPose;
   private final ArmPose rightArmPose;
   private final Runnable restoreAnimation;

   public PlayerModelRenderState(PlayerModel<?> model) {
      this.model = model;
      this.parts = Stream.of(
            model.head,
            model.hat,
            model.body,
            model.leftArm,
            model.rightArm,
            model.leftLeg,
            model.rightLeg,
            model.jacket,
            model.leftSleeve,
            model.rightSleeve,
            model.leftPants,
            model.rightPants
         )
         .<ModelPart>flatMap(ModelPart::getAllParts)
         .distinct()
         .map(PlayerModelRenderState.PartState::new)
         .toList();
      this.attackTime = model.attackTime;
      this.swimAmount = model.swimAmount;
      this.crouching = model.crouching;
      this.riding = model.riding;
      this.young = model.young;
      this.leftArmPose = model.leftArmPose;
      this.rightArmPose = model.rightArmPose;
      this.restoreAnimation = PlayerAnimatorCompat.captureModelState(model);
   }

   public void prepareArm(HumanoidArm arm, boolean visible) {
      if (arm == HumanoidArm.RIGHT) {
         this.model.rightArm.visible = visible;
         this.model.rightSleeve.visible = visible;
      } else {
         this.model.leftArm.visible = visible;
         this.model.leftSleeve.visible = visible;
      }
   }

   @Override
   public void close() {
      this.restoreAnimation.run();
      this.parts.forEach(PlayerModelRenderState.PartState::restore);
      this.model.attackTime = this.attackTime;
      this.model.swimAmount = this.swimAmount;
      this.model.crouching = this.crouching;
      this.model.riding = this.riding;
      this.model.young = this.young;
      this.model.leftArmPose = this.leftArmPose;
      this.model.rightArmPose = this.rightArmPose;
   }

   private record PartState(ModelPart part, PartPose pose, float xScale, float yScale, float zScale, boolean visible, boolean skipDraw) {
      private PartState(ModelPart part) {
         this(part, part.storePose(), part.xScale, part.yScale, part.zScale, part.visible, part.skipDraw);
      }

      private void restore() {
         this.part.loadPose(this.pose);
         this.part.xScale = this.xScale;
         this.part.yScale = this.yScale;
         this.part.zScale = this.zScale;
         this.part.visible = this.visible;
         this.part.skipDraw = this.skipDraw;
      }
   }
}

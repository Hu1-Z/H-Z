package com.zigythebird.playeranim.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zigythebird.playeranim.PlayerAnimLibMod;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.animation.AnimationController;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractFadeModifier;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import com.zigythebird.playeranimcore.math.Vec3f;
import com.zigythebird.playeranimcore.molang.MolangLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.mocha.MochaEngine;

public class PlayerAnimationController extends AnimationController {
   public static final Map<String, Vec3f> BONE_POSITIONS = Map.of(
      "right_arm",
      new Vec3f(5.0F, 22.0F, 0.0F),
      "left_arm",
      new Vec3f(-5.0F, 22.0F, 0.0F),
      "left_leg",
      new Vec3f(-2.0F, 12.0F, 0.0F),
      "right_leg",
      new Vec3f(2.0F, 12.0F, 0.0F),
      "torso",
      new Vec3f(0.0F, 24.0F, 0.0F),
      "head",
      new Vec3f(0.0F, 24.0F, 0.0F),
      "body",
      new Vec3f(0.0F, 12.0F, 0.0F),
      "cape",
      new Vec3f(0.0F, 24.0F, 2.0F),
      "elytra",
      new Vec3f(0.0F, 24.0F, 2.0F)
   );
   protected List<String> top_bones;
   protected final AbstractClientPlayer player;
   private float torsoBend;
   private float torsoBendYPosMultiplier;
   private float torsoBendZPosMultiplier;
   private int torsoBendSign;

   public PlayerAnimationController(AbstractClientPlayer player, AnimationController.AnimationStateHandler animationHandler) {
      this(player, animationHandler, MolangLoader::createNewEngine);
   }

   public PlayerAnimationController(
      AbstractClientPlayer player,
      AnimationController.AnimationStateHandler animationHandler,
      Function<AnimationController, MochaEngine<AnimationController>> molangRuntime
   ) {
      super(animationHandler, molangRuntime);
      this.player = player;
   }

   public AbstractClientPlayer getPlayer() {
      return this.player;
   }

   public boolean triggerAnimation(ResourceLocation newAnimation, float startAnimFrom) {
      if (PlayerAnimResources.hasAnimation(newAnimation)) {
         this.triggerAnimation(PlayerAnimResources.getAnimation(newAnimation), startAnimFrom);
         return true;
      } else {
         PlayerAnimLibMod.LOGGER.error("Could not find animation with the name:" + newAnimation);
         return false;
      }
   }

   public boolean triggerAnimation(ResourceLocation newAnimation) {
      return this.triggerAnimation(newAnimation, 0.0F);
   }

   public boolean replaceAnimationWithFade(@NotNull AbstractFadeModifier fadeModifier, @Nullable ResourceLocation newAnimation, boolean fadeFromNothing) {
      if (PlayerAnimResources.hasAnimation(newAnimation)) {
         this.replaceAnimationWithFade(fadeModifier, PlayerAnimResources.getAnimation(newAnimation), fadeFromNothing);
         return true;
      } else {
         return false;
      }
   }

   public boolean replaceAnimationWithFade(@NotNull AbstractFadeModifier fadeModifier, @Nullable ResourceLocation newAnimation) {
      return this.replaceAnimationWithFade(fadeModifier, newAnimation, true);
   }

   @Nullable
   public PoseStack getBoneWorldPositionPoseStack(String name, float tickDelta, Vec3 cameraPos) {
      if (!this.activeBones.containsKey(name)) {
         return null;
      }

      PoseStack poseStack = new PoseStack();
      Vec3f pivot = this.getBonePosition(name);
      Vec3 position = this.player.getPosition(tickDelta).subtract(cameraPos).add(pivot.x(), pivot.y(), pivot.z());
      poseStack.translate(position.x(), position.y(), position.z());
      poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.lerp(tickDelta, this.player.yBodyRotO, this.player.yBodyRot)));
      RenderUtil.translateMatrixToBone(poseStack, this.activeBones.get(name));
      return poseStack;
   }

   @Override
   public void registerBones() {
      this.top_bones = new ArrayList<>();
      this.registerPlayerAnimBone("body");
      this.registerTopPlayerAnimBone("right_arm");
      this.registerTopPlayerAnimBone("left_arm");
      this.registerPlayerAnimBone("right_leg");
      this.registerPlayerAnimBone("left_leg");
      this.registerTopPlayerAnimBone("head");
      this.registerPlayerAnimBone("torso");
      this.registerPlayerAnimBone("right_item");
      this.registerPlayerAnimBone("left_item");
      this.registerTopPlayerAnimBone("cape");
      this.registerPlayerAnimBone("elytra");
   }

   public void registerTopPlayerAnimBone(String name) {
      this.top_bones.add(name);
      this.registerPlayerAnimBone(name);
   }

   @Override
   public void process(AnimationData state) {
      super.process(state);
      this.torsoBend = this.bones.get("torso").getBend();
      float absBend = Mth.abs(this.torsoBend);
      if (absBend > 0.001 && this.currentAnimation != null && this.currentAnimation.animation().data().getNullable("applyBendToOtherBones") == Boolean.TRUE) {
         this.torsoBendSign = Mth.sign(this.torsoBend);
         this.torsoBendYPosMultiplier = -(1.0F - Mth.cos(absBend));
         this.torsoBendZPosMultiplier = 1.0F - Mth.sin(absBend);
      } else {
         this.torsoBendSign = 0;
      }
   }

   @Override
   public PlayerAnimBone get3DTransformRaw(@NotNull PlayerAnimBone bone) {
      bone = super.get3DTransformRaw(bone);
      String name = bone.getName();
      if (this.torsoBendSign != 0 && this.top_bones.contains(name)) {
         float offset = this.getBonePosition(name).y() - 18.0F;
         bone.rotX = bone.rotX + this.torsoBend;
         bone.positionZ = bone.positionZ + (offset * this.torsoBendZPosMultiplier - offset) * this.torsoBendSign;
         bone.positionY = bone.positionY + offset * this.torsoBendYPosMultiplier;
      }

      return bone;
   }

   @Override
   public Vec3f getBonePosition(String name) {
      if (BONE_POSITIONS.containsKey(name)) {
         return BONE_POSITIONS.get(name);
      } else {
         return this.pivotBones.containsKey(name) ? this.pivotBones.get(name).getPivot() : Vec3f.ZERO;
      }
   }
}

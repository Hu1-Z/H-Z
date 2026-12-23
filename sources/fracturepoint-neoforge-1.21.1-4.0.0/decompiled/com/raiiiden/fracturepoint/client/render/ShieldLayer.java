package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.raiiiden.fracturepoint.gear.ShieldGuard;
import com.raiiiden.fracturepoint.item.FsbShieldItem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ShieldLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
   private static final float UNIT = 0.9375F;
   private static final float ORIGIN = 1.501F;
   private static final float GRIP = 0.75F;

   public ShieldLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
      super(parent);
   }

   public void render(
      PoseStack poseStack,
      MultiBufferSource buffers,
      int light,
      AbstractClientPlayer player,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      ItemStack shield = FsbShieldItem.carried(player);
      if (!shield.isEmpty() && !player.isInvisible() && !player.isSleeping()) {
         poseStack.pushPose();
         poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
         float side = FsbShieldItem.side(player);
         float bob = Mth.cos(limbSwing * 0.6662F * 2.0F) * limbSwingAmount * 0.025F + Mth.sin(ageInTicks * 0.08F) * 0.006F;
         float raise = GearMotion.raise(player, partialTick);
         float down = 1.0F - raise;
         float sprint = GearMotion.sprint(player, partialTick);
         float jolt = GearMotion.jolt(player, partialTick);
         float nudge = GearMotion.nudge(player, partialTick);
         float base = 0.23999998F + bob - down * 0.45F - sprint * 0.08F;
         float punch = ShieldView.bash(player, partialTick);
         poseStack.translate(
            (ShieldGuard.aside(player) + side * (0.1F * down + 0.12F * sprint)) / 0.9375F,
            base / 0.9375F - 1.501F,
            (0.5F - 0.3F * down - 0.16F * sprint - 0.07F * jolt + 0.45F * punch) / 0.9375F
         );
         poseStack.translate(0.0F, 0.8F, 0.0F);
         float sway = Mth.sin(limbSwing * 0.6662F) * limbSwingAmount;
         poseStack.mulPose(Axis.YP.rotationDegrees(side * (28.0F * sprint + 4.0F * sway)));
         poseStack.mulPose(Axis.XP.rotationDegrees(55.0F * down + 10.0F * sprint - 9.0F * jolt));
         poseStack.mulPose(Axis.ZP.rotationDegrees(side * (2.5F * sway + 4.0F * nudge)));
         poseStack.translate(0.0F, -0.8F, 0.0F);
         float scale = 0.768F;
         poseStack.scale(scale, scale, scale);
         poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
         FsbShieldRenderer.draw(shield, poseStack, buffers, light, LivingEntityRenderer.getOverlayCoords(player, 0.0F));
         poseStack.popPose();
      }
   }

   public static void pose(LivingEntity entity, EntityModel<?> model, float partialTick) {
      if (model instanceof HumanoidModel<?> humanoid && !entity.isSleeping()) {
         GearMotion.poseReach(entity, humanoid, partialTick);
         if (!FsbShieldItem.carried(entity).isEmpty()) {
            boolean left = FsbShieldItem.side(entity) > 0.0F;
            ModelPart arm = left ? humanoid.leftArm : humanoid.rightArm;
            float down = 1.0F - GearMotion.raise(entity, partialTick);
            arm.xRot = -0.95F
               + (humanoid.crouching ? 0.4F : 0.0F)
               + 0.75F * down
               + 0.3F * GearMotion.sprint(entity, partialTick)
               + 0.22F * GearMotion.jolt(entity, partialTick);
            arm.yRot = left ? 0.35F : -0.35F;
            arm.zRot = 0.0F;
            if (model instanceof PlayerModel<?> player) {
               (left ? player.leftSleeve : player.rightSleeve).copyFrom(arm);
            }
         }
      }
   }
}

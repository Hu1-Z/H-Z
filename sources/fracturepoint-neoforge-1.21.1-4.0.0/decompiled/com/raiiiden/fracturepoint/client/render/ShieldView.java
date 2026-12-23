package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.raiiiden.fracturepoint.item.FsbShieldItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.GAME, value = Dist.CLIENT)
public final class ShieldView {
   private static final float IDLE_X = 0.45F;
   private static final float IDLE_Y = -0.03F;
   private static final float IDLE_Z = 0.62F;
   private static final float AIM_X = 0.345F;
   private static final float AIM_Y = 0.0F;
   private static final float AIM_Z = 0.42F;
   private static final float WINDOW = 30.75F;
   private static final float CANT_IDLE = 20.0F;
   private static final float CANT_AIM = 28.0F;
   private static final float PIVOT_X = 0.18F;
   private static final float PIVOT_Y = -0.15F;
   private static final float PIVOT_Z = -0.4F;
   public static final float RECOIL_PITCH = 1.6F;
   public static final float RECOIL_YAW = 2.0F;
   public static final float RESTED_PITCH = 0.75F;
   public static final float RESTED_YAW = 1.5F;
   private static final float BRACE_X = 0.03F;
   private static final float BRACE_Y = 0.0F;
   private static final float BRACE_Z = 0.4F;
   private static final float BRACE_WALK = 2.25F;
   private static float brace;
   private static long braceNanos;
   private static float aim;
   private static boolean gunDrawn;

   private ShieldView() {
   }

   private static boolean carrying() {
      LocalPlayer player = Minecraft.getInstance().player;
      return player != null && !FsbShieldItem.carried(player).isEmpty();
   }

   public static boolean cant(PoseStack poseStack, float aimProgress) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && !FsbShieldItem.carried(player).isEmpty()) {
         aim = Mth.clamp(aimProgress, 0.0F, 1.0F);
         gunDrawn = true;
         float idle = 1.0F - aim;
         float px = 0.18F * idle;
         float py = -0.15F * idle;
         float pz = -0.4F * idle;
         poseStack.pushPose();
         float reach = GearMotion.reachArm(player) == player.getMainArm()
            ? GearMotion.reach(player, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true))
            : 0.0F;
         poseStack.translate(0.0F, -0.22F * reach, 0.05F * reach);
         poseStack.mulPose(Axis.XP.rotationDegrees(-14.0F * reach));
         poseStack.translate(px, py, pz);
         poseStack.mulPose(Axis.ZP.rotationDegrees(-FsbShieldItem.side(player) * Mth.lerp(aim, 20.0F, 28.0F)));
         poseStack.translate(-px, -py, -pz);
         return true;
      } else {
         return false;
      }
   }

   public static boolean hideHand(boolean leftHand) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return false;
      } else if (GearMotion.reach(player, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true)) > 0.0F
         && leftHand == (GearMotion.reachArm(player) == HumanoidArm.LEFT)) {
         return true;
      } else {
         return FsbShieldItem.carried(player).isEmpty() ? false : leftHand == FsbShieldItem.side(player) > 0.0F;
      }
   }

   public static float recoil(float shielded, float rested) {
      if (!carrying()) {
         return 1.0F;
      } else {
         return Minecraft.getInstance().player.isCrouching() && aim > 0.5F ? rested : shielded;
      }
   }

   private static float braceAnim(LocalPlayer player) {
      long now = System.nanoTime();
      float dt = braceNanos == 0L ? 0.0F : Math.min(0.1F, (float)(now - braceNanos) / 1.0E9F);
      braceNanos = now;
      brace = brace + ((FsbShieldItem.braced(player) ? 1.0F : 0.0F) - brace) * Math.min(1.0F, dt * 12.0F);
      return brace * brace * (3.0F - 2.0F * brace);
   }

   public static float bash(LivingEntity entity, float partialTick) {
      return entity.swinging && entity.swingingArm == InteractionHand.OFF_HAND ? Mth.sin(entity.getAttackAnim(partialTick) * (float) Math.PI) : 0.0F;
   }

   @SubscribeEvent
   public static void onMovementInput(MovementInputUpdateEvent event) {
      if (FsbShieldItem.braced(event.getEntity()) && !event.getEntity().isPassenger()) {
         event.getInput().leftImpulse *= 2.25F;
         event.getInput().forwardImpulse *= 2.25F;
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
   public static void onRenderHand(RenderHandEvent event) {
      if (event.getHand() == InteractionHand.MAIN_HAND) {
         GearMotion.renderReach(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPartialTick());
         LocalPlayer self = Minecraft.getInstance().player;
         if (self != null
            && self.getMainHandItem().isEmpty()
            && GearMotion.reachArm(self) == self.getMainArm()
            && GearMotion.reach(self, event.getPartialTick()) > 0.0F) {
            event.setCanceled(true);
         }
      } else if (event.getHand() == InteractionHand.OFF_HAND) {
         boolean gun = gunDrawn;
         gunDrawn = false;
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            ItemStack shield = FsbShieldItem.carried(player);
            if (!shield.isEmpty()) {
               event.setCanceled(true);
               float a = gun ? aim : 0.0F;
               float b = braceAnim(player);
               float punch = bash(player, event.getPartialTick());
               float side = FsbShieldItem.side(player);
               PoseStack poseStack = event.getPoseStack();
               poseStack.pushPose();
               float pt = event.getPartialTick();
               float equip = event.getEquipProgress();
               float sprint = GearMotion.sprint(player, pt) * (1.0F - a);
               float jolt = GearMotion.jolt(player, pt);
               float nudge = GearMotion.nudge(player, pt);
               float down = Math.max(equip, 1.0F - GearMotion.raise(player, pt));
               float walk = player.walkDist + (player.walkDist - player.walkDistO) * pt;
               float stride = Mth.lerp(pt, player.oBob, player.bob) * (1.0F - 0.6F * Math.max(a, b));
               float swayX = Mth.sin(walk * (float) Math.PI) * stride * 0.05F;
               float swayY = -Math.abs(Mth.cos(walk * (float) Math.PI)) * stride * 0.04F;
               float breathe = Mth.sin((player.tickCount + pt) * 0.07F) * 0.006F * (1.0F - a);
               poseStack.translate(
                  -side * (Mth.lerp(b, Mth.lerp(a, 0.45F, 0.345F), 0.03F) + 0.12F * sprint) + swayX,
                  Mth.lerp(b, Mth.lerp(a, -0.03F, 0.0F), 0.0F) - down * 0.6F - 0.16F * sprint + swayY + breathe,
                  -Mth.lerp(b, Mth.lerp(a, 0.62F, 0.42F), 0.4F) + 0.07F * jolt - 0.38F * punch
               );
               float scale = 0.72F;
               poseStack.scale(scale, scale, scale);
               float wobble = Mth.sin((player.tickCount + pt) * 2.2F) * jolt;
               poseStack.mulPose(Axis.YP.rotationDegrees(side * 22.0F * sprint));
               poseStack.mulPose(Axis.XP.rotationDegrees(-40.0F * down - 8.0F * sprint + 7.0F * jolt - 12.0F * punch));
               poseStack.mulPose(Axis.ZP.rotationDegrees(side * (Mth.sin(walk * (float) Math.PI) * stride * 3.0F + 5.0F * nudge + 2.5F * wobble)));
               poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
               poseStack.translate(0.0F, -1.921875F, 0.0F);
               FsbShieldRenderer.draw(shield, poseStack, event.getMultiBufferSource(), event.getPackedLight(), OverlayTexture.NO_OVERLAY);
               poseStack.popPose();
            }
         }
      }
   }
}

package com.concorddeco.client.handheld;

import com.concorddeco.block.HandheldDecoItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class FirstPersonHands {
   private static final Vector3f SHOULDER = new Vector3f(0.58F, -0.95F, 0.15F);
   private static final float FIST = 8.5F;
   private static final float SUPPORT_DROP = 0.17F;

   private FirstPersonHands() {
   }

   @SubscribeEvent
   public static void onRenderHand(RenderHandEvent event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = event.getItemStack();
         HumanoidArm arm = armOf(player, event.getHand());
         if (stack.getItem() instanceof HandheldDecoItem item) {
            event.setCanceled(true);
            render(item.kind(), player, stack, arm, event);
         } else if (stack.isEmpty() && helping(player, arm, event.getPartialTick())) {
            event.setCanceled(true);
         }
      }
   }

   private static void render(HandheldDecoItem.Kind kind, LocalPlayer player, ItemStack stack, HumanoidArm arm, RenderHandEvent event) {
      PoseStack pose = event.getPoseStack();
      MultiBufferSource buffers = event.getMultiBufferSource();
      int light = event.getPackedLight();
      float partialTick = event.getPartialTick();
      boolean right = arm == HumanoidArm.RIGHT;
      Matrix4f view = new Matrix4f(pose.last().pose());
      pose.pushPose();
      HandheldPose.firstPerson(kind, pose, player, arm, partialTick, event.getEquipProgress(), event.getSwingProgress());
      if (!player.isInvisible()) {
         drawArm(pose, buffers, light, player, arm, view);
      }

      Minecraft.getInstance()
         .getEntityRenderDispatcher()
         .getItemInHandRenderer()
         .renderItem(
            player, stack, right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, !right, pose, buffers, light
         );
      pose.popPose();
      float shown = HandheldPose.shown(player, arm, partialTick);
      HumanoidArm other = arm.getOpposite();
      if (!(shown <= 0.0F) && !player.isInvisible() && player.getItemInHand(handOf(player, other)).isEmpty()) {
         pose.pushPose();
         HandheldPose.firstPerson(kind, pose, player, arm, partialTick, event.getEquipProgress(), event.getSwingProgress());
         float rise = 1.0F - shown;
         if (kind == HandheldDecoItem.Kind.SIGN) {
            pose.translate(0.0F, -0.17F - rise * 0.6F, 0.02F);
         } else {
            float away = right ? -1.0F : 1.0F;
            pose.translate(away * 0.8F, -rise * 0.6F, 0.0F);
         }

         drawArm(pose, buffers, light, player, other, view);
         pose.popPose();
      }
   }

   private static void drawArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, HumanoidArm arm, Matrix4f view) {
      boolean right = arm == HumanoidArm.RIGHT;
      float side = right ? 1.0F : -1.0F;
      Vector3f shoulder = new Vector3f(side * SHOULDER.x, SHOULDER.y, SHOULDER.z);
      new Matrix4f(pose.last().pose()).invert().mul(view).transformPosition(shoulder);
      Vector3f along = shoulder.negate().normalize();
      PlayerRenderer renderer = (PlayerRenderer)Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
      PlayerModel<AbstractClientPlayer> model = (PlayerModel<AbstractClientPlayer>)renderer.getModel();
      ModelPart part = right ? model.rightArm : model.leftArm;
      ModelPart sleeve = right ? model.rightSleeve : model.leftSleeve;
      boolean slim = player.getSkin().model() == Model.SLIM;
      float pivot = side * -5.0F;
      float middle = side * (slim ? -0.5F : -1.0F);
      pose.pushPose();
      pose.mulPose(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, along.x, along.y, along.z));
      pose.mulPose(Axis.YP.rotationDegrees(side * 200.0F));
      pose.translate(-(pivot + middle) / 16.0F, -0.65625F, 0.0F);
      PartPose partPose = part.storePose();
      PartPose sleevePose = sleeve.storePose();
      boolean partVisible = part.visible;
      boolean sleeveVisible = sleeve.visible;
      part.setPos(pivot, 2.0F, 0.0F);
      part.setRotation(0.0F, 0.0F, 0.0F);
      part.visible = true;
      sleeve.copyFrom(part);
      sleeve.visible = player.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE);
      ResourceLocation skin = player.getSkin().texture();
      part.render(pose, buffers.getBuffer(RenderType.entitySolid(skin)), light, OverlayTexture.NO_OVERLAY);
      if (sleeve.visible) {
         sleeve.render(pose, buffers.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);
      }

      part.loadPose(partPose);
      sleeve.loadPose(sleevePose);
      part.visible = partVisible;
      sleeve.visible = sleeveVisible;
      pose.popPose();
   }

   private static boolean helping(LocalPlayer player, HumanoidArm arm, float partialTick) {
      HumanoidArm other = arm.getOpposite();
      return player.getItemInHand(handOf(player, other)).getItem() instanceof HandheldDecoItem && HandheldPose.shown(player, other, partialTick) > 0.0F;
   }

   private static HumanoidArm armOf(LocalPlayer player, InteractionHand hand) {
      return hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
   }

   private static InteractionHand handOf(LocalPlayer player, HumanoidArm arm) {
      return arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
   }
}

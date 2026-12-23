package com.atsuishio.superbwarfare.client.renderer.gun;

import com.atsuishio.superbwarfare.client.ItemModelHelper;
import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.model.item.SksItemModel;
import com.atsuishio.superbwarfare.client.renderer.CustomGunRenderer;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.item.gun.rifle.SksItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.GeoBone;

public class SksItemRenderer extends CustomGunRenderer<SksItem> {
   public SksItemRenderer() {
      super(new SksItemModel());
   }

   public void renderRecursively(
      PoseStack stack,
      SksItem animatable,
      GeoBone bone,
      RenderType type,
      MultiBufferSource buffer,
      VertexConsumer bufferIn,
      boolean isReRender,
      float partialTick,
      int packedLightIn,
      int packedOverlayIn,
      int color
   ) {
      Minecraft mc = Minecraft.getInstance();
      String name = bone.getName();
      boolean renderingArms = false;
      if (!name.equals("Lefthand") && !name.equals("Righthand")) {
         bone.setHidden(false);
      } else {
         bone.setHidden(true);
         renderingArms = true;
      }

      LocalPlayer player = mc.player;
      if (player != null) {
         ItemStack itemStack = player.getMainHandItem();
         boolean needHide = name.equals("magazine2");
         if (!(itemStack.getItem() instanceof GunItem) || GeoItem.getId(itemStack) != this.getInstanceId(animatable)) {
            ItemModelHelper.hideAllAttachments(bone, name);
            if (needHide) {
               bone.setHidden(true);
            }
         } else if (this.renderPerspective != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
            && this.renderPerspective != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
            ItemModelHelper.hideAllAttachments(bone, name);
            if (needHide) {
               bone.setHidden(true);
            }
         } else {
            ItemModelHelper.handleGunAttachments(bone, itemStack, name);
            AnimationHelper.handleShootFlare(name, stack, itemStack, bone, buffer, packedLightIn);
            if (this.renderPerspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
               AnimationHelper.handleZoomCrossHair(
                  this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.25654375, 20.0, 2.0F, 0, 255, 0, 255, "okp_7", false
               );
            } else if (bone.getName().equals("magazine2")) {
               bone.setHidden(true);
            }
         }

         if (renderingArms) {
            AnimationHelper.renderArms(player, this.renderPerspective, stack, name, bone, buffer, type, packedLightIn, true);
         }

         super.renderRecursively(stack, animatable, bone, type, buffer, bufferIn, isReRender, partialTick, packedLightIn, packedOverlayIn, color);
      }
   }
}

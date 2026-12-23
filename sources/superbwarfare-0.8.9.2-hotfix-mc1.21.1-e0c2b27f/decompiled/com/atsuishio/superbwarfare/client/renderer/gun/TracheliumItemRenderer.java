package com.atsuishio.superbwarfare.client.renderer.gun;

import com.atsuishio.superbwarfare.client.ItemModelHelper;
import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.model.item.TracheliumItemModel;
import com.atsuishio.superbwarfare.client.renderer.CustomGunRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.item.gun.handgun.TracheliumItem;
import com.atsuishio.superbwarfare.tools.NBTTool;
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

public class TracheliumItemRenderer extends CustomGunRenderer<TracheliumItem> {
   public TracheliumItemRenderer() {
      super(new TracheliumItemModel());
   }

   public void renderRecursively(
      PoseStack stack,
      TracheliumItem animatable,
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
         boolean needHide = name.equals("humu") || name.equals("qianzhunxing1") || name.equals("railup") || name.equals("raildown");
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
            GunData data = GunData.from(itemStack);
            if (name.equals("humu")) {
               bone.setHidden(data.attachment.get(AttachmentType.SCOPE) == 0 && data.attachment.get(AttachmentType.GRIP) == 0);
            }

            if (name.equals("qianzhunxing1")) {
               bone.setHidden(data.attachment.get(AttachmentType.SCOPE) > 0 || data.attachment.get(AttachmentType.GRIP) > 0);
            }

            if (name.equals("railup")) {
               bone.setHidden(data.attachment.get(AttachmentType.SCOPE) == 0);
            }

            if (name.equals("raildown")) {
               bone.setHidden(data.attachment.get(AttachmentType.GRIP) == 0);
            }

            if (data.attachment.get(AttachmentType.SCOPE) == 2 && !NBTTool.getTag(itemStack).getBoolean("ScopeAlt") && name.equals("hidden")) {
               bone.setHidden(ClientEventHandler.zoomPos > 0.7 && ClientEventHandler.zoom);
            }

            AnimationHelper.handleShootFlare(name, stack, itemStack, bone, buffer, packedLightIn);
            ItemModelHelper.handleGunAttachments(bone, itemStack, name);
            if (this.renderPerspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
               int scopeType = data.attachment.get(AttachmentType.SCOPE);
               switch (scopeType) {
                  case 1:
                     AnimationHelper.handleZoomCrossHair(
                        this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.3, 30.0, 1.2F, 255, 0, 0, 255, "dot", false
                     );
                     break;
                  case 2:
                     if (NBTTool.getTag(itemStack).getBoolean("ScopeAlt")) {
                        AnimationHelper.handleZoomCrossHair(
                           this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.36, 30.0, 0.18F, 255, 0, 0, 255, "delta", false
                        );
                     } else {
                        AnimationHelper.handleZoomCrossHair(
                           this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.294, 13.0, 0.87F, 255, 0, 0, 255, "hamr", true
                        );
                     }
               }
            }
         }

         if (renderingArms) {
            AnimationHelper.renderArms(player, this.renderPerspective, stack, name, bone, buffer, type, packedLightIn, true);
         }

         super.renderRecursively(stack, animatable, bone, type, buffer, bufferIn, isReRender, partialTick, packedLightIn, packedOverlayIn, color);
      }
   }
}

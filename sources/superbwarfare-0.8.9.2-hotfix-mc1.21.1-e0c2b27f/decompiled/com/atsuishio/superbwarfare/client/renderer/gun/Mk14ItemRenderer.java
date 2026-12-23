package com.atsuishio.superbwarfare.client.renderer.gun;

import com.atsuishio.superbwarfare.client.ItemModelHelper;
import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.model.item.Mk14ItemModel;
import com.atsuishio.superbwarfare.client.renderer.CustomGunRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.item.gun.rifle.Mk14Item;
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

public class Mk14ItemRenderer extends CustomGunRenderer<Mk14Item> {
   public Mk14ItemRenderer() {
      super(new Mk14ItemModel());
   }

   public void renderRecursively(
      PoseStack stack,
      Mk14Item animatable,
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
         boolean needHide = name.equals("qiaojia");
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
            if (needHide) {
               bone.setHidden(data.attachment.get(AttachmentType.SCOPE) == 0);
            }

            AnimationHelper.handleShootFlare(name, stack, itemStack, bone, buffer, packedLightIn);
            ItemModelHelper.handleGunAttachments(bone, itemStack, name);
            if (this.renderPerspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
               if (data.attachment.get(AttachmentType.SCOPE) == 2 && name.equals("hidden")) {
                  bone.setHidden(ClientEventHandler.zoomPos > 0.7 && ClientEventHandler.zoom);
               }

               if (data.attachment.get(AttachmentType.SCOPE) == 3
                  && (name.equals("jing") || name.equals("yugu") || name.equals("qiangguan") || name.equals("Barrel"))) {
                  bone.setHidden(ClientEventHandler.zoomPos > 0.7 && ClientEventHandler.zoom);
               }

               int scopeType = data.attachment.get(AttachmentType.SCOPE);
               switch (scopeType) {
                  case 1:
                     AnimationHelper.handleZoomCrossHair(
                        this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.25, 30.0, 0.8F, 255, 0, 0, 255, "eotech", false
                     );
                     break;
                  case 2:
                     AnimationHelper.handleZoomCrossHair(
                        this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.338, 9.0, 1.0F, 255, 0, 0, 255, "acog", true
                     );
                     break;
                  case 3:
                     AnimationHelper.handleZoomCrossHair(
                        this.currentBuffer,
                        this.renderType,
                        name,
                        stack,
                        bone,
                        buffer,
                        0.0,
                        0.29,
                        45.0,
                        (float)ClientEventHandler.customZoom,
                        255,
                        0,
                        0,
                        255,
                        "lpvo",
                        true
                     );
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

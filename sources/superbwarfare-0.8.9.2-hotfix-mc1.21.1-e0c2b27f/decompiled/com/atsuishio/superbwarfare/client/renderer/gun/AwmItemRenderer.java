package com.atsuishio.superbwarfare.client.renderer.gun;

import com.atsuishio.superbwarfare.client.ItemModelHelper;
import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.model.item.AwmItemModel;
import com.atsuishio.superbwarfare.client.renderer.CustomGunRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.item.gun.sniper.AwmItem;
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

public class AwmItemRenderer extends CustomGunRenderer<AwmItem> {
   public AwmItemRenderer() {
      super(new AwmItemModel());
   }

   public void renderRecursively(
      PoseStack stack,
      AwmItem animatable,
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
         if (!(itemStack.getItem() instanceof GunItem) || GeoItem.getId(itemStack) != this.getInstanceId(animatable)) {
            ItemModelHelper.hideAllAttachments(bone, name);
         } else if (this.renderPerspective != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
            && this.renderPerspective != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
            ItemModelHelper.hideAllAttachments(bone, name);
         } else {
            AnimationHelper.handleShootFlare(name, stack, itemStack, bone, buffer, packedLightIn);
            ItemModelHelper.handleGunAttachments(bone, itemStack, name);
            if (this.renderPerspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
               GunData data = GunData.from(itemStack);
               if (data.attachment.get(AttachmentType.SCOPE) == 2) {
                  if (!data.tag.getBoolean("ScopeAlt") && (bone.getName().endsWith("_hide2") || bone.getName().equals("Barrel"))) {
                     bone.setHidden(ClientEventHandler.zoomPos > 0.7 && ClientEventHandler.zoom);
                  }

                  if (bone.getName().equals("bone27")) {
                     bone.setHidden(!(ClientEventHandler.zoomPos > 0.7) || !ClientEventHandler.zoom);
                  }
               }

               if (data.attachment.get(AttachmentType.SCOPE) == 3 && (bone.getName().endsWith("_hide3") || bone.getName().equals("Barrel"))) {
                  bone.setHidden(ClientEventHandler.zoomPos > 0.7 && ClientEventHandler.zoom);
               }

               int scopeType = data.attachment.get(AttachmentType.SCOPE);
               switch (scopeType) {
                  case 1:
                     AnimationHelper.handleZoomCrossHair(
                        this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.275, 30.0, 1.2F, 255, 0, 0, 255, "dot", false
                     );
                     break;
                  case 2:
                     AnimationHelper.handleZoomCrossHair(
                        this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.33, 20.0, 2.0F, 255, 0, 0, 255, "elcan", true
                     );
                     break;
                  case 3:
                     AnimationHelper.handleZoomCrossHair(
                        this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.3, 33.0, 5.0F, 255, 0, 0, 255, "sniper", true
                     );
               }
            }
         }

         if (renderingArms) {
            AnimationHelper.renderArms(player, this.renderPerspective, stack, name, bone, buffer, type, packedLightIn, false);
         }

         super.renderRecursively(stack, animatable, bone, type, buffer, bufferIn, isReRender, partialTick, packedLightIn, packedOverlayIn, color);
      }
   }
}

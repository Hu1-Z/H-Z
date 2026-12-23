package com.atsuishio.superbwarfare.client.renderer.gun;

import com.atsuishio.superbwarfare.client.ItemModelHelper;
import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.model.item.SentinelItemModel;
import com.atsuishio.superbwarfare.client.renderer.CustomGunRenderer;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.item.gun.sniper.SentinelItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.GeoBone;

public class SentinelItemRenderer extends CustomGunRenderer<SentinelItem> {
   public SentinelItemRenderer() {
      super(new SentinelItemModel());
   }

   public void renderRecursively(
      PoseStack stack,
      SentinelItem animatable,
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
         boolean needHide = name.equals("wires") || name.equals("charge_illuminated");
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
            IEnergyStorage cap = (IEnergyStorage)itemStack.getCapability(EnergyStorage.ITEM);
            boolean flag = cap != null && cap.getEnergyStored() > 0;
            if (name.equals("charge_illuminated")) {
               bone.setHidden(!flag);
               bone.setRotZ((float)(System.currentTimeMillis() % 36000000L) / 200.0F);
            }

            if (name.equals("charge_illuminated")) {
               bone.setHidden(!flag);
               bone.setRotZ((float)(System.currentTimeMillis() % 36000000L) / 200.0F);
            }

            if (name.equals("chamber2")) {
               bone.setRotZ((float)(bone.getRotZ() + 5.0 * ClientEventHandler.recoilForce));
            }

            ItemModelHelper.handleGunAttachments(bone, itemStack, name);
            AnimationHelper.handleShootFlare(name, stack, itemStack, bone, buffer, packedLightIn);
            if (this.renderPerspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
               AnimationHelper.handleZoomCrossHair(
                  this.currentBuffer, this.renderType, name, stack, bone, buffer, 0.0, 0.265, -0.05, 0.075F, 255, 0, 0, 255, "apex_3x", false
               );
            } else if (name.equals("wires")) {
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

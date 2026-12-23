package com.tryken.trydeas_meleez.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tryken.trydeas_meleez.entity.TomahawkProjectileEntity;
import com.tryken.trydeas_meleez.weapon.ModWeapons;
import com.tryken.trydeas_meleez.weapon.ModWeaponsGeckolib;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class TomahawkProjectileRenderer extends EntityRenderer<TomahawkProjectileEntity> {
   public TomahawkProjectileRenderer(Context context) {
      super(context);
   }

   public void render(TomahawkProjectileEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      poseStack.pushPose();
      float yaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F;
      float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
      poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
      poseStack.mulPose(Axis.ZP.rotationDegrees(pitch));
      if (!entity.isInGround()) {
         float spin = (entity.tickCount + partialTicks) * -35.0F;
         poseStack.mulPose(Axis.ZP.rotationDegrees(spin));
      } else {
         poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0F));
      }

      poseStack.translate(0.0, -0.25, 0.0);
      poseStack.scale(1.2F, 1.2F, 1.2F);
      ItemStack stack = entity.getItem();
      if (stack.isEmpty()) {
         stack = new ItemStack((ItemLike)ModWeaponsGeckolib.TOMAHAWK.get());
      }

      if (stack.is((Item)ModWeapons.SHORT_AXE.get())) {
         poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
      }

      BakedModel model = InventorTableDisplay.getPreviewModel(stack);
      Minecraft.getInstance()
         .getItemRenderer()
         .render(stack, ItemDisplayContext.FIXED, false, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, model);
      poseStack.popPose();
      super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
   }

   public ResourceLocation getTextureLocation(TomahawkProjectileEntity entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }
}

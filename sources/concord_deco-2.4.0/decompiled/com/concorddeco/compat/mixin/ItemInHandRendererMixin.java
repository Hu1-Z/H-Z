package com.concorddeco.compat.mixin;

import com.concorddeco.client.handheld.HandheldItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
   @Inject(method = "renderItem", at = @At("HEAD"))
   private void concordDeco$holdBy(
      LivingEntity entity,
      ItemStack stack,
      ItemDisplayContext context,
      boolean leftHand,
      PoseStack pose,
      MultiBufferSource buffers,
      int light,
      CallbackInfo callback
   ) {
      HandheldItemRenderer.setHolder(entity);
   }

   @Inject(method = "renderItem", at = @At("RETURN"))
   private void concordDeco$letGo(
      LivingEntity entity,
      ItemStack stack,
      ItemDisplayContext context,
      boolean leftHand,
      PoseStack pose,
      MultiBufferSource buffers,
      int light,
      CallbackInfo callback
   ) {
      HandheldItemRenderer.setHolder(null);
   }
}

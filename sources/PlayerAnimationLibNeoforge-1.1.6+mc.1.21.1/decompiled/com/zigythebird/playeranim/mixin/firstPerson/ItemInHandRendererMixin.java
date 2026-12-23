package com.zigythebird.playeranim.mixin.firstPerson;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zigythebird.playeranim.accessors.IAnimatedPlayer;
import com.zigythebird.playeranim.animation.PlayerAnimManager;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
   @Shadow
   private float mainHandHeight;
   @Shadow
   private float offHandHeight;
   @Shadow
   @Final
   private Minecraft minecraft;

   @Inject(
      method = "renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/player/LocalPlayer;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void disableDefaultItemIfNeeded(
      float partialTicks, PoseStack poseStack, BufferSource buffer, LocalPlayer localPlayer, int combinedLight, CallbackInfo ci
   ) {
      if (localPlayer instanceof IAnimatedPlayer player && player.playerAnimLib$getAnimManager().getFirstPersonTransitionProgress() == 1.0F) {
         ci.cancel();
      }
   }

   @Inject(method = "tick()V", at = @At("TAIL"))
   private void disableDefaultItemIfNeeded(CallbackInfo ci) {
      if (this.minecraft.player instanceof IAnimatedPlayer player) {
         PlayerAnimManager manager = player.playerAnimLib$getAnimManager();
         if (manager.getFirstPersonMode() == FirstPersonMode.THIRD_PERSON_MODEL) {
            float progress = 1.0F - manager.getFirstPersonTransitionProgress();
            progress = 0.4F + 0.6F * progress;
            this.mainHandHeight *= progress;
            this.offHandHeight *= progress;
         }
      }
   }

   @Inject(
      method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V"
      ),
      cancellable = true
   )
   private void cancelItemRender(
      LivingEntity entity,
      ItemStack itemStack,
      ItemDisplayContext displayContext,
      boolean leftHand,
      PoseStack poseStack,
      MultiBufferSource buffer,
      int seed,
      CallbackInfo ci
   ) {
      if (entity == Minecraft.getInstance().getCameraEntity()) {
         if (FirstPersonMode.isFirstPersonPass() && entity instanceof IAnimatedPlayer player) {
            FirstPersonConfiguration config = player.playerAnimLib$getAnimManager().getFirstPersonConfiguration();
            if (displayContext != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND && displayContext != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
               if (!config.isShowLeftItem()) {
                  ci.cancel();
               }
            } else if (!config.isShowRightItem()) {
               ci.cancel();
            }
         }
      }
   }
}

package com.raiiiden.packengine.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.packengine.client.ClientUnequipHandler;
import com.raiiiden.packengine.common.item.PackEngineItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
   @Shadow
   private ItemStack mainHandItem;
   private boolean packengine$isPackEngineStack = false;

   @Inject(method = "tick", at = @At("HEAD"))
   private void packengine$presyncMainHand(CallbackInfo ci) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         ItemStack real = mc.player.getMainHandItem();
         ClientUnequipHandler.update(mc.player, real);
         boolean outgoingUnequipPlaying = !ClientUnequipHandler.getPhantomStack().isEmpty();
         boolean incomingHasEquipAnim = real.getItem() instanceof PackEngineItem ai && !ai.getDefinition().equipAnimation().isBlank();
         if (outgoingUnequipPlaying || incomingHasEquipAnim || ClientUnequipHandler.phantomJustExpired()) {
            this.mainHandItem = real;
         }
      }
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void packengine$injectPhantomStack(CallbackInfo ci) {
      ItemStack phantom = ClientUnequipHandler.getPhantomStack();
      if (!phantom.isEmpty()) {
         this.mainHandItem = phantom;
      }
   }

   @Inject(method = "renderArmWithItem", at = @At("HEAD"))
   private void packengine$captureStack(
      AbstractClientPlayer pPlayer,
      float pPartialTicks,
      float pPitch,
      InteractionHand pHand,
      float pSwingProgress,
      ItemStack pStack,
      float pEquippedProgress,
      PoseStack pPoseStack,
      MultiBufferSource pBuffer,
      int pCombinedLight,
      CallbackInfo ci
   ) {
      this.packengine$isPackEngineStack = pStack.getItem() instanceof PackEngineItem;
   }

   @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), ordinal = 2, argsOnly = true)
   private float packengine$suppressSwingAnimation(float pSwingProgress) {
      return this.packengine$isPackEngineStack ? 0.0F : pSwingProgress;
   }

   @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), ordinal = 3, argsOnly = true)
   private float packengine$suppressEquipDip(float pEquippedProgress) {
      return this.packengine$isPackEngineStack ? 0.0F : pEquippedProgress;
   }
}

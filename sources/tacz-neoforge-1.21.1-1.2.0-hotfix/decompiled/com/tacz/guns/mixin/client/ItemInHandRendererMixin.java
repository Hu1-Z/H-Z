package com.tacz.guns.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.client.event.BeforeRenderHandEvent;
import com.tacz.guns.api.client.other.KeepingItemRenderer;
import com.tacz.guns.util.time.GunTime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin implements KeepingItemRenderer {
   @Shadow
   private float mainHandHeight;
   @Shadow
   private float oMainHandHeight;
   @Shadow
   private ItemStack mainHandItem;
   @Unique
   private ItemStack tacz$KeepItem;
   @Unique
   private long tacz$KeepTimeMs;
   @Unique
   private long tacz$KeepTimestamp;
   @Unique
   private long tacz$KeepEpoch = -1L;

   @Inject(method = "renderHandsWithItems", at = @At("HEAD"))
   public void beforeHandRender(
      float pPartialTicks, PoseStack pMatrixStack, BufferSource pBuffer, LocalPlayer pPlayerEntity, int pCombinedLight, CallbackInfo ci
   ) {
      NeoForge.EVENT_BUS.post(new BeforeRenderHandEvent(pMatrixStack));
   }

   @Inject(method = "tick", at = @At("HEAD"))
   public void cancelEquippedProgress(CallbackInfo ci) {
   }

   @Unique
   @Override
   public void keep(ItemStack itemStack, long timeMs) {
      if (this.tacz$KeepItem == null || this.tacz$KeepEpoch != GunTime.epoch() || !GunTime.isWithin(this.tacz$KeepTimestamp, this.tacz$KeepTimeMs)) {
         this.tacz$KeepTimeMs = timeMs;
         this.tacz$KeepTimestamp = GunTime.nowMillis();
         this.tacz$KeepEpoch = GunTime.epoch();
         this.tacz$KeepItem = itemStack;
         this.mainHandItem = itemStack;
      }
   }

   @Override
   public ItemStack getCurrentItem() {
      if (Minecraft.getInstance().player == null) {
         return this.mainHandItem;
      }

      if (this.tacz$KeepItem != null) {
         if (this.tacz$KeepEpoch == GunTime.epoch() && GunTime.isWithin(this.tacz$KeepTimestamp, this.tacz$KeepTimeMs)) {
            return this.tacz$KeepItem;
         }

         this.tacz$KeepItem = null;
      }

      return this.mainHandItem;
   }
}

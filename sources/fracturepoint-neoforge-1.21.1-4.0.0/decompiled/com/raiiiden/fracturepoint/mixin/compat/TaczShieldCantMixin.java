package com.raiiiden.fracturepoint.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.fracturepoint.client.render.ShieldView;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.client.renderer.item.AnimateGeoItemRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.tacz.guns.client.event.FirstPersonRenderEvent", remap = false)
public abstract class TaczShieldCantMixin {
   @WrapOperation(
      method = "onRenderHand",
      remap = false,
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lcom/tacz/guns/client/renderer/item/AnimateGeoItemRenderer;renderFirstPerson(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V"
      )
   )
   private static void fracturepoint$cant(
      AnimateGeoItemRenderer<?, ?> renderer,
      LocalPlayer player,
      ItemStack stack,
      ItemDisplayContext context,
      PoseStack poseStack,
      MultiBufferSource buffers,
      int light,
      float partialTick,
      Operation<Void> original
   ) {
      boolean canted = ShieldView.cant(poseStack, IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(partialTick));
      original.call(new Object[]{renderer, player, stack, context, poseStack, buffers, light, partialTick});
      if (canted) {
         poseStack.popPose();
      }
   }
}

package com.raiiiden.fracturepoint.mixin.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.fracturepoint.client.render.ShieldView;
import com.tacz.guns.client.model.functional.LeftHandRender;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = {"com.tacz.guns.client.model.functional.LeftHandRender", "com.tacz.guns.client.model.functional.RightHandRender"}, remap = false)
public abstract class TaczShieldHandMixin {
   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void fracturepoint$hideShieldHand(
      PoseStack poseStack, VertexConsumer buffer, ItemDisplayContext context, int light, int overlay, MultiBufferSource buffers, CallbackInfo ci
   ) {
      if (context.firstPerson() && ShieldView.hideHand(this instanceof LeftHandRender)) {
         ci.cancel();
      }
   }
}

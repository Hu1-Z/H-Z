package com.concorddeco.compat.mixin;

import com.concorddeco.client.GunPose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "com.tacz.guns.client.model.bedrock.BedrockModel", remap = false)
public abstract class TaczModelBufferMixin {
   @ModifyVariable(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFF)V",
      at = @At("STORE"),
      ordinal = 0,
      require = 0
   )
   private VertexConsumer concordDeco$measure(VertexConsumer buffer) {
      VertexConsumer measure = GunPose.measuring();
      return measure != null ? measure : buffer;
   }
}

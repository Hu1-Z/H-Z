package org.admany.taczt.platform.v21.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.admany.taczt.platform.v21.PlatformMods;
import org.admany.taczt.platform.v21.client.FixedModelCulling;
import org.admany.taczt.platform.v21.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockModel.class, remap = false)
public abstract class FixedModelCullingMixin {
   private static final String TACZT$RENDER = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFF)V";

   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFF)V",
      at = @At("HEAD")
   )
   private void taczt$beginFixedCulling(
      PoseStack pose, ItemDisplayContext context, RenderType type, int light, int overlay, float red, float green, float blue, float alpha, CallbackInfo ci
   ) {
      boolean fixed = context == ItemDisplayContext.FIXED
         && !GpuGunRenderer.isRenderingItemFrame()
         && !PlatformMods.get().isLoaded("oculus")
         && !PlatformMods.get().isLoaded("iris");
      FixedModelCulling.enter(fixed, RenderSystem.getProjectionMatrix());
   }

   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFF)V",
      at = @At("RETURN")
   )
   private void taczt$endFixedCulling(
      PoseStack pose, ItemDisplayContext context, RenderType type, int light, int overlay, float red, float green, float blue, float alpha, CallbackInfo ci
   ) {
      FixedModelCulling.leave();
   }
}

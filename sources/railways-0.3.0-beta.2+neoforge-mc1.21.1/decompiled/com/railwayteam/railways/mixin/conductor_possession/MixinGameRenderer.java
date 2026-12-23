package com.railwayteam.railways.mixin.conductor_possession;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.railwayteam.railways.content.conductor.ClientHandler;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class MixinGameRenderer {
   @Shadow
   @Final
   Minecraft minecraft;

   @Shadow
   abstract void loadEffect(ResourceLocation var1);

   @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
   private void railways$bobView(PoseStack matrixStack, float partialTicks, CallbackInfo ci) {
      if (this.minecraft.getCameraEntity() instanceof ConductorEntity conductor) {
         float var8 = conductor.walkDist - conductor.walkDistO;
         float g = -(conductor.walkDist + var8 * partialTicks);
         float h = Mth.lerp(partialTicks, conductor.oBob, conductor.bob);
         matrixStack.translate(Mth.sin(g * (float) Math.PI) * h * 0.5F, -Math.abs(Mth.cos(g * (float) Math.PI) * h), 0.0);
         matrixStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(g * (float) Math.PI) * h * 3.0F));
         matrixStack.mulPose(Axis.XP.rotationDegrees(Math.abs(Mth.cos(g * (float) Math.PI - 0.2F) * h) * 5.0F));
         ci.cancel();
      }
   }

   @Inject(method = "checkEntityPostEffect", at = @At("RETURN"))
   private void railways$checkEntityPostEffect(Entity entity, CallbackInfo ci) {
   }

   @Inject(method = "shouldRenderBlockOutline", at = @At("HEAD"), cancellable = true)
   private void railways$shouldRenderBlockOutline(CallbackInfoReturnable<Boolean> cir) {
      if (ClientHandler.isPlayerMountedOnCamera()) {
         boolean flag = !this.minecraft.options.hideGui;
         HitResult hitresult = this.minecraft.hitResult;
         if (hitresult != null && hitresult.getType() == Type.BLOCK && this.minecraft.level != null && hitresult instanceof BlockHitResult blockHitResult) {
            flag &= ConductorEntity.canSpyInteract(this.minecraft.level.getBlockState(blockHitResult.getBlockPos()));
         } else {
            flag = false;
         }

         cir.setReturnValue(flag);
      }
   }
}

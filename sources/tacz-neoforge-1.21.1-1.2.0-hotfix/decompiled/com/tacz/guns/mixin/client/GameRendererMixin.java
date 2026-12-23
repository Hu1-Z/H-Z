package com.tacz.guns.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.client.event.RenderItemInHandBobEvent;
import com.tacz.guns.api.client.event.RenderLevelBobEvent;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.client.renderer.other.GunHurtBobTweak;
import com.tacz.guns.client.renderer.scope.ScopeLensRenderer;
import com.tacz.guns.config.client.RenderConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   @Unique
   private boolean tacz$useFovSetting;

   @Inject(method = "renderLevel", at = @At("HEAD"))
   private void tacz$beginScopeFrame(DeltaTracker deltaTracker, CallbackInfo ci) {
      ScopeLensRenderer.beginFrame();
   }

   @Inject(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", ordinal = 2)
   )
   private void tacz$drawShaderScopeLenses(DeltaTracker deltaTracker, CallbackInfo ci) {
      ScopeLensRenderer.render();
   }

   @Inject(
      method = "renderItemInHand",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderScreenEffect(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;)V"
      )
   )
   private void tacz$drawVanillaScopeLenses(Camera camera, float partialTicks, Matrix4f projectionMatrix, CallbackInfo ci) {
      ScopeLensRenderer.render();
   }

   @Shadow
   public abstract Minecraft getMinecraft();

   @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
   public void onBobHurt(PoseStack pMatrixStack, float pPartialTicks, CallbackInfo ci) {
      if (this.getMinecraft().getCameraEntity() instanceof LocalPlayer player
         && !player.isDeadOrDying()
         && GunHurtBobTweak.onHurtBobTweak(player, pMatrixStack, pPartialTicks)) {
         ci.cancel();
      } else {
         boolean cancel;
         if (!this.tacz$useFovSetting) {
            cancel = ((RenderItemInHandBobEvent.BobHurt)NeoForge.EVENT_BUS.post(new RenderItemInHandBobEvent.BobHurt())).isCanceled();
         } else {
            cancel = ((RenderLevelBobEvent.BobHurt)NeoForge.EVENT_BUS.post(new RenderLevelBobEvent.BobHurt())).isCanceled();
         }

         if (cancel) {
            ci.cancel();
         }
      }
   }

   @ModifyArg(
      method = "bobHurt",
      at = @At(value = "INVOKE", target = "Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal = 2),
      index = 0
   )
   private float tacz$scaleHeldGunHurtTilt(float angle) {
      Minecraft minecraft = this.getMinecraft();
      if (minecraft.options.getCameraType().isFirstPerson()
         && minecraft.getCameraEntity() instanceof LocalPlayer player
         && !player.isDeadOrDying()
         && player.getMainHandItem().getItem() instanceof AbstractGunItem) {
         float frontBackWeight = Math.abs(Mth.sin(player.getHurtDir() * (float) (Math.PI / 180.0)));
         float directionMultiplier = 1.0F - 0.5F * frontBackWeight;
         return angle * ((Double)RenderConfig.GUN_HURT_BOB_MULTIPLIER.get()).floatValue() * directionMultiplier;
      } else {
         return angle;
      }
   }

   @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
   public void onBobView(PoseStack pMatrixStack, float pPartialTicks, CallbackInfo ci) {
      boolean cancel;
      if (!this.tacz$useFovSetting) {
         cancel = ((RenderItemInHandBobEvent.BobView)NeoForge.EVENT_BUS.post(new RenderItemInHandBobEvent.BobView())).isCanceled();
      } else {
         cancel = ((RenderLevelBobEvent.BobView)NeoForge.EVENT_BUS.post(new RenderLevelBobEvent.BobView())).isCanceled();
      }

      if (cancel) {
         ci.cancel();
      }
   }

   @Inject(method = "getFov", at = @At("HEAD"))
   public void switchRenderType(Camera pActiveRenderInfo, float pPartialTicks, boolean pUseFOVSetting, CallbackInfoReturnable<Double> cir) {
      this.tacz$useFovSetting = pUseFOVSetting;
   }
}

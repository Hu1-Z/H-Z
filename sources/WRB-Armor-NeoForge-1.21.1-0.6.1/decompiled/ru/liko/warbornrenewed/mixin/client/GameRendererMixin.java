package ru.liko.warbornrenewed.mixin.client;

import javax.annotation.Nullable;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.liko.warbornrenewed.client.shader.VisionShaderManager;
import ru.liko.warbornrenewed.client.shader.VisionShaderRegistry;

@OnlyIn(Dist.CLIENT)
@Mixin(GameRenderer.class)
public class GameRendererMixin {
   @Shadow
   @Nullable
   private PostChain postEffect;

   @Inject(method = "renderLevel", at = @At("TAIL"))
   private void warbornrenewed$applyVisionShader(DeltaTracker deltaTracker, CallbackInfo ci) {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null && mc.level != null && mc.player != null) {
         VisionShaderManager.processShaders(mc);
      }
   }

   @Inject(method = "checkEntityPostEffect", at = @At("HEAD"), cancellable = true)
   private void warbornrenewed$keepVisionShader(Entity entity, CallbackInfo ci) {
      if (this.warbornrenewed$isVisionPostEffectActive() && this.warbornrenewed$isWarbornEffect(this.postEffect)) {
         ci.cancel();
      }
   }

   @Inject(method = "shutdownEffect", at = @At("HEAD"), cancellable = true)
   private void warbornrenewed$preventExternalShutdown(CallbackInfo ci) {
      if (this.warbornrenewed$isVisionPostEffectActive()
         && !VisionShaderRegistry.getInstance().isInternalShutdownInProgress()
         && this.warbornrenewed$isWarbornEffect(this.postEffect)) {
         ci.cancel();
      }
   }

   @Unique
   private boolean warbornrenewed$isVisionPostEffectActive() {
      return VisionShaderRegistry.getInstance().isShaderActive();
   }

   @Unique
   private boolean warbornrenewed$isWarbornEffect(@Nullable PostChain effect) {
      if (effect == null) {
         return false;
      }

      String effectName = effect.toString();
      return effectName == null ? false : effectName.contains("warbornrenewed");
   }
}

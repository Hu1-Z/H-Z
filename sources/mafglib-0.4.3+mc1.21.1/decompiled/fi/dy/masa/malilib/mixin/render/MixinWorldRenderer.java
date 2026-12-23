package fi.dy.masa.malilib.mixin.render;

import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.event.RenderEventHandler;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class MixinWorldRenderer {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Inject(
      method = "renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
      at = @At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/renderer/LevelRenderer;renderSnowAndRain(Lnet/minecraft/client/renderer/LightTexture;FDDD)V"
      )
   )
   private void onRenderWorldLastNormal(
      DeltaTracker tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightTexture lightmapTextureManager,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      CallbackInfo ci
   ) {
      ((RenderEventHandler)RenderEventHandler.getInstance()).onRenderWorldLast(matrix4f, matrix4f2, this.minecraft);
   }

   @Inject(
      method = "renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
      slice = @Slice(
         from = @At(
            value = "FIELD",
            ordinal = 1,
            target = "Lnet/minecraft/client/renderer/RenderStateShard;WEATHER_TARGET:Lnet/minecraft/client/renderer/RenderStateShard$OutputStateShard;",
            opcode = 178
         ),
         to = @At(
            value = "INVOKE",
            ordinal = 1,
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderSnowAndRain(Lnet/minecraft/client/renderer/LightTexture;FDDD)V"
         )
      ),
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/PostChain;process(F)V")
   )
   private void onRenderWorldLastFabulous(
      DeltaTracker tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightTexture lightmapTextureManager,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      CallbackInfo ci
   ) {
      ((RenderEventHandler)RenderEventHandler.getInstance()).onRenderWorldLast(matrix4f, matrix4f2, this.minecraft);
   }

   @Inject(method = "allChanged()V", at = @At("HEAD"))
   private void malilib_verifyRenderTransparencyFix(CallbackInfo ci) {
      if (MaLiLibConfigs.Generic.RENDER_TRANSPARENCY_FIX.getBooleanValue() && Minecraft.useShaderTransparency()) {
         this.minecraft.options.graphicsMode().set(GraphicsStatus.FANCY);
      }
   }
}

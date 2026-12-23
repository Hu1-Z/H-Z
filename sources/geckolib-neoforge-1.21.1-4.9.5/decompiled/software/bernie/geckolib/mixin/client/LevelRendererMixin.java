package software.bernie.geckolib.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.util.helper.LevelRendererGeckoLibAccess;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin implements LevelRendererGeckoLibAccess {
   @Shadow
   private int renderedEntities;
   @Unique
   private boolean geckolib$renderingWorld = false;

   @Override
   public boolean geckolib$isRenderingInWorld() {
      return this.geckolib$renderingWorld;
   }

   @Inject(method = "renderLevel", at = @At("HEAD"))
   public void geckolib$captureRenderedEntities(
      DeltaTracker deltaTracker,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightTexture lightTexture,
      Matrix4f frustumMatrix,
      Matrix4f projectionMatrix,
      CallbackInfo ci
   ) {
      int renderedEntityCount = this.renderedEntities;
      MathParser.setVariable("query.actor_count", () -> renderedEntityCount);
      this.geckolib$renderingWorld = true;
   }

   @Inject(method = "renderLevel", at = @At("RETURN"))
   public void geckolib$markWorldRenderEnd(
      DeltaTracker deltaTracker,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightTexture lightTexture,
      Matrix4f frustumMatrix,
      Matrix4f projectionMatrix,
      CallbackInfo ci
   ) {
      this.geckolib$renderingWorld = false;
   }
}

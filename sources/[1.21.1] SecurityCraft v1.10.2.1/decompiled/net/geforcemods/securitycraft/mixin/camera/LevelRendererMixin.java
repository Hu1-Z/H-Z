package net.geforcemods.securitycraft.mixin.camera;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.geforcemods.securitycraft.compat.ium.IumCompat;
import net.geforcemods.securitycraft.entity.camera.CameraViewAreaExtension;
import net.geforcemods.securitycraft.entity.camera.FrameFeedHandler;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LevelRenderer.class, priority = 1100)
public class LevelRendererMixin {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   private SectionRenderDispatcher sectionRenderDispatcher;
   @Shadow
   private ClientLevel level;

   @WrapWithCondition(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ViewArea;repositionCamera(DD)V"))
   private boolean securitycraft$shouldRepositionCamera(ViewArea viewArea, double x, double z) {
      return !PlayerUtils.isPlayerMountedOnCamera(this.minecraft.player);
   }

   @Inject(method = "setupRender", at = @At("HEAD"), cancellable = true)
   private void securitycraft$onSetupRender(Camera camera, Frustum frustum, boolean hasCapturedFrustum, boolean isSpectator, CallbackInfo ci) {
      if (FrameFeedHandler.isCapturingCamera() && !IumCompat.isActive()) {
         ci.cancel();
      }
   }

   @Inject(
      method = "allChanged",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SectionOcclusionGraph;waitAndReset(Lnet/minecraft/client/renderer/ViewArea;)V")
   )
   private void securitycraft$onAllChanged(CallbackInfo ci) {
      CameraViewAreaExtension.allChanged(this.sectionRenderDispatcher, this.level);
   }

   @Inject(method = "isSectionCompiled", at = @At("HEAD"), cancellable = true)
   private void securitycraft$onIsSectionCompiled(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      if (FrameFeedHandler.isCapturingCamera()) {
         SectionPos sectionPos = SectionPos.of(pos);
         RenderSection renderSection = CameraViewAreaExtension.rawFetch(sectionPos.x(), sectionPos.y(), sectionPos.z(), false);
         if (renderSection != null && renderSection.compiled.get() != CompiledSection.UNCOMPILED) {
            cir.setReturnValue(true);
         }
      }
   }

   @ModifyVariable(
      method = "renderLevel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/FogRenderer;setupColor(Lnet/minecraft/client/Camera;FLnet/minecraft/client/multiplayer/ClientLevel;IF)V"
      ),
      ordinal = 1
   )
   private float securitycraft$modifyFogRenderDistance(float original) {
      return FrameFeedHandler.isCapturingCamera() ? FrameFeedHandler.getFrameFeedViewDistance(null) * 16 : original;
   }
}

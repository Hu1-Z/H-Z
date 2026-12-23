package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.core_rendering.AxiomBlending;
import com.moulberry.axiom.core_rendering.AxiomGpuTexture;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.ImageReferenceWindows;
import com.moulberry.axiom.utils.FramebufferUtils;
import com.moulberry.axiom.utils.WindowSizeTracker;
import net.minecraft.class_1041;
import net.minecraft.class_276;
import net.minecraft.class_310;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = class_310.class, priority = 900)
public class MixinMinecraftComposite {
   @Unique
   private class_276 compositeRenderTarget = null;

   @WrapOperation(method = "method_1523", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_276;method_1237(II)V"))
   public void runTick_blitToScreen(class_276 instance, int inWidth, int inHeight, Operation<Void> original) {
      if (RenderSystem.isOnRenderThread()) {
         EditorUI.drawOverlay();
      }

      boolean isEditorActive = EditorUI.isActive();
      if ((isEditorActive || ImageReferenceWindows.hasReferenceInGameUI()) && EditorUI.compositeOnTop != null) {
         class_1041 window = class_310.method_1551().method_22683();
         int framebufferWidth = WindowSizeTracker.getWidth(window);
         int framebufferHeight = WindowSizeTracker.getHeight(window);
         int[] lastViewport = new int[4];
         GL11.glGetIntegerv(2978, lastViewport);
         this.compositeRenderTarget = FramebufferUtils.resizeOrCreateFramebuffer(this.compositeRenderTarget, framebufferWidth, framebufferHeight, false);
         FramebufferUtils.clear(this.compositeRenderTarget, 0);
         AxiomGpuTexture textureView = new AxiomGpuTexture(instance.method_30277());
         if (!isEditorActive) {
            FramebufferUtils.blitTo(textureView, this.compositeRenderTarget, 0.0F, 0.0F, 1.0F, 1.0F, null);
         } else if (EditorUI.frameWidth > 1 && EditorUI.frameHeight > 1) {
            float frameTop = (float)EditorUI.frameY / EditorUI.viewportSizeY;
            float frameLeft = (float)EditorUI.frameX / EditorUI.viewportSizeX;
            float frameWidth = (float)EditorUI.frameWidth / EditorUI.viewportSizeX;
            float frameHeight = (float)EditorUI.frameHeight / EditorUI.viewportSizeY;
            FramebufferUtils.blitTo(textureView, this.compositeRenderTarget, frameLeft, frameTop, frameLeft + frameWidth, frameTop + frameHeight, null);
         }

         FramebufferUtils.blitTo(
            new AxiomGpuTexture(EditorUI.compositeOnTop.method_30277()),
            this.compositeRenderTarget,
            0.0F,
            0.0F,
            1.0F,
            1.0F,
            AxiomBlending.ONE_ONE_MINUS_SRC_ALPHA
         );
         GlStateManager._viewport(0, 0, framebufferWidth, framebufferHeight);
         original.call(new Object[]{this.compositeRenderTarget, framebufferWidth, framebufferHeight});
         GlStateManager._viewport(lastViewport[0], lastViewport[1], lastViewport[2], lastViewport[3]);
      } else {
         original.call(new Object[]{instance, inWidth, inHeight});
      }
   }
}

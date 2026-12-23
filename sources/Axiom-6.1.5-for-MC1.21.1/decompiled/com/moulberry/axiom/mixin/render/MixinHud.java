package com.moulberry.axiom.mixin.render;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ContextMenuManager;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.MouseHandledBy;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.screen.SwitchHotbarScreen;
import net.minecraft.class_1799;
import net.minecraft.class_239;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_329.class)
public abstract class MixinHud {
   @Shadow
   @Final
   private class_310 field_2035;
   @Shadow
   private class_1799 field_2031;
   @Shadow
   private int field_2040;
   @Unique
   private int builderToolHighlight = -1;
   @Unique
   private int builderToolHighlightTimer = 0;

   @Inject(method = "method_1753", at = @At("HEAD"))
   public void render(class_332 graphics, class_9779 deltaTracker, CallbackInfo ci) {
      float tickDelta = deltaTracker.method_60637(false);
      if (AxiomClient.isAxiomActive()) {
         int screenWidth = graphics.method_51421();
         int screenHeight = graphics.method_51443();
         ScreenRenderHook.renderFirst(graphics, screenWidth, screenHeight, tickDelta);
      }
   }

   @Inject(method = "method_1736", at = @At("HEAD"), cancellable = true)
   public void renderCrosshair(class_332 guiGraphics, class_9779 deltaTracker, CallbackInfo ci) {
      if (AxiomClient.isAxiomActive()) {
         if (ContextMenuManager.getInstance().isActive()) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_17534", at = @At("HEAD"), cancellable = true)
   public void canRenderCrosshairForSpectator(class_239 hitResult, CallbackInfoReturnable<Boolean> cir) {
      if (EditorUI.isActive() && EditorUI.imguiWindower.getMouseHandledBy() == MouseHandledBy.GAME) {
         cir.setReturnValue(true);
      }
   }

   @WrapWithCondition(
      method = "method_1759",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_52706(Lnet/minecraft/class_2960;IIII)V", ordinal = 1)
   )
   public boolean blitSelectedHotbar(class_332 instance, class_2960 resourceLocation, int i, int j, int k, int l) {
      return !BuilderToolManager.isToolSlotActive() && !DisplayEntityManipulator.hasActiveGizmo() && !MarkerEntityManipulator.hasActiveGizmo();
   }

   @Inject(method = "method_1759", at = @At("HEAD"), cancellable = true)
   public void renderHotbar(class_332 guiGraphics, class_9779 deltaTracker, CallbackInfo ci) {
      float tickDelta = deltaTracker.method_60637(false);
      if (AxiomClient.isAxiomActive()) {
         if (EditorUI.isActive()) {
            ci.cancel();
         } else {
            if (ContextMenuManager.getInstance().getActiveScreen() instanceof SwitchHotbarScreen) {
               ci.cancel();
            } else {
               int screenWidth = guiGraphics.method_51421();
               int screenHeight = guiGraphics.method_51443();
               ScreenRenderHook.renderHotbar(guiGraphics, screenWidth, screenHeight, tickDelta);
            }
         }
      }
   }

   @Inject(method = "method_1748()V", at = @At("RETURN"))
   public void tick(CallbackInfo ci) {
      if (BuilderToolManager.isToolSlotActive()) {
         this.field_2031 = class_1799.field_8037;
         this.field_2040 = 0;
         int selected = BuilderToolManager.getToolSlotSelected();
         if (this.builderToolHighlight != selected) {
            this.builderToolHighlight = selected;
            this.builderToolHighlightTimer = (int)(40.0 * (Double)this.field_2035.field_1690.method_48191().method_41753());
         }

         if (this.builderToolHighlightTimer > 0) {
            this.builderToolHighlightTimer--;
         }
      } else {
         this.builderToolHighlight = -1;
         this.builderToolHighlightTimer = 0;
      }
   }

   @Inject(method = "method_1749", at = @At("HEAD"), cancellable = true)
   public void renderSelectedItemName(class_332 guiGraphics, CallbackInfo ci) {
      if (!EditorUI.isActive() && !DisplayEntityManipulator.hasActiveGizmo() && !MarkerEntityManipulator.hasActiveGizmo()) {
         if (BuilderToolManager.isToolSlotActive()) {
            ci.cancel();
            if (this.builderToolHighlightTimer > 0 && this.builderToolHighlight >= 0) {
               int screenWidth = guiGraphics.method_51421();
               int screenHeight = guiGraphics.method_51443();
               class_2561 component = class_2561.method_43470(BuilderToolManager.getToolName(this.builderToolHighlight));
               int width = this.field_2035.field_1772.method_27525(component);
               int x = (screenWidth - width) / 2;
               int y = screenHeight - 59;
               if (!this.field_2035.field_1761.method_2908()) {
                  y += 14;
               }

               int opacity = (int)(this.builderToolHighlightTimer * 256.0F / 10.0F);
               if (opacity > 255) {
                  opacity = 255;
               }

               if (opacity > 0) {
                  guiGraphics.method_25294(x - 2, y - 2, x + width + 2, y + 9 + 2, this.field_2035.field_1690.method_19344(0));
                  guiGraphics.method_27535(this.field_2035.field_1772, component, x, y, 16777215 | opacity << 24);
               }
            }
         }
      } else {
         ci.cancel();
      }
   }
}

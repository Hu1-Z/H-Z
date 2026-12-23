package com.moulberry.axiom.mixin;

import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.hooks.WindowExt;
import com.moulberry.axiom.utils.WindowSizeTracker;
import net.minecraft.class_1041;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1041.class)
public abstract class MixinWindow implements WindowExt {
   @Shadow
   private int field_5181;
   @Shadow
   private int field_5196;
   @Shadow
   private int field_5182;
   @Shadow
   private int field_5197;
   @Shadow
   private double field_5179;
   @Shadow
   private int field_5180;
   @Shadow
   private int field_5194;

   @Shadow
   protected abstract void method_4488(long var1, int var3, int var4);

   @Shadow
   protected abstract void method_4504(long var1, int var3, int var4);

   @Override
   public void axiom$resize(int width, int height) {
      this.method_4488(((class_1041)this).method_4490(), width, height);
   }

   @Override
   public void axiom$resizeFramebuffer(int width, int height) {
      this.method_4504(((class_1041)this).method_4490(), width, height);
   }

   @Unique
   private float calculateWidthScaleFactor() {
      return Math.max(0.125F, Math.min(8.0F, (float)this.field_5181 / this.field_5182));
   }

   @Unique
   private float calculateHeightScaleFactor() {
      return Math.max(0.125F, Math.min(8.0F, (float)this.field_5196 / this.field_5197));
   }

   @Inject(method = "method_4489", at = @At("HEAD"), cancellable = true)
   public void getWidth(CallbackInfoReturnable<Integer> cir) {
      if (EditorUI.isActive()) {
         cir.setReturnValue(EditorUI.getNewGameWidth(this.calculateWidthScaleFactor()));
      }
   }

   @Inject(method = "method_4506", at = @At("HEAD"), cancellable = true)
   public void getHeight(CallbackInfoReturnable<Integer> cir) {
      if (EditorUI.isActive()) {
         cir.setReturnValue(EditorUI.getNewGameHeight(this.calculateHeightScaleFactor()));
      }
   }

   @Inject(method = "method_4480", at = @At("HEAD"), cancellable = true)
   public void getScreenWidth(CallbackInfoReturnable<Integer> cir) {
      if (EditorUI.isActive()) {
         cir.setReturnValue(EditorUI.getNewGameWidth(1.0F));
      }
   }

   @Inject(method = "method_4507", at = @At("HEAD"), cancellable = true)
   public void getScreenHeight(CallbackInfoReturnable<Integer> cir) {
      if (EditorUI.isActive()) {
         cir.setReturnValue(EditorUI.getNewGameHeight(1.0F));
      }
   }

   @Inject(method = "method_4488", at = @At("HEAD"), cancellable = true)
   public void onResizeInject(CallbackInfo ci) {
      WindowSizeTracker.dirty();
   }

   @Inject(method = "method_4476", at = @At("HEAD"), cancellable = true)
   public void calculateScale(int scale, boolean forceEven, CallbackInfoReturnable<Integer> cir) {
      if (EditorUI.isActive()) {
         int fbw = EditorUI.getNewGameWidth(this.calculateWidthScaleFactor());
         int fbh = EditorUI.getNewGameHeight(this.calculateHeightScaleFactor());
         int j = 1;

         while (j != scale && j < fbw && j < fbh && fbw / (j + 1) >= 320 && fbh / (j + 1) >= 240) {
            j++;
         }

         if (forceEven && j % 2 != 0) {
            j++;
         }

         cir.setReturnValue(j);
      }
   }

   @Inject(method = "method_15997", at = @At("HEAD"), cancellable = true)
   public void setGuiScale(double d, CallbackInfo ci) {
      if (EditorUI.isActive()) {
         int fbw = EditorUI.getNewGameWidth(this.calculateWidthScaleFactor());
         int fbh = EditorUI.getNewGameHeight(this.calculateHeightScaleFactor());
         this.field_5179 = d;
         int i = (int)(fbw / d);
         this.field_5180 = fbw / d > i ? i + 1 : i;
         int j = (int)(fbh / d);
         this.field_5194 = fbh / d > j ? j + 1 : j;
         ci.cancel();
      }
   }
}

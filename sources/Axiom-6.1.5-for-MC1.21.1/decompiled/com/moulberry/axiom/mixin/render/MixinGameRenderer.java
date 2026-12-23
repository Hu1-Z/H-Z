package com.moulberry.axiom.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.GeneralGameFeatures;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.hooks.GameRendererExt;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_3965;
import net.minecraft.class_757;
import net.minecraft.class_239.class_240;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_757.class)
public abstract class MixinGameRenderer implements GameRendererExt {
   @Shadow
   @Final
   class_310 field_4015;

   @Shadow
   public abstract void method_3203();

   @WrapOperation(method = "method_3192", at = @At(value = "FIELD", target = "Lnet/minecraft/class_315;field_1837:Z", opcode = 180))
   public boolean getPauseOnLostFocus(class_315 instance, Operation<Boolean> original) {
      return !EditorUI.isActive() && (Boolean)original.call(new Object[]{instance});
   }

   @Inject(method = "method_3172", at = @At("HEAD"), cancellable = true)
   public void renderItemInHand(CallbackInfo ci) {
      if (EditorUI.isActive()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_3190(F)V", at = @At("HEAD"), cancellable = true)
   public void pickHead(float f, CallbackInfo ci) {
      GeneralGameFeatures.injectPickHead(this.field_4015, f, ci);
   }

   @Inject(method = "method_3190(F)V", at = @At("RETURN"))
   public void pickReturn(float f, CallbackInfo ci) {
      GeneralGameFeatures.injectPickReturn(this.field_4015, f, ci);
   }

   @Inject(method = "method_3202", at = @At("HEAD"), cancellable = true)
   public void shouldRenderBlockOutline(CallbackInfoReturnable<Boolean> cir) {
      if (EditorUI.isActive()) {
         cir.setReturnValue(false);
      } else if (DisplayEntityManipulator.hoveredGizmoPart()) {
         cir.setReturnValue(false);
      } else if (MarkerEntityManipulator.hoveredGizmoPart()) {
         cir.setReturnValue(false);
      }

      if (BuilderToolManager.isToolSlotActive()) {
         class_239 hitResult = this.field_4015.field_1765;
         cir.setReturnValue(
            hitResult != null
               && hitResult.method_17783() == class_240.field_1332
               && BuilderToolManager.shouldRenderBlockOutline(((class_3965)hitResult).method_17777())
         );
      }
   }
}

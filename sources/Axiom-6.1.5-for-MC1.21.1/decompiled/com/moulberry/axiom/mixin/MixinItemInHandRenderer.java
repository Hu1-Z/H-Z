package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import net.minecraft.class_1799;
import net.minecraft.class_746;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_759.class)
public class MixinItemInHandRenderer {
   @Shadow
   private class_1799 field_4047;
   @Shadow
   private float field_4043;

   @WrapOperation(method = "method_3220", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_746;method_6047()Lnet/minecraft/class_1799;"))
   public class_1799 getMainHandItem(class_746 localPlayer, Operation<class_1799> original) {
      boolean noHeldItem = BuilderToolManager.isToolSlotActive() || DisplayEntityManipulator.hasActiveGizmo() || MarkerEntityManipulator.hasActiveGizmo();
      return noHeldItem ? class_1799.field_8037 : (class_1799)original.call(new Object[]{localPlayer});
   }

   @Inject(method = "method_3220", at = @At("RETURN"))
   public void tickEnd(CallbackInfo ci) {
      boolean noHeldItem = BuilderToolManager.isToolSlotActive() || DisplayEntityManipulator.hasActiveGizmo() || MarkerEntityManipulator.hasActiveGizmo();
      if (noHeldItem && this.field_4047.method_7960()) {
         this.field_4043 = 0.0F;
      }
   }
}

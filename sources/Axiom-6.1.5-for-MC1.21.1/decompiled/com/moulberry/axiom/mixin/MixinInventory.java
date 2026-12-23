package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.HotbarManager;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1661.class)
public class MixinInventory {
   @Shadow
   public int field_7545;

   @Inject(method = "method_7373", at = @At("HEAD"), cancellable = true)
   public void swapPaintHead(double d, CallbackInfo ci) {
      if (EditorUI.isActive()) {
         ci.cancel();
      }

      int dir = (int)Math.signum(d);
      int newSelected = this.field_7545 - dir;
      if (newSelected < 0) {
         newSelected += 9;
      }

      if (newSelected >= 9) {
         newSelected -= 9;
      }

      int overrideSlot = BuilderToolManager.scroll(this.field_7545, newSelected, dir);
      if (overrideSlot >= 0) {
         this.field_7545 = overrideSlot;
         ci.cancel();
      }
   }

   @WrapOperation(method = "method_7374", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1661;method_7395(Lnet/minecraft/class_1799;)I"))
   public int setPickedItem(class_1661 instance, class_1799 itemStack, Operation<Integer> original) {
      int slot = (Integer)original.call(new Object[]{instance, itemStack});
      if (Axiom.configuration.contextMenu.autoSwapToOtherHotbarWithItem && slot == -1) {
         int matchingHotbar = HotbarManager.findHotbarWithMatchingItem(itemStack);
         if (matchingHotbar >= 0) {
            ScreenRenderHook.setOverlayText(class_2561.method_43470("Switched to hotbar " + (matchingHotbar + 1)));
            HotbarManager.setActiveHotbarIndex(matchingHotbar);
            slot = (Integer)original.call(new Object[]{instance, itemStack});
         }
      }

      return slot;
   }
}

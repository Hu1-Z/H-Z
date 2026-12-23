package com.moulberry.axiom.mixin;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_437;
import net.minecraft.class_3675.class_307;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_304.class)
public class MixinKeyMapping {
   @Inject(method = "method_1434", at = @At("HEAD"), cancellable = true)
   public void isDown(CallbackInfoReturnable<Boolean> cir) {
      if (EditorUI.isActive()) {
         if (EditorUI.getIO().getWantTextInput()) {
            cir.setReturnValue(false);
            return;
         }

         class_304 thisMapping = (class_304)this;
         class_307 type = thisMapping.field_1655.method_1442();
         int value = thisMapping.field_1655.method_1444();
         if (Keybinds.hasShiftCtrl
            && type == class_307.field_1668
            && (value == 340 || value == 344)
            && VersionUtilsClient.wasteFirstBoolean(class_310.method_1551(), class_437.method_25441())) {
            cir.setReturnValue(false);
            return;
         }

         if (Keybinds.hasShiftAlt
            && type == class_307.field_1668
            && (value == 340 || value == 344)
            && VersionUtilsClient.wasteFirstBoolean(class_310.method_1551(), class_437.method_25443())) {
            cir.setReturnValue(false);
            return;
         }

         class_315 options = class_310.method_1551().field_1690;
         if (!Axiom.configuration.keybinds.useVanillaMovement) {
            if (thisMapping == options.field_1867) {
               cir.setReturnValue(Keybinds.MOVE_QUICK.isDownIgnoreMods());
            } else if (thisMapping == options.field_1894) {
               cir.setReturnValue(Keybinds.MOVE_FORWARD.isDownIgnoreMods());
            } else if (thisMapping == options.field_1913) {
               cir.setReturnValue(Keybinds.MOVE_LEFT.isDownIgnoreMods());
            } else if (thisMapping == options.field_1881) {
               cir.setReturnValue(Keybinds.MOVE_BACKWARD.isDownIgnoreMods());
            } else if (thisMapping == options.field_1849) {
               cir.setReturnValue(Keybinds.MOVE_RIGHT.isDownIgnoreMods());
            } else if (thisMapping == options.field_1903) {
               cir.setReturnValue(Keybinds.MOVE_UP.isDownIgnoreMods());
            } else if (thisMapping == options.field_1832) {
               cir.setReturnValue(Keybinds.MOVE_DOWN.isDownIgnoreMods());
            }
         }
      }
   }

   @Inject(method = "method_1436", at = @At("HEAD"), cancellable = true)
   public void isPressed(CallbackInfoReturnable<Boolean> cir) {
      if (EditorUI.isActive()) {
         class_315 options = class_310.method_1551().field_1690;
         if (!Axiom.configuration.keybinds.useVanillaMovement) {
            if (this == options.field_1867) {
               cir.setReturnValue(Keybinds.MOVE_QUICK.isPressedIgnoreMods(false));
            } else if (this == options.field_1894) {
               cir.setReturnValue(Keybinds.MOVE_FORWARD.isPressedIgnoreMods(false));
            } else if (this == options.field_1913) {
               cir.setReturnValue(Keybinds.MOVE_LEFT.isPressedIgnoreMods(false));
            } else if (this == options.field_1881) {
               cir.setReturnValue(Keybinds.MOVE_BACKWARD.isPressedIgnoreMods(false));
            } else if (this == options.field_1849) {
               cir.setReturnValue(Keybinds.MOVE_RIGHT.isPressedIgnoreMods(false));
            } else if (this == options.field_1903) {
               cir.setReturnValue(Keybinds.MOVE_UP.isPressedIgnoreMods(false));
            } else if (this == options.field_1832) {
               cir.setReturnValue(Keybinds.MOVE_DOWN.isPressedIgnoreMods(false));
            }
         }
      }
   }
}

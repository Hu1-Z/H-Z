package com.moulberry.axiom.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.keybinds.Keybind;
import com.moulberry.axiom.editor.keybinds.KeybindCategory;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.kyrptonaught.cmdkeybind.MacroTypes.BaseMacro;
import net.minecraft.class_3675.class_306;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("cmdkeybind")
@Mixin(BaseMacro.class)
public class MixinBaseMacro {
   @Shadow
   @Final
   private class_306 modifierKey;
   @Shadow
   @Final
   private class_306 primaryKey;

   @ModifyReturnValue(method = "isTriggered", remap = false, at = @At("RETURN"), require = 0)
   public boolean isTriggered(boolean triggered) {
      if (triggered && AxiomClient.isAxiomActive() && EditorUI.isActive()) {
         boolean shiftMod = this.modifierKey.method_1444() == 340 || this.modifierKey.method_1444() == 344;
         boolean ctrlMod = this.modifierKey.method_1444() == 341 || this.modifierKey.method_1444() == 345;
         boolean altMod = this.modifierKey.method_1444() == 342 || this.modifierKey.method_1444() == 346;
         boolean superMod = this.modifierKey.method_1444() == 343 || this.modifierKey.method_1444() == 347;

         for (KeybindCategory category : Keybinds.categories) {
            if (category.preventPassToGame()) {
               for (Keybind keybind : category.keybinds()) {
                  if (keybind.wouldBePressed(this.primaryKey.method_1444(), shiftMod, ctrlMod, altMod, superMod)) {
                     return false;
                  }
               }
            }
         }
      }

      return triggered;
   }
}

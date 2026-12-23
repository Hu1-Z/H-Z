package bin.cnpcplus.mixin.stats;

import bin.cnpcplus.accessor.MeleeFloatAccess;
import noppes.npcs.client.gui.SubGuiNpcMeleeProperties;
import noppes.npcs.entity.data.DataMelee;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SubGuiNpcMeleeProperties.class, remap = false)
public class MixinSubGuiNpcMeleePropertiesFloat {
   @Shadow
   private DataMelee stats;

   @Inject(method = "init", at = @At("TAIL"), require = 1)
   private void cnpcplus$initFloatFields(CallbackInfo ci) {
      SubGuiNpcMeleeProperties self = (SubGuiNpcMeleeProperties)this;
      MeleeFloatAccess access = (MeleeFloatAccess)this.stats;
      self.getTextField(1).numbersOnly = false;
      self.getTextField(1).setFloatsOnly().setMinMaxDefault(0.0F, Float.MAX_VALUE, 5.0F);
      self.getTextField(1).setValue(Float.toString(access.cnpcplus$getStrength()));
      self.getTextField(3).numbersOnly = false;
      self.getTextField(3).setFloatsOnly().setMinMaxDefault(0.1F, Float.MAX_VALUE, 20.0F);
      self.getTextField(3).setValue(Float.toString(access.cnpcplus$getDelay()));
   }

   @Inject(method = "unFocused", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$unFocusedFloat(GuiTextFieldNop textfield, CallbackInfo ci) {
      if (textfield.id == 1 || textfield.id == 3) {
         MeleeFloatAccess access = (MeleeFloatAccess)this.stats;
         if (textfield.id == 1) {
            access.cnpcplus$setStrength(textfield.getFloat());
            textfield.setValue(Float.toString(access.cnpcplus$getStrength()));
         } else {
            access.cnpcplus$setDelay(textfield.getFloat());
            textfield.setValue(Float.toString(access.cnpcplus$getDelay()));
         }

         ci.cancel();
      }
   }
}

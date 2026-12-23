package bin.cnpcplus.mixin.stats;

import bin.cnpcplus.accessor.StatsFloatAccess;
import noppes.npcs.client.gui.mainmenu.GuiNpcStats;
import noppes.npcs.client.gui.util.GuiNPCInterface2;
import noppes.npcs.entity.data.DataStats;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiNpcStats.class, remap = false)
public class MixinGuiNpcStatsFloat {
   @Shadow
   private DataStats stats;

   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$initFloatFields(CallbackInfo ci) {
      GuiNpcStats self = (GuiNpcStats)this;
      StatsFloatAccess access = (StatsFloatAccess)this.stats;
      self.getTextField(0).numbersOnly = false;
      self.getTextField(0).setFloatsOnly().setMinMaxDefault(0.0F, 99999.0F, 20.0F);
      self.getTextField(0).setValue(String.format("%.1f", access.cnpcplus$getMaxHealth()));
      self.getTextField(14).numbersOnly = false;
      self.getTextField(14).setFloatsOnly().setMinMaxDefault(0.0F, 99999.0F, 1.0F);
      self.getTextField(14).setValue(String.format("%.1f", access.cnpcplus$getHealthRegen()));
      self.getTextField(16).numbersOnly = false;
      self.getTextField(16).setFloatsOnly().setMinMaxDefault(0.0F, 99999.0F, 0.0F);
      self.getTextField(16).setValue(String.format("%.1f", access.cnpcplus$getCombatRegen()));
   }

   @Inject(method = "unFocused", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$unFocusedFloat(GuiTextFieldNop textfield, CallbackInfo ci) {
      GuiNpcStats self = (GuiNpcStats)this;
      if (textfield.id == 0) {
         float val = textfield.getFloat();
         if (val < 0.01F) {
            val = 20.0F;
         }

         ((StatsFloatAccess)this.stats).cnpcplus$setMaxHealth(val);
         ((GuiNPCInterface2)self).npc.heal(val);
         ci.cancel();
      } else if (textfield.id == 14) {
         float val = textfield.getFloat();
         if (val < 0.0F) {
            val = 0.0F;
         }

         ((StatsFloatAccess)this.stats).cnpcplus$setHealthRegen(val);
         ci.cancel();
      } else if (textfield.id == 16) {
         float val = textfield.getFloat();
         if (val < 0.0F) {
            val = 0.0F;
         }

         ((StatsFloatAccess)this.stats).cnpcplus$setCombatRegen(val);
         ci.cancel();
      }
   }
}

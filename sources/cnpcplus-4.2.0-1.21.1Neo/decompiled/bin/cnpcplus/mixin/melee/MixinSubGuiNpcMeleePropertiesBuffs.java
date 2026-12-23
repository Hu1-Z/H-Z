package bin.cnpcplus.mixin.melee;

import bin.cnpcplus.melee.MeleeBuff;
import bin.cnpcplus.melee.MeleeBuffsAccess;
import bin.cnpcplus.melee.client.SubGuiMeleeBuffs;
import java.util.List;
import net.minecraft.client.resources.language.I18n;
import noppes.npcs.client.gui.SubGuiNpcMeleeProperties;
import noppes.npcs.entity.data.DataMelee;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SubGuiNpcMeleeProperties.class, remap = false)
public class MixinSubGuiNpcMeleePropertiesBuffs {
   @Shadow
   private DataMelee stats;
   private static final int CNPCPLUS_BTN_BUFFS = 60;

   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$replaceEffectControls(CallbackInfo ci) {
      SubGuiNpcMeleeProperties self = (SubGuiNpcMeleeProperties)this;
      if (this.stats != null) {
         cnpcplus$hideButton(self.getButton(5));
         cnpcplus$hideButton(self.getButton(7));
         GuiLabel oldEffectLabel = self.getLabel(5);
         if (oldEffectLabel != null) {
            oldEffectLabel.enabled = false;
         }

         GuiTextFieldNop oldTime = self.getTextField(6);
         if (oldTime != null) {
            oldTime.enabled = false;
         }

         GuiLabel oldTimeLabel = self.getLabel(6);
         if (oldTimeLabel != null) {
            oldTimeLabel.enabled = false;
         }

         GuiLabel oldAmpLabel = self.getLabel(7);
         if (oldAmpLabel != null) {
            oldAmpLabel.enabled = false;
         }

         self.addLabel(new GuiLabel(60, I18n.get("stats.meleeeffect", new Object[0]), self.guiLeft + 5, self.guiTop + 135));
         self.addButton(new GuiButtonNop(self, 60, self.guiLeft + 85, self.guiTop + 130, 100, 20, this.cnpcplus$buttonText()));
      }
   }

   private static void cnpcplus$hideButton(GuiButtonNop button) {
      if (button != null) {
         button.shown = false;
         button.visible = false;
         button.active = false;
      }
   }

   private String cnpcplus$buttonText() {
      List<MeleeBuff> buffs = ((MeleeBuffsAccess)this.stats).cnpcplus$getMeleeBuffs();
      int count = buffs == null ? 0 : buffs.size();
      return count <= 0 ? I18n.get("cnpcplus.melee.noBuff", new Object[0]) : I18n.get("cnpcplus.melee.buffCount", new Object[]{count});
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$openBuffGui(GuiButtonNop button, CallbackInfo ci) {
      if (button != null && button.id == 60) {
         SubGuiNpcMeleeProperties self = (SubGuiNpcMeleeProperties)this;
         if (this.stats != null) {
            if (this.stats.getEffectType() != 0) {
               this.stats.setEffect(0, this.stats.getEffectStrength(), this.stats.getEffectTime());
            }

            self.setSubGui(new SubGuiMeleeBuffs(this.stats));
            ci.cancel();
         }
      }
   }
}

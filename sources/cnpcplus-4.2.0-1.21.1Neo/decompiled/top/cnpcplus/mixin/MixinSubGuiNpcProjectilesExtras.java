package top.cnpcplus.mixin;

import bin.cnpcplus.melee.client.SubGuiMeleeBuffs;
import java.util.List;
import net.minecraft.client.resources.language.I18n;
import noppes.npcs.client.gui.SubGuiNpcProjectiles;
import noppes.npcs.entity.data.DataRanged;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.drop.fx.DropFxConfig;
import top.cnpcplus.drop.fx.client.SubGuiDropFx;
import top.cnpcplus.ranged.RangedBuffStore;
import top.cnpcplus.ranged.RangedFxStore;
import top.cnpcplus.ranged.RangedSpinStore;

@Mixin(value = SubGuiNpcProjectiles.class, remap = false)
public abstract class MixinSubGuiNpcProjectilesExtras {
   @Shadow(remap = false)
   private DataRanged stats;
   private static final int BTN_BUFFS = 60;
   private static final int BTN_FX = 61;
   private static final int TF_SPIN_X = 12;
   private static final int TF_SPIN_Y = 13;
   private static final int TF_SPIN_Z = 14;
   @Unique
   private GuiTextFieldNop cnpcplus$spinTfX;
   @Unique
   private GuiTextFieldNop cnpcplus$spinTfY;
   @Unique
   private GuiTextFieldNop cnpcplus$spinTfZ;
   @Unique
   private GuiLabel cnpcplus$spinLabelX;
   @Unique
   private GuiLabel cnpcplus$spinLabelY;
   @Unique
   private GuiLabel cnpcplus$spinLabelZ;

   @Inject(method = "init", at = @At("TAIL"), remap = false)
   private void cnpcplus$replaceEffectAndTrailControls(CallbackInfo ci) {
      SubGuiNpcProjectiles self = (SubGuiNpcProjectiles)this;
      GuiButtonNop oldEffect = self.getButton(4);
      if (oldEffect != null) {
         oldEffect.shown = false;
         oldEffect.visible = false;
         oldEffect.active = false;
      }

      GuiTextFieldNop oldTime = self.getTextField(5);
      if (oldTime != null) {
         oldTime.enabled = false;
      }

      GuiButtonNop oldAmp = self.getButton(10);
      if (oldAmp != null) {
         oldAmp.shown = false;
         oldAmp.visible = false;
         oldAmp.active = false;
      }

      self.addButton(new GuiButtonNop(self, 60, self.guiLeft + 40, self.guiTop + 160, 100, 20, this.cnpcplus$buffButtonText()));
      GuiButtonNop oldTrail = self.getButton(5);
      if (oldTrail != null) {
         oldTrail.shown = false;
         oldTrail.visible = false;
         oldTrail.active = false;
      }

      self.addButton(new GuiButtonNop(self, 61, self.guiLeft + 60, self.guiTop + 190, 76, 20, this.cnpcplus$fxButtonText()));
      boolean showSpin = this.stats.getRender3D() && this.stats.getSpins();
      this.cnpcplus$spinLabelX = new GuiLabel(12, "X", self.guiLeft + 122, self.guiTop + 135, "guihint.cnpcplus.spinspeed");
      this.cnpcplus$spinLabelY = new GuiLabel(13, "Y", self.guiLeft + 166, self.guiTop + 135, "guihint.cnpcplus.spinspeedy");
      this.cnpcplus$spinLabelZ = new GuiLabel(14, "Z", self.guiLeft + 210, self.guiTop + 135, "guihint.cnpcplus.spinspeedz");
      this.cnpcplus$spinLabelX.enabled = showSpin;
      this.cnpcplus$spinLabelY.enabled = showSpin;
      this.cnpcplus$spinLabelZ.enabled = showSpin;
      self.addLabel(this.cnpcplus$spinLabelX);
      self.addLabel(this.cnpcplus$spinLabelY);
      self.addLabel(this.cnpcplus$spinLabelZ);
      this.cnpcplus$spinTfX = this.cnpcplus$createSpinField(self, 12, self.guiLeft + 131, self.guiTop + 130, 0, showSpin);
      this.cnpcplus$spinTfY = this.cnpcplus$createSpinField(self, 13, self.guiLeft + 175, self.guiTop + 130, 1, showSpin);
      this.cnpcplus$spinTfZ = this.cnpcplus$createSpinField(self, 14, self.guiLeft + 219, self.guiTop + 130, 2, showSpin);
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$openSubGuis(GuiButtonNop button, CallbackInfo ci) {
      if (button != null) {
         SubGuiNpcProjectiles self = (SubGuiNpcProjectiles)this;
         if (button.id == 66) {
            this.cnpcplus$saveSpinField(this.cnpcplus$spinTfX, 0);
            this.cnpcplus$saveSpinField(this.cnpcplus$spinTfY, 1);
            this.cnpcplus$saveSpinField(this.cnpcplus$spinTfZ, 2);
         }

         if (button.id == 60) {
            self.setSubGui(new SubGuiMeleeBuffs(RangedBuffStore.tableFor(this.stats)));
            ci.cancel();
         } else if (button.id == 61) {
            self.setSubGui(
               new SubGuiDropFx(
                  this::cnpcplus$applyFx,
                  RangedFxStore.get(this.stats),
                  RangedFxStore.follows(this.stats),
                  follow -> RangedFxStore.setFollows(this.stats, follow)
               )
            );
            ci.cancel();
         }
      }
   }

   @Inject(method = "buttonEvent", at = @At("TAIL"), remap = false)
   private void cnpcplus$syncSpinBox(GuiButtonNop button, CallbackInfo ci) {
      if (this.cnpcplus$spinTfX != null) {
         boolean show = this.stats.getRender3D() && this.stats.getSpins();
         this.cnpcplus$spinTfX.enabled = show;
         this.cnpcplus$spinTfY.enabled = show;
         this.cnpcplus$spinTfZ.enabled = show;
         this.cnpcplus$spinLabelX.enabled = show;
         this.cnpcplus$spinLabelY.enabled = show;
         this.cnpcplus$spinLabelZ.enabled = show;
      }
   }

   @Inject(method = "unFocused", at = @At("HEAD"), remap = false)
   private void cnpcplus$saveSpin(GuiTextFieldNop textfield, CallbackInfo ci) {
      if (textfield != null) {
         int axis = textfield.id == 12 ? 0 : (textfield.id == 13 ? 1 : (textfield.id == 14 ? 2 : -1));
         if (axis < 0) {
            return;
         }

         this.cnpcplus$saveSpinField(textfield, axis);
      }
   }

   @Unique
   private void cnpcplus$saveSpinField(GuiTextFieldNop field, int axis) {
      if (field != null) {
         try {
            RangedSpinStore.put(this.stats, axis, Float.parseFloat(field.getValue()));
         } catch (NumberFormatException ignored) {
            RangedSpinStore.put(this.stats, axis, 0.0F);
         }
      }
   }

   @Unique
   private GuiTextFieldNop cnpcplus$createSpinField(SubGuiNpcProjectiles self, int id, int x, int y, int axis, boolean enabled) {
      GuiTextFieldNop field = new GuiTextFieldNop(id, self, x, y, 32, 18, this.cnpcplus$spinText(axis));
      field.numbersOnly = false;
      field.floatsOnly = true;
      field.setMinMaxDefault(-1000.0F, 1000.0F, 0.0F);
      field.enabled = enabled;
      self.addTextField(field);
      return field;
   }

   @Unique
   private String cnpcplus$spinText(int axis) {
      float v = RangedSpinStore.get(this.stats, axis);
      return v == 0.0F ? "0" : String.valueOf(v);
   }

   @Unique
   private void cnpcplus$applyFx(List<DropFxConfig> fxs) {
      RangedFxStore.put(this.stats, fxs);
   }

   @Unique
   private String cnpcplus$buffButtonText() {
      int count = RangedBuffStore.size(this.stats);
      return count <= 0 ? I18n.get("cnpcplus.melee.nobuff", new Object[0]) : I18n.get("cnpcplus.melee.buffcount", new Object[]{count});
   }

   @Unique
   private String cnpcplus$fxButtonText() {
      int count = RangedFxStore.size(this.stats);
      return count <= 0 ? I18n.get("cnpcplus.projectile.nofx", new Object[0]) : I18n.get("cnpcplus.projectile.fxcount", new Object[]{count});
   }
}

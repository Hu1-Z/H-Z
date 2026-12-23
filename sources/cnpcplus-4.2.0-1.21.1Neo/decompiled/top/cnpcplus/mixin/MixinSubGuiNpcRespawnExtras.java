package top.cnpcplus.mixin;

import java.util.List;
import net.minecraft.client.resources.language.I18n;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.gui.SubGuiNpcRespawn;
import noppes.npcs.entity.data.DataStats;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.drop.fx.DropFxConfig;
import top.cnpcplus.drop.fx.client.SubGuiDropFx;
import top.cnpcplus.stats.DeathFxStore;
import top.cnpcplus.stats.HideDelayStore;

@OnlyIn(Dist.CLIENT)
@Mixin(value = SubGuiNpcRespawn.class, remap = false)
public abstract class MixinSubGuiNpcRespawnExtras implements ITextfieldListener {
   @Shadow(remap = false)
   private DataStats stats;
   @Unique
   private static final int TF_DELAY = 8;
   @Unique
   private static final int BTN_FX = 60;
   @Unique
   private GuiTextFieldNop cnpcplus$delayTf;
   @Unique
   private GuiLabel cnpcplus$delayLabel;

   @Inject(method = "init", at = @At("TAIL"), remap = false)
   private void cnpcplus$addDelayAndFx(CallbackInfo ci) {
      SubGuiNpcRespawn self = (SubGuiNpcRespawn)this;
      boolean hideOn = this.stats.hideKilledBody;
      this.cnpcplus$delayLabel = new GuiLabel(8, "cnpcplus.respawn.hidedelay", self.guiLeft + 5, self.guiTop + 110, "guihint.cnpcplus.hidedelay");
      this.cnpcplus$delayLabel.enabled = hideOn;
      self.addLabel(this.cnpcplus$delayLabel);
      this.cnpcplus$delayTf = new GuiTextFieldNop(8, self, self.guiLeft + 122, self.guiTop + 106, 50, 18, String.valueOf(HideDelayStore.get(this.stats)));
      this.cnpcplus$delayTf.numbersOnly = true;
      this.cnpcplus$delayTf.setMinMaxDefault(0, 1200, 5);
      this.cnpcplus$delayTf.enabled = hideOn;
      self.addTextField(this.cnpcplus$delayTf);
      self.addLabel(new GuiLabel(60, "cnpcplus.respawn.deathfx", self.guiLeft + 5, self.guiTop + 135));
      self.addButton(new GuiButtonNop(self, 60, self.guiLeft + 122, self.guiTop + 130, 80, 20, this.cnpcplus$fxButtonText()));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$openFx(GuiButtonNop button, CallbackInfo ci) {
      if (button != null) {
         if (button.id == 60) {
            SubGuiNpcRespawn self = (SubGuiNpcRespawn)this;
            self.setSubGui(new SubGuiDropFx(this::cnpcplus$applyFx, DeathFxStore.get(this.stats)));
            ci.cancel();
         }
      }
   }

   @Inject(method = "buttonEvent", at = @At("TAIL"), remap = false)
   private void cnpcplus$syncDelayBox(GuiButtonNop button, CallbackInfo ci) {
      if (this.cnpcplus$delayTf != null && this.cnpcplus$delayLabel != null) {
         boolean hideOn = this.stats.hideKilledBody;
         this.cnpcplus$delayTf.enabled = hideOn;
         this.cnpcplus$delayLabel.enabled = hideOn;
      }
   }

   @Inject(method = "unFocused", at = @At("HEAD"), remap = false)
   private void cnpcplus$saveDelay(GuiTextFieldNop textfield, CallbackInfo ci) {
      if (textfield != null && textfield.id == 8) {
         HideDelayStore.put(this.stats, textfield.getInteger());
      }
   }

   @Unique
   private void cnpcplus$applyFx(List<DropFxConfig> fxs) {
      DeathFxStore.put(this.stats, fxs);
   }

   @Unique
   private String cnpcplus$fxButtonText() {
      int count = DeathFxStore.size(this.stats);
      return count <= 0 ? I18n.get("cnpcplus.respawn.nofx", new Object[0]) : I18n.get("cnpcplus.respawn.fxcount", new Object[]{count});
   }
}

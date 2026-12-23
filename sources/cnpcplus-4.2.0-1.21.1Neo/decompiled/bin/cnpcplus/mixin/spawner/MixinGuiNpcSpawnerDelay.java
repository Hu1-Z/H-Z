package bin.cnpcplus.mixin.spawner;

import bin.cnpcplus.spawner.SpawnDelayStore;
import noppes.npcs.client.gui.roles.GuiNpcSpawner;
import noppes.npcs.roles.JobSpawner;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiNpcSpawner.class, remap = false)
public class MixinGuiNpcSpawnerDelay {
   @Shadow
   private JobSpawner job;

   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$addDelayField(CallbackInfo ci) {
      GuiNpcSpawner self = (GuiNpcSpawner)this;
      if (this.job != null) {
         GuiTextFieldNop zField = self.getTextField(9);
         if (zField != null) {
            int y = zField.getY();
            self.addLabel(new GuiLabel(12, "cnpcplus.spawner.delay", self.guiLeft + 200, y + 5));
            GuiTextFieldNop tf = new GuiTextFieldNop(11, self, self.guiLeft + 290, y, 60, 20, SpawnDelayStore.getDelay(this.job) + "");
            self.addTextField(tf);
            tf.numbersOnly = true;
            tf.setMinMaxDefault(0, Integer.MAX_VALUE, 0);
         }
      }
   }

   @Inject(method = "unFocused", at = @At("HEAD"))
   private void cnpcplus$readDelayField(GuiTextFieldNop textfield, CallbackInfo ci) {
      if (textfield != null && textfield.id == 11) {
         if (this.job != null) {
            SpawnDelayStore.setDelay(this.job, textfield.getInteger());
         }
      }
   }

   @Inject(method = "save", at = @At("HEAD"))
   private void cnpcplus$syncBeforeSave(CallbackInfo ci) {
      GuiNpcSpawner self = (GuiNpcSpawner)this;
      if (this.job != null) {
         GuiTextFieldNop tf = self.getTextField(11);
         if (tf != null) {
            SpawnDelayStore.setDelay(this.job, tf.getInteger());
         }
      }
   }
}

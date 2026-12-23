package bin.cnpcplus.mixin.lines;

import net.minecraft.client.gui.components.AbstractWidget;
import noppes.npcs.client.NoppesUtil;
import noppes.npcs.client.gui.advanced.GuiNPCLinesMenu;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.lines.client.GuiLinesArrayEditor;

@Mixin(value = GuiNPCLinesMenu.class, remap = false)
public class MixinGuiNPCLinesMenuMeleeHit {
   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$addMeleeHitButton(CallbackInfo ci) {
      GuiNPCLinesMenu self = (GuiNPCLinesMenu)this;
      AbstractWidget labelWidget = self.getLabel(16);
      if (labelWidget != null) {
         labelWidget.setY(labelWidget.getY() + 24);
      }

      GuiButtonNop randomButton = self.getButton(16);
      if (randomButton != null) {
         randomButton.setY(randomButton.getY() + 24);
      }

      self.addButton(new GuiButtonNop(self, 17, self.guiLeft + 85, self.guiTop + 156, "cnpcplus.lines.meleeHit"));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$openMeleeHitEditor(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 17) {
         GuiNPCLinesMenu self = (GuiNPCLinesMenu)this;
         NoppesUtil.openGUI(self.player, new GuiLinesArrayEditor(self.npc, 6));
         ci.cancel();
      }
   }
}

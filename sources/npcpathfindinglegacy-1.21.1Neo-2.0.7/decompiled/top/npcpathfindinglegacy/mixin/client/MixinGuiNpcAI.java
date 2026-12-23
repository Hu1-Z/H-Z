package top.npcpathfindinglegacy.mixin.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import noppes.npcs.client.gui.mainmenu.GuiNpcAI;
import noppes.npcs.entity.data.DataAI;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.npcpathfindinglegacy.client.gui.SubGuiNpcPathfinding;
import top.npcpathfindinglegacy.client.gui.SubGuiNpcTactics;

@Mixin(value = GuiNpcAI.class, remap = false)
public abstract class MixinGuiNpcAI extends Screen {
   private static final int PATHFINDING_BUTTON_ID = 990;
   @Shadow
   private DataAI ai;

   protected MixinGuiNpcAI(Component title) {
      super(title);
   }

   @Inject(method = "setGuiData", at = @At("HEAD"), cancellable = true, remap = false)
   private void npcpathfindinglegacy$ignoreLateDefaultReply(CompoundTag data, CallbackInfo ci) {
      if (data.contains("NPC_DefaultPathfindingMode") && !data.contains("NPC_PathfindingMode")) {
         ci.cancel();
      }
   }

   @Inject(method = "init", at = @At("TAIL"), remap = false)
   private void npcpathfindinglegacy$addPathfindingButton(CallbackInfo ci) {
      GuiNpcAI self = (GuiNpcAI)this;
      self.addLabel(new GuiLabel(991, "ai.tacticalvariant", self.guiLeft + 150, self.guiTop + 140));
      self.addLabel(new GuiLabel(992, "npcpathfindinglegacy.gui.open", self.guiLeft + 150, self.guiTop + 165));
      self.addButton(new GuiButtonNop(self, 17, self.guiLeft + 230, self.guiTop + 135, 60, 20, "npcpathfindinglegacy.tactics.configure"));
      self.getButton(17).setEnabled(this.ai.onAttack == 0);
      self.addButton(new GuiButtonNop(self, 990, self.guiLeft + 230, self.guiTop + 160, 60, 20, "npcpathfindinglegacy.gui.open"));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true, remap = false)
   private void npcpathfindinglegacy$openPathfindingGui(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 17) {
         GuiNpcAI self = (GuiNpcAI)this;
         self.setSubGui(new SubGuiNpcTactics(this.ai));
         ci.cancel();
      } else if (button.id == 990) {
         GuiNpcAI self = (GuiNpcAI)this;
         self.setSubGui(new SubGuiNpcPathfinding(this.ai));
         ci.cancel();
      }
   }
}

package org.cnpccombat.mixin.client;

import noppes.npcs.client.gui.mainmenu.GuiNpcAI;
import noppes.npcs.client.gui.util.GuiNPCInterface2;
import noppes.npcs.entity.data.DataAI;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import org.cnpccombat.CnpcCombat;
import org.cnpccombat.api.NpcAnimGroupData;
import org.cnpccombat.api.NpcAnimGroupMirror;
import org.cnpccombat.client.gui.SubGuiAttackAnimGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiNpcAI.class)
public abstract class GuiNpcAIMixin extends GuiNPCInterface2 {
   @Unique
   private static final int CNPC$BUTTON_ID = 240;
   @Unique
   private static final int CNPC$LABEL_ID = 241;
   @Unique
   private static final int CNPC$ROW_Y = 185;
   @Shadow(remap = false)
   private DataAI ai;
   @Unique
   private GuiButtonNop cnpc$attackAnimGroupButton;

   private GuiNpcAIMixin() {
      super(null);
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void cnpc$addAnimGroupButton(CallbackInfo ci) {
      try {
         this.addLabel(new GuiLabel(241, "cnpccombat.gui.attackAnimGroup", this.guiLeft + 4, this.guiTop + 185 + 6));
         boolean enabled = this.npc.display instanceof NpcAnimGroupMirror mirror && mirror.cnpc$areAttackAnimationsEnabled();
         this.cnpc$attackAnimGroupButton = new GuiButtonNop(this, 240, this.guiLeft + 86, this.guiTop + 185, 60, 20, "selectServer.edit", enabled);
         this.addButton(this.cnpc$attackAnimGroupButton);
      } catch (Throwable t) {
         CnpcCombat.LOGGER.error("Failed to add attack anim group button to AI screen", t);
      }
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpc$openAnimGroupGui(GuiButtonNop button, CallbackInfo ci) {
      if (button != null) {
         if (button.id == 240) {
            if (this.npc.display instanceof NpcAnimGroupMirror mirror && !mirror.cnpc$areAttackAnimationsEnabled()) {
               ci.cancel();
            } else {
               ci.cancel();
               if (this.ai instanceof NpcAnimGroupData data) {
                  this.setSubGui(new SubGuiAttackAnimGroup(data));
               }
            }
         }
      }
   }
}

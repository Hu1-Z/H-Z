package bin.cnpcplus.mixin.invpage;

import bin.cnpcplus.invpage.DropPageStore;
import bin.cnpcplus.invpage.network.PacketNpcInvPage;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.mainmenu.GuiNPCInv;
import noppes.npcs.client.gui.util.GuiContainerNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiNPCInv.class, remap = false)
public class MixinGuiNPCInv {
   @Shadow(remap = false)
   public HashMap<Integer, Float> chances;
   @Unique
   private final HashMap<Integer, Float> cnpcplus$pending = new HashMap<>();
   @Unique
   private static final int BTN_PREV = 100;
   @Unique
   private static final int BTN_NEXT = 101;

   private EntityNPCInterface cnpcplus$npc() {
      return ((GuiContainerNPCInterface)this).npc;
   }

   @Inject(
      method = "renderBg",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/client/gui/util/GuiContainerNPCInterface2;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V",
         shift = Shift.AFTER
      ),
      cancellable = true,
      require = 1
   )
   private void cnpcplus$skipSlotHighlightsWithSubGui(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
      if (((IGuiInterface)this).hasSubGui()) {
         ci.cancel();
      }
   }

   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/client/gui/util/GuiContainerNPCInterface2;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
         shift = Shift.AFTER
      ),
      cancellable = true,
      require = 1
   )
   private void cnpcplus$skipNpcPreviewWithSubGui(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      if (((IGuiInterface)this).hasSubGui()) {
         ci.cancel();
      }
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$pageControls(CallbackInfo ci) {
      GuiNPCInv self = (GuiNPCInv)this;
      EntityNPCInterface npc = this.cnpcplus$npc();
      int page = DropPageStore.get(npc.inventory);

      for (int i = 0; i < 9; i++) {
         GuiTextFieldNop tf = self.getTextField(2 + i);
         if (tf != null) {
            int slot = page * 9 + i;
            tf.id = 2 + slot;
            float chance = 100.0F;
            if (this.cnpcplus$pending.containsKey(slot)) {
               chance = this.cnpcplus$pending.get(slot);
            } else if (npc.inventory.dropchance.containsKey(slot)) {
               chance = (Float)npc.inventory.dropchance.get(slot);
            }

            this.chances.put(slot, chance);
            tf.setValue(String.valueOf(chance));
         }
      }

      self.addButton(new GuiButtonNop(self, 100, self.guiLeft + 50, self.guiTop + 189, 20, 20, "<"));
      self.addButton(new GuiButtonNop(self, 101, self.guiLeft + 100, self.guiTop + 189, 20, 20, ">"));
      self.addLabel(new GuiLabel(200, page + 1 + "/3", self.guiLeft + 75, self.guiTop + 195));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$onPageButton(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 100 || button.id == 101) {
         GuiNPCInv self = (GuiNPCInv)this;
         EntityNPCInterface npc = this.cnpcplus$npc();
         int page = DropPageStore.get(npc.inventory);
         int target = button.id == 100 ? page - 1 : page + 1;
         if (target >= 0 && target <= 2) {
            for (int i = 0; i < 9; i++) {
               GuiTextFieldNop tf = self.getTextField(2 + i);
               if (tf != null) {
                  this.cnpcplus$pending.put(page * 9 + i, tf.getFloat());
               }
            }

            DropPageStore.set(npc.inventory, target);
            PacketDistributor.sendToServer(new PacketNpcInvPage(target), new CustomPacketPayload[0]);
            self.init();
            ci.cancel();
         } else {
            ci.cancel();
         }
      }
   }

   @Inject(method = "save", at = @At("HEAD"))
   private void cnpcplus$mergeChances(CallbackInfo ci) {
      this.chances.putAll(this.cnpcplus$pending);

      for (Entry<Integer, Float> e : ((GuiNPCInv)this).npc.inventory.dropchance.entrySet()) {
         this.chances.putIfAbsent(e.getKey(), e.getValue());
      }

      GuiTextFieldNop.unfocus();
   }
}

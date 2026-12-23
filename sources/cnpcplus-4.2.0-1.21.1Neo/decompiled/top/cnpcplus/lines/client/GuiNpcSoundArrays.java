package top.cnpcplus.lines.client;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.client.gui.util.GuiNPCInterface2;
import noppes.npcs.constants.EnumMenuType;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketMenuSave;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import top.cnpcplus.lines.NpcSoundArrays;

public final class GuiNpcSoundArrays extends GuiNPCInterface2 {
   private static final String[] LABELS = new String[]{
      "advanced.idlesound", "advanced.angersound", "advanced.hurtsound", "advanced.deathsound", "advanced.stepsound"
   };

   public GuiNpcSoundArrays(EntityNPCInterface npc) {
      super(npc);
   }

   public void init() {
      super.init();
      NpcSoundArrays sounds = NpcSoundArrays.get(this.npc.advanced);

      for (int i = 0; i < 5; i++) {
         int y = this.guiTop + 12 + i * 33;
         this.addLabel(new GuiLabel(i, LABELS[i], this.guiLeft + 4, y + 5));
         this.addButton(
            new GuiButtonNop(
               this, i, this.guiLeft + 88, y, 325, 20, I18n.get("cnpcplus.arrays.sounds", new Object[0]) + " (" + sounds.slots[i].sounds.size() + ")"
            )
         );
      }
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id >= 0 && button.id < 5) {
         int slot = button.id;
         this.setSubGui(
            new SubGuiSoundArray(NpcSoundArrays.get(this.npc.advanced).slots[slot], true, value -> NpcSoundArrays.get(this.npc.advanced).slots[slot] = value)
         );
      }
   }

   public void save() {
      Packets.sendServer(new SPacketMenuSave(EnumMenuType.ADVANCED, this.npc.advanced.save(new CompoundTag())));
   }
}

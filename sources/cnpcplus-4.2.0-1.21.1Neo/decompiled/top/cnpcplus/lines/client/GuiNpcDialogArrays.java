package top.cnpcplus.lines.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.client.gui.select.GuiDialogSelection;
import noppes.npcs.client.gui.util.GuiNPCInterface2;
import noppes.npcs.constants.EnumMenuType;
import noppes.npcs.controllers.data.DialogOption;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketMenuGet;
import noppes.npcs.packets.server.SPacketMenuSave;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.listeners.GuiSelectionListener;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import noppes.npcs.shared.client.gui.listeners.IGuiData;
import top.cnpcplus.lines.DialogArrays;

public final class GuiNpcDialogArrays extends GuiNPCInterface2 implements ICustomScrollListener, IGuiData, GuiSelectionListener {
   private final List<DialogOption> entries = new ArrayList<>();
   private int selected = -1;
   private boolean edited;

   public GuiNpcDialogArrays(EntityNPCInterface npc) {
      super(npc);
      this.load();
      Packets.sendServer(new SPacketMenuGet(EnumMenuType.ADVANCED));
   }

   private void load() {
      this.entries.clear();
      DialogArrays.ordered(this.npc.dialogs).forEach(option -> this.entries.add(DialogArrays.copy(option)));
      this.selected = this.entries.isEmpty() ? -1 : Math.max(0, Math.min(this.selected, this.entries.size() - 1));
   }

   public void init() {
      super.init();
      this.addLabel(new GuiLabel(0, "cnpcplus.arrays.dialogs", this.guiLeft + 4, this.guiTop + 5));
      GuiCustomScrollNop scroll = new GuiCustomScrollNop(this, 0);
      scroll.disabledSearch();
      scroll.setSize(408, 117);
      scroll.guiLeft = this.guiLeft + 4;
      scroll.guiTop = this.guiTop + 18;
      List<String> labels = new ArrayList<>();

      for (int i = 0; i < this.entries.size(); i++) {
         labels.add(i + 1 + ". " + this.entries.get(i).title + " [" + this.entries.get(i).dialogId + "]");
      }

      scroll.setUnsortedList(labels);
      scroll.setSelectedIndex(this.selected);
      this.addScroll(scroll);
      this.addButton(new GuiButtonNop(this, 4, this.guiLeft + 4, this.guiTop + 141, 408, 20, "dialog.selectoption"));
      this.getButton(4).setEnabled(this.selected >= 0);
      this.addButton(new GuiButtonNop(this, 0, this.guiLeft + 4, this.guiTop + 167, 96, 20, "gui.add"));
      this.addButton(new GuiButtonNop(this, 1, this.guiLeft + 108, this.guiTop + 167, 96, 20, "gui.remove"));
      this.addButton(new GuiButtonNop(this, 2, this.guiLeft + 212, this.guiTop + 167, 96, 20, "cnpcplus.arrays.up"));
      this.addButton(new GuiButtonNop(this, 3, this.guiLeft + 316, this.guiTop + 167, 96, 20, "cnpcplus.arrays.down"));
      this.getButton(1).setEnabled(this.selected >= 0);
      this.getButton(2).setEnabled(this.selected > 0);
      this.getButton(3).setEnabled(this.selected >= 0 && this.selected + 1 < this.entries.size());
   }

   public void buttonEvent(GuiButtonNop button) {
      switch (button.id) {
         case 0:
            this.entries.add(new DialogOption());
            this.selected = this.entries.size() - 1;
            break;
         case 1:
            this.entries.remove(this.selected);
            this.selected = Math.min(this.selected, this.entries.size() - 1);
            break;
         case 2:
         case 3:
            int next = this.selected + (button.id == 2 ? -1 : 1);
            if (this.selected < 0 || next < 0 || next >= this.entries.size()) {
               return;
            }

            Collections.swap(this.entries, this.selected, next);
            this.selected = next;
            break;
         case 4:
            this.edited = true;
            this.setSubGui(new GuiDialogSelection(this.entries.get(this.selected).dialogId));
            return;
      }

      this.edited = true;
      this.init();
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      this.selected = scroll.getSelectedIndex();
      this.init();
   }

   public void scrollDoubleClicked(String label, GuiCustomScrollNop scroll) {
      if (this.selected >= 0) {
         this.edited = true;
         this.setSubGui(new GuiDialogSelection(this.entries.get(this.selected).dialogId));
      }
   }

   public void selected(int id, String name) {
      if (this.selected >= 0 && this.selected < this.entries.size()) {
         this.entries.get(this.selected).dialogId = id;
         this.entries.get(this.selected).title = name;
         this.edited = true;
      }
   }

   public void setGuiData(CompoundTag tag) {
      this.npc.advanced.readToNBT(tag);
      if (!this.edited) {
         this.load();
      }

      this.init();
   }

   public void save() {
      HashMap<Integer, DialogOption> dialogs = new HashMap<>();

      for (int i = 0; i < this.entries.size(); i++) {
         DialogOption option = DialogArrays.copy(this.entries.get(i));
         option.slot = i;
         dialogs.put(i, option);
      }

      this.npc.dialogs = dialogs;
      Packets.sendServer(new SPacketMenuSave(EnumMenuType.ADVANCED, this.npc.advanced.save(new CompoundTag())));
   }
}

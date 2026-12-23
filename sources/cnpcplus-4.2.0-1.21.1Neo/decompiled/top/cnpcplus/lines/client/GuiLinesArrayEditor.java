package top.cnpcplus.lines.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.client.gui.util.GuiNPCInterface2;
import noppes.npcs.constants.EnumMenuType;
import noppes.npcs.controllers.data.Line;
import noppes.npcs.controllers.data.Lines;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketMenuGet;
import noppes.npcs.packets.server.SPacketMenuSave;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextArea;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import noppes.npcs.shared.client.gui.listeners.IGuiData;
import top.cnpcplus.lines.ArrayLine;
import top.cnpcplus.lines.LinesData;
import top.cnpcplus.text.StyledText;
import top.cnpcplus.text.client.NativeTextToolbar;
import top.cnpcplus.text.client.StyledTextArea;

public final class GuiLinesArrayEditor extends GuiNPCInterface2 implements ICustomScrollListener, IGuiData {
   private final int type;
   private final List<ArrayLine> entries = new ArrayList<>();
   private int selected = -1;
   private GuiTextArea text;
   private boolean edited;
   private GuiCustomScrollNop scroll;
   private NativeTextToolbar toolbar;

   public GuiLinesArrayEditor(EntityNPCInterface npc, int type) {
      super(npc);
      this.type = type;
      this.load();
      Packets.sendServer(new SPacketMenuGet(EnumMenuType.ADVANCED));
   }

   private void load() {
      Lines lines = LinesData.category(this.npc.advanced, this.type);
      this.entries.clear();

      for (int slot : LinesData.slots(lines.lines)) {
         this.entries.add(ArrayLine.of((Line)lines.lines.get(slot)).copy());
      }

      this.selected = this.entries.isEmpty() ? -1 : Math.max(0, Math.min(this.selected, this.entries.size() - 1));
   }

   public void init() {
      super.init();
      this.addLabel(new GuiLabel(0, "cnpcplus.arrays.texts", this.guiLeft + 4, this.guiTop + 5));
      this.scroll = new GuiCustomScrollNop(this, 0);
      this.scroll.disabledSearch();
      this.scroll.setSize(158, 140);
      this.scroll.guiLeft = this.guiLeft + 4;
      this.scroll.guiTop = this.guiTop + 18;
      List<String> labels = new ArrayList<>();

      for (int i = 0; i < this.entries.size(); i++) {
         labels.add(this.label(i));
      }

      this.scroll.setUnsortedList(labels);
      this.scroll.setSelectedIndex(this.selected);
      this.addScroll(this.scroll);
      this.text = new StyledTextArea(
         0,
         this.guiLeft + 170,
         this.guiTop + 66,
         242,
         60,
         this.selected < 0 ? new StyledText("", "") : this.entries.get(this.selected).styled(),
         () -> this.selected < 0 ? new StyledText("", "") : this.entries.get(this.selected).styled()
      );
      this.text.enabled = this.selected >= 0;
      this.text.setListener(value -> {
         if (this.selected >= 0 && this.selected < this.entries.size()) {
            this.edited = this.edited | !this.entries.get(this.selected).getText().equals(value);
            this.entries.get(this.selected).setText(value);
            this.refreshLabel();
         }
      });
      this.add(this.text);
      this.toolbar = new NativeTextToolbar(this, this.text, this.guiTop + 18, () -> this.entries.get(this.selected).styled(), value -> {
         this.entries.get(this.selected).styled(value);
         this.edited = true;
         this.refreshLabel();
      }, false);
      this.addButton(new GuiButtonNop(this, 4, this.guiLeft + 170, this.guiTop + 133, 242, 20, "cnpcplus.arrays.sounds"));
      this.getButton(4).setEnabled(this.selected >= 0);
      this.addButton(new GuiButtonNop(this, 0, this.guiLeft + 4, this.guiTop + 166, 96, 20, "gui.add"));
      this.addButton(new GuiButtonNop(this, 1, this.guiLeft + 108, this.guiTop + 166, 96, 20, "gui.remove"));
      this.addButton(new GuiButtonNop(this, 2, this.guiLeft + 212, this.guiTop + 166, 96, 20, "cnpcplus.arrays.up"));
      this.addButton(new GuiButtonNop(this, 3, this.guiLeft + 316, this.guiTop + 166, 96, 20, "cnpcplus.arrays.down"));
      this.getButton(1).setEnabled(this.selected >= 0);
      this.getButton(2).setEnabled(this.selected > 0);
      this.getButton(3).setEnabled(this.selected >= 0 && this.selected + 1 < this.entries.size());
   }

   private void storeField() {
      if (this.text != null && this.selected >= 0 && this.selected < this.entries.size()) {
         this.edited = this.edited | !this.entries.get(this.selected).getText().equals(this.text.text);
         this.entries.get(this.selected).setText(this.text.text);
      }
   }

   private String label(int row) {
      return row + 1 + ". " + this.entries.get(row).getText().replace('\n', ' ');
   }

   private void refreshLabel() {
      if (this.scroll != null && this.selected >= 0 && this.selected < this.scroll.getList().size()) {
         this.scroll.getList().set(this.selected, this.label(this.selected));
      }
   }

   public void render(GuiGraphics graphics, int x, int y, float partial) {
      super.render(graphics, x, y, partial);
      if (!this.hasSubGui() && this.toolbar != null) {
         this.toolbar.draw(graphics);
      }
   }

   public void buttonEvent(GuiButtonNop button) {
      if (this.toolbar == null || !this.toolbar.click(button.id)) {
         this.storeField();
         switch (button.id) {
            case 0:
               this.entries.add(new ArrayLine());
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
               ArrayLine line = this.entries.get(this.selected);
               this.setSubGui(new SubGuiSoundArray(line.sounds, false, value -> {
                  line.sounds = value;
                  this.edited = true;
               }));
               return;
         }

         this.edited = true;
         this.init();
      }
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      this.storeField();
      this.selected = scroll.getSelectedIndex();
      this.init();
   }

   public void scrollDoubleClicked(String label, GuiCustomScrollNop scroll) {
   }

   public void setGuiData(CompoundTag tag) {
      this.storeField();
      this.npc.advanced.readToNBT(tag);
      if (!this.edited) {
         this.load();
      }

      this.init();
   }

   public void save() {
      this.storeField();
      HashMap<Integer, Line> lines = new HashMap<>();

      for (int i = 0; i < this.entries.size(); i++) {
         lines.put(i, this.entries.get(i).copy());
      }

      LinesData.category(this.npc.advanced, this.type).lines = lines;
      Packets.sendServer(new SPacketMenuSave(EnumMenuType.ADVANCED, this.npc.advanced.save(new CompoundTag())));
   }
}

package top.cnpcplus.lines.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
import noppes.npcs.client.gui.select.GuiSoundSelection;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiButtonYesNo;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import top.cnpcplus.lines.SoundArray;

public final class SubGuiSoundArray extends GuiBasic implements ICustomScrollListener {
   private final SoundArray draft;
   private final Consumer<SoundArray> commit;
   private final boolean editPitch;
   private int selected = -1;
   private GuiCustomScrollNop scroll;

   public SubGuiSoundArray(SoundArray sounds, boolean editPitch, Consumer<SoundArray> commit) {
      this.draft = sounds.copy();
      this.commit = commit;
      this.editPitch = editPitch;
      this.imageWidth = 366;
      this.imageHeight = 200;
      this.title = "";
      this.setBackground("menubg.png");
      if (!this.draft.sounds.isEmpty()) {
         this.selected = 0;
      }
   }

   public void init() {
      super.init();
      this.addLabel(new GuiLabel(0, "cnpcplus.arrays.sounds", this.guiLeft + 4, this.guiTop + 5));
      this.scroll = new GuiCustomScrollNop(this, 0);
      this.scroll.disabledSearch();
      this.scroll.setSize(358, 112);
      this.scroll.guiLeft = this.guiLeft + 4;
      this.scroll.guiTop = this.guiTop + 18;
      List<String> labels = new ArrayList<>();

      for (int i = 0; i < this.draft.sounds.size(); i++) {
         labels.add(i + 1 + ". " + this.draft.sounds.get(i));
      }

      this.scroll.setUnsortedList(labels);
      this.scroll.setSelectedIndex(this.selected);
      this.addScroll(this.scroll);
      this.addTextField(
         new GuiTextFieldNop(0, this, this.guiLeft + 4, this.guiTop + 135, 275, 20, this.selected < 0 ? "" : this.draft.sounds.get(this.selected))
      );
      this.getTextField(0).enabled = this.selected >= 0;
      this.getTextField(0).setResponder(value -> {
         if (this.selected >= 0 && this.selected < this.draft.sounds.size()) {
            this.draft.sounds.set(this.selected, value);
         }
      });
      this.addButton(new GuiButtonNop(this, 0, this.guiLeft + 283, this.guiTop + 135, 79, 20, "mco.template.button.select"));
      this.getButton(0).setEnabled(this.selected >= 0);
      this.addButton(new GuiButtonNop(this, 1, this.guiLeft + 4, this.guiTop + 161, 70, 20, "gui.add"));
      this.addButton(new GuiButtonNop(this, 2, this.guiLeft + 78, this.guiTop + 161, 70, 20, "gui.remove"));
      this.addButton(new GuiButtonNop(this, 3, this.guiLeft + 152, this.guiTop + 161, 35, 20, "↑"));
      this.addButton(new GuiButtonNop(this, 4, this.guiLeft + 191, this.guiTop + 161, 35, 20, "↓"));
      this.getButton(2).setEnabled(this.selected >= 0);
      this.getButton(3).setEnabled(this.selected > 0);
      this.getButton(4).setEnabled(this.selected >= 0 && this.selected + 1 < this.draft.sounds.size());
      if (this.editPitch) {
         this.addLabel(new GuiLabel(1, "cnpcplus.arrays.pitch", this.guiLeft + 232, this.guiTop + 166));
         this.addButton(new GuiButtonYesNo(this, 5, this.guiLeft + 310, this.guiTop + 161, 52, 20, this.draft.randomPitch));
      }
   }

   private void storeField() {
      if (this.selected >= 0 && this.selected < this.draft.sounds.size() && this.getTextField(0) != null) {
         this.draft.sounds.set(this.selected, this.getTextField(0).getValue());
      }
   }

   public void buttonEvent(GuiButtonNop button) {
      this.storeField();
      switch (button.id) {
         case 0:
            this.setSubGui(new GuiSoundSelection(this.draft.sounds.get(this.selected)));
            return;
         case 1:
            this.draft.sounds.add("");
            this.selected = this.draft.sounds.size() - 1;
            break;
         case 2:
            this.draft.sounds.remove(this.selected);
            this.selected = Math.min(this.selected, this.draft.sounds.size() - 1);
            break;
         case 3:
         case 4:
            int next = this.selected + (button.id == 3 ? -1 : 1);
            if (this.selected < 0 || next < 0 || next >= this.draft.sounds.size()) {
               return;
            }

            Collections.swap(this.draft.sounds, this.selected, next);
            this.selected = next;
            break;
         case 5:
            this.draft.randomPitch = button.getValue() == 1;
      }

      this.init();
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      this.storeField();
      this.selected = scroll.getSelectedIndex();
      this.init();
   }

   public void scrollDoubleClicked(String label, GuiCustomScrollNop scroll) {
   }

   public void subGuiClosed(Screen subgui) {
      if (subgui instanceof GuiSoundSelection sound && sound.selectedResource != null && this.selected >= 0) {
         this.draft.sounds.set(this.selected, sound.selectedResource.toString());
         this.getTextField(0).setValue(sound.selectedResource.toString());
      }
   }

   public void save() {
      this.storeField();
      this.commit.accept(this.draft.copy());
   }
}

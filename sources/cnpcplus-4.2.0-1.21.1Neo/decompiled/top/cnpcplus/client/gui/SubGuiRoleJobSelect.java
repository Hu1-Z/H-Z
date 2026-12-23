package top.cnpcplus.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import noppes.npcs.client.gui.mainmenu.GuiNpcAdvanced;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import top.cnpcplus.mixin.GuiButtonOptionsAccess;
import top.cnpcplus.wand.WandTools;

public final class SubGuiRoleJobSelect extends GuiBasic implements ICustomScrollListener {
   private final GuiNpcAdvanced parent;
   private final int buttonId;
   private final String[] options;
   private final List<Integer> visible = new ArrayList<>();
   private String search = "";
   private GuiCustomScrollNop list;

   public SubGuiRoleJobSelect(GuiNpcAdvanced parent, int buttonId) {
      this.parent = parent;
      this.buttonId = buttonId;
      this.options = (String[])((GuiButtonOptionsAccess)parent.getButton(buttonId)).cnpcplus$options().clone();
      this.imageWidth = 280;
      this.imageHeight = 220;
      this.setBackground("menubg.png");
   }

   public void init() {
      super.init();
      this.addTextField(new GuiTextFieldNop(0, this, this.guiLeft + 12, this.guiTop + 28, 256, 20, this.search));
      this.addWidget(this.getTextField(0));
      this.getTextField(0).setResponder(value -> {
         this.search = value;
         this.filter();
      });
      this.list = new GuiCustomScrollNop(this, 0);
      this.list.disabledSearch();
      this.list.setSize(256, 136);
      this.list.guiLeft = this.guiLeft + 12;
      this.list.guiTop = this.guiTop + 52;
      this.addScroll(this.list);
      this.addButton(new GuiButtonNop(this, 0, this.guiLeft + 12, this.guiTop + 194, 122, 20, "gui.select"));
      this.addButton(new GuiButtonNop(this, 1, this.guiLeft + 146, this.guiTop + 194, 122, 20, "gui.cancel"));
      this.filter();
   }

   private void filter() {
      this.visible.clear();
      List<String> labels = new ArrayList<>();

      for (int i = 0; i < this.options.length; i++) {
         String label = I18n.get(this.options[i], new Object[0]);
         if (WandTools.matches(this.search, label) || WandTools.matches(this.search, this.options[i])) {
            this.visible.add(i);
            labels.add(i + "  " + label);
         }
      }

      this.list.setUnsortedList(labels);
      int selected = this.visible.indexOf(this.parent.getButton(this.buttonId).getValue());
      this.list.setSelectedIndex(selected);
      this.getButton(0).setEnabled(selected >= 0);
   }

   private void select() {
      int index = this.list.getSelectedIndex();
      if (index >= 0 && index < this.visible.size() && this.parent.npc != null) {
         GuiButtonNop button = this.parent.getButton(this.buttonId);
         int value = this.visible.get(index);
         if (value != button.getValue()) {
            button.setDisplay(value);
            this.parent.buttonEvent(button);
         }

         this.close();
      }
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 0) {
         this.select();
      } else {
         this.close();
      }
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      this.getButton(0).setEnabled(scroll.getSelectedIndex() >= 0);
   }

   public void scrollDoubleClicked(String selected, GuiCustomScrollNop scroll) {
      this.select();
   }

   public boolean mouseClicked(double x, double y, int button) {
      boolean handled = super.mouseClicked(x, y, button);
      if (!this.hasSubGui()) {
         this.setFocused(this.getTextField(0).isFocused() ? this.getTextField(0) : null);
         this.setDragging(button == 0 && this.getTextField(0).isFocused());
      }

      return handled;
   }

   public void render(GuiGraphics g, int x, int y, float partial) {
      super.render(g, x, y, partial);
      g.drawString(
         this.font,
         I18n.get(this.buttonId == 8 ? "cnpcplus.select.roles" : "cnpcplus.select.jobs", new Object[0])
            + "  "
            + this.visible.size()
            + "/"
            + this.options.length,
         this.guiLeft + 12,
         this.guiTop + 12,
         2105376,
         false
      );
   }
}

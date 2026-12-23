package noppes.npcs.shared.client.gui.components;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList.Entry;
import net.minecraft.network.chat.Component;
import noppes.npcs.shared.common.util.NaturalOrderComparator;

public class GuiStringSlotNop<E extends GuiStringSlotNop.ListEntry> extends ObjectSelectionList {
   public HashSet<String> selectedList = new HashSet<>();
   private boolean multiSelect;
   private GuiBasic parent;

   public GuiStringSlotNop(Collection<String> list, GuiBasic parent, boolean multiSelect) {
      super(Minecraft.getInstance(), parent.width, parent.height - 96, 32, 9 + 3);
      this.parent = parent;
      this.multiSelect = multiSelect;
      if (list != null) {
         this.setList(list);
      }
   }

   public void setList(Collection<String> l) {
      this.clearEntries();
      List<String> list = new ArrayList<>(l);
      Collections.sort(list, new NaturalOrderComparator());

      for (String s : list) {
         this.addEntry(new GuiStringSlotNop.ListEntry(s));
      }

      this.setSelected((GuiStringSlotNop.ListEntry)null);
   }

   public void setColoredList(Map<String, Integer> m) {
      this.clearEntries();
      List<String> list = new ArrayList<>(m.keySet());
      Collections.sort(list, new NaturalOrderComparator());

      for (String s : list) {
         this.addEntry(new GuiStringSlotNop.ListEntry(s, m.get(s)));
      }

      this.setSelected((GuiStringSlotNop.ListEntry)null);
   }

   public void setSelected(String s) {
      if (s == null) {
         this.setSelected((GuiStringSlotNop.ListEntry)null);
      } else {
         for (Object e : this.children()) {
            if (((GuiStringSlotNop.ListEntry)e).data.equals(s)) {
               this.setSelected((GuiStringSlotNop.ListEntry)e);
            }
         }
      }
   }

   public String getSelectedString() {
      return this.getSelected() == null ? null : ((GuiStringSlotNop.ListEntry)this.getSelected()).data;
   }

   protected boolean isSelectedItem(int i) {
      return !this.multiSelect ? super.isSelectedItem(i) : this.selectedList.contains(((GuiStringSlotNop.ListEntry)this.getEntry(i)).data);
   }

   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.parent.renderBackground(graphics, mouseX, mouseY, partialTicks);
      super.renderWidget(graphics, mouseX, mouseY, partialTicks);
   }

   public void clear() {
      this.clearEntries();
   }

   public class ListEntry extends Entry {
      public final String data;
      public final int color;
      private long prevTime = 0L;

      public ListEntry(String data) {
         this.data = data;
         this.color = 16777215;
      }

      public ListEntry(String data, int color) {
         this.data = data;
         this.color = color;
      }

      public void render(
         GuiGraphics graphics, int index, int rowTop, int rowBottom, int width, int height, int mouseX, int mouseY, boolean mouseOver, float partialTicks
      ) {
         graphics.drawString(GuiStringSlotNop.this.parent.getFontRenderer(), this.data, rowBottom, rowTop, this.color);
      }

      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         long time = System.currentTimeMillis();
         GuiStringSlotNop<E>.ListEntry s = (GuiStringSlotNop.ListEntry)GuiStringSlotNop.this.getSelected();
         if (s == this && time - this.prevTime < 400L) {
            GuiStringSlotNop.this.parent.doubleClicked();
         }

         this.prevTime = time;
         GuiStringSlotNop.this.setSelected(this);
         if (GuiStringSlotNop.this.selectedList.contains(this.data)) {
            GuiStringSlotNop.this.selectedList.remove(this.data);
         } else {
            GuiStringSlotNop.this.selectedList.add(this.data);
         }

         GuiStringSlotNop.this.parent.elementClicked();
         return true;
      }

      public Component getNarration() {
         return Component.literal(this.data);
      }
   }
}

package top.cnpcplus.wand.client;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import top.cnpcplus.mixin.WandScrollAccess;
import top.cnpcplus.wand.WandTools;

final class WandNpcScroll extends GuiCustomScrollNop {
   private final GuiWandNpcList owner;
   private final Set<String> beforeDrag = new LinkedHashSet<>();
   private double startX;
   private double startY;
   private double mouseX;
   private double mouseY;
   private boolean dragging;
   private boolean rectangle;
   private long lastScroll;

   WandNpcScroll(GuiWandNpcList owner) {
      super(owner, 0, true);
      this.owner = owner;
      this.disabledSearch();
   }

   private WandScrollAccess access() {
      return (WandScrollAccess)this;
   }

   private int offset() {
      return this.access().cnpcplus$scrollY();
   }

   public boolean mouseClicked(double x, double y, int button) {
      return false;
   }

   public boolean mouseScrolled(double x, double y, double horizontal, double amount) {
      if (amount != 0.0 && !(x < this.guiLeft) && !(x >= this.guiLeft + this.getWidth()) && !(y < this.guiTop) && !(y >= this.guiTop + this.getHeight())) {
         this.access().cnpcplus$scrollY(Mth.clamp(this.offset() + (amount > 0.0 ? -14 : 14), 0, Math.max(0, this.access().cnpcplus$maxScrollY())));
         if (this.dragging && this.rectangle) {
            this.selectRectangle();
         }

         return true;
      } else {
         return false;
      }
   }

   boolean pointerDown(double x, double y, int button) {
      if (button == 0
         && !(x < this.guiLeft + 2)
         && !(x >= this.guiLeft + this.getWidth() - 12)
         && !(y < this.guiTop + 2)
         && !(y >= this.guiTop + this.getHeight() - 2)) {
         this.beforeDrag.clear();
         if (Screen.hasControlDown()) {
            this.beforeDrag.addAll(this.getSelectedList());
         }

         this.startX = this.mouseX = x;
         this.mouseY = y;
         this.startY = y + this.offset();
         this.dragging = true;
         this.rectangle = false;
         this.lastScroll = System.nanoTime();
         int row = (int)Math.floor((y - this.guiTop - 1.0 + this.offset()) / 14.0);
         Set<String> next = new LinkedHashSet<>(this.beforeDrag);
         if (row >= 0 && row < this.list.size()) {
            String label = (String)this.list.get(row);
            if (!next.add(label)) {
               next.remove(label);
            }

            this.setSelected(label);
         } else {
            this.setSelectedIndex(-1);
         }

         this.setSelectedList(next);
         this.owner.selectionChanged();
         return true;
      } else {
         return false;
      }
   }

   boolean pointerDrag(double x, double y, int button) {
      if (this.dragging && button == 0) {
         this.mouseX = x;
         this.mouseY = y;
         if (Math.abs(x - this.startX) > 3.0 || Math.abs(y + this.offset() - this.startY) > 3.0) {
            this.rectangle = true;
         }

         if (this.rectangle) {
            this.selectRectangle();
         }

         return true;
      } else {
         return false;
      }
   }

   boolean pointerUp(int button) {
      if (this.dragging && button == 0) {
         this.cancelDrag();
         return true;
      } else {
         return false;
      }
   }

   void cancelDrag() {
      this.dragging = this.rectangle = false;
      this.beforeDrag.clear();
   }

   private void selectRectangle() {
      Set<String> next = new LinkedHashSet<>(this.beforeDrag);
      double endY = Mth.clamp(this.mouseY, this.guiTop + 2, this.guiTop + this.getHeight() - 2) + this.offset();

      for (int i = 0; i < this.list.size(); i++) {
         double top = this.guiTop + 1 + i * 14;
         if (WandTools.intersects(this.startX, this.startY, this.mouseX, endY, this.guiLeft + 2, top, this.guiLeft + this.getWidth() - 12, top + 14.0)) {
            next.add((String)this.list.get(i));
         }
      }

      this.setSelectedList(next);
      this.owner.selectionChanged();
   }

   protected void drawItems(GuiGraphics graphics) {
      super.drawItems(graphics);
      int borderWidth = this.getWidth() - (this.access().cnpcplus$maxScrollY() > 0 ? 15 : 5);

      for (int row = (this.offset() + 13) / 14; row < this.list.size(); row++) {
         int textY = row * 14 + 4 - this.offset();
         if (textY + 12 >= this.getHeight()) {
            break;
         }

         if (this.owner.isIndividuallyFrozen((String)this.list.get(row))) {
            graphics.renderOutline(2, textY - 3, borderWidth, 14, -13398529);
         }
      }
   }

   public void render(GuiGraphics graphics, int x, int y, float partial) {
      if (this.dragging && this.rectangle && System.nanoTime() - this.lastScroll >= 70000000L) {
         int direction = this.mouseY < this.guiTop + 12 ? -1 : (this.mouseY > this.guiTop + this.getHeight() - 12 ? 1 : 0);
         this.access().cnpcplus$scrollY(Mth.clamp(this.offset() + direction * 14, 0, Math.max(0, this.access().cnpcplus$maxScrollY())));
         this.lastScroll = System.nanoTime();
         this.selectRectangle();
      }

      super.render(graphics, x, y, partial);
      if (this.dragging && this.rectangle) {
         int left = (int)Mth.clamp(Math.min(this.startX, this.mouseX), this.guiLeft + 2, this.guiLeft + this.getWidth() - 12);
         int right = (int)Mth.clamp(Math.max(this.startX, this.mouseX), this.guiLeft + 2, this.guiLeft + this.getWidth() - 12);
         int top = (int)Mth.clamp(Math.min(this.startY - this.offset(), this.mouseY), this.guiTop + 2, this.guiTop + this.getHeight() - 2);
         int bottom = (int)Mth.clamp(Math.max(this.startY - this.offset(), this.mouseY), this.guiTop + 2, this.guiTop + this.getHeight() - 2);
         graphics.fill(left, top, right, bottom, 860142557);
         graphics.renderOutline(left, top, Math.max(1, right - left), Math.max(1, bottom - top), -12272675);
      }
   }
}

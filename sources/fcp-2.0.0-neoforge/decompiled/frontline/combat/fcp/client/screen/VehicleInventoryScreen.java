package frontline.combat.fcp.client.screen;

import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import frontline.combat.fcp.menu.VehicleInventoryMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class VehicleInventoryScreen extends AbstractContainerScreen<VehicleInventoryMenu> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fcp", "textures/gui/vehicle_inventory.png");
   private static final int TEX_W = 512;
   private static final int TEX_H = 512;
   private static final int TOP_H = 17;
   private static final int ROW_H = 18;
   private static final int BOTTOM_H = 97;
   private static final int NARROW_U = 0;
   private static final int NARROW_W = 176;
   private static final int WIDE_U = 200;
   private static final int WIDE_W = 194;
   private static final int KNOB_U = 400;
   private static final int KNOB_V = 0;
   private static final int KNOB_W = 12;
   private static final int KNOB_H = 15;
   private static final int BULK_U = 0;
   private static final int BULK_V = 140;
   private static final int CHANNEL_H = 36;
   private static final int TRACK_X = 175;
   private static final int TRACK_Y = 18;
   private static final int WELL_U = 460;
   private static final int WELL_V = 0;
   private static final int FRAME_S = 26;
   private static final int GRID_MARGIN = 8;
   private static final int WIDE_CELL = 70;
   private final boolean bulk;
   private final boolean scrollable;
   private final int panelU;
   private boolean draggingKnob;
   private static final int SORT_SIZE = 14;

   public VehicleInventoryScreen(VehicleInventoryMenu menu, Inventory playerInv, Component title) {
      super(menu, playerInv, title);
      this.bulk = menu.getStyle() == VehicleInventory.InventoryStyle.BULK;
      this.scrollable = menu.isScrollable();
      this.panelU = this.scrollable ? 200 : 0;
      this.imageWidth = this.scrollable ? 194 : 176;
      this.imageHeight = 17 + (this.bulk ? this.bulkRows() * 36 : menu.getVisibleRows() * 18) + 97;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   private int trackTravel() {
      return ((VehicleInventoryMenu)this.menu).getVisibleRows() * 18 - 2 - 15;
   }

   protected void init() {
      super.init();
      boolean grid = !this.bulk && ((VehicleInventoryMenu)this.menu).getVisibleRows() > 0;
      if (grid) {
         int rightEdge = this.scrollable ? 173 : this.imageWidth - 6;
         int bx = this.leftPos + rightEdge - 14;
         int by = this.topPos + 2;
         this.addRenderableWidget(new SortButton(bx, by, this::sendSort));
      }
   }

   private void sendSort() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.gameMode != null) {
         mc.gameMode.handleInventoryButtonClick(((VehicleInventoryMenu)this.menu).containerId, 2000);
      }
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = (this.width - this.imageWidth) / 2;
      int y = (this.height - this.imageHeight) / 2;
      if (this.bulk) {
         int bulkCursor = y;
         graphics.blit(TEXTURE, x, bulkCursor, 0.0F, 140.0F, this.imageWidth, 17, 512, 512);
         bulkCursor += 17;

         for (int row = 0; row < this.bulkRows(); row++) {
            graphics.blit(TEXTURE, x, bulkCursor, 0.0F, 157.0F, this.imageWidth, 36, 512, 512);
            bulkCursor += 36;
         }

         graphics.blit(TEXTURE, x, bulkCursor, 0.0F, 193.0F, this.imageWidth, 97, 512, 512);

         for (int channel = 0; channel < ((VehicleInventoryMenu)this.menu).getChannels(); channel++) {
            graphics.blit(TEXTURE, this.wellX(channel), this.wellY(channel), 460.0F, 0.0F, 26, 26, 512, 512);
         }
      } else {
         int cursor = y;
         graphics.blit(TEXTURE, x, cursor, this.panelU, 0.0F, this.imageWidth, 17, 512, 512);
         cursor += 17;

         for (int row = 0; row < ((VehicleInventoryMenu)this.menu).getVisibleRows(); row++) {
            graphics.blit(TEXTURE, x, cursor, this.panelU, 17.0F, this.imageWidth, 18, 512, 512);
            cursor += 18;
         }

         graphics.blit(TEXTURE, x, cursor, this.panelU, 35.0F, this.imageWidth, 97, 512, 512);
         if (this.scrollable) {
            int max = ((VehicleInventoryMenu)this.menu).maxScrollRow();
            float progress = max == 0 ? 0.0F : (float)((VehicleInventoryMenu)this.menu).getScrollRow() / max;
            int knobY = y + 18 + Math.round(progress * this.trackTravel());
            graphics.blit(TEXTURE, x + 175, knobY, 400.0F, 0.0F, 12, 15, 512, 512);
         }
      }
   }

   private int bulkCols() {
      return ((VehicleInventoryMenu)this.menu).bulkCols();
   }

   private int bulkRows() {
      return ((VehicleInventoryMenu)this.menu).bulkRows();
   }

   private int cellWidth() {
      return (this.imageWidth - 16) / this.bulkCols();
   }

   private int wellX(int channel) {
      int col = channel % this.bulkCols();
      int cellX = this.leftPos + 8 + col * this.cellWidth();
      return cellX + (this.cellWidth() - 26) / 2;
   }

   private int wellY(int channel) {
      int row = channel / this.bulkCols();
      return this.topPos + 17 + row * 36 + 1;
   }

   private void renderBulk(GuiGraphics graphics) {
      boolean roomForCapacity = this.cellWidth() >= 70;

      for (int channel = 0; channel < ((VehicleInventoryMenu)this.menu).getChannels(); channel++) {
         int wx = this.wellX(channel);
         int wy = this.wellY(channel);
         ItemStack type = ((VehicleInventoryMenu)this.menu).bulkTypeOf(channel);
         Component label;
         int colour;
         if (type.isEmpty()) {
            label = Component.translatable("gui.fcp.bulk.empty");
            colour = 8421504;
         } else {
            graphics.renderItem(type, wx + 5, wy + 5);
            String count = formatCount(((VehicleInventoryMenu)this.menu).bulkCountOf(channel));
            label = Component.literal(roomForCapacity ? count + " / " + formatCount(((VehicleInventoryMenu)this.menu).bulkCapacityOf(channel)) : count);
            colour = 4210752;
         }

         int cellX = this.leftPos + 8 + channel % this.bulkCols() * this.cellWidth();
         int tx = cellX + this.cellWidth() / 2 - this.font.width(label) / 2;
         graphics.drawString(this.font, label, tx, wy + 26 + 1, colour, false);
      }
   }

   private static String formatCount(int count) {
      return String.format("%,d", count);
   }

   private int frameUnderMouse(double mouseX, double mouseY) {
      if (!this.bulk) {
         return -1;
      }

      for (int channel = 0; channel < ((VehicleInventoryMenu)this.menu).getChannels(); channel++) {
         int wx = this.wellX(channel);
         int wy = this.wellY(channel);
         if (mouseX >= wx && mouseX < wx + 26 && mouseY >= wy && mouseY < wy + 26) {
            return channel;
         }
      }

      return -1;
   }

   private void sendButton(int id) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.gameMode != null) {
         mc.gameMode.handleInventoryButtonClick(((VehicleInventoryMenu)this.menu).containerId, id);
      }
   }

   private void scrollTo(int row) {
      int clamped = Mth.clamp(row, 0, ((VehicleInventoryMenu)this.menu).maxScrollRow());
      if (clamped != ((VehicleInventoryMenu)this.menu).getScrollRow()) {
         ((VehicleInventoryMenu)this.menu).setScrollRow(clamped);
         this.sendButton(clamped);
      }
   }

   private void scrollToMouse(double mouseY) {
      int travel = this.trackTravel();
      if (travel > 0) {
         float progress = Mth.clamp((float)(mouseY - (this.topPos + 18) - 7.5) / travel, 0.0F, 1.0F);
         this.scrollTo(Math.round(progress * ((VehicleInventoryMenu)this.menu).maxScrollRow()));
      }
   }

   private boolean overTrack(double mouseX, double mouseY) {
      return mouseX >= this.leftPos + 175
         && mouseX < this.leftPos + 175 + 12
         && mouseY >= this.topPos + 18
         && mouseY < this.topPos + 18 + ((VehicleInventoryMenu)this.menu).getVisibleRows() * 18;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double delta) {
      if (this.scrollable) {
         this.scrollTo(((VehicleInventoryMenu)this.menu).getScrollRow() - (int)Math.signum(delta));
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, deltaX, delta);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      int frame = this.frameUnderMouse(mouseX, mouseY);
      if (frame >= 0) {
         if (hasShiftDown()) {
            this.sendButton(1200 + frame);
         } else {
            this.sendButton(((VehicleInventoryMenu)this.menu).getCarried().isEmpty() ? 1100 + frame : 1000);
         }

         return true;
      } else if (this.scrollable && this.overTrack(mouseX, mouseY)) {
         this.draggingKnob = true;
         this.scrollToMouse(mouseY);
         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (this.draggingKnob) {
         this.scrollToMouse(mouseY);
         return true;
      } else {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.draggingKnob = false;
      return super.mouseReleased(mouseX, mouseY, button);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      if (this.bulk) {
         this.renderBulk(graphics);
      }

      this.renderTooltip(graphics, mouseX, mouseY);
      int frame = this.frameUnderMouse(mouseX, mouseY);
      if (frame >= 0) {
         ItemStack type = ((VehicleInventoryMenu)this.menu).bulkTypeOf(frame);
         if (!type.isEmpty()) {
            graphics.renderTooltip(this.font, type, mouseX, mouseY);
         }
      }
   }
}

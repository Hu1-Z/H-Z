package dev.fieldmed.client;

import com.raiiiden.fracturepoint.client.gui.GearScreen;
import com.raiiiden.fracturepoint.gear.GearMenu;
import dev.fieldmed.ExternalPocketLayout;
import dev.fieldmed.ExternalPockets;
import dev.fieldmed.Pockets;
import dev.fieldmed.StoragePack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;

final class TacticalExternalScreens {
   private TacticalExternalScreens() {
   }

   static void opening(Opening event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         if (event.getNewScreen() instanceof CraftingScreen screen
            && !(screen instanceof TacticalExternalScreens.Table)
            && ExternalPockets.of(screen.getMenu()) != null) {
            event.setNewScreen(new TacticalExternalScreens.Table((CraftingMenu)screen.getMenu(), mc.player.getInventory(), screen.getTitle()));
            return;
         }

         if (event.getNewScreen() instanceof AbstractContainerScreen<?> screen
            && !(screen instanceof TacticalExternalScreens.Storage)
            && ExternalPockets.storageMenu(screen.getMenu())
            && ExternalPockets.of(screen.getMenu()) != null) {
            event.setNewScreen(new TacticalExternalScreens.Storage(screen.getMenu(), mc.player.getInventory(), screen.getTitle()));
            return;
         }

         if (Pockets.FP) {
            TacticalExternalScreens.Bridge.opening(event, mc.player.getInventory());
         }
      }
   }

   private static void panels(GuiGraphics g, AbstractContainerMenu menu, int left, int top, int mx, int my) {
      TacticalUi.panel(g, left, top, 176, 198);
      TacticalUi.panel(g, left + 180, top, 138, 198);

      for (Slot slot : menu.slots) {
         if (!(slot instanceof StoragePack.PackSlot) || StoragePack.of(menu) == null || StoragePack.of(menu).opened()) {
            int x = left + slot.x - 1;
            int y = top + slot.y - 1;
            boolean active = slot.isActive();
            TacticalUi.cell(g, x, y, 18, 18, active && mx >= x && mx < x + 18 && my >= y && my < y + 18, false, active);
            if (KitClient.enabled()
               && active
               && slot.container instanceof Inventory
               && slot.getContainerSlot() >= 0
               && slot.getContainerSlot() < 3
               && slot.getItem().isEmpty()) {
               TacticalUi.hotbarGhost(g, slot.getContainerSlot(), x, y);
            }
         }
      }

      ExternalPockets pockets = ExternalPockets.of(menu);
      if (pockets != null && (pockets.restricted() || !pockets.ready() && KitClient.enabled())) {
         for (int i = 1; i < 3; i++) {
            int y = top + ExternalPocketLayout.separatorY(i);
            g.fill(left + 186, y, left + 318 - 6, y + 1, -12234149);
         }
      }
   }

   private static void labels(GuiGraphics g, AbstractContainerMenu menu, Component title) {
      Font font = TacticalUi.font();
      g.drawString(font, font.plainSubstrByWidth(title.getString(), 160), 8, 6, -1775380, false);

      for (Slot slot : menu.slots) {
         if (slot.container instanceof Inventory && slot.getContainerSlot() == 0) {
            g.drawString(font, "Быстрый доступ", 8, slot.y - 12, -5852742, false);
            break;
         }
      }

      ExternalPockets pockets = ExternalPockets.of(menu);
      if (pockets != null) {
         if (pockets.restricted() || !pockets.ready() && KitClient.enabled()) {
            String[] names = new String[]{"Бронежилет", "Куртка", "Штаны"};
            String[] icons = new String[]{"vest", "jacket", "pants"};

            for (int visual = 0; visual < 3; visual++) {
               int y = ExternalPocketLayout.headingY(visual);
               int color = pockets.available(2 - visual) ? -1775380 : -5852742;
               TacticalUi.icon(g, icons[visual], 188, y, 12, color);
               g.drawString(font, names[visual], 205, y + 2, color, false);
            }
         } else {
            TacticalUi.icon(g, "backpack", 188, 11, 12, -5852742);
            g.drawString(font, "Инвентарь", 205, 13, -1775380, false);
         }
      }
   }

   private static final class Bridge {
      static void opening(Opening event, Inventory inv) {
         if (event.getNewScreen() instanceof GearScreen screen
            && !(screen instanceof TacticalExternalScreens.Pack)
            && ExternalPockets.of(screen.getMenu()) != null) {
            event.setNewScreen(new TacticalExternalScreens.Pack((GearMenu)screen.getMenu(), inv, screen.getTitle()));
         }
      }
   }

   private static final class Pack extends GearScreen {
      Pack(GearMenu menu, Inventory inv, Component title) {
         super(menu, inv, title);
         this.imageWidth = 318;
         this.imageHeight = 198;
      }

      protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
         TacticalExternalScreens.panels(g, this.menu, this.leftPos, this.topPos, mx, my);
         int max = ((GearMenu)this.menu).maxScrollRow();
         if (max > 0) {
            int x = this.leftPos + 176 - 6;
            int y = this.topPos + 18;
            int h = ((GearMenu)this.menu).visibleRows() * 18;
            g.fill(x, y, x + 4, y + h, -16052718);
            int pos = y + Math.round((float)((h - 12) * ((GearMenu)this.menu).scrollRow()) / (float)max);
            g.fill(x, pos, x + 4, pos + 12, -8413263);
         }
      }

      protected void renderLabels(GuiGraphics g, int mx, int my) {
         TacticalExternalScreens.labels(g, this.menu, this.title);
      }

      public boolean mouseScrolled(double x, double y, double dx, double dy) {
         return x >= (double)this.leftPos && x < (double)(this.leftPos + 176) && super.mouseScrolled(x, y, dx, dy);
      }
   }

   private static final class Storage extends AbstractContainerScreen<AbstractContainerMenu> {
      Storage(AbstractContainerMenu menu, Inventory inv, Component title) {
         super(menu, inv, title);
         this.imageWidth = 318;
         this.imageHeight = 198;
      }

      public void render(GuiGraphics g, int mx, int my, float partial) {
         super.render(g, mx, my, partial);
         this.renderTooltip(g, mx, my);
      }

      protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
         TacticalExternalScreens.panels(g, this.menu, this.leftPos, this.topPos, mx, my);
         StoragePack pack = StoragePack.of(this.menu);
         if (pack != null) {
            int x = this.leftPos + 7;
            int y = this.topPos + 127;
            boolean enabled = pack.status() != 0;
            TacticalUi.cell(g, x, y, 107, 13, mx >= x && mx < x + 107 && my >= y && my < y + 13, pack.opened(), enabled);

            String label = switch (pack.status()) {
               case 0 -> "Рюкзак не надет";
               default -> "Открыть рюкзак";
               case 2 -> pack.openingLabel();
               case 3 -> "Закрыть рюкзак";
            };
            g.drawString(this.font, label, x + 4, y + 3, enabled ? -1775380 : -5852742, false);
            if (pack.opened()) {
               for (int i = 0; i < 2; i++) {
                  int bx = this.leftPos + (i == 0 ? 117 : 155);
                  boolean active = i == 0 ? pack.page() > 0 : pack.page() + 1 < pack.pages();
                  TacticalUi.cell(g, bx, y, 13, 13, mx >= bx && mx < bx + 13 && my >= y && my < y + 13, false, active);
                  g.drawCenteredString(this.font, i == 0 ? "‹" : "›", bx + 6, y + 3, active ? -1775380 : -5852742);
               }

               g.drawCenteredString(this.font, pack.page() + 1 + "/" + pack.pages(), this.leftPos + 142, y + 3, -5852742);
            }
         }
      }

      protected void renderLabels(GuiGraphics g, int mx, int my) {
         TacticalExternalScreens.labels(g, this.menu, this.title);
      }

      public boolean mouseClicked(double x, double y, int button) {
         StoragePack pack = StoragePack.of(this.menu);
         if (button == 0 && pack != null && y >= (double)(this.topPos + 127) && y < (double)(this.topPos + 127 + 13)) {
            double local = x - (double)this.leftPos;
            int id = local >= 7.0 && local < 114.0
               ? 200
               : (pack.opened() && local >= 117.0 && local < 130.0 ? 201 : (pack.opened() && local >= 155.0 && local < 168.0 ? 202 : -1));
            if (id >= 0 && this.minecraft != null && this.minecraft.gameMode != null && this.menu.getCarried().isEmpty()) {
               this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
               return true;
            }
         }

         return super.mouseClicked(x, y, button);
      }
   }

   private static final class Table extends CraftingScreen implements ExternalPocketLayout.TacticalTable {
      Table(CraftingMenu menu, Inventory inv, Component title) {
         super(menu, inv, title);
         this.imageWidth = 318;
         this.imageHeight = 198;
      }

      protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
         TacticalExternalScreens.panels(g, this.menu, this.leftPos, this.topPos, mx, my);
         TacticalUi.arrow(g, this.leftPos + 104, this.topPos + 43, -8413263);
      }

      protected void renderLabels(GuiGraphics g, int mx, int my) {
         TacticalExternalScreens.labels(g, this.menu, this.title);
      }
   }
}

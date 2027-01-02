package dev.fieldmed.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.api.item.IGun;
import dev.fieldmed.KitMenu;
import dev.fieldmed.Pockets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

final class KitScreen extends Screen implements MenuAccess<KitMenu> {
   static final int WIDTH = 400;
   private static final int HEIGHT = 282;
   private static final int RADIUS = 53;
   private static boolean nextCraft;
   private final KitMenu menu;
   private final GunPreview[] previews = new GunPreview[]{new GunPreview(), new GunPreview(), new GunPreview()};
   private final List<KitScreen.Area> areas = new ArrayList<>();
   private boolean reserve;
   private boolean craft;
   private boolean showPockets;
   private int page;
   private int mx;
   private int my;
   private int left;
   private int top;
   private int heightUnits;
   private float scale;
   private KitScreen.Area pending;
   private ItemStack pendingOriginal = ItemStack.EMPTY;
   private double pressX;
   private double pressY;
   private boolean dragging;
   private int distribute = -1;
   private int distributionSource = -1;
   private boolean distributing;
   private final Set<Integer> distributed = new HashSet<>();
   private KitScreen.Wheel wheel;

   KitScreen(KitMenu menu, Inventory inventory, Component title) {
      super(title);
      this.menu = menu;
      this.craft = !menu.looting();
      nextCraft = false;
      this.showPockets = !menu.looting();
   }

   static void requestCraft(boolean craft) {
      nextCraft = craft;
   }

   static float screenScale(int w, int h) {
      return TacticalLayout.scaleFor(w, h, 400, 282);
   }

   static int screenTop(int h, float s) {
      return TacticalLayout.top(h, 282, s);
   }

   public KitMenu getMenu() {
      return this.menu;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean shouldCloseOnEsc() {
      return true;
   }

   public void onClose() {
      if (this.minecraft.player != null) {
         this.minecraft.player.closeContainer();
      }
   }

   public void tick() {
      if (this.minecraft.player == null || this.minecraft.player.containerMenu != this.menu) {
         this.minecraft.setScreen(null);
      }
   }

   protected void init() {
      this.heightUnits = 282;
      this.scale = screenScale(this.width, this.height);
      this.left = TacticalLayout.leftFor(this.width, 400, this.scale);
      this.top = TacticalLayout.top(this.height, this.heightUnits, this.scale);
      this.wheel = null;
      this.pending = null;
      this.dragging = false;
      this.distribute = -1;
      this.distributing = false;
      this.distributed.clear();
      TacticalCursor.restore(this);
   }

   private void mouse(double x, double y) {
      this.mx = TacticalLayout.local(x, this.left, this.scale);
      this.my = TacticalLayout.local(y, this.top, this.scale);
   }

   private Slot slot(int i) {
      return this.menu.getSlot(i);
   }

   private ItemStack stack(int i) {
      return this.slot(i).getItem();
   }

   private boolean active(int i) {
      return i >= 0 && i < this.menu.slots.size() && this.slot(i).isActive();
   }

   private void text(GuiGraphics g, String s, int x, int y, int c) {
      g.drawString(this.font, s, x, y, c, false);
   }

   private KitScreen.Area add(GuiGraphics g, int x, int y, int w, int h, int id, String action, String hint, boolean selected, boolean enabled) {
      KitScreen.Area a = new KitScreen.Area(x, y, w, h, id, action, hint, enabled);
      TacticalUi.cell(g, x, y, w, h, a.inside(this.mx, this.my) && this.wheel == null, selected, enabled);
      this.areas.add(a);
      return a;
   }

   private void button(GuiGraphics g, int x, int y, int w, int h, String action, String label, String icon) {
      this.add(g, x, y, w, h, -1, action, label, false, true);
      if (!icon.isEmpty()) {
         TacticalUi.icon(g, icon, x + 2, y + (h - 14) / 2, 14, -5852742);
      }

      if (!label.isEmpty()) {
         this.text(g, this.font.plainSubstrByWidth(label, w - (icon.isEmpty() ? 4 : 20)), x + (icon.isEmpty() ? 2 : 18), y + (h - 8) / 2, -1775380);
      }
   }

   private void cell(GuiGraphics g, int id, int x, int y, int size, String ghost, String hint) {
      boolean enabled = this.active(id);
      boolean selected = id >= 36 && id < 45 && this.minecraft.player.getInventory().selected == id - 36;
      this.add(g, x, y, size, size, id, "", hint, selected, enabled);
      ItemStack item = this.stack(id);
      if (!item.isEmpty()) {
         int itemSize = size <= 22 ? size - 2 : Math.min(30, size - 6);
         TacticalUi.item(g, item, x + (size - itemSize) / 2, y + (size - itemSize) / 2, itemSize);
      } else if (id >= 36 && id < 39 && enabled) {
         TacticalUi.hotbarGhost(g, id - 36, x, y);
      } else if (!ghost.isEmpty()) {
         int iconSize = size <= 22 ? 12 : size - 3;
         TacticalUi.icon(g, ghost, x + (size - iconSize) / 2, y + (size - iconSize) / 2, iconSize, enabled ? -5852742 : -13617088);
      } else if (!enabled) {
         g.fill(x + 7, y + 8, x + 11, y + 9, -12234149);
      }
   }

   private void weapon(GuiGraphics g, int number, int x, int y, int w, int h, String icon) {
      int id = 35 + number;
      this.add(
         g,
         x,
         y,
         w,
         h,
         id,
         "",
         number == 3 ? "Кобура" : (number == 1 ? "На спине" : "На ремне"),
         this.minecraft.player.getInventory().selected == number - 1,
         true
      );
      ItemStack item = this.stack(id);
      if (item.isEmpty()) {
         if (number == 3) {
            int size = Math.min(h - 4, w - 4);
            TacticalUi.icon(g, icon, x + (w - size) / 2, y + (h - size) / 2, size, -3024674);
         } else {
            int iw = Math.min(w - 12, 94);
            int ih = Math.round((float)iw * 80.0F / 256.0F);
            TacticalUi.wideIcon(g, icon, x + (w - iw) / 2, y + (h - ih) / 2, iw, ih, -3024674);
         }
      } else if (item.getItem() instanceof IGun) {
         int pw = Pockets.pistol(item) ? Math.min(w - 8, 34) : w - 10;
         if (!this.previews[number - 1].draw(g, item, x + (w - pw) / 2, y + 2, pw, h - 4)) {
            TacticalUi.item(g, item, x + w / 2 - 9, y + 3, 18);
         }
      } else {
         TacticalUi.item(g, item, x + w / 2 - 8, y + (h - 16) / 2, 16);
      }
   }

   private void gear(GuiGraphics g) {
      TacticalUi.panel(g, 0, 23, 208, 253);
      int n = 36;
      this.cell(g, 186, 22, 30, n, "dogtag", "Жетон");
      this.cell(g, 5, 78, 30, n, "helmet", "Голова");
      this.cell(g, 181, 135, 30, n, "mask", "Маска");
      this.cell(g, 183, 22, 71, n, "backpack", "Рюкзак");
      this.cell(g, 182, 78, 71, n, "jacket", "Куртка");
      this.cell(g, 6, 135, 71, n, "vest", "Бронежилет");
      TacticalGear.plateIndicators(g, this.stack(6), 175, 81, 12, 16, 2);
      this.cell(g, 184, 22, 112, n, "belt", "Пояс");
      this.cell(g, 7, 78, 112, n, "pants", "Штаны");
      this.cell(g, 185, 135, 112, n, "shoulders", "Наплечники");
      this.cell(g, 45, 22, 152, n, "hand", "Вторая рука");
      this.cell(g, 8, 78, 152, n, "boots", "Ботинки");
      g.fill(7, 193, 201, 194, -12234149);
      this.weapon(g, 2, 7, 199, 140, 33, "rifle");
      this.weapon(g, 1, 7, 237, 140, 33, "rifle");
      this.weapon(g, 3, 155, 212, 46, 46, "pistol");
   }

   private void pockets(GuiGraphics g) {
      TacticalUi.panel(g, 212, 23, 188, 253);
      String[] icons = new String[]{"vest", "jacket", "pants"};
      String[] hints = new String[]{"Бронежилет", "Куртка", "Штаны"};

      for (int group = 0; group < 3; group++) {
         int y = 29 + group * 78;
         TacticalUi.icon(g, icons[group], 223, y, 12, -5852742);
         this.text(g, hints[group], 239, y + 2, -1775380);

         for (int i = 0; i < 9; i++) {
            int id = TacticalLayout.pocketIndex(group, i);
            int x = TacticalLayout.pocketX(i);
            int yy = TacticalLayout.pocketY(group, i);
            if (this.menu.available(2 - group,i)) {
               this.cell(g, id, x, yy, 18, "", "");
            } else {
               TacticalUi.cell(g, x, yy, 18, 18, false, false, false);
            }
         }

         if (group < 2) {
            g.fill(223, y + 67, 390, y + 68, -12234149);
         }
      }

      if (this.menu.looting() || this.overflow() || !this.menu.restricted()) {
         this.button(g, 375, 26, 20, 16, "storage", "", "loot");
      }
   }

   private void craftInventory(GuiGraphics g) {
      boolean useReserve = !this.menu.restricted() || this.reserve;
      if (this.menu.restricted() && this.overflow()) {
         this.button(g, 375, 28, 20, 16, "craftStorage", "", this.reserve ? "vest" : "backpack");
      }

      if (useReserve) {
         TacticalUi.icon(g, "backpack", 223, 90, 12, -5852742);
         this.text(g, "Запас", 239, 92, -1775380);

         for (int i = 0; i < 27; i++) {
            this.cell(g, 154 + i, 230 + i % 5 * 24, 108 + i / 5 * 24, 18, "", "");
         }
      } else {
         String[] icons = new String[]{"vest", "jacket", "pants"};
         String[] hints = new String[]{"Бронежилет", "Куртка", "Штаны"};

         for (int group = 0; group < 3; group++) {
            int y = 88 + group * 60;
            TacticalUi.icon(g, icons[group], 223, y, 12, -5852742);
            this.text(g, hints[group], 239, y + 2, -1775380);

            for (int i = 0; i < 9; i++) {
               int id = TacticalLayout.pocketIndex(group, i);
               int x = 238 + i % 5 * 24;
               int yy = y + 15 + i / 5 * 21;
               if (this.menu.available(2 - group,i)) {
                  this.cell(g, id, x, yy, 18, "", "");
               } else {
                  TacticalUi.cell(g, x, yy, 18, 18, false, false, false);
               }
            }

            if (group < 2) {
               g.fill(223, y + 57, 390, y + 58, -12234149);
            }
         }
      }
   }

   private boolean overflow() {
      for (int i = 154; i < 181; i++) {
         if (this.slot(i).hasItem()) {
            return true;
         }
      }

      return false;
   }

   private void side(GuiGraphics g) {
      if (this.craft || !this.showPockets && (this.menu.looting() || this.reserve || !this.menu.restricted())) {
         TacticalUi.panel(g, 212, 23, 188, 253);
         if (this.craft && !this.menu.looting()) {
            TacticalUi.icon(g, "craft", 218, 31, 14, -8413263);

            for (int i = 0; i < 4; i++) {
               this.cell(g, i + 1, 254 + i % 2 * 20, 36 + i / 2 * 20, 18, "", "");
            }

            TacticalUi.arrow(g, 308, 55, -8413263);
            this.cell(g, 0, 326, 46, 18, "", "");
            g.fill(221, 81, 390, 82, -12234149);
            this.craftInventory(g);
         } else {
            boolean isLoot = this.menu.looting() && !this.reserve;
            int first = isLoot ? 46 : 154;
            int count = isLoot ? 108 : 27;
            int per = 56;
            int pages = (count + per - 1) / per;
            this.page = Math.max(0, Math.min(this.page, pages - 1));
            TacticalUi.icon(g, isLoot ? "loot" : "backpack", 218, 29, 12, -5852742);
            this.text(g, isLoot ? "Трофеи" : "Запас", 234, 31, -5852742);
            this.button(g, 375, 26, 20, 16, "pockets", "", "vest");

            for (int i = 0; i < per && this.page * per + i < count; i++) {
               this.cell(g, first + this.page * per + i, 219 + i % 7 * 24, 44 + i / 7 * 24, 22, "", "");
            }

            if (pages > 1) {
               this.button(g, 219, 241, 24, 15, "prev", "‹", "");
               this.text(g, this.page + 1 + "/" + pages, 292, 245, -5852742);
               this.button(g, 362, 241, 24, 15, "next", "›", "");
            }

            if (this.menu.looting() && (this.overflow() || this.reserve || !this.menu.restricted())) {
               this.button(g, 219, 259, 70, 14, "reserve", this.reserve ? "Трофеи" : "Запас", "");
            }
         }
      } else {
         this.pockets(g);
      }
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
      if (this.minecraft.player != null) {
         if (this.heightUnits != 282) {
            this.init();
         }

         this.mouse((double)mouseX, (double)mouseY);
         this.areas.clear();
         g.fill(0, 0, this.width, this.height, -1878323694);
         g.pose().pushPose();
         g.pose().translate((float)this.left, (float)this.top, 0.0F);
         g.pose().scale(this.scale, this.scale, 1.0F);
         TacticalUi.tabs(g, 0, 0, 0, this.mx, this.my);
         this.areas.add(new KitScreen.Area(382, 1, 18, 18, -1, "close", "", true));
         TacticalUi.close(g, 382, 1, this.mx >= 382 && this.mx < 400 && this.my >= 1 && this.my < 19);
         this.gear(g);
         this.side(g);
         int hotY = TacticalLayout.hudY(this.height, this.top, this.scale);
         TacticalUi.panel(g, 108, hotY - 2, 184, 22);

         for (int i = 0; i < 9; i++) {
            this.cell(g, 36 + i, 111 + i * 20, hotY, 18, "", "");
         }

         if (this.wheel != null) {
            this.drawWheel(g);
         }

         g.pose().popPose();
         TacticalHudPass.renderInventory(g, this.scale);
         ItemStack carried = this.menu.getCarried();
         if (!carried.isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(0.0F, 0.0F, 400.0F);
            TacticalUi.item(g, carried, mouseX - 8, mouseY - 8, 16);
            g.pose().popPose();
         } else if (this.wheel == null) {
            KitScreen.Area a = this.hovered();
            if (a != null) {
               if (a.id >= 0 && !this.stack(a.id).isEmpty()) {
                  KitClient.tooltip(g, this.stack(a.id), mouseX, mouseY);
               } else if (!a.hint.isEmpty()) {
                  g.renderTooltip(this.font, Component.literal(a.hint + (a.enabled ? "" : " · слот недоступен")), mouseX, mouseY);
               }
            }
         }
      }
   }

   private KitScreen.Area hovered() {
      for (int i = this.areas.size() - 1; i >= 0; i--) {
         if (this.areas.get(i).inside(this.mx, this.my)) {
            return this.areas.get(i);
         }
      }

      return null;
   }

   private void action(String action) {
      switch (action) {
         case "health":
            TacticalCursor.remember(this);
            this.onClose();
            this.minecraft.setScreen(new HealthScreen());
            break;
         case "close":
            this.onClose();
            break;
         case "reserve":
            this.reserve = !this.reserve;
            this.showPockets = false;
            this.page = 0;
            this.craft = false;
            break;
         case "craftStorage":
            this.reserve = !this.reserve;
            this.page = 0;
            break;
         case "storage":
            this.showPockets = false;
            this.reserve = !this.menu.looting();
            this.page = 0;
            break;
         case "pockets":
            this.showPockets = true;
            this.craft = !this.menu.looting();
            this.page = 0;
            break;
         case "prev":
            this.page = Math.max(0, this.page - 1);
            break;
         case "next":
            this.page++;
      }
   }

   private void tab(int tab) {
      if (tab == 0) {
         this.craft = !this.menu.looting();
         this.reserve = false;
         this.showPockets = !this.menu.looting();
         this.page = 0;
      } else {
         TacticalCursor.remember(this);
         this.onClose();
         TacticalUi.navigate(tab, this);
      }
   }

   private void click(int id, int button, ClickType type) {
      if (this.minecraft.player != null && this.minecraft.gameMode != null && this.minecraft.player.containerMenu == this.menu) {
         this.minecraft.gameMode.handleInventoryMouseClick(this.menu.containerId, id, button, type, this.minecraft.player);
      }
   }

   private boolean special(int id) {
      return TacticalLayout.wheelSlot(id);
   }

   private KitScreen.Option slotOption(int id, String name, String icon) {
      return new KitScreen.Option(name, icon, "slot", id, this.active(id), this.stack(id));
   }

   private void openWheel(KitScreen.Area a) {
      int id = a.id;
      ItemStack item = this.stack(id);
      List<KitScreen.Option> options;
      if (id == 6) {
         ItemStack back = TacticalGear.plate(item, false);
         ItemStack front = TacticalGear.plate(item, true);
         options = List.of(
            new KitScreen.Option("Спина", "plate", "back", -1, !back.isEmpty(), back),
            new KitScreen.Option("Грудь", "plate", "front", -1, !front.isEmpty(), front)
         );
      } else {
         if (id != 5) {
            return;
         }

         ItemStack goggles = TacticalGear.goggles(item);
         options = List.of(
            new KitScreen.Option("Очки", "goggles", "visor", -1, TacticalGear.visor(item), ItemStack.EMPTY),
            new KitScreen.Option("ПНВ", "nvg", "vision", -1, !goggles.isEmpty(), goggles)
         );
      }

      int cx = Math.max(55, Math.min(345, a.x + a.w + 53 + 4));
      int cy = Math.max(76, Math.min(this.heightUnits - 53 - 3, a.y + a.h / 2));
      this.wheel = new KitScreen.Wheel(cx, cy, id, item.copy(), options);
   }

   private void drawWheel(GuiGraphics g) {
      KitScreen.Wheel w = this.wheel;
      int n = w.options.size();
      int picked = TacticalLayout.sector((double)(this.mx - w.x), (double)(this.my - w.y), n, 53);
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 250.0F);
      g.flush();
      ring(g, w.x, w.y, 0, 53, 0.0, Math.PI * 2, -12234149);

      for (int i = 0; i < n; i++) {
         double a = (-Math.PI / 2) + (double)i * Math.PI * 2.0 / (double)n;
         double b = (-Math.PI / 2) + (double)(i + 1) * Math.PI * 2.0 / (double)n;
         KitScreen.Option o = w.options.get(i);
         ring(g, w.x, w.y, 10, 52, a + 0.018, b - 0.018, !o.enabled ? -16052718 : (picked == i ? -13616573 : -15328479));
      }

      ring(g, w.x, w.y, 0, 9, 0.0, Math.PI * 2, -16052718);
      g.flush();

      for (int i = 0; i < n; i++) {
         double angle = (-Math.PI / 2) + ((double)i + 0.5) * Math.PI * 2.0 / (double)n;
         int x = w.x + (int)Math.round(Math.cos(angle) * 32.0);
         int y = w.y + (int)Math.round(Math.sin(angle) * 30.0);
         KitScreen.Option o = w.options.get(i);
         if (!o.stack.isEmpty()) {
            TacticalUi.item(g, o.stack, x - 8, y - 10, 16);
         } else {
            TacticalUi.icon(g, o.icon, x - 8, y - 11, 16, o.enabled ? -8413263 : -5852742);
         }

         g.drawCenteredString(this.font, o.label, x, y + 8, o.enabled ? -1775380 : -5852742);
      }

      g.drawCenteredString(this.font, "×", w.x, w.y - 4, -5852742);
      if (picked >= 0 && !w.options.get(picked).enabled) {
         String hint = w.source == 6 ? "Установка пластины — через использование" : "Недоступно";
         int tx = Math.max(3, Math.min(400 - this.font.width(hint) - 3, w.x - this.font.width(hint) / 2));
         g.fill(tx - 2, w.y + 53 + 1, tx + this.font.width(hint) + 2, w.y + 53 + 13, -16052718);
         this.text(g, hint, tx, w.y + 53 + 3, -5852742);
      }

      g.pose().popPose();
   }

   private static void ring(GuiGraphics g, int cx, int cy, int inner, int outer, double start, double end, int color) {
      VertexConsumer v = g.bufferSource().getBuffer(RenderType.gui());
      Matrix4f matrix = g.pose().last().pose();
      int steps = Math.max(2, (int)Math.ceil((end - start) / 0.1));

      for (int i = 0; i < steps; i++) {
         double a = start + (end - start) * (double)i / (double)steps;
         double b = start + (end - start) * (double)(i + 1) / (double)steps;
         vertex(v, matrix, cx, cy, outer, a, color);
         vertex(v, matrix, cx, cy, inner, a, color);
         vertex(v, matrix, cx, cy, inner, b, color);
         vertex(v, matrix, cx, cy, outer, b, color);
      }
   }

   private static void vertex(VertexConsumer v, Matrix4f m, int x, int y, int radius, double a, int color) {
      v.addVertex(m, (float)x + (float)Math.cos(a) * (float)radius, (float)y + (float)Math.sin(a) * (float)radius, 0.0F).setColor(color);
   }

   private void chooseWheel() {
      KitScreen.Wheel w = this.wheel;
      this.wheel = null;
      int idx = TacticalLayout.sector((double)(this.mx - w.x), (double)(this.my - w.y), w.options.size(), 53);
      if (idx >= 0) {
         KitScreen.Option o = w.options.get(idx);
         if (o.enabled) {
            if (ItemStack.matches(w.original, this.stack(w.source))) {
               String var4 = o.action;
               switch (var4) {
                  case "slot":
                     if (this.active(o.slot)) {
                        this.click(o.slot, 0, ClickType.PICKUP);
                     }
                     break;
                  case "move":
                     if (this.active(o.slot)) {
                        this.click(o.slot, 0, ClickType.QUICK_MOVE);
                     }
                     break;
                  case "drop":
                     if (this.active(o.slot) && this.menu.getCarried().isEmpty()) {
                        this.click(o.slot, 0, ClickType.THROW);
                     }
                     break;
                  case "front":
                  case "back":
                     this.onClose();
                     TacticalGear.removePlate(o.action.equals("front"));
                     break;
                  case "vision":
                     this.onClose();
                     TacticalGear.toggleVision();
                     break;
                  case "visor":
                     this.onClose();
                     TacticalGear.toggleVisor();
               }
            }
         }
      }
   }

   public boolean mouseClicked(double x, double y, int button) {
      this.mouse(x, y);
      if (this.wheel != null) {
         if (button == 0) {
            this.chooseWheel();
         } else {
            this.wheel = null;
         }

         return true;
      } else {
         if (button == 0) {
            int tab = TacticalLayout.tabAt(this.mx, this.my, 0);
            if (tab >= 0) {
               this.tab(tab);
               return true;
            }
         }

         KitScreen.Area a = this.hovered();
         if (a == null) {
            if ((this.mx < 0 || this.my < 0 || this.mx >= 400 || this.my >= this.heightUnits) && button < 2) {
               this.click(-999, button, ClickType.PICKUP);
            }

            return true;
         } else if (a.id < 0) {
            if (button == 0) {
               this.action(a.action);
            }

            return true;
         } else if (!a.enabled || !this.active(a.id)) {
            return true;
         } else if (button == 2 && this.special(a.id)) {
            this.openWheel(a);
            return true;
         } else if (button == 1 && this.special(a.id) && this.menu.getCarried().isEmpty()) {
            this.openWheel(a);
            return true;
         } else if (button < 2 && !hasShiftDown() && !this.menu.getCarried().isEmpty() && this.canDistribute(a)) {
            this.distribute = button;
            this.distributionSource = a.id;
            this.pressX = (double)this.mx;
            this.pressY = (double)this.my;
            this.distributing = false;
            this.distributed.clear();
            return true;
         } else if (button != 0 || hasShiftDown() || !this.menu.getCarried().isEmpty() || !this.special(a.id) && this.stack(a.id).isEmpty()) {
            if (button < 2) {
               this.click(a.id, button, hasShiftDown() ? ClickType.QUICK_MOVE : ClickType.PICKUP);
            }

            return true;
         } else {
            this.pending = a;
            this.pendingOriginal = this.stack(a.id).copy();
            this.pressX = (double)this.mx;
            this.pressY = (double)this.my;
            this.dragging = false;
            return true;
         }
      }
   }

   private boolean canDistribute(KitScreen.Area a) {
      return a != null
         && a.id > 0
         && a.enabled
         && this.active(a.id)
         && this.menu.canDragTo(this.slot(a.id))
         && this.slot(a.id).mayPlace(this.menu.getCarried())
         && AbstractContainerMenu.canItemQuickReplace(this.slot(a.id), this.menu.getCarried(), true);
   }

   private void distributeAt(KitScreen.Area a) {
      if (this.canDistribute(a) && this.distributed.add(a.id)) {
         this.click(a.id, 1 | this.distribute << 2, ClickType.QUICK_CRAFT);
      }
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      if (this.distribute != button) {
         if (this.pending != null && button == 0) {
            this.mouse(x, y);
            if (!this.dragging && TacticalLayout.moved((double)this.mx, (double)this.my, this.pressX, this.pressY)) {
               this.dragging = true;
               if (this.active(this.pending.id)
                  && !this.pendingOriginal.isEmpty()
                  && ItemStack.matches(this.pendingOriginal, this.stack(this.pending.id))
                  && this.menu.getCarried().isEmpty()) {
                  this.click(this.pending.id, 0, ClickType.PICKUP);
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         this.mouse(x, y);
         if (!this.distributing && TacticalLayout.moved((double)this.mx, (double)this.my, this.pressX, this.pressY)) {
            this.distributing = true;
            this.click(-999, this.distribute << 2, ClickType.QUICK_CRAFT);

            for (KitScreen.Area a : this.areas) {
               if (a.id == this.distributionSource) {
                  this.distributeAt(a);
                  break;
               }
            }
         }

         if (this.distributing) {
            this.distributeAt(this.hovered());
         }

         return true;
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      if (this.distribute == button) {
         this.mouse(x, y);
         if (this.distributing) {
            this.distributeAt(this.hovered());
            this.click(-999, 2 | this.distribute << 2, ClickType.QUICK_CRAFT);
         } else {
            KitScreen.Area a = this.hovered();
            if (a != null && a.id == this.distributionSource && this.active(a.id)) {
               this.click(a.id, button, ClickType.PICKUP);
            }
         }

         this.distribute = -1;
         this.distributing = false;
         this.distributed.clear();
         return true;
      } else if (button == 0 && this.pending != null) {
         this.mouse(x, y);
         KitScreen.Area source = this.pending;
         this.pending = null;
         if (this.dragging) {
            KitScreen.Area target = this.hovered();
            if (target != null && target.id >= 0 && this.active(target.id) && !this.menu.getCarried().isEmpty()) {
               this.click(target.id, 0, ClickType.PICKUP);
            }
         } else if (source.inside(this.mx, this.my) && this.active(source.id) && ItemStack.matches(this.pendingOriginal, this.stack(source.id))) {
            if (this.special(source.id)) {
               this.openWheel(source);
            } else {
               this.click(source.id, 0, ClickType.PICKUP);
            }
         }

         this.dragging = false;
         return true;
      } else {
         return false;
      }
   }

   public boolean keyPressed(int key, int scan, int mods) {
      if (key == 256) {
         if (this.distributing) {
            this.click(-999, 2 | this.distribute << 2, ClickType.QUICK_CRAFT);
         }

         this.distribute = -1;
         this.distributing = false;
         this.distributed.clear();
         if (this.wheel != null) {
            this.wheel = null;
            return true;
         } else {
            this.onClose();
            return true;
         }
      } else if (this.minecraft.options.keyInventory.matches(key, scan)) {
         return true;
      } else if (KitClient.enabled() && FieldMedicineClient.OPEN.matches(key, scan)) {
         this.action("health");
         return true;
      } else {
         KitScreen.Area a = this.hovered();
         if (this.wheel == null && a != null && a.id >= 0 && this.active(a.id) && this.menu.getCarried().isEmpty()) {
            if (this.minecraft.options.keyDrop.matches(key, scan)) {
               this.click(a.id, hasControlDown() ? 1 : 0, ClickType.THROW);
               return true;
            }

            for (int i = 0; i < 9; i++) {
               if (this.minecraft.options.keyHotbarSlots[i].matches(key, scan)) {
                  this.click(a.id, i, ClickType.SWAP);
                  return true;
               }
            }
         }

         return super.keyPressed(key, scan, mods);
      }
   }

   private static record Area(int x, int y, int w, int h, int id, String action, String hint, boolean enabled) {
      boolean inside(int x0, int y0) {
         return x0 >= this.x && x0 < this.x + this.w && y0 >= this.y && y0 < this.y + this.h;
      }
   }

   private static record Option(String label, String icon, String action, int slot, boolean enabled, ItemStack stack) {
   }

   private static record Wheel(int x, int y, int source, ItemStack original, List<KitScreen.Option> options) {
   }
}


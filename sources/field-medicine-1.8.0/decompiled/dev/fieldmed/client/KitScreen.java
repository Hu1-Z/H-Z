package dev.fieldmed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.item.IGun;
import dev.fieldmed.KitMenu;
import dev.fieldmed.Pockets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

final class KitScreen extends Screen implements MenuAccess<KitMenu> {
   static final int WIDTH = 392;
   private static final int HEIGHT = 291;
   private static final int LINE = -12168882;
   private static final int PANEL = -233365985;
   private static final int WELL = -14406096;
   private static final String[] GROUPS = new String[]{"БРЮКИ", "ФОРМА", "БРОНЕЖИЛЕТ"};
   private final KitMenu menu;
   private final GunPreview[] previews = new GunPreview[]{new GunPreview(), new GunPreview(), new GunPreview()};
   private final List<KitScreen.Area> areas = new ArrayList<>();
   private boolean inventory;
   private int page;
   private int mx;
   private int my;
   private float scale;
   private int left;
   private int top;

   KitScreen(KitMenu var1, Inventory var2, Component var3) {
      super(var3);
      this.menu = var1;
   }

   public KitMenu getMenu() {
      return this.menu;
   }

   public boolean isPauseScreen() {
      return false;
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
      this.scale = screenScale(this.width, this.height);
      this.left = Math.round((this.width - 392.0F * this.scale) / 2.0F);
      this.top = screenTop(this.height, this.scale);
   }

   static float screenScale(int var0, int var1) {
      return Math.min(1.75F, Math.min((var0 - 8.0F) / 392.0F, (var1 - 8.0F) / panelHeight()));
   }

   static int screenTop(int var0, float var1) {
      return Math.round((var0 - panelHeight() * var1) / 2.0F);
   }

   private static int panelHeight() {
      if (!KitClient.enabled()) {
         return 291;
      } else {
         return FieldMedicineClient.condition().getBoolean("expanded") ? 360 : 312;
      }
   }

   private void label(GuiGraphics var1, String var2, int var3, int var4, int var5) {
      var1.drawString(this.font, var2, var3, var4, var5, false);
   }

   private void frame(GuiGraphics var1, KitScreen.Area var2, boolean var3) {
      boolean var4 = var2.inside(this.mx, this.my);
      var1.fill(var2.x, var2.y, var2.x + var2.w, var2.y + var2.h, var4 ? -12432826 : -14406096);
      var1.renderOutline(var2.x, var2.y, var2.w, var2.h, !var4 && !var3 ? -12168882 : -1524109);
      this.areas.add(var2);
   }

   private void button(GuiGraphics var1, int var2, int var3, int var4, int var5, String var6, String var7) {
      KitScreen.Area var8 = new KitScreen.Area(var2, var3, var4, var5, -1, var7);
      this.frame(var1, var8, false);
      var1.drawCenteredString(this.font, var6, var2 + var4 / 2, var3 + (var5 - 8) / 2, var8.inside(this.mx, this.my) ? -1524109 : -1644065);
   }

   private void drawItem(GuiGraphics var1, ItemStack var2, int var3, int var4, int var5) {
      PoseStack var6 = var1.pose();
      var6.pushPose();
      var6.translate(var3, var4, 0.0F);
      var6.scale(var5 / 16.0F, var5 / 16.0F, 1.0F);
      var1.renderItem(var2, 0, 0);
      var1.renderItemDecorations(this.font, var2, 0, 0);
      var6.popPose();
   }

   private void slot(GuiGraphics var1, int var2, int var3, int var4, int var5) {
      KitScreen.Area var6 = new KitScreen.Area(var2, var3, var4, var4, var5, "");
      this.frame(var1, var6, var5 >= 36 && var5 < 45 && this.minecraft.player.getInventory().selected == var5 - 36);
      ItemStack var7 = this.menu.getSlot(var5).getItem();
      if (!var7.isEmpty()) {
         this.drawItem(var1, var7, var2 + 2, var3 + 2, var4 - 4);
      }
   }

   private void gear(GuiGraphics var1, int var2, int var3, int var4, String var5) {
      this.label(var1, var5, var2, var3, -5984344);
      this.slot(var1, var2, var3 + 11, 39, var4);
   }

   private void weapon(GuiGraphics var1, int var2, int var3, int var4, int var5, String var6) {
      int var7 = var2 + 35;
      this.frame(var1, new KitScreen.Area(var3, var4, var5, 49, var7, ""), this.minecraft.player.getInventory().selected == var2 - 1);
      var1.fill(var3 + 1, var4 + 1, var3 + 13, var4 + 12, -5269397);
      this.label(var1, String.valueOf(var2), var3 + 4, var4 + 3, -233365985);
      ItemStack var8 = this.menu.getSlot(var7).getItem();
      String var9 = var8.isEmpty() ? var6 : var8.getHoverName().getString();
      String var10 = var9.replaceAll("§.", "");
      int var11 = var10.indexOf(" (");
      if (var11 > 0) {
         var10 = var10.substring(0, var11);
      }

      if (this.font.width(var10) > var5 - 17) {
         var1.pose().pushPose();
         var1.pose().translate(var3 + 15, var4 + 3, 0.0F);
         var1.pose().scale(0.8F, 0.8F, 1.0F);
         this.label(var1, this.font.plainSubstrByWidth(var10, (int)((var5 - 17) / 0.8F)), 0, 0, -1644065);
         var1.pose().popPose();
      } else {
         this.label(var1, var10, var3 + 16, var4 + 3, var8.isEmpty() ? -5984344 : -1644065);
      }

      Item var13;
      if ((var13 = var8.getItem()) instanceof IGun) {
         IGun var12 = (IGun)var13;
         int var14 = Pockets.pistol(var8) ? 44 : var5 - 10;
         if (!this.previews[var2 - 1].draw(var1, var8, var3 + (var5 - var14) / 2, var4 + 14, var14, 31)) {
            this.drawItem(var1, var8, var3 + var5 / 2 - 14, var4 + 15, 28);
         }

         String var15 = Integer.toString(var12.getCurrentAmmoCount(var8));
         this.label(var1, var15, var3 + var5 - this.font.width(var15) - 4, var4 + 38, -1524109);
      } else if (!var8.isEmpty()) {
         this.drawItem(var1, var8, var3 + var5 / 2 - 13, var4 + 16, 26);
      }
   }

   private void grid(GuiGraphics var1) {
      for (int var2 = 0; var2 < 3; var2++) {
         int var3 = 31 + var2 * 73;
         boolean var4 = this.menu.available(var2);
         this.label(var1, GROUPS[var2], 204, var3, var4 ? -1524109 : -5984344);

         for (int var5 = 0; var5 < 9; var5++) {
            int var6 = 204 + var5 % 3 * 20;
            int var7 = var3 + 10 + var5 / 3 * 20;
            if (var4) {
               this.slot(var1, var6, var7, 20, 9 + var2 * 9 + var5);
            } else {
               var1.fill(var6, var7, var6 + 19, var7 + 19, -15064797);
               var1.renderOutline(var6, var7, 19, 19, -13353667);
               var1.fill(var6 + 7, var7 + 9, var6 + 12, var7 + 10, -12168882);
            }
         }
      }
   }

   private boolean overflow() {
      for (int var1 = 0; var1 < 27; var1++) {
         if (this.menu.getSlot(154 + var1).hasItem()) {
            return true;
         }
      }

      return false;
   }

   private void side(GuiGraphics var1) {
      short var2 = 280;
      if (!this.inventory && !this.menu.looting()) {
         this.label(var1, "СОЗДАНИЕ", var2, 36, -1524109);

         for (int var7 = 0; var7 < 4; var7++) {
            this.slot(var1, var2 + 22 * (var7 % 2), 52 + 22 * (var7 / 2), 22, var7 + 1);
         }

         this.label(var1, "→", var2 + 53, 70, -5984344);
         this.slot(var1, var2 + 73, 60, 28, 0);
         this.button(var1, var2, 108, 104, 28, "Фракции", "factions");
         this.button(var1, var2, 141, 104, 28, "Квесты", "quests");
         this.button(var1, var2, 182, 104, 23, "Рюкзак", "pack");
         if (this.overflow()) {
            this.button(var1, var2, 211, 104, 23, "Забрать запас", "reserve");
         }
      } else {
         int var3 = this.inventory ? 154 : 46;
         int var4 = this.inventory ? 27 : 108;
         int var5 = (var4 + 34) / 35;
         this.page = Math.clamp(this.page, 0, var5 - 1);
         this.label(var1, this.inventory ? "ЗАПАС" : "ТРОФЕИ", var2, 34, -1524109);
         this.label(var1, this.page + 1 + " / " + var5, var2 + 72, 34, -5984344);

         for (int var6 = 0; var6 < 35 && this.page * 35 + var6 < var4; var6++) {
            this.slot(var1, var2 + 21 * (var6 % 5), 49 + 21 * (var6 / 5), 21, var3 + this.page * 35 + var6);
         }

         if (var5 > 1) {
            this.button(var1, var2, 200, 50, 18, "‹", "prev");
            this.button(var1, var2 + 54, 200, 50, 18, "›", "next");
         }

         if (this.inventory || !this.menu.restricted() || this.overflow()) {
            this.button(var1, var2, 224, 104, 19, this.inventory ? "Назад" : "Запас", "reserve");
         }
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.mx = (int)Math.floor((var2 - this.left) / this.scale);
      this.my = (int)Math.floor((var3 - this.top) / this.scale);
      this.areas.clear();
      var1.fill(0, 0, this.width, this.height, -1341649649);
      var1.pose().pushPose();
      var1.pose().translate(this.left, this.top, 0.0F);
      var1.pose().scale(this.scale, this.scale, 1.0F);
      if (KitClient.enabled()) {
         KitClient.tabs(var1, 0, 0, true, this.mx, this.my);
         this.areas.add(new KitScreen.Area(104, 0, 103, 21, -1, "health"));
      } else {
         this.label(var1, "ИНВЕНТАРЬ", 4, 6, -1644065);
      }

      this.button(var1, 341, 0, 51, 21, "ESC  ×", "close");
      var1.fill(0, 24, 196, 251, -233365985);
      var1.fill(199, 24, 269, 251, -233365985);
      var1.fill(272, 24, 392, 251, -233365985);
      var1.fill(0, 24, 196, 25, -1524109);
      this.button(var1, 9, 42, 49, 39, "Curios", "curios");
      this.label(var1, "АКСЕССУАРЫ", 9, 31, -5984344);
      this.gear(var1, 80, 31, 5, "ШЛЕМ");
      this.gear(var1, 145, 31, 7, "ШТАНЫ");
      this.gear(var1, 80, 85, 6, "БРОНЯ");
      this.gear(var1, 145, 85, 8, "ОБУВЬ");
      this.gear(var1, 9, 85, 45, "ЛЕВАЯ РУКА");
      this.weapon(var1, 2, 9, 141, 117, "НА РЕМНЕ");
      this.weapon(var1, 3, 129, 141, 58, "КОБУРА");
      this.weapon(var1, 1, 9, 195, 178, "НА СПИНЕ");
      this.grid(var1);
      this.side(var1);
      var1.fill(0, 254, 392, 291, -233365985);

      for (int var5 = 0; var5 < 9; var5++) {
         int var6 = 75 + var5 * 27;
         this.slot(var1, var6, 259, 26, 36 + var5);
         this.label(var1, Integer.toString(var5 + 1), var6 + 2, 260, var5 < 3 ? -1524109 : -5984344);
      }

      var1.pose().popPose();
      ItemStack var7 = this.menu.getCarried();
      if (!var7.isEmpty()) {
         var1.pose().pushPose();
         var1.pose().translate(0.0F, 0.0F, 380.0F);
         this.drawItem(var1, var7, var2 - 8, var3 - 8, 16);
         var1.pose().popPose();
      } else {
         KitScreen.Area var8 = this.hovered();
         if (var8 != null && var8.slot >= 0 && this.menu.getSlot(var8.slot).hasItem()) {
            KitClient.tooltip(var1, this.menu.getSlot(var8.slot).getItem(), var2, var3);
         }
      }
   }

   private KitScreen.Area hovered() {
      for (KitScreen.Area var1 : this.areas) {
         if (var1.inside(this.mx, this.my)) {
            return var1;
         }
      }

      return null;
   }

   private void action(String var1) {
      String var2 = var1;
      switch (var1.hashCode()) {
         case -1221262756:
            if (var2.equals("health")) {
               this.onClose();
               this.minecraft.setScreen(new HealthScreen());
               return;
            }
            break;
         case 3377907:
            if (var2.equals("next")) {
               this.page++;
               return;
            }
            break;
         case 3432985:
            if (var2.equals("pack")) {
               this.onClose();
               KitClient.send("pack");
               return;
            }
            break;
         case 3449395:
            if (var2.equals("prev")) {
               this.page = Math.max(0, this.page - 1);
               return;
            }
            break;
         case 94756344:
            if (var2.equals("close")) {
               this.onClose();
               return;
            }
            break;
         case 1097075900:
            if (var2.equals("reserve")) {
               this.inventory = !this.inventory;
               this.page = 0;
               return;
            }
      }

      this.onClose();
      Links.open(var1);
   }

   private void click(int var1, int var2, ClickType var3) {
      this.minecraft.gameMode.handleInventoryMouseClick(this.menu.containerId, var1, var2, var3, this.minecraft.player);
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      this.mx = (int)Math.floor((var1 - this.left) / this.scale);
      this.my = (int)Math.floor((var3 - this.top) / this.scale);
      KitScreen.Area var6 = this.hovered();
      if (var6 == null) {
         if ((this.mx < 0 || this.my < 0 || this.mx >= 392 || this.my >= 291) && var5 < 2) {
            this.click(-999, var5, ClickType.PICKUP);
         }

         return true;
      } else {
         if (var6.slot >= 0 && var5 < 2) {
            this.click(var6.slot, var5, hasShiftDown() ? ClickType.QUICK_MOVE : ClickType.PICKUP);
         } else if (var5 == 0) {
            this.action(var6.action);
         }

         return true;
      }
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (this.minecraft.options.keyInventory.matches(var1, var2)) {
         this.onClose();
         return true;
      }

      if (KitClient.enabled() && FieldMedicineClient.OPEN.matches(var1, var2)) {
         this.action("health");
         return true;
      }

      KitScreen.Area var4 = this.hovered();
      if (var4 != null && var4.slot >= 0 && this.menu.getCarried().isEmpty()) {
         if (this.minecraft.options.keyDrop.matches(var1, var2)) {
            this.click(var4.slot, hasControlDown() ? 1 : 0, ClickType.THROW);
            return true;
         }

         for (int var5 = 0; var5 < 9; var5++) {
            if (this.minecraft.options.keyHotbarSlots[var5].matches(var1, var2)) {
               this.click(var4.slot, var5, ClickType.SWAP);
               return true;
            }
         }
      }

      return super.keyPressed(var1, var2, var3);
   }

   private record Area(int x, int y, int w, int h, int slot, String action) {
      boolean inside(int var1, int var2) {
         return this.x <= var1 && var1 < this.x + this.w && this.y <= var2 && var2 < this.y + this.h;
      }
   }
}

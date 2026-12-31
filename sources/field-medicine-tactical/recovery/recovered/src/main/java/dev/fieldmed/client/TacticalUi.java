package dev.fieldmed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.fieldmed.BodyPart;
import dev.fieldmed.FieldMedicine;
import dev.fieldmed.Temperature;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

final class TacticalUi {
   static final int PANEL = -15328479;
   static final int WELL = -14538191;
   static final int EDGE = -12234149;
   static final int DARK = -16052718;
   static final int HOVER = -13616573;
   static final int ACCENT = -8413263;
   static final int INK = -1775380;
   static final int MUTED = -5852742;
   static final int GHOST = -5852742;
   static final int WEAPON_GHOST = -3024674;
   static final int RED = -6141366;
   static final int DIM = -1878323694;
   static final int DISABLED = -13617088;
   static final String[] TAB_ICONS = new String[]{"backpack", "health", "factions", "quests"};
   static final String[] TAB_NAMES = new String[]{"Инвентарь", "Здоровье", "Фракции", "Квесты"};
   private static final Map<String, ResourceLocation> ICONS = new HashMap<>();
   static boolean hudPass;
   private static final BodyPart[] HUD_PARTS = new BodyPart[]{
      BodyPart.HEAD, BodyPart.CHEST, BodyPart.LEFT_ARM, BodyPart.RIGHT_ARM, BodyPart.LEFT_LEG, BodyPart.RIGHT_LEG
   };

   private TacticalUi() {
   }

   static Font font() {
      return Minecraft.getInstance().font;
   }

   private static void image(GuiGraphics g, String name, int x, int y, int w, int h, int u, int v, int sw, int sh, int tw, int th, int color) {
      ResourceLocation id = ICONS.computeIfAbsent(name, k -> FieldMedicine.id("textures/gui/tactical/" + k + ".png"));
      g.flush();
      if (hudPass) {
         RenderSystem.disableDepthTest();
      }

      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      g.setColor(
         (float)(color >> 16 & 0xFF) / 255.0F, (float)(color >> 8 & 0xFF) / 255.0F, (float)(color & 0xFF) / 255.0F, (float)(color >>> 24 & 0xFF) / 255.0F
      );

      try {
         g.blit(id, x, y, w, h, (float)u, (float)v, sw, sh, tw, th);
      } finally {
         g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.disableBlend();
      }
   }

   static void icon(GuiGraphics g, String name, int x, int y, int size, int color) {
      image(g, name, x, y, size, size, 0, 0, 128, 128, 128, 128, color);
   }

   static void wideIcon(GuiGraphics g, String name, int x, int y, int w, int h, int color) {
      image(g, name, x, y, w, h, 0, 0, 256, 80, 256, 80, color);
   }

   static void panel(GuiGraphics g, int x, int y, int w, int h) {
      g.fill(x, y, x + w, y + h, -16052718);
      g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, -14538191, -15328479);
      g.renderOutline(x, y, w, h, -12234149);
      g.renderOutline(x + 2, y + 2, w - 4, h - 4, -13617088);
   }

   static void cell(GuiGraphics g, int x, int y, int w, int h, boolean hover, boolean selected, boolean active) {
      int border = selected ? -8413263 : (hover && active ? -8413263 : -12234149);
      g.fill(x, y, x + w, y + h, -16052718);
      g.fillGradient(
         x + 1, y + 1, x + w - 1, y + h - 1, active ? (hover ? -13616573 : -14538191) : -15196636, active ? (hover ? -14406347 : -15328479) : -15723238
      );
      g.renderOutline(x, y, w, h, border);
      if (w >= 30 && h >= 26) {
         int detail = selected ? -8413263 : -11115667;
         g.hLine(x + 2, x + 6, y + 2, detail);
         g.vLine(x + 2, y + 2, y + 6, detail);
         g.hLine(x + w - 7, x + w - 3, y + 2, detail);
         g.vLine(x + w - 3, y + 2, y + 6, detail);
         g.hLine(x + 2, x + 6, y + h - 3, detail);
         g.vLine(x + 2, y + h - 7, y + h - 3, detail);
         g.hLine(x + w - 7, x + w - 3, y + h - 3, detail);
         g.vLine(x + w - 3, y + h - 7, y + h - 3, detail);
      }
   }

   static void tabs(GuiGraphics g, int x, int y, int selected, int mx, int my) {
      for (int i = 0; i < 4; i++) {
         int tx = x + TacticalLayout.tabX(i, selected);
         int w = TacticalLayout.tabWidth(i, selected);
         boolean hover = mx >= tx && mx < tx + w && my >= y && my < y + 20;
         cell(g, tx, y, w, 20, hover, i == selected, true);
         icon(g, TAB_ICONS[i], tx + 3, y + 4, 12, i == selected ? -8413263 : -5852742);
         g.drawString(font(), font().plainSubstrByWidth(TAB_NAMES[i], w - 18), tx + 17, y + 6, i == selected ? -1775380 : -5852742, false);
      }
   }

   static void close(GuiGraphics g, int x, int y, boolean hover) {
      cell(g, x, y, 18, 18, hover, false, true);
      icon(g, "close", x + 3, y + 3, 12, -1775380);
   }

   static void outlinedIcon(GuiGraphics g, String name, int x, int y, int size, int color) {
      icon(g, name, x - 1, y, size, -16052718);
      icon(g, name, x + 1, y, size, -16052718);
      icon(g, name, x, y - 1, size, -16052718);
      icon(g, name, x, y + 1, size, -16052718);
      icon(g, name, x, y, size, color);
   }

   static void item(GuiGraphics g, ItemStack stack, int x, int y, int size) {
      if (!stack.isEmpty()) {
         PoseStack p = g.pose();
         p.pushPose();

         try {
            p.translate((float)x, (float)y, 0.0F);
            p.scale((float)size / 16.0F, (float)size / 16.0F, 1.0F);
            g.renderItem(stack, 0, 0);
            g.renderItemDecorations(font(), stack, 0, 0);
         } finally {
            p.popPose();
         }
      }
   }

   static int grade(float ratio) {
      return ratio <= 0.25F ? -6141366 : (ratio < 0.55F ? -3363739 : -1775380);
   }

   static int level(float ratio) {
      return Math.max(0, Math.min(20, (int)Math.ceil((double)(ratio * 20.0F))));
   }

   static void blood(GuiGraphics g, int x, int y, int size, int blood) {
      outlinedIcon(
         g, "blood_" + level((float)blood / 3000.0F), x, y, size, blood <= 0 ? -8945532 : (blood <= 1000 ? -6141366 : (blood <= 2000 ? -3363739 : -1775380))
      );
   }

   static void temperature(GuiGraphics g, int x, int y, int size, Temperature.Stage stage, boolean on) {
      outlinedIcon(g, "temperature_" + (on ? Math.max(0, Math.min(4, stage.ordinal())) : 0), x, y, size, on ? stage.color : -5852742);
   }

   static void bleeding(GuiGraphics var0, int var1, int var2, int var3, int var4) {
      if (var4 > 0) {
         String var5 = switch (Math.min(3, var4)) {
            case 1 -> "wound_1";
            case 2 -> "wound_2";
            default -> "wound_3";
         };
         outlinedIcon(var0, var5, var1, var2, var3, -6141366);
      }
   }

   static int limbColor(BodyPart.Grade grade) {
      return switch (grade) {
         case GREEN -> -8413263;
         case YELLOW -> -3757202;
         case RED -> -6141366;
         case GREY -> -8945532;
      };
   }

   static void body(GuiGraphics g, CompoundTag state, int x, int y, int size) {
      icon(g, "body_outline", x, y, size, -16052718);

      for (BodyPart part : HUD_PARTS) {
         String key = part.name() + "_grade";
         int color = state.contains(key, 99) ? limbColor(BodyPart.Grade.byId(state.getByte(key))) : -5852742;
         icon(g, "body_" + part.name().toLowerCase(Locale.ROOT), x, y, size, color);
      }
   }

   static void vitals(GuiGraphics g, Player player, CompoundTag state) {
      HudPlacement.Position p = HudPlacement.world(g.guiWidth(), g.guiHeight(), player.getMainArm() == HumanoidArm.LEFT);
      g.pose().pushPose();

      try {
         g.pose().translate(p.x(), p.y(), 0.0F);
         g.pose().scale(p.scale(), p.scale(), 1.0F);
         vitalsAt(g, player, state, 0, 0);
         g.flush();
      } finally {
         g.pose().popPose();
      }
   }

   static void vitalsAt(GuiGraphics g, Player player, CompoundTag state, int x, int y) {
      boolean synced = state.contains("blood", 99);
      int bleed = synced ? state.getInt("bleed") : 0;
      float food = (float)player.getFoodData().getFoodLevel() / 20.0F;
      outlinedIcon(g, "food_" + level(food), x, y, 18, grade(food));
      if (synced) {
         temperature(g, x + 20, y, 18, Temperature.stage(state.getInt("degrees")), state.getBoolean("thermal"));
         blood(g, x + 40, y, 18, state.getInt("blood"));
      } else {
         outlinedIcon(g, "temperature_0", x + 20, y, 18, -5852742);
         outlinedIcon(g, "blood_0", x + 40, y, 18, -5852742);
      }

      body(g, state, x + 60, y, 18);
      if (bleed > 0) {
         bleeding(g, x + 80, y, 18, bleed);
      }

      int rate = state.getInt("netRate");
      if (rate != 0 && state.getBoolean("thermal")) {
         int color = rate > 0 ? -3563163 : -8867898;

         for (int i = 0; i < 3; i++) {
            int yy = y + 2 + (rate > 0 ? i : 2 - i);
            g.fill(x + 37 - i, yy, x + 38 + i, yy + 1, color);
         }
      }
   }

   static void arrow(GuiGraphics g, int x, int y, int color) {
      g.fill(x - 6, y - 1, x + 2, y + 2, color);

      for (int i = 0; i < 5; i++) {
         g.fill(x + 1 + i, y - 4 + i, x + 2 + i, y + 5 - i, color);
      }
   }

   static int panelHeight() {
      return 282;
   }

   static void navigate(int tab, Screen current) {
      Minecraft mc = Minecraft.getInstance();
      TacticalCursor.remember(current);
      if (tab == 0) {
         if (KitClient.enabled()) {
            KitScreen.requestCraft(true);
            KitClient.send("open");
         } else if (mc.player != null) {
            mc.setScreen(new InventoryScreen(mc.player));
         }
      } else if (tab == 1) {
         mc.setScreen(new HealthScreen());
      } else if (tab == 2 || tab == 3) {
         TacticalNpcScreens.open(tab);
      }
   }

   static void plateGauge(GuiGraphics g, int x, int y, int w, int h, float integrity, String side) {
      boolean absent = !Float.isFinite(integrity) || integrity < 0.0F;
      int level = absent ? -1 : Math.round(Math.clamp(integrity, 0.0F, 1.0F) * 20.0F);
      image(g, "plate_" + side.toLowerCase(Locale.ROOT) + "_" + (absent ? "absent" : level), x, y, w, h, 0, 0, 128, 128, 128, 128, -1);
   }

   static void hotbarGhost(GuiGraphics var0, int var1, int var2, int var3) {
      int var4 = -3681575;
      if (var1 == 0 || var1 == 1) {
         wideIcon(var0, "hotbar_rifle", var2 + 3, var3 + 6, 14, 5, var4);
      } else if (var1 == 2) {
         icon(var0, "hotbar_pistol", var2 + 3, var3 + 3, 12, var4);
      }
   }
}

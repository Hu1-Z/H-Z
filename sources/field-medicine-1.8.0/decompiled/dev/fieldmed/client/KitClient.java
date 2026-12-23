package dev.fieldmed.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import dev.fieldmed.HealthNetwork;
import dev.fieldmed.Kit;
import dev.fieldmed.Pockets;
import dev.fieldmed.Remains;
import dev.fieldmed.Temperature;
import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public final class KitClient {
   private static final KeyMapping PICKUP = new KeyMapping("fieldmed.key.collect", Type.KEYSYM, 74, "fieldmed.key.category");
   static final int TEXT = -1644065;
   static final int MUTED = -5984344;
   static final int GOLD = -1524109;
   private static final String[] FOOD = new String[]{
      "        ### ",
      "       ##   ",
      "    # ##    ",
      "  #######   ",
      " #.......#  ",
      "#.........# ",
      "#.........# ",
      "#.........# ",
      " #.......#  ",
      " #.......#  ",
      "  #..#..#   ",
      "   ## ##    "
   };
   private static final String[] HP = new String[]{
      "    ####    ",
      "    #..#    ",
      "    #..#    ",
      "    #..#    ",
      "#####..#####",
      "#..........#",
      "#..........#",
      "#####..#####",
      "    #..#    ",
      "    #..#    ",
      "    #..#    ",
      "    ####    "
   };

   static boolean enabled() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.gameMode != null && var0.player != null) {
         GameType var1 = var0.gameMode.getPlayerMode();
         return var1 == GameType.ADVENTURE || var1 == GameType.SURVIVAL && FieldMedicineClient.condition().getBoolean("kit");
      } else {
         return false;
      }
   }

   static void send(String var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putString("op", var0);
      PacketDistributor.sendToServer(new HealthNetwork.KitAction(var1), new CustomPacketPayload[0]);
   }

   static void register(IEventBus var0) {
      Kit.localMode = KitClient::enabled;
      var0.addListener(var0x -> var0x.register(PICKUP));
      var0.addListener(var0x -> var0x.register(Kit.MENU.get(), KitScreen::new));
      var0.addListener(var0x -> {
         var0x.registerEntityRenderer(Kit.BAG.get(), RemainsRenderer::new);
         var0x.registerEntityRenderer(Kit.BODY.get(), RemainsRenderer::new);
      });
      IEventBus var1 = NeoForge.EVENT_BUS;
      var1.addListener(var0x -> {
         if (var0x.getNewScreen() instanceof InventoryScreen && enabled()) {
            var0x.setCanceled(true);
            send("open");
         }
      });
      var1.addListener(var0x -> {
         if (enabled() && (var0x.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) || var0x.getName().equals(VanillaGuiLayers.FOOD_LEVEL))) {
            var0x.setCanceled(true);
         }
      });
      var1.addListener(var0x -> {
         Minecraft var1x = Minecraft.getInstance();

         while (PICKUP.consumeClick()) {
            if (var1x.player != null && var1x.screen == null && !var1x.player.isCreative() && !var1x.player.isSpectator()) {
               Entity var2 = Kit.target(var1x.player, enabled());
               if (var2 != null) {
                  CompoundTag var3 = new CompoundTag();
                  var3.putString("op", "take");
                  var3.putInt("target", var2.getId());
                  PacketDistributor.sendToServer(new HealthNetwork.KitAction(var3), new CustomPacketPayload[0]);
               }
            }
         }
      });
      var1.addListener(
         var0x -> {
            Minecraft var1x = Minecraft.getInstance();
            if (var1x.player != null && var1x.screen == null && !var1x.options.hideGui && !var1x.player.isCreative() && !var1x.player.isSpectator()) {
               Entity var2 = Kit.target(var1x.player, enabled());
               GuiGraphics var3 = var0x.getGuiGraphics();
               int var4 = var3.guiWidth() / 2 + 8;
               int var5 = var3.guiHeight() / 2 + 10;
               if (var2 instanceof ItemEntity var6) {
                  tooltip(var3, var6.getItem(), var4, var5);
               }

               if (var2 != null) {
                  String var7 = var2 instanceof Remains ? "Обыскать мешок" : "Подобрать";
                  var3.drawCenteredString(
                     var1x.font, "[" + PICKUP.getTranslatedKeyMessage().getString() + "] " + var7, var3.guiWidth() / 2, var3.guiHeight() / 2 - 23, -1524109
                  );
               }
            }
         }
      );
   }

   static void tooltip(GuiGraphics var0, ItemStack var1, int var2, int var3) {
      Minecraft var4 = Minecraft.getInstance();
      ArrayList var5 = new ArrayList(Screen.getTooltipFromItem(var4, var1));
      if (Pockets.group(var1) >= 0) {
         for (ItemStack var7 : Pockets.preview(var1)) {
            if (!var7.isEmpty()) {
               var5.add(Component.literal("  " + var7.getCount() + " × ").append(var7.getHoverName()).withStyle(ChatFormatting.GRAY));
            }
         }
      }

      var0.renderTooltip(var4.font, var5, var1.getTooltipImage(), var1, var2, var3);
   }

   static void tabs(GuiGraphics var0, int var1, int var2, boolean var3, int var4, int var5) {
      for (int var6 = 0; var6 < 2; var6++) {
         int var7 = var1 + 104 * var6;
         boolean var8 = var6 == 0 == var3;
         boolean var9 = var4 >= var7 && var4 < var7 + 103 && var5 >= var2 && var5 < var2 + 21;
         var0.fill(var7, var2, var7 + 103, var2 + 21, var8 ? -4348811 : (var9 ? -12760759 : -14537682));
         Font var10 = Minecraft.getInstance().font;
         String var11 = var6 == 0 ? "ИНВЕНТАРЬ" : "ЗДОРОВЬЕ";
         var0.drawString(var10, var11, var7 + (103 - var10.width(var11)) / 2, var2 + 7, var8 ? -15131106 : -1644065, false);
      }
   }

   private static int tint(float var0) {
      return var0 <= 0.25F ? -1220011 : (var0 < 0.55F ? -1655707 : -1644065);
   }

   private static void icon(GuiGraphics var0, String[] var1, int var2, int var3, float var4) {
      int var5 = var1.length - Math.round(var1.length * Math.clamp(var4, 0.0F, 1.0F));

      for (int var6 = 0; var6 < var1.length; var6++) {
         for (int var7 = 0; var7 < var1[var6].length(); var7++) {
            char var8 = var1[var6].charAt(var7);
            if (var8 != ' ') {
               var0.fill(var2 + var7, var3 + var6, var2 + var7 + 1, var3 + var6 + 1, var6 < var5 && var8 != '#' ? -1440337867 : tint(var4));
            }
         }
      }
   }

   static void vitals(GuiGraphics var0, Player var1, CompoundTag var2) {
      int var3 = var0.guiWidth() - 92;
      int var4 = var0.guiHeight() - 24;
      if (var3 < var0.guiWidth() / 2 + 94) {
         var4 -= 28;
      }

      var0.fill(var3, var4, var3 + 88, var4 + 22, -1777330407);
      icon(var0, FOOD, var3 + 6, var4 + 5, var1.getFoodData().getFoodLevel() / 20.0F);
      Temperature.Stage var5 = Temperature.stage(var2.getInt("degrees"));
      VitalGauges.thermometer(var0, var3 + 25, var4 + 2, 18, var5, var2.getBoolean("thermal"));
      VitalGauges.bloodAt(var0, var3 + 46, var4 + 2, var2.getInt("blood"));
      icon(var0, HP, var3 + 68, var4 + 5, var1.getHealth() / var1.getMaxHealth());
      if (var2.getInt("bleed") != 0 && var1.tickCount % 20 < 12) {
         var0.fill(var3 + 47, var4 + 20, var3 + 59, var4 + 22, -1220011);
      }

      int var6 = var2.getInt("netRate");
      if (var6 != 0 && var2.getBoolean("thermal")) {
         int var7 = Integer.signum(var6);

         for (int var8 = 0; var8 < 3; var8++) {
            int var9 = var4 + 10 + (var8 - 1) * var7;
            var0.fill(var3 + 40 - var8, var9, var3 + 41 + var8, var9 + 1, var7 > 0 ? -165532 : -8337153);
         }
      }
   }
}

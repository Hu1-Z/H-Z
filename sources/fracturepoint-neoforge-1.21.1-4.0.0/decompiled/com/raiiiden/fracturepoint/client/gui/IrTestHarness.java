package com.raiiiden.fracturepoint.client.gui;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.gear.PatchSlots;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.VisionDefinition;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.GAME, value = Dist.CLIENT)
public final class IrTestHarness {
   private static final String PREFIX = System.getProperty("fracturepoint.irtest");
   private static int stage;
   private static int timer;

   private IrTestHarness() {
   }

   private static void log(String message, Object... args) {
      FracturePoint.LOGGER.info("[irtest] " + message, args);
   }

   private static void shot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, PREFIX + "_" + name + ".png", mc.getMainRenderTarget(), c -> log("shot {}", name));
   }

   private static void vision(String id) {
      VisionDefinition v = id == null ? null : PackContent.vision(FracturePoint.id(id));
      if (id != null && v == null) {
         log("FAIL no vision {}", id);
      }

      VisionClient.holdForTest(v);
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      if (PREFIX != null) {
         Minecraft mc = Minecraft.getInstance();
         timer++;
         switch (stage) {
            case 0:
               if (mc.screen instanceof TitleScreen && timer > 40) {
                  mc.options.pauseOnLostFocus = false;
                  mc.createWorldOpenFlows().openWorld("New World", () -> mc.setScreen(new TitleScreen()));
                  next();
               }
               break;
            case 1:
               if (mc.player != null && mc.getSingleplayerServer() != null && mc.screen == null && timer > 80) {
                  setUp(mc);
                  next();
               }
               break;
            case 2:
               if (timer > 60) {
                  shot(mc, "1_plain");
                  next();
               }
               break;
            case 3:
               if (timer > 5) {
                  vision("dual_white");
                  next();
               }
               break;
            case 4:
               if (timer > 40) {
                  shot(mc, "2_nvg_white");
                  vision("nvg");
                  next();
               }
               break;
            case 5:
               if (timer > 40) {
                  shot(mc, "3_nvg");
                  vision("digital");
                  next();
               }
               break;
            case 6:
               if (timer > 40) {
                  shot(mc, "4_digital");
                  vision("dual_white");
                  mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                  next();
               }
               break;
            case 7:
               if (timer > 40) {
                  shot(mc, "5_third_nvg");
                  next();
               }
               break;
            case 8:
               if (timer > 5) {
                  mc.options.setCameraType(CameraType.FIRST_PERSON);
                  IntegratedServer server = mc.getSingleplayerServer();
                  server.execute(() -> server.overworld().setDayTime(6000L));
                  next();
               }
               break;
            case 9:
               if (timer > 40) {
                  shot(mc, "6_day_nvg");
                  vision(null);
                  next();
               }
               break;
            case 10:
               if (timer > 20) {
                  shot(mc, "7_day_plain");
                  next();
               }
               break;
            case 11:
               if (timer > 10) {
                  log("done");
                  mc.stop();
                  next();
               }
         }
      }
   }

   private static void next() {
      stage++;
      timer = 0;
   }

   private static void setUp(Minecraft mc) {
      IntegratedServer server = mc.getSingleplayerServer();
      UUID uuid = mc.player.getUUID();
      mc.options.hideGui = true;
      server.execute(() -> {
         ServerPlayer player = server.getPlayerList().getPlayer(uuid);
         if (player != null) {
            ServerLevel level = player.serverLevel();
            level.setDayTime(18000L);
            ((BooleanValue)level.getGameRules().getRule(GameRules.RULE_DAYLIGHT)).set(false, server);
            level.setWeatherParameters(6000, 0, false, false);
            player.setGameMode(GameType.CREATIVE);
            BlockPos spawn = level.getSharedSpawnPos();
            BlockPos ground = new BlockPos(spawn.getX(), 200, spawn.getZ());

            for (int dx = -6; dx <= 6; dx++) {
               for (int dz = -6; dz <= 6; dz++) {
                  level.setBlockAndUpdate(ground.offset(dx, -1, dz), Blocks.SMOOTH_STONE.defaultBlockState());
               }
            }

            player.teleportTo(level, ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, 0.0F, 10.0F);

            for (int i = -1; i <= 1; i++) {
               ArmorStand stand = (ArmorStand)EntityType.ARMOR_STAND.create(level);
               if (stand != null) {
                  stand.moveTo(ground.getX() + 0.5 + i * 1.2, ground.getY(), ground.getZ() + 3.5, 180.0F, 0.0F);
                  ItemStack chest = new ItemStack(item("beta7_chestplate"));
                  if (i != 0) {
                     boolean ok = PatchSlots.attach(chest, new ItemStack(item("ir_square")));
                     log("{} patch attached on stand {}", ok ? "PASS" : "FAIL", i);
                  }

                  stand.setItemSlot(EquipmentSlot.CHEST, chest);
                  level.addFreshEntity(stand);
               }
            }
         }
      });
   }

   private static Item item(String id) {
      for (ResourceLocation key : new ResourceLocation[]{
         ResourceLocation.fromNamespaceAndPath("fracturepoint", id), ResourceLocation.fromNamespaceAndPath("packengine", "fracturepoint_" + id)
      }) {
         Item item = (Item)BuiltInRegistries.ITEM.get(key);
         if (item != null && item != Items.AIR) {
            return item;
         }
      }

      log("FAIL unknown item {}", id);
      return Items.AIR;
   }
}

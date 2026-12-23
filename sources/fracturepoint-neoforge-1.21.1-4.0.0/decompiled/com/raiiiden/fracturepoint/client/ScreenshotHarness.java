package com.raiiiden.fracturepoint.client;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.gear.BulletHoles;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid = "fracturepoint", value = Dist.CLIENT)
public final class ScreenshotHarness {
   private static final String PREFIX = System.getProperty("fracturepoint.screenshot");
   private static final String[] NONE = new String[0];
   private static final List<ScreenshotHarness.Shot> SHOTS = new ArrayList<>();
   private static int stage;
   private static int timer;
   private static int shot;

   private ScreenshotHarness() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      if (PREFIX != null) {
         Minecraft mc = Minecraft.getInstance();
         mc.options.pauseOnLostFocus = false;
         if (mc.screen instanceof PauseScreen) {
            mc.setScreen(null);
         }

         switch (stage) {
            case 0:
               if (mc.screen instanceof TitleScreen && ++timer > 40) {
                  mc.createWorldOpenFlows().openWorld("New World", () -> mc.setScreen(new TitleScreen()));
                  stage = 1;
                  timer = 0;
               }
               break;
            case 1:
               if (mc.player != null && mc.getSingleplayerServer() != null && mc.screen == null && ++timer > 100) {
                  stage = 2;
                  timer = 0;
               }
               break;
            case 2:
               ScreenshotHarness.Shot current = SHOTS.get(shot);
               if (timer == 0) {
                  dress(mc, current);
                  mc.resizeDisplay();
               }

               pose(mc, current);
               if (++timer == 80) {
                  Screenshot.grab(
                     mc.gameDirectory,
                     PREFIX + "_" + current.name + ".png",
                     mc.getMainRenderTarget(),
                     message -> FracturePoint.LOGGER.info("[screenshot] {}", message.getString())
                  );
               } else if (timer > 85) {
                  timer = 0;
                  if (++shot >= SHOTS.size()) {
                     stage = 3;
                     mc.stop();
                  }
               }
         }
      }
   }

   private static void pose(Minecraft mc, ScreenshotHarness.Shot current) {
      mc.options.setCameraType(current.camera);
      mc.options.hideGui = current.hotbar.length == 0;
      mc.options.fov().set(current.name.startsWith("holes_") ? 30 : (current.hotbar.length == 0 ? 50 : 70));
      mc.options.guiScale().set(4);
      if (mc.player != null) {
         mc.player.setYRot(current.yaw);
         mc.player.yRotO = current.yaw;
         mc.player.setYHeadRot(current.yaw);
         mc.player.yHeadRotO = current.yaw;
         mc.player.yBodyRot = current.yaw;
         mc.player.yBodyRotO = current.yaw;
         mc.player.setXRot(current.hotbar.length == 0 ? 5.0F : 90.0F);
         mc.player.xRotO = mc.player.getXRot();
         mc.player.getInventory().selected = 8;
      }
   }

   private static void dress(Minecraft mc, ScreenshotHarness.Shot current) {
      MinecraftServer server = mc.getSingleplayerServer();
      if (server != null && mc.player != null) {
         UUID uuid = mc.player.getUUID();
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player != null) {
               ServerLevel level = player.serverLevel();
               level.setDayTime(6000L);
               level.setWeatherParameters(6000, 0, false, false);
               player.setGameMode(GameType.CREATIVE);
               BlockPos spawn = level.getSharedSpawnPos();
               BlockPos ground = new BlockPos(spawn.getX() + (current.name.startsWith("holes_") ? 64 : 0), 200, spawn.getZ());

               for (int dx = -6; dx <= 6; dx++) {
                  for (int dz = -6; dz <= 6; dz++) {
                     level.setBlockAndUpdate(ground.offset(dx, -1, dz), Blocks.SMOOTH_STONE.defaultBlockState());
                  }
               }

               player.teleportTo(level, ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, current.yaw, 0.0F);
               player.getInventory().clearContent();
               EquipmentSlot[] slots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

               for (int i = 0; i < slots.length; i++) {
                  player.setItemSlot(slots[i], i < current.armor.length ? stack(current.armor[i]) : ItemStack.EMPTY);
               }

               CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
                  inventory.getCurios().forEach((id, handler) -> {
                     for (int i = 0; i < handler.getSlots(); i++) {
                        handler.getStacks().setStackInSlot(i, ItemStack.EMPTY);
                     }
                  });

                  for (String[] curio : current.curios) {
                     inventory.setEquippedCurio(curio[0], 0, stack(curio[1]));
                  }
               });

               for (int i = 0; i < current.hotbar.length; i++) {
                  player.getInventory().setItem(i, stack(current.hotbar[i]));
               }

               if (current.name.startsWith("holes_")) {
                  player.setYRot(current.yaw);
                  player.setYHeadRot(current.yaw);
                  player.yBodyRot = current.yaw;
                  player.setXRot(0.0F);
                  float yaw = (float)Math.toRadians(current.yaw);
                  Vec3 look = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
                  Vec3 side = new Vec3(Math.cos(yaw), 0.0, Math.sin(yaw));
                  Vec3 toward = current.name.endsWith("back") ? look : look.scale(-1.0);
                  double[][] rounds = new double[][]{{1.12, 0.06}};

                  for (double[] round : rounds) {
                     Vec3 from = player.position().add(0.0, round[0], 0.0).add(side.scale(round[1])).subtract(toward.scale(3.0));
                     BulletHoles.shoot(player, from, toward.scale(5.0));
                  }
               }

               player.inventoryMenu.broadcastChanges();
            }
         });
      }
   }

   private static ItemStack stack(String id) {
      for (ResourceLocation key : new ResourceLocation[]{
         ResourceLocation.fromNamespaceAndPath("fracturepoint", id), ResourceLocation.fromNamespaceAndPath("packengine", "fracturepoint_" + id)
      }) {
         Item item = (Item)BuiltInRegistries.ITEM.get(key);
         if (item != null && item != Items.AIR) {
            return new ItemStack(item);
         }
      }

      FracturePoint.LOGGER.warn("[screenshot] unknown item {}", id);
      return ItemStack.EMPTY;
   }

   static {
      String[] ratnik = new String[]{"ratnik_helmet", "ratnik_chestplate", "ratnik_leggings", "ratnik_boots"};
      String[][] ratnikCurios = new String[][]{{"uniform", "ratnik_uniform"}, {"backpack", "ratnik_backpack"}};
      SHOTS.add(new ScreenshotHarness.Shot("ratnik_front", ratnik, ratnikCurios, CameraType.THIRD_PERSON_FRONT, 0.0F, NONE));
      SHOTS.add(new ScreenshotHarness.Shot("ratnik_back", ratnik, ratnikCurios, CameraType.THIRD_PERSON_BACK, 0.0F, NONE));
      String[] beta = new String[]{"beta7_nvg_helmet", "beta7_chestplate", "beta7_leggings", "beta7_boots"};
      String[][] betaCurios = new String[][]{{"uniform", "beta7_uniform"}, {"shoulderpads", "beta7_shoulderpads"}};
      SHOTS.add(new ScreenshotHarness.Shot("beta7_front", beta, betaCurios, CameraType.THIRD_PERSON_FRONT, 0.0F, NONE));
      SHOTS.add(new ScreenshotHarness.Shot("beta7_side", beta, betaCurios, CameraType.THIRD_PERSON_FRONT, 90.0F, NONE));
      String[] ghillie = new String[]{"ghillie_helmet_oak", "ghillie_chestplate_oak", "ghillie_leggings_oak", "ghillie_boots_oak"};
      SHOTS.add(
         new ScreenshotHarness.Shot("ghillie_front", ghillie, new String[][]{{"uniform", "ghillie_uniform_oak"}}, CameraType.THIRD_PERSON_FRONT, 0.0F, NONE)
      );
      String[] fsb = new String[]{"fsb_squad_leader_helmet", "fsb_squad_leader_chestplate", "fsb_leggings", "fsb_boots"};
      SHOTS.add(new ScreenshotHarness.Shot("fsb_front", fsb, new String[][]{{"uniform", "fsb_uniform"}}, CameraType.THIRD_PERSON_FRONT, 0.0F, NONE));
      String[] sso = new String[]{"sso_machine_gunner_helmet", "sso_machine_gunner_chestplate", "sso_machine_gunner_leggings", "sso_boots"};
      SHOTS.add(
         new ScreenshotHarness.Shot(
            "sso_back",
            sso,
            new String[][]{{"uniform", "sso_uniform"}, {"backpack", "sso_machine_gunner_backpack"}, {"shoulderpads", "sso_shoulderpads"}},
            CameraType.THIRD_PERSON_BACK,
            0.0F,
            NONE
         )
      );
      String[] crew = new String[]{"ratnik_crew_helmet", "ratnik_crew_vest", "", "ratnik_boots"};
      SHOTS.add(
         new ScreenshotHarness.Shot("holes_beta7_back", new String[]{"", "beta7_chestplate", "", ""}, new String[0][], CameraType.THIRD_PERSON_BACK, 0.0F, NONE)
      );
      SHOTS.add(new ScreenshotHarness.Shot("crew_front", crew, new String[][]{{"uniform", "ratnik_crew_uniform"}}, CameraType.THIRD_PERSON_FRONT, 0.0F, NONE));
      SHOTS.add(new ScreenshotHarness.Shot("crew_back", crew, new String[][]{{"uniform", "ratnik_crew_uniform"}}, CameraType.THIRD_PERSON_BACK, 0.0F, NONE));
      SHOTS.add(
         new ScreenshotHarness.Shot("crew_camo_side", crew, new String[][]{{"uniform", "ratnik_crew_uniform_camo"}}, CameraType.THIRD_PERSON_FRONT, 45.0F, NONE)
      );
      SHOTS.add(
         new ScreenshotHarness.Shot(
            "crew_icons",
            NONE,
            new String[0][],
            CameraType.FIRST_PERSON,
            0.0F,
            new String[]{"ratnik_crew_helmet", "ratnik_crew_vest", "ratnik_crew_uniform", "ratnik_crew_uniform_camo"}
         )
      );
      SHOTS.add(
         new ScreenshotHarness.Shot(
            "icons",
            NONE,
            new String[0][],
            CameraType.FIRST_PERSON,
            0.0F,
            new String[]{
               "ratnik_helmet",
               "ratnik_chestplate",
               "ratnik_backpack",
               "beta7_nvg_helmet",
               "ghillie_chestplate_oak",
               "fsb_uniform",
               "sso_shoulderpads",
               "tagilla_helmet"
            }
         )
      );
   }

   private record Shot(String name, String[] armor, String[][] curios, CameraType camera, float yaw, String[] hotbar) {
   }
}

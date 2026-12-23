package com.raiiiden.fracturepoint.client.gui;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.render.PatchPlacement;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.PatchSlots;
import com.raiiiden.fracturepoint.init.FPBlocks;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.workstation.GearEditSlots;
import com.raiiiden.fracturepoint.workstation.SizedIngredient;
import com.raiiiden.fracturepoint.workstation.WorkstationMenu;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.joml.Vector3f;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.GAME, value = Dist.CLIENT)
public final class BenchTestHarness {
   private static final String PREFIX = System.getProperty("fracturepoint.benchtest");
   private static final List<BenchTestHarness.Step> STEPS = new ArrayList<>();
   private static int stage;
   private static int timer;
   private static int step;
   private static BlockPos benchPos;
   private static int patch = -1;
   private static int row = -1;

   private BenchTestHarness() {
   }

   private static Minecraft mc() {
      return Minecraft.getInstance();
   }

   private static BallisticsBenchScreen screen() {
      return mc().screen instanceof BallisticsBenchScreen bench ? bench : null;
   }

   private static void log(String message, Object... args) {
      FracturePoint.LOGGER.info("[benchtest] " + message, args);
   }

   private static void shot(String name) {
      Screenshot.grab(mc().gameDirectory, PREFIX + "_" + name + ".png", mc().getMainRenderTarget(), m -> {});
      log("shot {}", name);
   }

   private static void setMouse(double x, double y) {
      double scale = mc().getWindow().getGuiScale();

      for (String[] names : new String[][]{{"xpos", "f_91507_"}, {"ypos", "f_91508_"}}) {
         for (String name : names) {
            try {
               Field field = MouseHandler.class.getDeclaredField(name);
               field.setAccessible(true);
               field.setDouble(mc().mouseHandler, (names[0].equals("xpos") ? x : y) * scale);
               break;
            } catch (ReflectiveOperationException var15) {
            }
         }
      }

      if (screen() != null) {
         screen().mouseMoved(x, y);
      }
   }

   private static void click(double x, double y, int button) {
      setMouse(x, y);
      BallisticsBenchScreen s = screen();
      if (s != null) {
         s.mouseClicked(x, y, button);
         s.mouseReleased(x, y, button);
      }
   }

   private static double[] buttonCenter(String label) {
      BallisticsBenchScreen s = screen();

      for (BallisticsBenchScreen.Button b : s.buttons) {
         if (b.label != null && b.label.getString().equals(label)) {
            return new double[]{s.getGuiLeft() + b.x + b.w / 2.0, s.getGuiTop() + b.y + b.h / 2.0};
         }
      }

      log("FAIL no button {}", label);
      return new double[]{0.0, 0.0};
   }

   private static void press(String label) {
      double[] c = buttonCenter(label);
      click(c[0], c[1], 0);
      log("pressed {}", label);
   }

   private static Slot slotWith(String id) {
      Item item = item(id);

      for (Slot slot : ((WorkstationMenu)screen().getMenu()).slots) {
         if (slot.getItem().is(item) && !(slot instanceof GearEditSlots.PartSlot)) {
            return slot;
         }
      }

      log("FAIL no slot with {}", id);
      return null;
   }

   private static void clickSlot(Slot slot) {
      if (slot != null) {
         BallisticsBenchScreen s = screen();
         click(s.getGuiLeft() + slot.x + 8, s.getGuiTop() + slot.y + 8, 0);
      }
   }

   private static Slot targetSlot() {
      for (Slot slot : ((WorkstationMenu)screen().getMenu()).slots) {
         if (slot instanceof GearEditSlots.TargetSlot) {
            return slot;
         }
      }

      return null;
   }

   private static double[] spotCenter(int part) {
      BenchPreview.Spot spot = BenchPreview.spot(part);
      if (spot != null && !spot.quads.isEmpty()) {
         double bx = 0.0;
         double by = 0.0;
         int best = -1;

         for (float[] q : spot.quads) {
            double x = (q[0] + q[3] + q[6] + q[9]) / 4.0F;
            double y = (q[1] + q[4] + q[7] + q[10]) / 4.0F;
            if (spot.hit(x, y) != Float.NEGATIVE_INFINITY) {
               int count = 0;

               for (float[] o : spot.quads) {
                  double ox = (o[0] + o[3] + o[6] + o[9]) / 4.0F;
                  double oy = (o[1] + o[4] + o[7] + o[10]) / 4.0F;
                  if (Math.hypot(ox - x, oy - y) < 6.0) {
                     count++;
                  }
               }

               if (count > best) {
                  best = count;
                  bx = x;
                  by = y;
               }
            }
         }

         return best < 0 ? null : new double[]{bx, by};
      } else {
         log("FAIL no spot {}", part);
         return null;
      }
   }

   private static void hoverSpot(int part) {
      double[] c = spotCenter(part);
      if (c != null) {
         setMouse(c[0], c[1]);
      }
   }

   private static void then(int wait, Runnable action) {
      STEPS.add(new BenchTestHarness.Step(wait, action));
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      if (PREFIX != null) {
         Minecraft mc = mc();
         switch (stage) {
            case 0:
               if (mc.screen instanceof TitleScreen && ++timer > 40) {
                  mc.options.pauseOnLostFocus = false;
                  mc.options.guiScale().set(3);
                  mc.resizeDisplay();
                  mc.createWorldOpenFlows().openWorld("New World", () -> mc.setScreen(new TitleScreen()));
                  stage = 1;
                  timer = 0;
               }
               break;
            case 1:
               if (mc.player != null && mc.getSingleplayerServer() != null && mc.screen == null && ++timer > 80) {
                  setUp(mc);
                  stage = 2;
                  timer = 0;
               }
               break;
            case 2:
               if (screen() != null) {
                  stage = 3;
                  timer = 0;
               } else if (++timer > 200) {
                  log("FAIL bench screen never opened (screen {})", mc.screen);
                  mc.stop();
                  stage = 9;
               }
               break;
            case 3:
               if (screen() == null) {
                  log("FAIL screen closed at step {} (now {})", step, mc.screen);
                  mc.stop();
                  stage = 9;
                  return;
               }

               if (step >= STEPS.size()) {
                  return;
               }

               if (++timer >= STEPS.get(step).delay) {
                  timer = 0;

                  try {
                     STEPS.get(step).action.run();
                  } catch (RuntimeException e) {
                     FracturePoint.LOGGER.error("[benchtest] FAIL step {} threw", step, e);
                  }

                  step++;
               }
         }
      }
   }

   private static void setUp(Minecraft mc) {
      MinecraftServer server = mc.getSingleplayerServer();
      UUID uuid = mc.player.getUUID();
      server.execute(() -> {
         ServerPlayer player = server.getPlayerList().getPlayer(uuid);
         if (player != null) {
            ServerLevel level = player.serverLevel();
            level.setDayTime(6000L);
            level.setWeatherParameters(6000, 0, false, false);
            player.setGameMode(GameType.SURVIVAL);
            BlockPos spawn = level.getSharedSpawnPos();
            BlockPos ground = new BlockPos(spawn.getX(), 200, spawn.getZ());

            for (int dx = -4; dx <= 4; dx++) {
               for (int dz = -4; dz <= 4; dz++) {
                  level.setBlockAndUpdate(ground.offset(dx, -1, dz), Blocks.SMOOTH_STONE.defaultBlockState());
               }
            }

            player.teleportTo(level, ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, 0.0F, 0.0F);
            player.getInventory().clearContent();

            for (String id : new String[]{"beta7_nvg_helmet", "nvg_goggles", "nvg_battery", "ir_square", "ir_square", "beta7_chestplate"}) {
               player.getInventory().add(stack(id));
            }

            List<WorkstationRecipe> recipes = new ArrayList<>(BenchGroups.load(level));
            recipes.removeIf(r -> r.getResultItem(level.registryAccess()).isEmpty());
            recipes.sort(Comparator.comparing(r -> r.getResultItem(level.registryAccess()).getHoverName().getString().toLowerCase(Locale.ROOT)));
            if (!recipes.isEmpty()) {
               log("first recipe {}", BenchGroups.id(recipes.get(0)));

               for (SizedIngredient ingredient : recipes.get(0).sizedIngredients()) {
                  ItemStack[] items = ingredient.ingredient().getItems();
                  if (items.length > 0) {
                     player.getInventory().add(items[0].copyWithCount(ingredient.count()));
                  }
               }
            }

            benchPos = ground.offset(0, 0, 2);
            level.setBlockAndUpdate(benchPos, ((Block)FPBlocks.BALLISTICS_BENCH.get()).defaultBlockState());
            player.inventoryMenu.broadcastChanges();
            level.getBlockState(benchPos).useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(benchPos), Direction.UP, benchPos, false));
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

      return Items.AIR;
   }

   private static ItemStack stack(String id) {
      Item item = item(id);
      if (item == Items.AIR) {
         log("FAIL unknown item {}", id);
      }

      return new ItemStack(item);
   }

   static {
      then(30, () -> shot("01_craft_open"));
      then(2, () -> {
         BallisticsBenchScreen s = screen();
         long headers = s.shown.stream().filter(BallisticsBenchScreen.Row::header).count();
         boolean beta = s.shown.stream().anyMatch(r -> r.header() && r.key().equals("beta7"));
         boolean tagilla = s.shown.stream().anyMatch(r -> r.header() && r.key().equals("tagilla"));
         log("{} craft list split by set: {} sections, beta7={} tagilla={}", headers >= 5L && beta && tagilla ? "PASS" : "FAIL", headers, beta, tagilla);
         press("Type");
      });
      then(4, () -> {
         BallisticsBenchScreen s = screen();
         boolean chest = s.shown.stream().anyMatch(r -> r.header() && r.key().equals("chestplate"));
         boolean helmet = s.shown.stream().anyMatch(r -> r.header() && r.key().equals("helmet"));
         log("{} craft list split by type: chestplate={} helmet={}", s.grouping == BenchGroups.Mode.TYPE && chest && helmet ? "PASS" : "FAIL", chest, helmet);
         press("Set");
      });
      then(4, () -> {
         BallisticsBenchScreen s = screen();
         int row = -1;

         for (int i = 0; i < s.shown.size(); i++) {
            if (s.shown.get(i).header() && s.shown.get(i).key().equals("backpacks")) {
               row = i;
            }
         }

         click(s.getGuiLeft() + s.listX + 30, s.getGuiTop() + s.listY + 19 + row * 20 + 9, 0);
         BenchTestHarness.row = row;
      });
      then(4, () -> {
         BallisticsBenchScreen s = screen();
         int row = BenchTestHarness.row;
         boolean opened = row >= 0 && row + 1 < s.shown.size() && !s.shown.get(row + 1).header();
         log("{} clicking a section opens it: {}", opened ? "PASS" : "FAIL", opened ? BenchGroups.id(s.shown.get(row + 1).recipe()) : null);
         shot("01b_craft_section");
         click(s.getGuiLeft() + s.listX + 30, s.getGuiTop() + s.listY + 19 + (row + 1) * 20 + 9, 0);
      });
      then(10, () -> shot("02_craft_picked"));
      then(2, () -> press("Put in grid"));
      then(15, () -> {
         int filled = 0;

         for (int i = 0; i < 9; i++) {
            if (((Slot)((WorkstationMenu)screen().getMenu()).slots.get(i)).hasItem()) {
               filled++;
            }
         }

         log("{} after Put in grid: {} grid slots filled", filled > 0 ? "PASS" : "FAIL", filled);
         shot("03_craft_filled");
      });
      then(2, () -> press("Clear grid"));
      then(15, () -> {
         int filled = 0;

         for (int i = 0; i < 9; i++) {
            if (((Slot)((WorkstationMenu)screen().getMenu()).slots.get(i)).hasItem()) {
               filled++;
            }
         }

         log("{} after Clear grid: {} grid slots filled", filled == 0 ? "PASS" : "FAIL", filled);
      });
      then(2, () -> press("Edit"));
      then(10, () -> {
         log("{} edit tab: {}", ((WorkstationMenu)screen().getMenu()).tab() == 1 ? "PASS" : "FAIL", ((WorkstationMenu)screen().getMenu()).tab());
         shot("04_edit_empty");
      });
      then(2, () -> clickSlot(slotWith("beta7_nvg_helmet")));
      then(4, () -> clickSlot(targetSlot()));
      then(
         15,
         () -> {
            log(
               "{} helmet in bench: {}",
               ((WorkstationMenu)screen().getMenu()).edit().gear().isEmpty() ? "FAIL" : "PASS",
               ((WorkstationMenu)screen().getMenu()).edit().gear()
            );
            BallisticsBenchScreen s = screen();
            setMouse(s.getGuiLeft() + s.previewX + 4, s.getGuiTop() + s.previewY + s.previewH / 2.0);
            log("fit {}", Arrays.toString(s.fitBounds));
         }
      );
      then(10, () -> shot("05_edit_default"));
      then(2, () -> hoverSpot(0));
      then(10, () -> {
         log("{} hover goggles: hovered={}", BenchPreview.hovered() == 0 ? "PASS" : "FAIL", BenchPreview.hovered());
         shot("06_hover_nvg_empty");
      });
      then(2, () -> clickSlot(slotWith("nvg_goggles")));
      then(4, () -> hoverSpot(0));
      then(10, () -> shot("07_carry_nvg"));
      then(2, () -> {
         double[] c = spotCenter(0);
         if (c != null) {
            click(c[0], c[1], 0);
         }
      });
      then(15, () -> {
         boolean fitted = GoggleMount.hasGoggles(((WorkstationMenu)screen().getMenu()).edit().gear());
         log("{} goggles fitted by clicking the model: {}", fitted ? "PASS" : "FAIL", fitted);
         hoverSpot(0);
      });
      then(10, () -> shot("08_nvg_fitted_hover"));
      then(2, () -> {
         BallisticsBenchScreen s = screen();
         setMouse(s.getGuiLeft() + s.previewX + 4, s.getGuiTop() + s.previewY + s.previewH / 2.0);
      });
      then(8, () -> shot("09_nvg_fitted_idle"));
      then(2, () -> {
         log("goggle offset before arrows {}", Arrays.toString(GoggleMount.offset(((WorkstationMenu)screen().getMenu()).edit().gear())));
         press("→");
      });
      then(4, () -> press("→"));
      then(4, () -> press("↑"));
      then(4, () -> press("Out"));
      then(
         12,
         () -> {
            float[] offset = GoggleMount.offset(((WorkstationMenu)screen().getMenu()).edit().gear());
            boolean moved = offset[0] != 0.0F || offset[1] != 0.0F || offset[2] != 0.0F;
            log(
               "{} goggle offset after arrows {} (selected {})",
               moved ? "PASS" : "FAIL",
               Arrays.toString(offset),
               ((WorkstationMenu)screen().getMenu()).selectedPart()
            );
            shot("10_after_arrows");
         }
      );
      then(2, () -> press("↺"));
      then(10, () -> {
         float[] offset = GoggleMount.offset(((WorkstationMenu)screen().getMenu()).edit().gear());
         log("{} goggle offset after reset {}", offset[0] == 0.0F && offset[1] == 0.0F && offset[2] == 0.0F ? "PASS" : "FAIL", Arrays.toString(offset));
      });
      then(2, () -> {
         BallisticsBenchScreen s = screen();
         double x = s.getGuiLeft() + s.previewX + 12;
         double y = s.getGuiTop() + s.previewY + s.previewH - 40;
         setMouse(x, y);
         s.mouseClicked(x, y, 0);

         for (int i = 0; i < 10; i++) {
            s.mouseDragged(x, y, 0, 0.0, 5.0);
         }

         s.mouseReleased(x, y, 0);
         log("view after drag yaw={} pitch={}", s.yaw, s.pitch);
      });
      then(10, () -> shot("11_pitched"));
      then(2, () -> {
         BallisticsBenchScreen s = screen();
         double x = s.getGuiLeft() + s.previewX + 12;
         double y = s.getGuiTop() + s.previewY + s.previewH - 40;
         s.mouseClicked(x, y, 0);

         for (int i = 0; i < 10; i++) {
            s.mouseDragged(x, y, 0, 8.0, -9.0);
         }

         s.mouseReleased(x, y, 0);
      });
      then(10, () -> shot("12_turned"));
      then(2, () -> press("Reset view"));
      then(10, () -> {
         BallisticsBenchScreen s = screen();
         log("{} reset view yaw={} pitch={}", s.yaw == 200.0F && s.pitch == -8.0F ? "PASS" : "FAIL", s.yaw, s.pitch);
      });
      then(2, () -> clickSlot(targetSlot()));
      then(4, () -> {
         for (Slot slot : ((WorkstationMenu)screen().getMenu()).slots) {
            if (slot.container == mc().player.getInventory() && !slot.hasItem() && slot.getContainerSlot() >= 9) {
               clickSlot(slot);
               break;
            }
         }
      });
      then(4, () -> clickSlot(slotWith("beta7_chestplate")));
      then(4, () -> clickSlot(targetSlot()));
      then(
         15,
         () -> {
            log(
               "{} chestplate in bench: {} ({} patch spots), fit {}",
               ((WorkstationMenu)screen().getMenu()).edit().gear().isEmpty() ? "FAIL" : "PASS",
               ((WorkstationMenu)screen().getMenu()).edit().gear(),
               ((WorkstationMenu)screen().getMenu()).edit().patchSlots().size(),
               Arrays.toString(screen().fitBounds)
            );
            BallisticsBenchScreen s = screen();
            setMouse(s.getGuiLeft() + s.previewX + 4, s.getGuiTop() + s.previewY + s.previewH / 2.0);
         }
      );
      then(8, () -> shot("12b_chest_default"));
      then(2, () -> clickSlot(slotWith("ir_square")));
      then(6, () -> {
         int part = -1;

         for (int i = 0; i < 8; i++) {
            if (BenchPreview.spot(7 + i) != null) {
               part = 7 + i;
               break;
            }
         }

         log("first visible patch spot {}", part);
         if (part >= 0) {
            hoverSpot(part);
         }

         patch = part;
      });
      then(10, () -> shot("13_carry_patch"));
      then(2, () -> {
         double[] c = patch >= 0 ? spotCenter(patch) : null;
         if (c != null) {
            click(c[0], c[1], 0);
         }
      });
      then(
         15,
         () -> {
            boolean on = patch >= 0 && !((WorkstationMenu)screen().getMenu()).edit().parts().getItem(patch).isEmpty();
            log("{} patch placed by clicking the model", on ? "PASS" : "FAIL");

            for (int i = 0; i < ((WorkstationMenu)screen().getMenu()).edit().patchSlots().size(); i++) {
               PatchPlacement.Spot placed = screen().patchSpot(7 + i);
               boolean fitted = !((WorkstationMenu)screen().getMenu()).edit().parts().getItem(7 + i).isEmpty();
               log(
                  "{} patch spot {} ({}) sits flat: {}",
                  fitted && (placed == null || !placed.fits()) ? "FAIL" : "PASS",
                  ((WorkstationMenu)screen().getMenu()).edit().patchSlot(7 + i).id(),
                  fitted ? "fitted" : "empty",
                  placed
               );
            }

            if (patch >= 0) {
               hoverSpot(patch);
            }
         }
      );
      then(10, () -> shot("14_patch_hover"));
      then(2, () -> {
         double[] c = patch >= 0 ? spotCenter(patch) : null;
         if (c != null) {
            BallisticsBenchScreen s = screen();
            s.mouseClicked(c[0], c[1], 0);

            for (int i = 0; i < 6; i++) {
               s.mouseDragged(c[0] - i * 3, c[1], 0, -3.0, 0.0);
            }

            s.mouseReleased(c[0] - 18.0, c[1], 0);
         }
      });
      then(
         12,
         () -> {
            String id = ((WorkstationMenu)screen().getMenu()).edit().patchSlot(patch) == null
               ? ""
               : ((WorkstationMenu)screen().getMenu()).edit().patchSlot(patch).id();
            ItemStack gear = ((WorkstationMenu)screen().getMenu()).edit().gear();
            float[] stored = PatchSlots.place(gear, id);
            log("{} patch dragged, stored {}", stored[0] >= 0.0F ? "PASS" : "FAIL", Arrays.toString(stored));
            PatchPlacement.Spot placed = screen().patchSpot(patch);
            log(
               "{} dragged patch sits flat where stored: {}",
               placed != null && placed.fits() && placed.face() == (int)stored[0] && placed.x() == stored[1] && placed.y() == stored[2] ? "PASS" : "FAIL",
               placed
            );
            if (gear.getItem() instanceof PackEngineArmorItem item) {
               ArmorDefinition.PatchSlot slot = ((WorkstationMenu)screen().getMenu()).edit().patchSlot(patch);
               StringBuilder sides = new StringBuilder();
               int found = 0;

               for (int face = 0; face < 4; face++) {
                  PatchPlacement.Spot spot = PatchPlacement.tryNear(
                     item.definition(),
                     ((WorkstationMenu)screen().getMenu()).edit().patchSlots(),
                     gear,
                     slot,
                     face,
                     0.0F,
                     placed == null ? 0.0F : placed.y(),
                     8.0F,
                     mc().player
                  );
                  if (spot != null) {
                     found++;
                  }

                  sides.append(face).append('=').append(spot == null ? "none" : spot.x() + "," + spot.y() + " x" + spot.scale()).append("; ");
               }

               log("{} patch can go on {} sides: {}", found >= 2 ? "PASS" : "FAIL", found, sides);
               PatchPlacement.Spot airRight = PatchPlacement.tryAt(
                  item.definition(), ((WorkstationMenu)screen().getMenu()).edit().patchSlots(), gear, slot, 1, 0.0F, 23.5F, mc().player
               );
               PatchPlacement.Spot airLeft = PatchPlacement.tryAt(
                  item.definition(), ((WorkstationMenu)screen().getMenu()).edit().patchSlots(), gear, slot, 3, 0.0F, 23.5F, mc().player
               );
               log("{} no patch on see-through surface: right={} left={}", airRight == null && airLeft == null ? "PASS" : "FAIL", airRight, airLeft);
               StringBuilder tilts = new StringBuilder();
               boolean tilted = false;

               for (int face : new int[]{1, 3}) {
                  for (float y = 14.0F; y <= 17.5F; y += 0.5F) {
                     PatchPlacement.Spot plate = PatchPlacement.tryAt(
                        item.definition(), ((WorkstationMenu)screen().getMenu()).edit().patchSlots(), gear, slot, face, 0.0F, y, mc().player
                     );
                     if (plate == null) {
                        tilts.append(face).append('@').append(y).append(" none; ");
                     } else {
                        Vector3f b = plate.frame().transformDirection(new Vector3f(0.0F, 0.0F, 1.0F)).normalize();
                        double degrees = Math.toDegrees(Math.asin(Math.min(1.0, Math.abs(b.y))));
                        tilts.append(face)
                           .append('@')
                           .append(y)
                           .append('=')
                           .append(String.format(Locale.ROOT, "%.2f", degrees))
                           .append(" x")
                           .append(plate.scale())
                           .append("; ");
                        if (degrees > 1.5 && degrees < 4.0) {
                           tilted = true;
                        }
                     }
                  }
               }

               log("{} patch leans with a sloped plate: {}", tilted ? "PASS" : "FAIL", tilts);
            }

            shot("15_patch_dragged");
         }
      );
      then(2, () -> clickSlot(slotWith("ir_square")));
      then(4, () -> {
         int other = patch == 7 ? 8 : 7;
         log("second patch spot {} room={}", other, screen().roomFor(other));
         Slot slot = null;

         for (Slot each : ((WorkstationMenu)screen().getMenu()).slots) {
            if (each instanceof GearEditSlots.PartSlot part && part.part() == other) {
               slot = each;
            }
         }

         if (slot != null) {
            clickSlot(slot);
         }
      });
      then(12, () -> {
         GearEditSlots edit = ((WorkstationMenu)screen().getMenu()).edit();
         boolean all = true;
         StringBuilder out = new StringBuilder();

         for (int i = 0; i < edit.patchSlots().size(); i++) {
            int part = 7 + i;
            PatchPlacement.Spot placed = screen().patchSpot(part);
            boolean on = !edit.parts().getItem(part).isEmpty();
            out.append(edit.patchSlot(part).id()).append(on ? " on " : " empty ").append(placed).append("; ");
            if (on && (placed == null || !placed.fits())) {
               all = false;
            }
         }

         log("{} every fitted patch sits flat and clear: {}", all ? "PASS" : "FAIL", out);
         shot("15b_two_patches");
         if (!((WorkstationMenu)screen().getMenu()).getCarried().isEmpty()) {
            for (Slot each : ((WorkstationMenu)screen().getMenu()).slots) {
               if (each.container instanceof Inventory && !each.hasItem()) {
                  clickSlot(each);
                  break;
               }
            }
         }
      });
      then(
         4,
         () -> {
            BallisticsBenchScreen s = screen();
            GearEditSlots edit = ((WorkstationMenu)s.getMenu()).edit();
            int moving = ((WorkstationMenu)s.getMenu()).selectedPart();
            int other = moving == 7 ? 8 : 7;
            PatchPlacement.Spot a = s.patchSpot(moving);
            PatchPlacement.Spot b = s.patchSpot(other);
            if (a == null || b == null || edit.parts().getItem(moving).isEmpty() || edit.parts().getItem(other).isEmpty()) {
               log("FAIL push into patch: missing patches {} {}", a, b);
            } else if (a.face() != b.face()) {
               log("PASS push into patch: on different sides ({} / {}), nothing to push", a.face(), b.face());
            } else {
               float dx = b.x() - a.x();
               float dy = b.y() - a.y();
               int dir = Math.abs(dx) >= Math.abs(dy) ? (dx > 0.0F ? 1 : 0) : (dy > 0.0F ? 2 : 3);

               for (int i = 0; i < 160; i++) {
                  s.movePatch(dir);
               }

               PatchPlacement.Spot a2 = s.patchSpot(moving);
               PatchPlacement.Spot b2 = s.patchSpot(other);
               boolean clear = a2 != null
                  && b2 != null
                  && a2.fits()
                  && b2.fits()
                  && (
                     !(Math.abs(a2.x() - b2.x()) / 16.0F < a2.halfWidth() + b2.halfWidth() - 1.0E-5F)
                        || !(Math.abs(a2.y() - b2.y()) / 16.0F < a2.halfHeight() + b2.halfHeight() - 1.0E-5F)
                  );
               boolean kept = b2 != null && b2.scale() == b.scale() && b2.x() == b.x() && b2.y() == b.y();
               boolean moved = a2 != null && (a2.x() != a.x() || a2.y() != a.y());
               log(
                  "{} pushed patch stops at the other: moved={} clear={} other kept={} ({} -> {}, other {} -> {})",
                  clear && kept ? "PASS" : "FAIL",
                  moved,
                  clear,
                  kept,
                  a,
                  a2,
                  b,
                  b2
               );
               shot("15c_pushed");
            }
         }
      );
      then(2, () -> {
         double[] c = patch >= 0 ? spotCenter(patch) : null;
         if (c != null) {
            setMouse(c[0], c[1]);
         }
      });
      then(2, () -> {
         double[] c = patch >= 0 ? spotCenter(patch) : null;
         if (c != null) {
            setMouse(c[0], c[1]);
         }
      });
      then(1, () -> {
         double[] c = patch >= 0 ? spotCenter(patch) : null;
         if (c != null) {
            screen().mouseClicked(c[0], c[1], 1);
            screen().mouseReleased(c[0], c[1], 1);
         }
      });
      then(12, () -> {
         boolean off = patch >= 0 && ((WorkstationMenu)screen().getMenu()).edit().parts().getItem(patch).isEmpty();
         log("{} right-click took the patch off (carried {})", off ? "PASS" : "FAIL", ((WorkstationMenu)screen().getMenu()).getCarried());
         shot("16_patch_removed");
      });
      then(
         2,
         () -> {
            GearEditSlots edit = ((WorkstationMenu)screen().getMenu()).edit();
            PackEngineArmorItem item = (PackEngineArmorItem)edit.gear().getItem();
            ArmorDefinition.PatchSlot slot0 = edit.patchSlot(7);
            float worst = 0.0F;
            String where = "";
            int spots = 0;
            int hanging = 0;

            for (int face = 0; face < 4; face++) {
               for (float x = -8.0F; x <= 8.0F; x += 0.25F) {
                  for (float y = 8.0F; y <= 32.0F; y += 0.25F) {
                     PatchPlacement.Spot spot = PatchPlacement.tryAt(
                        item.definition(), List.of(slot0), new ItemStack(item), slot0, face, x, y, screen().standForTest()
                     );
                     if (spot != null) {
                        spots++;
                        float[] probe = PatchPlacement.hang(item.definition(), slot0, screen().standForTest(), spot);
                        float hang = Math.max(probe[0], probe[1]);
                        if (hang > 0.3F) {
                           hanging++;
                        }

                        if (hang > 0.3F && hanging <= 6) {
                           log("  hang {} {} {} x{}: overhang {}px gap {}px", face, x, y, spot.scale(), probe[0], probe[1]);
                        }

                        if (hang > worst) {
                           worst = hang;
                           where = face + "@" + x + "," + y + " x" + spot.scale();
                        }
                     }
                  }
               }
            }

            log("{} no patch spot hangs off the gear: {} spots, {} hanging, worst {}px at {}", hanging == 0 ? "PASS" : "FAIL", spots, hanging, worst, where);
         }
      );
      then(5, () -> mc().stop());
   }

   private record Step(int delay, Runnable action) {
   }
}

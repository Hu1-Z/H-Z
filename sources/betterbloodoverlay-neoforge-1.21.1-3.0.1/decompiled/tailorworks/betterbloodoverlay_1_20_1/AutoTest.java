package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "betterbloodoverlay_1_20_1", value = Dist.CLIENT)
public final class AutoTest {
   private static final String SCENARIO = System.getProperty("bbo.autotest");
   private static final Logger LOG = LogUtils.getLogger();
   private static List<AutoTest.Step> steps;
   private static int tick = -1;
   private static int next = 0;
   private static int readyDelay = 0;
   private static boolean allowScreen = false;
   private static int totalTicks = 0;
   private static String lastPrompt = "";
   private static boolean placed = false;
   private static final int AX = 0;
   private static final int AY = 200;
   private static final int AZ = 0;

   private AutoTest() {
   }

   public static boolean active() {
      return SCENARIO != null;
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      if (SCENARIO != null) {
         Minecraft mc = Minecraft.getInstance();
         moveToLeftMonitor(mc);
         if (++totalTicks > 12000) {
            LOG.error("[BBO-AUTOTEST] TIMEOUT — stopping");
            mc.stop();
         } else {
            if (mc.level == null && mc.screen != null) {
               proceedPastPrompt(mc);
            }

            if (mc.level != null && mc.player != null && mc.getSingleplayerServer() != null) {
               if (mc.screen != null && !allowScreen) {
                  mc.setScreen(null);
               }

               if (tick < 0) {
                  if (++readyDelay < 60) {
                     return;
                  }

                  steps = build(SCENARIO);
                  steps.sort(Comparator.comparingInt(AutoTest.Step::atTick));
                  LOG.info("[BBO-AUTOTEST] start scenario '{}' ({} steps)", SCENARIO, steps.size());
                  tick = 0;
               }

               for (; next < steps.size() && steps.get(next).atTick() <= tick; next++) {
                  try {
                     steps.get(next).action().accept(mc);
                  } catch (Throwable t) {
                     LOG.error("[BBO-AUTOTEST] step {} failed", next, t);
                  }
               }

               if (next >= steps.size()) {
                  LOG.info("[BBO-AUTOTEST] DONE '{}'", SCENARIO);
                  mc.stop();
               } else {
                  tick++;
               }
            }
         }
      }
   }

   private static void proceedPastPrompt(Minecraft mc) {
      Screen scr = mc.screen;
      String name = scr.getClass().getSimpleName();
      if (!name.equals(lastPrompt)) {
         LOG.info("[BBO-AUTOTEST] screen before world: {}", name);
         lastPrompt = name;
      }

      if (totalTicks % 20 == 0) {
         String[] proceed = new String[]{
            "without backup", "ohne sicherung", "continue", "proceed", "yes", "ja", "load", "laden", "i know what", "fortfahren", "weiter"
         };

         for (GuiEventListener child : scr.children()) {
            if (child instanceof Button b && b.active) {
               String label = b.getMessage().getString().toLowerCase(Locale.ROOT);

               for (String p : proceed) {
                  if (label.contains(p) && !label.contains("cancel") && !label.contains("abbrechen") && !label.contains("back up and")) {
                     LOG.info("[BBO-AUTOTEST] pressing '{}' on {}", label, name);
                     b.onPress();
                     return;
                  }
               }
            }
         }
      }
   }

   private static void moveToLeftMonitor(Minecraft mc) {
      if (!placed) {
         placed = true;

         try {
            PointerBuffer mons = GLFW.glfwGetMonitors();
            if (mons == null || mons.limit() == 0) {
               return;
            }

            long best = 0L;
            int bx = Integer.MAX_VALUE;
            int by = 0;
            int[] x = new int[1];
            int[] y = new int[1];

            for (int i = 0; i < mons.limit(); i++) {
               long m = mons.get(i);
               GLFW.glfwGetMonitorPos(m, x, y);
               if (x[0] < bx) {
                  bx = x[0];
                  by = y[0];
                  best = m;
               }
            }

            GLFWVidMode mode = GLFW.glfwGetVideoMode(best);
            if (mode == null) {
               return;
            }

            long win = mc.getWindow().getWindow();
            int[] w = new int[1];
            int[] h = new int[1];
            GLFW.glfwGetWindowSize(win, w, h);
            GLFW.glfwSetWindowPos(win, bx + Math.max(0, (mode.width() - w[0]) / 2), by + Math.max(30, (mode.height() - h[0]) / 2));
            LOG.info("[BBO-AUTOTEST] window moved to left monitor at x={}", bx);
         } catch (Throwable t) {
            LOG.warn("[BBO-AUTOTEST] could not move window: {}", t.toString());
         }
      }
   }

   private static AutoTest.T arena() {
      AutoTest.T s = new AutoTest.T();
      s.hud(false)
         .cmd(
            "gamerule doDaylightCycle false",
            "gamerule doWeatherCycle false",
            "gamerule doMobSpawning false",
            "gamerule sendCommandFeedback false",
            "time set noon",
            "weather clear",
            "difficulty easy",
            "kill @e[type=!player]",
            fill(-7, -1, -7, 7, 7, 7, "minecraft:stone"),
            fill(-6, 0, -6, 6, 6, 6, "minecraft:air"),
            fill(-6, 6, -6, 6, 6, 6, "minecraft:smooth_stone"),
            "setblock -3 206 0 minecraft:glowstone",
            "setblock 3 206 0 minecraft:glowstone",
            "setblock 0 206 3 minecraft:glowstone",
            "setblock 0 206 -3 minecraft:glowstone",
            "gamemode creative @p",
            "clear @p",
            "item replace entity @p weapon.mainhand with minecraft:iron_sword",
            "effect give @p minecraft:night_vision 99999 0 true"
         );
      return s.wait(20);
   }

   static String fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
      return "fill " + (0 + x1) + " " + (200 + y1) + " " + (0 + z1) + " " + (0 + x2) + " " + (200 + y2) + " " + (0 + z2) + " " + block;
   }

   static void stairDbg(String tag) {
      String o = "";
      double[][] pts = new double[][]{
         {0.25, 3.0, 2.5}, {0.5, 2.75, 2.5}, {0.75, 2.5, 2.5}, {1.25, 2.0, 2.5}, {1.75, 1.5, 2.5}, {2.25, 1.0, 2.5}, {2.75, 0.5, 2.5}
      };

      for (double[] q : pts) {
         float[] r = BloodSurfaces.sumNear(new Vec3(0.0 + q[0], 200.0 + q[1], 0.0 + q[2]), 0.3);
         o = o + String.format(" [%.2f,%.2f]=%.1f", q[0], q[1], r[0] + r[1]);
      }

      LOG.info("[BBO-AUTOTEST] stairs {}:{} faces={}", new Object[]{tag, o, BloodSurfaces.dumpFaces()});
   }

   static void measure(String tag) {
      float[] w = BloodSurfaces.sumNear(new Vec3(1.0, 201.0, 5.0), 1.6);
      float[] f = BloodSurfaces.sumNear(new Vec3(1.0, 200.0, 2.0), 1.2);
      LOG.info(
         "[BBO-AUTOTEST] clean {}: wall liquid={} soaked={} | floor liquid={} soaked={}",
         new Object[]{tag, String.format("%.1f", w[0]), String.format("%.1f", w[1]), String.format("%.1f", f[0]), String.format("%.1f", f[1])}
      );
   }

   static String at(double x, double y, double z) {
      return 0.0 + x + " " + (200.0 + y) + " " + (0.0 + z);
   }

   static String cam(double x, double y, double z, float yaw, float pitch) {
      return "tp @p " + at(x, y, z) + " " + yaw + " " + pitch;
   }

   static String summon(String type, String tag, double x, double y, double z, float yaw) {
      return "summon " + type + " " + at(x, y, z) + " {NoAI:1b,PersistenceRequired:1b,Silent:1b,Tags:[\"" + tag + "\"],Rotation:[" + yaw + "f,0f]}";
   }

   static String dmg(String tag, float amount, String type) {
      return "damage @e[tag=" + tag + ",limit=1] " + amount + " " + type + " by @p";
   }

   static String dmgNoSrc(String tag, float amount, String type) {
      return "damage @e[tag=" + tag + ",limit=1] " + amount + " " + type;
   }

   static void attack(Minecraft mc, String tag) {
      for (Entity e : mc.level.entitiesForRendering()) {
         if (e.getTags().contains(tag) || e instanceof LivingEntity && e != mc.player && tag.equals("any")) {
            mc.gameMode.attack(mc.player, e);
            mc.player.swing(InteractionHand.MAIN_HAND);
            return;
         }
      }

      LOG.warn("[BBO-AUTOTEST] attack: no entity tagged {}", tag);
   }

   private static List<AutoTest.Step> build(String name) {
      AutoTest.T s = arena();
      switch (name) {
         case "smoke":
            s.cmd(summon("minecraft:zombie", "z", 0.0, 0.0, 3.0, 180.0F), cam(0.0, 0.0, -1.0, 0.0F, 10.0F))
               .wait(20)
               .shot("before")
               .cmd(dmg("z", 6.0F, "minecraft:player_attack"))
               .wait(10)
               .cmd(dmg("z", 6.0F, "minecraft:player_attack"))
               .wait(60)
               .shot("after");
            break;
         case "drops":
            s.cmd(fill(-6, 2, 2, 6, 2, 6, "minecraft:smooth_stone"), fill(2, 1, -1, 3, 1, 0, "minecraft:stone"), cam(-1.0, 0.0, -0.5, 20.0F, -10.0F))
               .wait(10)
               .run(mc -> {
                  ClientLevel lvl = mc.level;

                  for (int kx = 0; kx < 4; kx++) {
                     BloodFlight.spatter(new Vec3(-1.5, 201.3, 4.0), new Vec3(0.0, 1.0, 0.0), 0.9F, false, true, 2.0F, BloodDecalManager.RED_COLOR, 1234 + kx);
                  }

                  BloodSurfaces.pour(lvl, 2.5, 202.0, -0.93, 1600.0F, BloodDecalManager.RED_COLOR);
                  BloodSurfaces.pour(lvl, 3.6, 202.0, -0.5, 400.0F, BloodDecalManager.RED_COLOR);
               })
               .wait(14)
               .cmd(cam(-1.5, 0.1, 2.8, 0.0F, -28.0F))
               .wait(2)
               .shot("ceiling_forming")
               .wait(44)
               .dump()
               .cmd(cam(-1.5, 0.1, 2.8, 0.0F, -28.0F))
               .wait(4)
               .shot("ceiling_3s")
               .cmd(cam(1.0, 1.4, -3.2, -20.0F, 28.0F))
               .wait(4)
               .shot("ledge_3s")
               .wait(100)
               .dump()
               .cmd(cam(-1.5, 0.1, 2.8, 0.0F, -28.0F))
               .wait(4)
               .shot("ceiling_8s")
               .cmd(cam(1.0, 1.4, -3.2, -20.0F, 28.0F))
               .wait(4)
               .shot("ledge_8s")
               .cmd(cam(0.2, -0.1, -2.6, -35.0F, -12.0F))
               .wait(4)
               .shot("ledge_under");
            break;
         case "aim":
            s.cmd(summon("minecraft:horse", "h", 0.5, 0.0, 4.0, 180.0F))
               .wait(15)
               .cmd(cam(3.6, 0.0, 4.0, 102.7F, 9.3F))
               .wait(3)
               .cmd(dmg("h", 0.6F, "minecraft:player_attack"))
               .wait(10)
               .cmd(cam(3.6, 0.0, 4.0, 75.5F, 11.0F))
               .wait(3)
               .cmd(dmg("h", 0.6F, "minecraft:player_attack"))
               .wait(40)
               .cmd(cam(3.4, -0.3, 4.0, 90.0F, 15.0F))
               .wait(4)
               .shot("horse_side")
               .dump()
               .cmd("kill @e[type=!player]")
               .cmd(summon("minecraft:sheep", "s", 0.5, 0.0, 3.0, 180.0F))
               .wait(15);

            for (int k = 0; k < 2; k++) {
               s.cmd(cam(0.5, 0.0, 0.8, 0.0F, 20.0F)).wait(2).cmd(dmg("s", 0.6F, "minecraft:player_attack")).wait(8);
            }

            s.wait(10)
               .cmd(cam(0.5, -0.3, 1.4, 0.0F, 22.0F))
               .wait(3)
               .shot("sheep_fresh")
               .wait(200)
               .cmd(cam(0.5, -0.3, 1.4, 0.0F, 22.0F))
               .wait(3)
               .shot("sheep_soaked")
               .cmd("kill @e[type=!player]")
               .cmd(
                  "summon minecraft:zombie "
                     + at(0.5, 0.0, 3.0)
                     + " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[180f,0f],Tags:[\"z\"],ArmorItems:[{},{id:\"minecraft:iron_leggings\",count:1},{id:\"minecraft:iron_chestplate\",count:1},{id:\"minecraft:iron_helmet\",count:1}]}"
               )
               .wait(15);

            for (int k = 0; k < 3; k++) {
               s.cmd(cam(0.5, 0.0, 0.8, 0.0F, 8.0F)).wait(2).cmd(dmg("z", 3.0F, "minecraft:player_attack")).wait(10);
            }

            s.wait(10).cmd(cam(0.5, 0.1, 1.5, 0.0F, 12.0F)).wait(4).shot("armor_front").dump();
            break;
         case "epic":
            s.cmd("kill @e[type=!player]")
               .cmd(fill(-6, 0, -6, 6, 4, 6, "minecraft:air"), fill(-6, -1, -6, 6, -1, 6, "minecraft:smooth_stone"))
               .cmd(summon("minecraft:zombie", "z", 0.5, 0.0, 2.5, 180.0F), summon("minecraft:husk", "h", 2.5, 0.0, 2.5, 180.0F))
               .wait(20)
               .cmd(cam(1.5, 0.2, 0.2, 0.0F, 15.0F))
               .wait(4)
               .shot("before");

            for (int k = 0; k < 3; k++) {
               s.cmd(cam(0.5, 0.0, 0.9, 0.0F, 10.0F))
                  .wait(2)
                  .cmd(dmg("z", 3.0F, "minecraft:player_attack"))
                  .wait(10)
                  .cmd(cam(2.5, 0.0, 0.9, 0.0F, 10.0F))
                  .wait(2)
                  .cmd(dmg("h", 3.0F, "minecraft:player_attack"))
                  .wait(10);
            }

            s.wait(10)
               .dump()
               .cmd(cam(1.5, 0.2, 0.2, 0.0F, 15.0F))
               .wait(4)
               .shot("front")
               .wait(6)
               .shot("front_later")
               .cmd(cam(1.5, 0.1, 4.8, 180.0F, 12.0F))
               .wait(4)
               .shot("back");
            break;
         case "thermal":
            s.cmd("kill @e[type=!player]", "weather clear")
               .cmd(
                  fill(-8, 0, -8, 8, 6, 8, "minecraft:air"),
                  fill(-8, -1, -8, 8, -1, 8, "minecraft:smooth_stone"),
                  fill(0, -1, 2, 1, -1, 3, "minecraft:magma_block"),
                  fill(3, -1, 2, 4, -1, 3, "minecraft:packed_ice")
               )
               .wait(5)
               .run(mc -> {
                  BloodSurfaces.pour(mc.level, -1.5, 200.0, 3.0, 30.0F, BloodDecalManager.RED_COLOR);
                  BloodSurfaces.pour(mc.level, 1.0, 200.0, 3.0, 30.0F, BloodDecalManager.RED_COLOR);
                  BloodSurfaces.pour(mc.level, 4.0, 200.0, 3.0, 30.0F, BloodDecalManager.RED_COLOR);
               })
               .wait(40)
               .cmd(cam(1.2, 1.6, -0.5, 0.0F, 45.0F))
               .wait(3)
               .shot("2s")
               .wait(160)
               .cmd(cam(1.2, 1.6, -0.5, 0.0F, 45.0F))
               .wait(3)
               .shot("10s");
            break;
         case "fparm":
            s.cmd("kill @e[type=!player]", "weather clear", "time set noon", "gamemode creative @p", "effect clear @p")
               .cmd(fill(-6, 0, -6, 6, 40, 6, "minecraft:air"), fill(-6, -1, -6, 6, -1, 6, "minecraft:smooth_stone"))
               .cmd("item replace entity @p weapon.mainhand with minecraft:air")
               .run(mc -> BloodConfig.CLIENT.shockEffects.set(false))
               .cmd(cam(0.5, 0.0, 0.5, 0.0F, 25.0F))
               .wait(5)
               .hud(true)
               .wait(6)
               .shot("before")
               .run(mc -> mc.getSingleplayerServer().execute(() -> {
                  ServerPlayer sp = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                  BloodHitHandler.createWound(sp, Limb.RIGHT_ARM, 0, 0.5F, 0.35F, DamageCategory.BLOOD, 0.45F);
                  BloodHitHandler.createWound(sp, Limb.RIGHT_ARM, 2, 0.4F, 0.6F, DamageCategory.BLOOD, 0.4F);
                  BloodHitHandler.createWound(sp, Limb.RIGHT_ARM, 1, 0.5F, 0.3F, DamageCategory.BLOOD, 0.4F);
                  BloodHitHandler.createWound(sp, Limb.RIGHT_ARM, 3, 0.5F, 0.3F, DamageCategory.BLOOD, 0.4F);
               }))
               .wait(60)
               .shot("arm")
               .hud(false)
               .run(mc -> BloodConfig.CLIENT.shockEffects.set(true));
            break;
         case "firstaid":
            s.cmd("kill @e[type=!player]", "weather clear", "gamemode survival @p", "effect clear @p")
               .cmd(fill(-6, 0, -6, 6, 6, 6, "minecraft:air"), fill(-6, -1, -6, 6, -1, 6, "minecraft:smooth_stone"))
               .cmd(summon("minecraft:zombie", "z", 0.5, 0.0, 1.4, 180.0F), summon("minecraft:zombie", "b", 3.5, 0.0, 1.4, 180.0F))
               .cmd("data merge entity @e[tag=b,limit=1] {IsBaby:1b}")
               .wait(15)
               .cmd(cam(0.5, 0.0, 0.5, 0.0F, 0.0F))
               .wait(3)
               .cmd("damage @p 3 minecraft:mob_attack by @e[tag=z,limit=1]")
               .wait(30)
               .cmd(cam(3.5, 0.0, 0.5, 0.0F, 0.0F))
               .wait(3)
               .cmd("damage @p 3 minecraft:mob_attack by @e[tag=b,limit=1]")
               .wait(30)
               .dump()
               .cmd(cam(2.0, 0.0, 3.5, 180.0F, 0.0F))
               .wait(3)
               .cmd("gamemode creative @p");
            break;
         case "combat":
            s.cmd("kill @e[type=!player]", "weather clear", "gamemode survival @p", "effect give @p minecraft:resistance 9999 4 true")
               .cmd(
                  fill(-6, 0, -6, 6, 6, 6, "minecraft:air"),
                  fill(-6, -1, -6, 6, -1, 6, "minecraft:smooth_stone"),
                  fill(-4, 0, 4, 5, 3, 4, "minecraft:smooth_stone"),
                  fill(-4, 3, -3, 5, 3, 4, "minecraft:smooth_stone")
               )
               .cmd(summon("minecraft:zombie", "z", 0.5, 0.0, 1.9, 180.0F))
               .wait(15)
               .cmd("item replace entity @p weapon.mainhand with minecraft:iron_sword")
               .cmd(cam(0.5, 0.0, 0.4, 0.0F, 15.0F))
               .wait(5);

            for (int k = 0; k < 2; k++) {
               s.run(mc -> {
                  KeyMapping.set(mc.options.keyAttack.getKey(), true);
                  KeyMapping.click(mc.options.keyAttack.getKey());
               }).wait(3).run(mc -> KeyMapping.set(mc.options.keyAttack.getKey(), false)).wait(22);
            }

            s.cmd("kill @e[type=minecraft:zombie]")
               .wait(10)
               .run(mc -> LOG.info("[BBO-AUTOTEST] combat before swings: launched={}", BloodFlight.statLaunched))
               .cmd(cam(0.5, 0.0, 0.4, 0.0F, -5.0F))
               .wait(5);

            for (int k = 0; k < 4; k++) {
               s.run(mc -> {
                     KeyMapping.set(mc.options.keyAttack.getKey(), true);
                     KeyMapping.click(mc.options.keyAttack.getKey());
                  })
                  .wait(3)
                  .run(mc -> KeyMapping.set(mc.options.keyAttack.getKey(), false))
                  .wait(1)
                  .run(mc -> LOG.info("[BBO-AUTOTEST] combat swing +4t: launched={}", BloodFlight.statLaunched))
                  .wait(18);
            }

            s.wait(40).cmd(cam(0.5, 0.3, -1.5, 0.0F, 10.0F)).wait(4).shot("wall").cmd(cam(0.5, 0.2, 0.0, 0.0F, -60.0F)).wait(4).shot("ceiling");
            break;
         case "guns":
            s.cmd("kill @e[type=!player]", "weather clear")
               .cmd(fill(-8, 0, -8, 8, 6, 8, "minecraft:air"), fill(-8, -1, -8, 8, -1, 8, "minecraft:smooth_stone"))
               .cmd(summon("minecraft:zombie", "g", 0.5, 0.0, 3.5, 180.0F), summon("minecraft:zombie", "w", 2.5, 0.0, 3.5, 180.0F))
               .wait(15)
               .cmd("item replace entity @p weapon.mainhand with " + System.getProperty("bbo.zoo", "pointblank:ak47"))
               .cmd(cam(0.5, 0.0, 0.5, 0.0F, 0.0F))
               .wait(3)
               .cmd(dmg("g", 9.0F, "minecraft:player_attack"))
               .wait(10)
               .cmd("item replace entity @p weapon.mainhand with minecraft:iron_sword")
               .cmd(cam(2.5, 0.0, 0.5, 0.0F, 0.0F))
               .wait(3)
               .cmd(dmg("w", 5.0F, "minecraft:player_attack"))
               .wait(15)
               .dump()
               .cmd(cam(1.5, 0.2, 1.2, 0.0F, 10.0F))
               .wait(4)
               .shot("front")
               .cmd(cam(1.5, 0.2, 5.8, 180.0F, 10.0F))
               .wait(4)
               .shot("back");
            break;
         case "stairs":
            s.cmd("kill @e[type=!player]", "weather clear")
               .cmd(
                  fill(-8, 0, -8, 8, 6, 8, "minecraft:air"),
                  fill(-8, -1, -8, 8, -1, 8, "minecraft:smooth_stone"),
                  fill(0, 0, 1, 0, 1, 3, "minecraft:stone"),
                  fill(0, 2, 1, 0, 2, 3, "minecraft:stone_stairs[facing=west]"),
                  fill(1, 0, 1, 1, 0, 3, "minecraft:stone"),
                  fill(1, 1, 1, 1, 1, 3, "minecraft:stone_stairs[facing=west]"),
                  fill(2, 0, 1, 2, 0, 3, "minecraft:stone_stairs[facing=west]")
               )
               .wait(5)
               .run(mc -> {
                  BloodSurfaces.pour(mc.level, 0.3, 203.0, 2.5, 600.0F, BloodDecalManager.RED_COLOR);
                  BloodSurfaces.pour(mc.level, 1.75, 201.6, 1.4, 10.0F, BloodDecalManager.RED_COLOR);
               })
               .wait(20)
               .run(mc -> stairDbg("1s"))
               .cmd(cam(4.6, 2.2, 2.5, 90.0F, 28.0F))
               .wait(3)
               .shot("1s")
               .wait(40)
               .run(mc -> stairDbg("3s"))
               .wait(120)
               .cmd(cam(4.6, 2.2, 2.5, 90.0F, 28.0F))
               .wait(3)
               .shot("7s")
               .cmd(cam(1.5, 3.2, -0.8, 20.0F, 40.0F))
               .wait(3)
               .shot("7s_side");
            break;
         case "rain":
            s.cmd("kill @e[type=!player]", "weather clear")
               .cmd(
                  fill(-8, 0, -8, 8, 30, 8, "minecraft:air"),
                  fill(-8, -1, -8, 8, -1, 8, "minecraft:smooth_stone"),
                  fill(-1, 0, 5, 3, 2, 5, "minecraft:smooth_stone")
               )
               .run(mc -> {
                  for (int kx = 0; kx < 4; kx++) {
                     BloodFlight.spatter(new Vec3(1.0, 201.0, 3.5), new Vec3(0.0, 0.0, 1.0), 1.0F, false, false, 2.0F, BloodDecalManager.RED_COLOR, 77 + kx);
                  }

                  BloodSurfaces.pour(mc.level, 1.0, 200.0, 2.0, 60.0F, BloodDecalManager.RED_COLOR);
               })
               .wait(50)
               .run(mc -> measure("dry weather"))
               .cmd(cam(1.0, 0.5, 0.2, 0.0F, 22.0F))
               .wait(3)
               .shot("before")
               .cmd("weather rain")
               .wait(100)
               .run(mc -> measure("rain 5s"))
               .cmd(cam(1.0, 0.5, 0.2, 0.0F, 22.0F))
               .wait(3)
               .shot("rain_5s")
               .wait(300)
               .run(mc -> measure("rain 20s"))
               .cmd(cam(1.0, 0.5, 0.2, 0.0F, 22.0F))
               .wait(3)
               .shot("rain_20s")
               .cmd("weather clear");
            break;
         case "wobble":
            s.cmd("kill @e[type=!player]")
               .cmd(
                  fill(-15, 0, -15, 15, 5, 15, "minecraft:air"),
                  fill(-15, -1, -15, 15, -1, 15, "minecraft:smooth_stone"),
                  fill(-5, 0, -1, 6, 1, -1, "minecraft:barrier"),
                  fill(-5, 0, 9, 6, 1, 9, "minecraft:barrier"),
                  fill(-5, 0, -1, -5, 1, 9, "minecraft:barrier"),
                  fill(6, 0, -1, 6, 1, 9, "minecraft:barrier")
               )
               .cmd("summon minecraft:pig " + at(0.5, 0.0, 4.0) + " {PersistenceRequired:1b,Silent:1b,Tags:[\"p\"],Rotation:[90f,0f]}")
               .wait(15)
               .cmd(cam(3.5, 0.0, 4.0, 90.0F, 15.0F))
               .wait(3)
               .cmd(dmg("p", 3.5F, "minecraft:player_attack"))
               .wait(4)
               .cmd(cam(3.5, 0.0, 4.0, 90.0F, 15.0F))
               .wait(2)
               .cmd(dmg("p", 3.0F, "minecraft:player_attack"))
               .wait(4);
            String follow = "execute at @e[tag=p,limit=1] run tp @p ~1.1 ~0.3 ~0.9 facing entity @e[tag=p,limit=1]";

            for (int k = 0; k < 8; k++) {
               s.cmd(follow).wait(1).shot("run" + k + "a").wait(1).shot("run" + k + "b").wait(4);
            }

            s.cmd("data merge entity @e[tag=p,limit=1] {NoAI:1b}")
               .wait(30)
               .cmd(follow)
               .wait(3)
               .shot("stopped")
               .cmd("execute at @e[tag=p,limit=1] run tp @p ~ ~2.2 ~2.2 facing entity @e[tag=p,limit=1] feet")
               .wait(3)
               .shot("trail");
            break;
         case "clean":
            s.cmd(fill(-1, 0, 5, 3, 2, 5, "minecraft:smooth_stone"))
               .wait(5)
               .run(mc -> {
                  for (int kx = 0; kx < 4; kx++) {
                     BloodFlight.spatter(new Vec3(1.0, 201.0, 3.5), new Vec3(0.0, 0.0, 1.0), 1.0F, false, false, 2.0F, BloodDecalManager.RED_COLOR, 77 + kx);
                  }

                  BloodSurfaces.pour(mc.level, 1.0, 200.0, 2.0, 60.0F, BloodDecalManager.RED_COLOR);
               })
               .wait(60)
               .cmd(cam(1.0, 0.0, 1.0, 0.0F, 15.0F))
               .wait(3)
               .shot("before")
               .cmd("item replace entity @p weapon.mainhand with minecraft:potion[potion_contents={potion:\"minecraft:water\"}]")
               .cmd(cam(1.0, 0.0, 2.6, 0.0F, 14.5F))
               .wait(3)
               .run(mc -> mc.options.keyShift.setDown(true))
               .wait(2)
               .run(mc -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND))
               .wait(4)
               .run(mc -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND))
               .wait(6)
               .cmd("item replace entity @p weapon.mainhand with minecraft:wet_sponge")
               .cmd(cam(1.0, 0.0, 0.5, 0.0F, 47.0F))
               .wait(3)
               .run(mc -> {
                  if (mc.player.pick(5.0, 0.0F, false) instanceof BlockHitResult bh) {
                     mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, bh);
                  }
               })
               .wait(6)
               .run(mc -> mc.options.keyShift.setDown(false))
               .cmd(cam(1.0, 0.0, 1.0, 0.0F, 15.0F))
               .wait(5)
               .shot("after");
            break;
         case "real":
            s.cmd(
                  fill(-6, 3, -6, 6, 3, 6, "minecraft:smooth_stone"),
                  "setblock " + at(0.0, 3.0, 0.0).replace(".0", "") + " minecraft:glowstone",
                  summon("minecraft:zombie", "z", 0.5, 0.0, 1.6, 180.0F),
                  cam(0.5, 0.0, -0.4, 0.0F, 8.0F)
               )
               .wait(20)
               .hud(true);

            for (int k = 0; k < 4; k++) {
               s.run(mc -> attack(mc, "any")).wait(3).shot("hit" + k + "_a").wait(6).shot("hit" + k + "_b").wait(6);
            }

            for (int k = 0; k < 3; k++) {
               s.run(mc -> mc.player.swing(InteractionHand.MAIN_HAND)).wait(10);
            }

            s.cmd(cam(0.5, 0.0, -0.4, 0.0F, -55.0F))
               .wait(2)
               .shot("ceiling_up")
               .wait(14)
               .shot("ceiling_1s")
               .wait(30)
               .dump()
               .shot("ceiling_2s")
               .cmd(cam(-2.5, 0.0, -2.5, -35.0F, -8.0F))
               .wait(3)
               .shot("ceiling_side")
               .cmd(cam(-0.5, 0.2, -1.6, 20.0F, -12.0F))
               .wait(2)
               .shot("ceil_near_a")
               .wait(3)
               .shot("ceil_near_b")
               .wait(3)
               .shot("ceil_near_c")
               .wait(40)
               .shot("ceiling_side_4s")
               .cmd(cam(-2.0, 0.0, -1.5, -40.0F, 30.0F))
               .wait(3)
               .shot("room")
               .dump();
            break;
         case "shock":
            s.cmd(
                  summon("minecraft:zombie", "z", 0.5, 0.0, 2.5, 180.0F),
                  cam(0.5, 0.0, 0.0, 0.0F, 5.0F),
                  "gamemode survival @p",
                  "effect give @p minecraft:resistance 60 1 true"
               )
               .wait(20)
               .hud(true);

            for (int k = 0; k < 4; k++) {
               s.cmd("damage @p 3 minecraft:mob_attack by @e[tag=z,limit=1]", "effect give @p minecraft:instant_health 1 0 true").wait(8);
            }

            s.wait(4).shot("hurt").wait(40).log("bloodLoss after 2.5 s").run(mc -> LOG.info("[BBO-AUTOTEST] bloodLoss={}", HudBloodOverlay.bloodLoss()));
            s.run(mc -> HudBloodOverlay.debugSetBloodLoss(0.5F))
               .wait(3)
               .shot("loss50")
               .run(mc -> HudBloodOverlay.debugSetBloodLoss(0.8F))
               .wait(3)
               .shot("loss80")
               .run(mc -> HudBloodOverlay.debugSetBloodLoss(1.0F))
               .wait(3)
               .shot("loss100")
               .run(mc -> HudBloodOverlay.debugSetBloodLoss(0.0F))
               .cmd("gamemode creative @p");
            break;
         case "drip":
            s.cmd(
                  fill(-6, 2, 2, 6, 2, 6, "minecraft:smooth_stone"),
                  "summon minecraft:pig " + at(3.5, 0.0, -3.5) + " {PersistenceRequired:1b,Silent:1b,Tags:[\"run\"]}",
                  cam(-1.75, 0.1, 2.75, 0.0F, -6.0F)
               )
               .wait(10);
            double[][] feeds = new double[][]{{-2.47, 0.1}, {-1.97, 0.13}, {-1.47, 0.08}, {-0.97, 0.9}};

            for (int k = 0; k < 260; k++) {
               s.run(mc -> {
                  for (double[] f : feeds) {
                     BloodPendants.hang(mc.level, new Vec3(0.0 + f[0], 202.0, 4.03), (float)f[1], BloodDecalManager.RED_COLOR);
                  }
               }).wait(1);
            }

            s.t -= 200;

            for (int k = 0; k < 8; k++) {
               s.shot("side_t" + k).wait(1);
            }

            s.wait(40).shot("side_later").dump();
            s.t += 151;
            s.cmd(cam(-1.75, 0.1, 3.0, 0.0F, 89.0F))
               .wait(4)
               .shot("floor_top")
               .cmd(cam(-1.75, 0.1, 1.2, 0.0F, 45.0F))
               .wait(4)
               .shot("floor_angle")
               .cmd(dmg("run", 4.0F, "minecraft:player_attack"))
               .wait(100)
               .cmd(dmg("run", 2.0F, "minecraft:player_attack"))
               .wait(100)
               .dump()
               .cmd(cam(1.5, 3.0, -2.0, 0.0F, 70.0F))
               .wait(4)
               .shot("trail");
            break;
         case "flight":
            s.cmd("kill @e[type=!player]", "weather clear")
               .cmd(fill(-6, 0, -6, 6, 5, 6, "minecraft:air"), fill(-6, -1, -6, 6, -1, 6, "minecraft:smooth_stone"), "setblock -3 199 4 minecraft:lava")
               .cmd(summon("minecraft:pig", "p", 0.5, 0.0, 4.5, 180.0F), summon("minecraft:skeleton", "k", 1.55, 0.0, 4.15, 135.0F))
               .wait(15);

            for (int k = 0; k < 3; k++) {
               s.cmd(cam(2.6, 0.0, 2.4, 45.0F, 22.0F)).wait(3).cmd(dmg("p", 1.0F, "minecraft:player_attack")).wait(8);
            }

            s.run(mc -> {
                  for (int kxx = 0; kxx < 10; kxx++) {
                     BloodFlight.launch(new Vec3(-2.5 + kxx * 0.03, 201.2, 4.5), new Vec3(0.0, -0.05, 0.0), 1.2F, BloodDecalManager.RED_COLOR);
                  }

                  for (int kx = 0; kx < 4; kx++) {
                     BloodFlight.launch(new Vec3(1.45 + kx * 0.07, 203.2, 4.15), new Vec3(0.0, -0.02, 0.0), 1.6F, BloodDecalManager.RED_COLOR);
                  }

                  BloodFlight.launch(new Vec3(-4.0, 201.5, 1.0), new Vec3(0.75, 0.05, 0.0), 4.0F, BloodDecalManager.RED_COLOR);
               })
               .wait(60)
               .run(
                  mc -> LOG.info(
                     "[BBO-AUTOTEST] flight onEntity={} breakup={} lava={} launched={} impacts={}",
                     new Object[]{BloodFlight.statOnEntity, BloodFlight.statBreakup, BloodFlight.statLava, BloodFlight.statLaunched, BloodFlight.statImpacts}
                  )
               )
               .dump()
               .cmd(cam(1.2, 3.2, 3.6, 0.0F, 89.0F))
               .wait(4)
               .shot("floor_top")
               .cmd(cam(2.9, 0.0, 2.6, 45.0F, 20.0F))
               .wait(4)
               .shot("skeleton")
               .cmd(cam(1.55, 1.6, 5.4, 180.0F, 60.0F))
               .wait(4)
               .shot("skeleton_top")
               .cmd(cam(-3.0, 0.0, 2.0, 0.0F, 35.0F))
               .wait(4)
               .shot("lava");
            s.run(
                  mc -> {
                     for (Entity e : mc.level.entitiesForRendering()) {
                        if (e.getType() == EntityType.SKELETON && e instanceof LivingEntity sk) {
                           Vec3 c = sk.getBoundingBox().getCenter();
                           Vec3 f = sk.getViewVector(1.0F);
                           WoundStore.addSplashMark(
                              sk,
                              new Vec3(c.x + f.x * 0.3, sk.getY() + 1.2, c.z + f.z * 0.3),
                              new Vec3(-f.x * 0.3, -0.05, -f.z * 0.3),
                              3.0F,
                              BloodDecalManager.RED_COLOR
                           );
                           LOG.info("[BBO-AUTOTEST] flight skeleton yaw={} body={}", sk.getYRot(), sk.yBodyRot);
                        }
                     }
                  }
               )
               .wait(3)
               .dump()
               .cmd(cam(0.15, 0.0, 2.75, -45.0F, 15.0F))
               .wait(4)
               .shot("skeleton_direct");
            break;
         case "ceiling":
            s.cmd("kill @e[type=!player]")
               .cmd(fill(-6, 2, -6, 6, 6, 6, "minecraft:smooth_stone"))
               .cmd(summon("minecraft:pig", "p", 0.5, 0.0, 3.5, 180.0F))
               .wait(15)
               .cmd(cam(0.5, 0.0, 0.8, 0.0F, -12.0F))
               .wait(4)
               .shot("before");

            for (int k = 0; k < 3; k++) {
               s.cmd(dmg("p", 1.0F, "minecraft:player_attack")).wait(3);
            }

            s.run(mc -> {
               for (int kx = 0; kx < 3; kx++) {
                  BloodFlight.spatter(new Vec3(0.5, 200.9, 3.5), new Vec3(0.0, 1.0, 0.0), 1.0F, false, true, 1.5F, BloodDecalManager.RED_COLOR, 300 + kx);
               }
            });

            for (int k = 0; k < 8; k++) {
               s.run(mc -> BloodFlight.spurt(new Vec3(-1.0, 200.9, 3.5), new Vec3(0.05, 1.0, 0.0), 1.0F, BloodDecalManager.RED_COLOR)).wait(1);
            }

            s.t -= 8;

            for (int k = 0; k < 24; k++) {
               s.run(
                     mc -> LOG.info(
                        "[BBO-AUTOTEST] ceiling t={} pendants={} released={} flying={}",
                        new Object[]{mc.level.getGameTime(), BloodPendants.count(), BloodPendants.statReleased, BloodFlight.count()}
                     )
                  )
                  .shot(String.format("f%02d", k))
                  .wait(2);
            }

            s.cmd(cam(-1.0, 0.0, 2.3, 0.0F, -8.0F));

            for (int k = 0; k < 30; k++) {
               s.shot(String.format("c%02d", k)).wait(3);
            }

            s.t -= 90;

            for (int sec : new int[]{3, 6, 10, 20, 40}) {
               s.wait(sec == 3 ? 12 : 20 * (sec - (sec == 6 ? 3 : (sec == 10 ? 6 : (sec == 20 ? 10 : 20)))))
                  .run(
                     mc -> LOG.info(
                        "[BBO-AUTOTEST] ceiling t={} pendants={} released={} flying={}",
                        new Object[]{mc.level.getGameTime(), BloodPendants.count(), BloodPendants.statReleased, BloodFlight.count()}
                     )
                  )
                  .shot("s" + sec);
            }

            s.cmd(cam(-1.0, 0.0, 2.7, 0.0F, -45.0F)).wait(4).shot("ceiling_up");
            break;
         case "zoo":
            String list = System.getProperty(
               "bbo.zoo", "wolf,zoglin,hoglin,cat,fox,horse,sheep,chicken,spider,ravager,goat,llama,polar_bear,panda,rabbit,turtle,axolotl,frog,camel,strider"
            );

            for (String mob : list.split(",")) {
               s.cmd("kill @e[type=!player]")
                  .cmd(
                     mob.startsWith("baby_")
                        ? "summon minecraft:"
                           + mob.substring(5)
                           + " "
                           + at(0.5, 0.0, 4.0)
                           + " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Age:-24000,Rotation:[180f,0f],Tags:[\"m\"]}"
                        : summon("minecraft:" + mob, "m", 0.5, 0.0, 4.0, 180.0F)
                  )
                  .wait(15);

               for (int k = 0; k < 2; k++) {
                  s.cmd(cam(0.5, 0.0, 0.6, 0.0F, 20.0F)).wait(2).cmd(dmg("m", 0.6F, "minecraft:player_attack")).wait(8);
               }

               for (int k = 0; k < 2; k++) {
                  s.cmd(cam(3.6, 0.0, 4.0, 90.0F, 20.0F)).wait(2).cmd(dmg("m", 0.6F, "minecraft:player_attack")).wait(8);
               }

               s.wait(6)
                  .dump()
                  .cmd(cam(0.5, -0.4, 1.3, 0.0F, 22.0F))
                  .wait(4)
                  .shot(mob + "_front")
                  .cmd(cam(3.3, -0.4, 4.0, 90.0F, 22.0F))
                  .wait(4)
                  .shot(mob + "_right")
                  .cmd(cam(-2.3, -0.4, 4.0, -90.0F, 22.0F))
                  .wait(4)
                  .shot(mob + "_left");
            }
            break;
         case "citadel":
            s.cmd(
                  summon("alexsmobs:grizzly_bear", "b", -3.0, 0.0, 2.5, 180.0F),
                  summon("alexsmobs:gorilla", "g", 0.5, 0.0, 2.5, 180.0F),
                  summon("alexsmobs:crocodile", "c", 3.8, 0.0, 2.5, 180.0F)
               )
               .wait(20);

            for (int k = 0; k < 3; k++) {
               s.cmd(cam(-3.0, 0.0, -0.5, 0.0F, 12.0F))
                  .wait(2)
                  .cmd(dmg("b", 1.5F, "minecraft:player_attack"))
                  .wait(10)
                  .cmd(cam(3.0, 0.0, 2.5, 90.0F, 15.0F))
                  .wait(2)
                  .cmd(dmg("g", 1.5F, "minecraft:player_attack"))
                  .wait(10)
                  .cmd(cam(1.6, 0.0, 2.5, -90.0F, 30.0F))
                  .wait(2)
                  .cmd(dmg("c", 1.5F, "minecraft:player_attack"))
                  .wait(10);
            }

            s.wait(10)
               .dump()
               .cmd(cam(-3.0, 0.2, -0.4, 0.0F, 15.0F))
               .wait(5)
               .shot("bear_front")
               .cmd(cam(2.6, 0.2, 2.5, 90.0F, 15.0F))
               .wait(5)
               .shot("gorilla_right")
               .cmd(cam(-1.6, 0.2, 2.5, -90.0F, 15.0F))
               .wait(5)
               .shot("gorilla_left")
               .cmd(cam(1.9, 0.3, 2.5, -90.0F, 35.0F))
               .wait(5)
               .shot("croc_left")
               .cmd(cam(0.5, 1.5, -2.5, 0.0F, 25.0F))
               .wait(5)
               .shot("overview");
            break;
         case "ribbit":
            String geo = System.getProperty("bbo.zoo", "ribbits:ribbit");
            double dd = Double.parseDouble(System.getProperty("bbo.geodist", geo.startsWith("ribbits") ? "1.9" : (geo.contains("grizzly") ? "2.6" : "3.6")));
            double ch = dd > 3.0 ? 0.6 : 0.0;
            s.cmd("kill @e[type=!player]")
               .cmd(fill(-8, 0, -8, 8, 5, 8, "minecraft:air"), fill(-8, -1, -8, 8, -1, 8, "minecraft:smooth_stone"))
               .cmd("summon " + geo + " " + at(0.5, 0.0, 2.5) + " {NoAI:1b,PersistenceRequired:1b,Silent:1b,Tags:[\"r\"],Rotation:[180f,0f]}")
               .wait(20)
               .cmd(cam(0.5, ch, 2.5 - dd * 0.75, 0.0F, 18.0F))
               .wait(5)
               .shot("before");

            for (int k = 0; k < 3; k++) {
               s.cmd(cam(0.5, 0.0, 2.5 - dd, 0.0F, 18.0F)).wait(2).cmd(dmg("r", geo.startsWith("ribbits") ? 2.0F : 8.0F, "minecraft:player_attack")).wait(12);
            }

            for (int k = 0; k < 2; k++) {
               s.cmd(cam(0.5 + dd, 0.0, 2.5, 90.0F, 20.0F)).wait(2).cmd(dmg("r", geo.startsWith("ribbits") ? 2.0F : 8.0F, "minecraft:player_attack")).wait(12);
            }

            s.wait(10)
               .dump()
               .cmd(cam(0.5, ch, 2.5 - dd * 0.75, 0.0F, 18.0F))
               .wait(5)
               .shot("front")
               .wait(1)
               .shot("front_b")
               .cmd(cam(0.5 + dd * 0.75, ch, 2.5, 90.0F, 22.0F))
               .wait(5)
               .shot("right")
               .cmd(cam(0.5 - dd * 0.75, ch, 2.5, -90.0F, 22.0F))
               .wait(5)
               .shot("left");
            break;
         case "gecko":
            s.cmd(summon("dragnlivestock:o_cow", "c", -1.5, 0.0, 1.5, 180.0F), summon("dragnlivestock:o_pig", "g", 2.5, 0.0, 1.5, 180.0F)).wait(20);

            for (int k = 0; k < 3; k++) {
               s.cmd(cam(-1.5, 0.0, -0.8, 0.0F, 12.0F)).wait(2).cmd(dmg("c", 1.5F, "minecraft:player_attack")).wait(12);
            }

            for (int k = 0; k < 3; k++) {
               s.cmd(cam(4.6, 0.0, 1.5, 90.0F, 18.0F)).wait(2).cmd(dmg("g", 1.5F, "minecraft:player_attack")).wait(12);
            }

            s.wait(10)
               .dump()
               .cmd(cam(-1.5, 0.3, -0.6, 0.0F, 15.0F))
               .wait(5)
               .shot("cow_front")
               .cmd(cam(4.3, 0.2, 1.5, 90.0F, 20.0F))
               .wait(5)
               .shot("pig_right")
               .cmd(cam(0.6, 0.2, 1.5, -90.0F, 20.0F))
               .wait(5)
               .shot("pig_left")
               .cmd(cam(0.5, 1.2, -2.5, 0.0F, 20.0F))
               .wait(5)
               .shot("overview");
            break;
         case "firstlaunch":
            s.run(mc -> {
                  allowScreen = true;
                  BloodConfig.CLIENT.setupDone.set(false);
                  FirstLaunchHandler.resetForTest();
                  mc.setScreen(new TitleScreen());
               })
               .wait(15)
               .shot("first")
               .run(
                  mc -> LOG.info(
                     "[BBO-FIRST] screen={} setupDone={}",
                     mc.screen == null ? "none" : mc.screen.getClass().getSimpleName(),
                     BloodConfig.CLIENT.setupDone.get()
                  )
               )
               .run(mc -> mc.setScreen(new TitleScreen()))
               .wait(15)
               .shot("second")
               .run(mc -> LOG.info("[BBO-FIRST] again screen={}", mc.screen == null ? "none" : mc.screen.getClass().getSimpleName()))
               .run(mc -> {
                  mc.setScreen(null);
                  allowScreen = false;
               });
            break;
         case "menu":
            s.hud(true);

            for (int tab : new int[]{1, 2, 3, 4, 6}) {
               s.run(mc -> {
                  allowScreen = true;
                  mc.setScreen(new BloodSettingsScreen(null, tab));
               }).wait(8).shot("tab" + tab);
            }

            s.run(mc -> {
               mc.setScreen(null);
               allowScreen = false;
            });
            break;
         case "surfaces":
            s.cmd(
               fill(-6, -1, -6, 6, -1, 6, "minecraft:stone"),
               fill(-5, -1, 2, -4, -1, 3, "minecraft:dirt_path"),
               fill(-2, 0, 2, -1, 0, 3, "minecraft:smooth_stone_slab[type=bottom]"),
               fill(1, 0, 2, 2, 0, 3, "minecraft:white_carpet"),
               fill(4, -1, 2, 5, -1, 3, "minecraft:farmland"),
               fill(-5, -1, -2, -4, -1, -1, "minecraft:grass_block")
            );
            String[] spots = new String[]{"-4.5 0 2.5", "-1.5 0.5 2.5", "1.5 0.0625 2.5", "4.5 0 2.5", "-4.5 0 -1.5", "1.5 0 -1.5"};

            for (int i = 0; i < spots.length; i++) {
               String[] p = spots[i].split(" ");
               s.cmd(summon("minecraft:pig", "p" + i, Double.parseDouble(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2]), 0.0F));
            }

            s.wait(10);

            for (int k = 0; k < 4; k++) {
               for (int i = 0; i < spots.length; i++) {
                  s.cmd(dmg("p" + i, 2.5F, "minecraft:player_attack"));
               }

               s.wait(12);
            }

            s.wait(140).cmd("kill @e[type=pig]").wait(20).cmd(cam(0.0, 4.5, -4.5, 0.0F, 50.0F)).wait(10).shot("pools");
            break;
         case "categories":
            s.cmd(
                  summon("minecraft:cow", "cowfire", -3.0, 0.0, 3.0, 180.0F),
                  summon("minecraft:cow", "cowfist", 0.0, 0.0, 3.0, 180.0F),
                  summon("minecraft:zombie", "zbolt", 3.0, 0.0, 3.0, 180.0F),
                  cam(0.0, 0.6, -2.5, 0.0F, 8.0F)
               )
               .wait(20)
               .cmd(dmgNoSrc("cowfire", 3.0F, "minecraft:on_fire"), dmg("zbolt", 3.0F, "minecraft:lightning_bolt"))
               .wait(6)
               .cmd(
                  dmgNoSrc("cowfire", 3.0F, "minecraft:in_fire"),
                  dmgNoSrc("zbolt", 3.0F, "minecraft:in_wall"),
                  "item replace entity @p weapon.mainhand with minecraft:air",
                  dmg("cowfist", 4.0F, "minecraft:player_attack"),
                  "item replace entity @p weapon.mainhand with minecraft:iron_sword"
               )
               .wait(30)
               .dump()
               .shot("types")
               .cmd(cam(-3.0, 0.3, 1.3, 0.0F, 10.0F))
               .wait(5)
               .shot("cowfire_close")
               .cmd(cam(0.0, 0.3, 1.3, 0.0F, 10.0F))
               .wait(5)
               .shot("cowfist_close")
               .cmd(cam(3.0, 0.6, 1.4, 0.0F, 0.0F))
               .wait(5)
               .shot("zombie_close");
            break;
         case "mesh":
            s.cmd(summon("minecraft:cow", "c", -1.5, 0.0, 0.5, 180.0F), summon("minecraft:pig", "g", 2.0, 0.0, 0.5, 180.0F)).wait(10);
            double[][] sides = new double[][]{{0.0, -2.2}, {2.2, 0.0}, {0.0, 2.2}, {-2.2, 0.0}};
            String[][] mobs = new String[][]{{"c", "-1.5"}, {"g", "2.0"}};

            for (String[] m : mobs) {
               double mx = Double.parseDouble(m[1]);

               for (double[] sd : sides) {
                  float yaw = (float)Math.toDegrees(Math.atan2(sd[0], -sd[1]));
                  s.cmd(cam(mx + sd[0], 0.0, 0.5 + sd[1], yaw, 10.0F)).wait(3).cmd(dmg(m[0], 2.0F, "minecraft:player_attack")).wait(14);
               }
            }

            s.wait(20)
               .dump()
               .cmd(cam(-4.0, 1.6, -2.5, -45.0F, 25.0F))
               .wait(6)
               .shot("diag_nw")
               .cmd(cam(4.5, 1.6, -2.5, 45.0F, 25.0F))
               .wait(6)
               .shot("diag_ne")
               .cmd(cam(4.5, 1.6, 3.5, 135.0F, 25.0F))
               .wait(6)
               .shot("diag_se")
               .cmd(cam(-4.0, 1.6, 3.5, -135.0F, 25.0F))
               .wait(6)
               .shot("diag_sw")
               .cmd(cam(-1.5, 0.4, -1.3, 0.0F, 10.0F))
               .wait(6)
               .shot("cow_front");
            break;
         case "physics":
            s.cmd(
                  fill(-6, 3, 3, 6, 3, 6, "minecraft:stone"),
                  fill(2, 0, -1, 3, 1, 0, "minecraft:stone"),
                  summon("minecraft:zombie", "z", -1.5, 0.0, 5.2, 180.0F),
                  summon("minecraft:pig", "p", 2.5, 2.0, -0.5, 90.0F)
               )
               .wait(10)
               .cmd(cam(-1.5, 0.0, 3.4, 0.0F, 0.0F))
               .wait(3)
               .cmd(dmg("z", 5.0F, "minecraft:player_attack"))
               .wait(2)
               .cmd(cam(-4.5, 0.5, 1.5, -45.0F, 5.0F))
               .wait(1)
               .shot("inflight")
               .dump()
               .cmd(cam(-1.5, 0.0, 3.4, 0.0F, 0.0F))
               .wait(10)
               .cmd(dmg("z", 5.0F, "minecraft:player_attack"))
               .wait(12)
               .cmd(dmg("z", 5.0F, "minecraft:player_attack"))
               .wait(8);

            for (int k = 0; k < 3; k++) {
               s.cmd(cam(2.5, 2.0, -2.5, 0.0F, 20.0F)).wait(2).cmd(dmg("p", 2.5F, "minecraft:player_attack")).wait(12);
            }

            s.cmd(cam(-4.5, 0.5, 1.5, -45.0F, 5.0F))
               .wait(40)
               .dump()
               .shot("t3s")
               .wait(200)
               .shot("t13s")
               .cmd(cam(-1.5, 0.2, 3.2, 0.0F, 15.0F))
               .wait(4)
               .shot("wall_close")
               .cmd(cam(-1.5, 0.2, 4.5, 0.0F, -60.0F))
               .wait(4)
               .shot("ceiling_close")
               .cmd(cam(0.5, 1.2, -3.5, -45.0F, 25.0F))
               .wait(4)
               .shot("plinth_edge");
            break;
         case "flow":
            s.cmd(
                  fill(-6, 2, 3, 6, 2, 6, "minecraft:smooth_stone"),
                  fill(2, 0, -1, 3, 1, 0, "minecraft:stone"),
                  summon("minecraft:zombie", "z", -1.5, 0.0, 6.35, 180.0F),
                  summon("minecraft:pig", "p", 2.5, 2.0, -0.5, 90.0F)
               )
               .wait(10);

            for (int k = 0; k < 3; k++) {
               s.cmd(cam(-1.5, 0.0, 4.6, 0.0F, -22.0F)).wait(2).cmd(dmg("z", 5.0F, "minecraft:player_attack")).wait(12);
            }

            s.cmd(dmg("z", 20.0F, "minecraft:player_attack")).wait(4);

            for (int k = 0; k < 4; k++) {
               s.cmd(cam(2.5, 2.0, -2.5, 0.0F, 20.0F)).wait(2).cmd(dmg("p", 2.2F, "minecraft:player_attack")).wait(10);
            }

            s.cmd(cam(-1.5, 0.1, 3.6, 0.0F, 8.0F))
               .wait(30)
               .dump()
               .shot("wall_t2")
               .wait(160)
               .shot("wall_t10")
               .cmd(cam(-1.5, 0.1, 5.2, 0.0F, -55.0F))
               .wait(4)
               .shot("ceiling")
               .cmd(cam(0.8, 1.4, -3.2, -35.0F, 30.0F))
               .wait(4)
               .shot("plinth")
               .cmd(cam(5.2, 0.3, -0.5, 90.0F, 15.0F))
               .wait(4)
               .shot("plinth_side");
            break;
         case "shield":
            s.cmd(
                  "gamemode survival @p",
                  "effect give @p minecraft:resistance 99999 4 true",
                  "item replace entity @p weapon.offhand with minecraft:shield",
                  summon("minecraft:zombie", "atk", 0.0, 0.0, 2.0, 180.0F),
                  cam(0.0, 0.0, -0.5, 0.0F, 0.0F)
               )
               .wait(10)
               .run(mc -> {
                  mc.options.keyUse.setDown(true);
                  mc.gameMode.useItem(mc.player, InteractionHand.OFF_HAND);
               })
               .wait(12)
               .run(mc -> {
                  IntegratedServer srv = mc.getSingleplayerServer();
                  srv.execute(() -> {
                     ServerPlayer sp = srv.getPlayerList().getPlayer(mc.player.getUUID());
                     LOG.info("[BBO-AUTOTEST] server player blocking={} using={}", sp.isBlocking(), sp.getUseItem());
                  });
               })
               .cmd("damage @p 4 minecraft:mob_attack by @e[tag=atk,limit=1]")
               .wait(5)
               .dump()
               .run(mc -> LOG.info("[BBO-AUTOTEST] wounds on self after shield block: {}", WoundStore.getWounds(mc.player.getUUID()).size()))
               .run(mc -> mc.options.keyUse.setDown(false))
               .wait(5)
               .cmd("damage @p 4 minecraft:mob_attack by @e[tag=atk,limit=1]")
               .wait(5)
               .run(mc -> LOG.info("[BBO-AUTOTEST] wounds on self after unblocked hit: {}", WoundStore.getWounds(mc.player.getUUID()).size()))
               .cmd("gamemode creative @p");
            break;
         default:
            s.log("unknown scenario " + name);
      }

      return s.wait(10).list;
   }

   private record Step(int atTick, Consumer<Minecraft> action) {
   }

   private static final class T {
      final List<AutoTest.Step> list = new ArrayList<>();
      int t = 0;

      AutoTest.T wait(int ticks) {
         this.t += ticks;
         return this;
      }

      AutoTest.T run(Consumer<Minecraft> a) {
         this.list.add(new AutoTest.Step(this.t, a));
         return this;
      }

      AutoTest.T cmd(String... commands) {
         return this.run(mc -> {
            IntegratedServer srv = mc.getSingleplayerServer();
            srv.execute(() -> {
               ServerPlayer sp = srv.getPlayerList().getPlayer(mc.player.getUUID());
               CommandSourceStack src = (sp != null ? sp.createCommandSourceStack() : srv.createCommandSourceStack()).withPermission(4).withSuppressedOutput();

               for (String c : commands) {
                  srv.getCommands().performPrefixedCommand(src, c);
               }
            });
         });
      }

      AutoTest.T shot(String name) {
         return this.run(mc -> {
            String file = "bbo_" + AutoTest.SCENARIO + "_" + name + ".png";
            Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), c -> {});
            AutoTest.LOG.info("[BBO-AUTOTEST] screenshot {}", file);
         });
      }

      AutoTest.T hud(boolean show) {
         return this.run(mc -> mc.options.hideGui = !show);
      }

      AutoTest.T log(String msg) {
         return this.run(mc -> AutoTest.LOG.info("[BBO-AUTOTEST] {}", msg));
      }

      AutoTest.T dump() {
         return this.run(
            mc -> {
               AutoTest.LOG
                  .info(
                     "[BBO-AUTOTEST] flight: launched={} impacts={} airborne={} | faces={} pendants={} released={}",
                     new Object[]{
                        BloodFlight.statLaunched,
                        BloodFlight.statImpacts,
                        BloodFlight.count(),
                        BloodSurfaces.faceCount(),
                        BloodPendants.count(),
                        BloodPendants.statReleased
                     }
                  );

               for (Entity e : mc.level.entitiesForRendering()) {
                  List<WoundStore.ClientWound> ws = WoundStore.getWounds(e.getUUID());
                  if (!ws.isEmpty()) {
                     StringBuilder sb = new StringBuilder();

                     for (WoundStore.ClientWound w : ws) {
                        sb.append(w.data.category())
                           .append('/')
                           .append(w.data.limb())
                           .append("/f")
                           .append(w.data.faceIndex())
                           .append(String.format("/%.2f u%.2f v%.2f", w.data.severity(), w.data.normU(), w.data.normV()))
                           .append(' ');
                     }

                     AutoTest.LOG.info("[BBO-AUTOTEST] wounds {} : {}", e.getType().getDescriptionId(), sb);
                  }
               }
            }
         );
      }
   }
}

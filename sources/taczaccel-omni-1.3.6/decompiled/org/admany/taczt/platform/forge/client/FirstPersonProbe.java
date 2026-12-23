package org.admany.taczt.platform.forge.client;

import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ShootResult;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.client.input.AimKey;
import com.tacz.guns.client.input.ShootKey;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.IntegerValue;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.InputEvent.Key;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.fml.ModList;
import org.admany.taczt.platform.forge.TacztForge;
import org.admany.taczt.platform.forge.client.gpu.GpuGunRenderer;
import org.admany.taczt.platform.forge.client.gpu.GpuParityProbe;
import org.admany.taczt.platform.forge.client.gpu.IrisDepthSync;
import org.admany.taczt.platform.forge.client.gpu.IrisDirectSource;
import org.admany.taczt.platform.forge.client.gpu.IrisGpuBridge;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL43;
import org.lwjgl.opengl.GLDebugMessageCallback;

final class FirstPersonProbe {
   private static final List<FirstPersonProbe.Run> RUNS = new ArrayList<>();
   private static final String STAMP = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
   private static boolean setup;
   private static boolean capturing;
   private static boolean complete;
   private static volatile boolean ready;
   private static int run = -1;
   private static int tick;
   private static int actions;
   private static long warmUntil;
   private static long timeout;
   private static long cpuStart;
   private static String before;
   private static long capturesBefore;
   private static long fallbacksBefore;
   private static long modelsBefore;
   private static long directBefore;
   private static int shots;
   private static int reloadTicks;
   private static int aimTicks;
   private static int underbarrelChanges;
   private static boolean underbarrel;
   private static String expectedGun;
   private static boolean parityChecked;
   private static CompletableFuture<Void> resourceReload;
   private static int completedReloads;
   private static final int WIDTH = Integer.getInteger("taczt.benchmark.width", 1920);
   private static final int HEIGHT = Integer.getInteger("taczt.benchmark.height", 1080);
   private static GLDebugMessageCallback debugCallback;

   static void render(Phase phase) {
      Minecraft mc = Minecraft.m_91087_();
      if (!complete && mc.f_91074_ != null && mc.f_91073_ != null && mc.m_91092_() != null) {
         if (!setup) {
            setup = true;
            if (Boolean.getBoolean("taczt.benchmark.glStacks") && GL.getCapabilities().OpenGL43) {
               long pointer = GL43.glGetPointer(33348);
               GLDebugMessageCallback previous = GLDebugMessageCallback.createSafe(pointer);
               debugCallback = GLDebugMessageCallback.create((source, type, id, severity, length, message, user) -> {
                  if (type == 33356) {
                     new IllegalStateException("Probe GL error: " + GLDebugMessageCallback.getMessage(length, message)).printStackTrace();
                  }

                  if (previous != null) {
                     previous.invoke(source, type, id, severity, length, message, user);
                  }
               });
               GL11.glEnable(33346);
               GL43.glDebugMessageCallback(debugCallback, 0L);
            }

            int repeats = Math.max(1, Math.min(10, Integer.getInteger("taczt.benchmark.repeats", 5)));
            GpuGunRenderer.Mode[] modes = Arrays.stream(System.getProperty("taczt.benchmark.backends", "OFF,GPU,DIRECT").split(","))
               .map(String::trim)
               .map(GpuGunRenderer.Mode::valueOf)
               .toArray(GpuGunRenderer.Mode[]::new);

            for (String gun : System.getProperty("taczt.benchmark.guns", "tacz:m4a1").split(",")) {
               for (String scenario : System.getProperty("taczt.benchmark.scenarios", "IDLE,WALK,ADS,RELOAD,ARCANA,FIRE").split(",")) {
                  for (int repeat = 0; repeat < repeats; repeat++) {
                     for (int m = 0; m < modes.length; m++) {
                        GpuGunRenderer.Mode backend = modes[repeat % 2 == 0 ? m : modes.length - 1 - m];
                        if (Boolean.getBoolean("taczt.benchmark.compareScope")) {
                           RUNS.add(new FirstPersonProbe.Run(gun.trim(), FirstPersonProbe.Scenario.valueOf(scenario.trim()), backend, repeat, repeat % 2 != 0));
                           RUNS.add(new FirstPersonProbe.Run(gun.trim(), FirstPersonProbe.Scenario.valueOf(scenario.trim()), backend, repeat, repeat % 2 == 0));
                        } else {
                           RUNS.add(
                              new FirstPersonProbe.Run(
                                 gun.trim(),
                                 FirstPersonProbe.Scenario.valueOf(scenario.trim()),
                                 backend,
                                 repeat,
                                 Boolean.parseBoolean(System.getProperty("taczt.render.scopeGpu", "true"))
                              )
                           );
                        }
                     }
                  }
               }
            }

            mc.f_91066_.f_92062_ = false;
            mc.f_91066_.m_231837_().m_231514_(70);
            mc.f_91066_.m_231817_().m_231514_(false);
            mc.f_91066_.m_232035_().m_231514_(260);
            mc.f_91066_.m_231984_().m_231514_(6);
            mc.f_91066_.m_232001_().m_231514_(5);
            mc.f_91066_.m_232050_().m_231514_(CloudStatus.OFF);
            Window window = mc.m_91268_();
            Monitor monitor = window.m_85450_();
            VideoMode selectedMode = null;
            if (monitor != null) {
               for (int i = 0; i < monitor.m_84953_(); i++) {
                  VideoMode candidate = monitor.m_84944_(i);
                  if (candidate.m_85332_() == WIDTH
                     && candidate.m_85335_() == HEIGHT
                     && (selectedMode == null || Math.abs(candidate.m_85341_() - 60) < Math.abs(selectedMode.m_85341_() - 60))) {
                     selectedMode = candidate;
                  }
               }
            }

            if (selectedMode == null) {
               throw new IllegalStateException("No exact fullscreen mode for " + WIDTH + "x" + HEIGHT);
            }

            window.m_85405_(Optional.of(selectedMode));
            if (!window.m_85440_()) {
               window.m_85438_();
            }

            window.m_85437_();
            next();
         } else {
            if (phase != Phase.START) {
               if (capturing) {
                  TacztClientBenchmark.endFrame();
                  TacztClientBenchmark.Summary result = TacztClientBenchmark.consumeCompletedSummary();
                  if (result != null) {
                     export(result);
                     capturing = false;
                     next();
                  }
               }
            } else {
               if (!capturing) {
                  if (resourceReload != null) {
                     if (!resourceReload.isDone()) {
                        return;
                     }

                     resourceReload.join();
                     resourceReload = null;
                     completedReloads++;
                     warmUntil = 0L;
                     timeout = System.nanoTime() + 60000000000L;
                     TacztForge.logBenchmark("FIRSTPERSON_RESOURCE_RELOAD_COMPLETE count=" + completedReloads + " resources=" + GpuGunRenderer.resources());
                  }

                  if (System.nanoTime() > timeout) {
                     throw new IllegalStateException("Probe loadout did not arrive: " + expectedGun);
                  }

                  ItemStack held = mc.f_91074_.m_21205_();
                  if (!ready || !held.m_41784_().m_128461_("GunId").equals(expectedGun)) {
                     return;
                  }

                  if (RUNS.get(run).scenario == FirstPersonProbe.Scenario.GUI && mc.f_91080_ == null) {
                     mc.m_91152_(new InventoryScreen(mc.f_91074_));
                  }

                  if (warmUntil == 0L) {
                     warmUntil = System.nanoTime() + 8000000000L;
                  }

                  if (System.nanoTime() < warmUntil) {
                     return;
                  }

                  if (GpuGunRenderer.mode() == GpuGunRenderer.Mode.AUTO && GpuGunRenderer.autoCalibrationPending()) {
                     return;
                  }

                  if (!parityChecked) {
                     parityChecked = true;
                     IrisGpuBridge iris = IrisGpuBridge.activeBridge();
                     boolean irisLoaded = ModList.get().isLoaded("oculus") || ModList.get().isLoaded("iris");
                     if (Boolean.parseBoolean(System.getProperty("taczt.optimizations.enabled", "true")) && iris == null && !irisLoaded) {
                        GpuParityProbe.verifyDirect();
                     } else if (Boolean.parseBoolean(System.getProperty("taczt.optimizations.enabled", "true"))
                        && iris != null
                        && !GpuGunRenderer.nativeShaderRendering()) {
                        GpuParityProbe.verify();
                     } else if (irisLoaded && iris == null) {
                        TacztForge.logBenchmark("DIRECT_PARITY_SKIPPED irisLayoutUnsupported; renderer will use the compatibility path");
                     }

                     warmUntil = System.nanoTime() + 8000000000L;
                     return;
                  }

                  if (mc.m_91268_().m_85441_() != WIDTH || mc.m_91268_().m_85442_() != HEIGHT) {
                     complete = true;
                     TacztForge.logBenchmark("FIRSTPERSON_INVALID framebuffer=" + mc.m_91268_().m_85441_() + "x" + mc.m_91268_().m_85442_());
                     if (Boolean.getBoolean("taczt.benchmark.exit")) {
                        mc.execute(mc::m_91395_);
                     }

                     return;
                  }

                  actions = 0;
                  tick = 0;
                  underbarrelChanges = 0;
                  aimTicks = 0;
                  reloadTicks = 0;
                  shots = 0;
                  underbarrel = held.m_41784_().m_128469_("Extras").m_128471_("UsingUnderBarrel");
                  mc.f_91074_.m_6034_(0.5, 121.0, 0.5);
                  mc.f_91074_.m_20256_(Vec3.f_82478_);
                  mc.f_91074_.m_146922_(180.0F);
                  mc.f_91074_.m_146926_(0.0F);
                  before = GpuGunRenderer.diagnostics();
                  capturesBefore = GpuGunRenderer.captures;
                  fallbacksBefore = GpuGunRenderer.fallbacks;
                  modelsBefore = GpuGunRenderer.modelCalls;
                  directBefore = GpuGunRenderer.directDraws();
                  ThreadMXBean threads = ManagementFactory.getThreadMXBean();
                  if (threads.isCurrentThreadCpuTimeSupported()) {
                     threads.setThreadCpuTimeEnabled(true);
                     cpuStart = threads.getCurrentThreadCpuTime();
                  }

                  TacztClientBenchmark.start();
                  capturing = true;
                  TacztForge.logBenchmark("FIRSTPERSON_START " + RUNS.get(run) + " actualGun=" + expectedGun);
               }

               TacztClientBenchmark.beginFrame();
            }
         }
      }
   }

   private static void next() {
      Minecraft mc = Minecraft.m_91087_();
      if (mc.f_91080_ != null) {
         mc.m_91152_(null);
      }

      AimKey.AIM_KEY.m_7249_(false);
      ShootKey.SHOOT_KEY.m_7249_(false);
      mc.f_91066_.f_92085_.m_7249_(false);
      if (++run >= RUNS.size()) {
         complete = true;
         GpuGunRenderer.use(GpuGunRenderer.Mode.AUTO);
         TacztForge.logBenchmark("FIRSTPERSON_COMPLETE runs=" + run);
         if (Boolean.getBoolean("taczt.benchmark.exit")) {
            mc.execute(mc::m_91395_);
         }
      } else {
         FirstPersonProbe.Run next = RUNS.get(run);
         expectedGun = next.scenario == FirstPersonProbe.Scenario.ARCANA ? "tacztprobe:ak47" : next.gun;
         if (TimelessAPI.getClientGunIndex(new ResourceLocation(expectedGun)).isEmpty()) {
            throw new IllegalStateException("Missing benchmark gun " + expectedGun);
         }

         GpuGunRenderer.use(next.backend);
         GpuGunRenderer.scopeGeometry(next.scopeGeometry);
         mc.f_91066_.m_231830_().m_231514_(next.scenario == FirstPersonProbe.Scenario.WALK);
         warmUntil = 0L;
         timeout = System.nanoTime() + 60000000000L;
         ready = false;
         actions = 0;
         tick = 0;
         int reloadEvery = Math.max(0, Integer.getInteger("taczt.benchmark.resourceReloadEvery", 0));
         if (run > 0 && reloadEvery > 0 && run % reloadEvery == 0) {
            TacztForge.logBenchmark("FIRSTPERSON_RESOURCE_RELOAD_BEGIN resources=" + GpuGunRenderer.resources());
            resourceReload = mc.m_91391_();
         }

         IntegratedServer server = mc.m_91092_();
         UUID uuid = mc.f_91074_.m_20148_();
         String id = expectedGun;
         server.execute(
            () -> {
               ServerLevel world = server.m_129783_();
               ((BooleanValue)world.m_46469_().m_46170_(GameRules.f_46140_)).m_46246_(false, server);
               ((BooleanValue)world.m_46469_().m_46170_(GameRules.f_46150_)).m_46246_(false, server);
               ((BooleanValue)world.m_46469_().m_46170_(GameRules.f_46134_)).m_46246_(false, server);
               ((IntegerValue)world.m_46469_().m_46170_(GameRules.f_46143_)).m_151489_(0, server);
               world.m_8615_(6000L);
               world.m_8606_(1000000, 0, false, false);
               server.m_129827_(Difficulty.PEACEFUL, true);
               ArrayList<Entity> staleEntities = new ArrayList<>();

               for (Entity entity : world.m_8583_()) {
                  if (!(entity instanceof Player)) {
                     staleEntities.add(entity);
                  }
               }

               staleEntities.forEach(Entity::m_146870_);
               if (run == 0) {
                  for (int x = -24; x <= 24; x++) {
                     for (int z = -24; z <= 24; z++) {
                        world.m_7731_(new BlockPos(x, 120, z), Blocks.f_50069_.m_49966_(), 2);

                        for (int y = 121; y <= 125; y++) {
                           world.m_7731_(new BlockPos(x, y, z), Blocks.f_50016_.m_49966_(), 2);
                        }
                     }
                  }
               }

               ServerPlayer player = server.m_6846_().m_11259_(uuid);
               if (player == null) {
                  throw new IllegalStateException("Probe player missing");
               }

               player.m_143403_(GameType.CREATIVE);
               player.m_150109_().m_6211_();
               GunItemBuilder builder = GunItemBuilder.create()
                  .setId(new ResourceLocation(id))
                  .setAmmoCount(next.scenario == FirstPersonProbe.Scenario.RELOAD ? 0 : 30)
                  .setAmmoInBarrel(next.scenario != FirstPersonProbe.Scenario.RELOAD)
                  .setFireMode(FireMode.SEMI);
               if (next.scenario == FirstPersonProbe.Scenario.ADS) {
                  builder.putAttachment(AttachmentType.SCOPE, new ResourceLocation("tacz:scope_acog_ta31"));
               }

               ItemStack gun = builder.build();
               if (gun.m_41619_()) {
                  throw new IllegalStateException("Cannot build " + id);
               }

               player.m_150109_().m_6836_(0, gun);
               player.m_150109_().f_35977_ = 0;
               player.f_8906_.m_9774_(0.5, 121.0, 0.5, 180.0F, 0.0F);
               player.f_36095_.m_38946_();
               ready = true;
            }
         );
      }
   }

   static void tick() {
      Minecraft mc = Minecraft.m_91087_();
      if (!complete && run >= 0 && ready && mc.f_91074_ != null && mc.f_91074_.m_21205_().m_41784_().m_128461_("GunId").equals(expectedGun)) {
         FirstPersonProbe.Scenario scenario = RUNS.get(run).scenario;
         IClientPlayerGunOperator operator = IClientPlayerGunOperator.fromLocalPlayer(mc.f_91074_);
         tick++;
         AimKey.AIM_KEY.m_7249_(scenario == FirstPersonProbe.Scenario.ADS);
         operator.aim(scenario == FirstPersonProbe.Scenario.ADS);
         if (scenario == FirstPersonProbe.Scenario.WALK) {
            mc.f_91066_.f_92085_.m_7249_(true);
            mc.f_91074_.m_146922_(180.0F + (float)Math.sin(tick * 0.035) * 150.0F);
            mc.f_91074_.m_146926_((float)Math.sin(tick * 0.027) * 12.0F);
         }

         if (capturing) {
            if (scenario == FirstPersonProbe.Scenario.FIRE && tick % 8 == 0) {
               if (operator.shoot() == ShootResult.SUCCESS) {
                  shots++;
               }

               operator.bolt();
               actions++;
            }

            if (scenario == FirstPersonProbe.Scenario.RELOAD && tick % 100 == 1) {
               operator.reload();
               actions++;
            }

            if (scenario == FirstPersonProbe.Scenario.ARCANA && tick % 60 == 1) {
               switchUnderbarrel();
               actions++;
            }

            if (operator.getClientAimingProgress(1.0F) > 0.9F) {
               aimTicks++;
            }

            if (IGunOperator.fromLivingEntity(mc.f_91074_).getSynReloadState().getStateType().isReloading()) {
               reloadTicks++;
            }

            boolean active = mc.f_91074_.m_21205_().m_41784_().m_128469_("Extras").m_128471_("UsingUnderBarrel");
            if (active != underbarrel) {
               underbarrelChanges++;
               underbarrel = active;
            }
         }
      }
   }

   private static void switchUnderbarrel() {
      for (KeyMapping key : Minecraft.m_91087_().f_91066_.f_92059_) {
         if (key.m_90860_().equals("key.taczexpands.switch_under_barrel.desc")) {
            int code = key.getKey().m_84873_();
            MinecraftForge.EVENT_BUS.post(new Key(code, 0, 1, 0));
            MinecraftForge.EVENT_BUS.post(new Key(code, 0, 0, 0));
            return;
         }
      }

      throw new IllegalStateException("Arcana underbarrel key was not registered");
   }

   private static void export(TacztClientBenchmark.Summary result) {
      Minecraft mc = Minecraft.m_91087_();
      LinkedHashMap<String, Object> data = new LinkedHashMap<>();
      data.put("run", RUNS.get(run));
      data.put("actualGun", expectedGun);
      data.put("renderTick", result);
      data.put("firstPersonCpu", GunRenderProfiler.snapshotFirstPersonAndReset());
      data.put("animationCpu", GunRenderProfiler.snapshotAnimationAndReset());
      data.put("rootTransformCpu", GunRenderProfiler.snapshotTransformAndReset());
      data.put("geometryCpu", GunRenderProfiler.snapshotModelGeometryAndReset());
      data.put("delegatesCpu", GunRenderProfiler.snapshotModelDelegatesAndReset());
      data.put("attachmentCpu", GunRenderProfiler.snapshotAttachmentModelAndReset());
      data.put("clientWorkCpu", ClientWorkProfiler.snapshotAndReset());
      data.put("wholeFrame", WholeFrameMetrics.report());
      data.put("actionsRequested", actions);
      data.put("frameMetrics", WholeFrameMetrics.snapshot());
      data.put("frameGpu", WholeFrameGpuTimers.snapshot());
      data.put("renderPasses", RenderPassProfiler.snapshot());
      data.put("vsync", mc.f_91066_.m_231817_().m_231551_());
      data.put("framerateLimit", mc.f_91066_.m_232035_().m_231551_());
      data.put("fullscreen", mc.m_91268_().m_85440_());
      data.put("refreshRate", mc.m_91268_().m_85377_());
      data.put("runtimeActivity", WholeFrameMetrics.runtimeActivity());
      data.put("gpuResources", GpuGunRenderer.resources());
      data.put("completedResourceReloads", completedReloads);
      data.put("animationCursor", Boolean.parseBoolean(System.getProperty("taczt.animation.cursor", "true")));
      data.put("shaderLoader", ModList.get().isLoaded("oculus") || ModList.get().isLoaded("iris"));
      if (ModList.get().isLoaded("oculus")) {
         try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            data.put("shaderPackActive", api.getMethod("isShaderPackInUse").invoke(api.getMethod("getInstance").invoke(null)));
            data.put("irisDepthSynchronizations", IrisDepthSync.synchronizations);
         } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot verify active shader pack", failure);
         }
      }

      data.put("cpuProfiling", Boolean.getBoolean("taczt.profile.render"));
      data.put("gpuCaptures", GpuGunRenderer.captures - capturesBefore);
      data.put("fallbacks", GpuGunRenderer.fallbacks - fallbacksBefore);
      data.put("modelCalls", GpuGunRenderer.modelCalls - modelsBefore);
      data.put("directDraws", GpuGunRenderer.directDraws() - directBefore);
      data.put("successfulShots", shots);
      data.put("reloadTicks", reloadTicks);
      data.put("aimTicks", aimTicks);
      data.put("underbarrelChanges", underbarrelChanges);
      boolean visible = !mc.f_91066_.f_92062_ && mc.f_91066_.m_92176_().m_90612_();

      boolean actionSeen = switch (RUNS.get(run).scenario) {
         case FIRE -> shots > 0;
         case RELOAD -> reloadTicks > 0;
         case ADS -> aimTicks > 0;
         case ARCANA -> underbarrelChanges > 0;
         default -> true;
      };
      GpuGunRenderer.Mode selected = RUNS.get(run).backend;
      boolean backendSeen = selected == GpuGunRenderer.Mode.OFF || selected == GpuGunRenderer.Mode.AUTO || GpuGunRenderer.captures > capturesBefore;
      if (selected == GpuGunRenderer.Mode.DIRECT) {
         backendSeen = GpuGunRenderer.directDraws() > directBefore;
      }

      boolean valid = visible && actionSeen && GpuGunRenderer.modelCalls > modelsBefore && backendSeen;
      data.put("valid", valid);
      if (!valid) {
         TacztForge.logBenchmark("FIRSTPERSON_INVALID no held-gun rendering observed for " + RUNS.get(run));
      }

      data.put("before", before);
      data.put("after", GpuGunRenderer.diagnostics());
      data.put("gpu", GL11.glGetString(7937));
      data.put("driver", GL11.glGetString(7938));
      data.put("width", mc.m_91268_().m_85441_());
      data.put("height", mc.m_91268_().m_85442_());
      int otherEntities = 0;

      for (Entity entity : mc.f_91073_.m_104735_()) {
         if (entity != mc.f_91074_) {
            otherEntities++;
         }
      }

      data.put("otherRenderedEntities", otherEntities);
      data.put("gpuProfiling", Boolean.getBoolean("taczt.profile.gpu"));
      data.put("cachedBones", System.getProperty("taczt.render.cachedBones", "true"));
      data.put("irisDirect", IrisDirectSource.enabled());
      data.put("scopeGpu", RUNS.get(run).scopeGeometry);
      data.put("optimizationsEnabled", Boolean.parseBoolean(System.getProperty("taczt.optimizations.enabled", "true")));
      data.put(
         "baselineKind", Boolean.parseBoolean(System.getProperty("taczt.optimizations.enabled", "true")) ? "TACZ_ACCEL" : "STOCK_TACZ_MEASUREMENT_HOOKS_ONLY"
      );
      data.put("shaderGuiGpu", Boolean.getBoolean("taczt.render.shaderGuiGpu"));
      data.put("shaderSmallScopeGpu", Boolean.parseBoolean(System.getProperty("taczt.render.shaderSmallScopeGpu", "true")));
      data.put("irisVanillaDirect", Boolean.parseBoolean(System.getProperty("taczt.render.irisVanillaDirect", "true")));

      try {
         Path folder = mc.f_91069_.toPath().resolve("logs/taczt-firstperson/" + STAMP);
         Files.createDirectories(folder);
         Files.writeString(folder.resolve(String.format(Locale.ROOT, "%03d.json", run)), new GsonBuilder().setPrettyPrinting().create().toJson(data));
         if (Boolean.getBoolean("taczt.benchmark.screenshots")) {
            Screenshot.m_92295_(mc.f_91069_, String.format(Locale.ROOT, "firstperson-%s-%03d.png", STAMP, run), mc.m_91385_(), ignored -> {});
         }
      } catch (IOException failure) {
         throw new IllegalStateException("Cannot export first-person capture", failure);
      }

      TacztForge.logBenchmark("FIRSTPERSON_RESULT " + RUNS.get(run) + " " + WholeFrameMetrics.report() + " " + result.format());
   }

   private record Run(String gun, FirstPersonProbe.Scenario scenario, GpuGunRenderer.Mode backend, int repeat, boolean scopeGeometry) {
   }

   private enum Scenario {
      IDLE,
      WALK,
      ADS,
      RELOAD,
      ARCANA,
      FIRE,
      GUI;
   }
}

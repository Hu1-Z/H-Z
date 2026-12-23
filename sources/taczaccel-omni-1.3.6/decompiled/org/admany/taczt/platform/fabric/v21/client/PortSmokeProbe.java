package org.admany.taczt.platform.fabric.v21.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.api.item.nbt.GunItemDataAccessor;
import com.tacz.guns.client.animation.screen.RefitTransform;
import com.tacz.guns.client.gui.GunRefitScreen;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_1132;
import net.minecraft.class_1533;
import net.minecraft.class_1799;
import net.minecraft.class_1934;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_318;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_442;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_8032;
import net.minecraft.class_4587.class_4665;
import net.minecraft.class_7225.class_7874;
import org.admany.taczt.platform.fabric.v21.TacztForge;
import org.admany.taczt.platform.fabric.v21.client.gpu.GpuGunRenderer;
import org.admany.taczt.platform.fabric.v21.client.gpu.IrisGpuBridge;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

public final class PortSmokeProbe {
   private static final boolean ENABLED = Boolean.getBoolean("taczt.smoke");
   private static final boolean PERFORMANCE = Boolean.getBoolean("taczt.smoke.perf");
   private static final boolean VISUALS = Boolean.getBoolean("taczt.smoke.visuals");
   private static final class_2960 SMOKE_GUN = class_2960.method_60654(System.getProperty("taczt.smoke.gun", "tacz:m4a1"));
   private static final long WARMUP_NANOS = Math.max(0, Integer.getInteger("taczt.smoke.warmSeconds", 15)) * 1000000000L;
   private static int frames;
   private static long started;
   private static long modelCallsBefore;
   private static long capturesBefore;
   private static long directDrawsBefore;
   private static long fallbacksBefore;
   private static String lastScreen;
   private static boolean opened;
   private static boolean stopping;
   private static boolean captureStarted;
   private static boolean performanceReported;
   private static volatile long visualDeadline;
   private static volatile int visualPhase;

   private PortSmokeProbe() {
   }

   public static void frame() {
      if (ENABLED && !stopping) {
         class_310 mc = class_310.method_1551();
         String screen = mc.field_1755 == null ? "none" : mc.field_1755.getClass().getName();
         if (!screen.equals(lastScreen)) {
            lastScreen = screen;
            TacztForge.logBenchmark("PORT_SMOKE_SCREEN " + screen);
         }

         if (mc.field_1755 instanceof class_8032 onboarding) {
            onboarding.method_25419();
         }

         if (!opened && mc.field_1755 instanceof class_442 && mc.method_18506() == null) {
            opened = true;
            mc.method_41735().method_57784("TaCZ Omni Smoke", () -> {
               throw new IllegalStateException("Smoke world failed to load");
            });
         }

         if (mc.field_1687 != null && mc.field_1724 != null) {
            if (frames++ == 0) {
               TacztForge.logBenchmark(
                  "PORT_SMOKE_BACKEND mode="
                     + GpuGunRenderer.mode()
                     + " reloading="
                     + RenderReloadLifecycle.isReloading()
                     + " gl40="
                     + GL.getCapabilities().OpenGL40
                     + " gl="
                     + GL11.glGetString(7938)
               );
               if (Boolean.getBoolean("taczt.smoke.mesh")) {
                  try {
                     meshParity();
                  } catch (ReflectiveOperationException failure) {
                     throw new IllegalStateException("Mesh smoke failed", failure);
                  }
               }

               class_1799 smokeStack = buildSmokeGun(mc.field_1687.method_30349());
               if (smokeStack.method_7960()
                  || !(smokeStack.method_7909() instanceof GunItemDataAccessor accessor)
                  || !SMOKE_GUN.equals(accessor.getGunId(smokeStack))) {
                  throw new IllegalStateException("Smoke gun did not build: requested=" + SMOKE_GUN + " stack=" + smokeStack);
               }

               mc.field_1724.method_31548().method_5447(0, smokeStack);
               if (VISUALS) {
                  mc.field_1724.method_31548().method_5447(1, AttachmentItemBuilder.create().setId(class_2960.method_60654("tacz:scope_acog_ta31")).build());
               }

               mc.field_1724.method_31548().field_7545 = 0;
               TacztForge.logBenchmark("PORT_SMOKE_GUN requested=" + SMOKE_GUN + " clientStack=" + accessor.getGunId(smokeStack));
               class_1132 server = mc.method_1576();
               UUID playerId = mc.field_1724.method_5667();
               if (server != null) {
                  server.execute(() -> {
                     class_3222 player = server.method_3760().method_14602(playerId);
                     if (player != null) {
                        player.method_31548().method_5447(0, buildSmokeGun(server.method_30611()));
                        if (VISUALS) {
                           player.method_31548().method_5447(1, AttachmentItemBuilder.create().setId(class_2960.method_60654("tacz:scope_acog_ta31")).build());
                        }

                        player.method_31548().field_7545 = 0;
                        player.field_7498.method_7623();
                        if (VISUALS) {
                           class_3218 world = server.method_30002();
                           world.method_29199(6000L);
                           world.method_27910(1000000, 0, false, false);
                           player.method_7336(class_1934.field_9220);

                           for (int column = -2; column <= 2; column++) {
                              class_2338 pos = new class_2338(column * 2, 119, -8);
                              world.method_8652(pos.method_10095(), class_2246.field_10340.method_9564(), 3);
                              class_1533 frame = new class_1533(world, pos, class_2350.field_11035);
                              frame.method_6933(buildSmokeGun(server.method_30611()), false);
                              frame.method_5648(true);
                              frame.method_5684(true);
                              world.method_8649(frame);
                           }

                           player.field_13987.method_14363(0.5, 119.0, 4.5, 180.0F, 0.0F);
                           visualDeadline = System.nanoTime() + 5000000000L;
                           visualPhase = 1;
                        }
                     }
                  });
               }

               started = System.nanoTime();
            }

            if (VISUALS) {
               visualFrame(mc);
            } else if (mc.field_1755 == null) {
               if (!PERFORMANCE) {
                  if (System.nanoTime() - started > 20000000000L) {
                     TacztForge.logBenchmark("PORT_SMOKE_PASS frames=" + frames + " " + GpuGunRenderer.stats() + " directDraws=" + GpuGunRenderer.directDraws());
                     stop(mc);
                  }
               } else {
                  long elapsed = System.nanoTime() - started;
                  if (!captureStarted
                     && elapsed >= WARMUP_NANOS
                     && (GpuGunRenderer.mode() != GpuGunRenderer.Mode.AUTO || !GpuGunRenderer.autoCalibrationPending())) {
                     class_1799 held = mc.field_1724.method_6047();
                     class_2960 heldGun = held.method_7909() instanceof GunItemDataAccessor accessor ? accessor.getGunId(held) : null;
                     if (!SMOKE_GUN.equals(heldGun)) {
                        throw new IllegalStateException("Smoke capture has wrong held gun: expected=" + SMOKE_GUN + " actual=" + heldGun);
                     }

                     captureStarted = true;
                     modelCallsBefore = GpuGunRenderer.modelCalls;
                     capturesBefore = GpuGunRenderer.captures;
                     directDrawsBefore = GpuGunRenderer.directDraws();
                     fallbacksBefore = GpuGunRenderer.fallbacks;
                     TacztClientBenchmark.start();
                     TacztForge.logBenchmark("PORT_FIRSTPERSON_CAPTURE_START mode=" + GpuGunRenderer.mode() + " warmupSeconds=" + WARMUP_NANOS / 1000000000L);
                  }

                  if (captureStarted && !performanceReported) {
                     TacztClientBenchmark.Summary summary = TacztClientBenchmark.consumeCompletedSummary();
                     if (summary != null) {
                        performanceReported = true;
                        TacztForge.logBenchmark(
                           "PORT_FIRSTPERSON_RESULT mode="
                              + GpuGunRenderer.mode()
                              + " "
                              + summary.format()
                              + " "
                              + WholeFrameMetrics.report()
                              + " modelCalls="
                              + (GpuGunRenderer.modelCalls - modelCallsBefore)
                              + " gpuCaptures="
                              + (GpuGunRenderer.captures - capturesBefore)
                              + " directDraws="
                              + (GpuGunRenderer.directDraws() - directDrawsBefore)
                              + " fallbacks="
                              + (GpuGunRenderer.fallbacks - fallbacksBefore)
                              + " auto="
                              + GpuGunRenderer.diagnostics()
                        );
                     }
                  }

                  if (performanceReported) {
                     TacztForge.logBenchmark(
                        "PORT_SMOKE_PASS frames="
                           + frames
                           + " mode="
                           + GpuGunRenderer.mode()
                           + " "
                           + GpuGunRenderer.stats()
                           + " directDraws="
                           + GpuGunRenderer.directDraws()
                     );
                     stop(mc);
                  } else {
                     if (elapsed > 120000000000L) {
                        throw new IllegalStateException("Timed first-person capture did not complete");
                     }
                  }
               }
            }
         }
      }
   }

   private static void visualFrame(class_310 mc) {
      if (visualPhase >= 1) {
         if (visualPhase <= 2) {
            mc.field_1724.method_5814(0.5, 119.0, 4.5);
            mc.field_1724.method_36456(180.0F);
            mc.field_1724.method_36457(0.0F);
            mc.field_1724.field_5982 = 180.0F;
            mc.field_1724.field_6004 = 0.0F;
            mc.field_1724.method_18800(0.0, 0.0, 0.0);
         }

         if (System.nanoTime() >= visualDeadline) {
            if (visualPhase == 1) {
               class_318.method_22690(
                  mc.field_1697,
                  "taczt-item-frame-gun-wall.png",
                  mc.method_1522(),
                  message -> TacztForge.logBenchmark("PORT_VISUAL_SCREENSHOT itemFrames " + message.getString())
               );
               TacztForge.logBenchmark("PORT_VISUAL_CAPTURE itemFrames count=5 shaderPack=" + (IrisGpuBridge.activeBridge() != null));
               visualPhase = 2;
               visualDeadline = System.nanoTime() + 3000000000L;
            } else if (visualPhase == 2) {
               mc.method_1507(new GunRefitScreen());
               visualPhase = 3;
               visualDeadline = System.nanoTime() + 3000000000L;
            } else if (visualPhase == 3) {
               if (!RefitTransform.changeRefitScreenView(AttachmentType.SCOPE)) {
                  throw new IllegalStateException("Could not select scope preview transform");
               }

               mc.method_1507(new GunRefitScreen());
               visualPhase = 4;
               visualDeadline = System.nanoTime() + 3000000000L;
            } else if (visualPhase == 4) {
               class_318.method_22690(
                  mc.field_1697,
                  "taczt-gun-refit-preview.png",
                  mc.method_1522(),
                  message -> TacztForge.logBenchmark("PORT_VISUAL_SCREENSHOT gunRefit " + message.getString())
               );
               TacztForge.logBenchmark("PORT_VISUAL_CAPTURE gunRefit screen=" + mc.field_1755.getClass().getName());
               visualPhase = 5;
               visualDeadline = System.nanoTime() + 3000000000L;
            } else {
               mc.method_1507(null);
               TacztForge.logBenchmark("PORT_VISUAL_PASS itemFrames=5 gunRefit=true");
               stop(mc);
            }
         }
      }
   }

   private static void stop(class_310 mc) {
      stopping = true;
      class_1132 server = mc.method_1576();
      if (server != null) {
         server.method_3747(false);
      }

      if (mc.field_1687 != null) {
         mc.method_56134(new class_442());
      }

      mc.method_1592();
   }

   private static class_1799 buildSmokeGun(class_7874 registries) {
      GunItemBuilder builder = GunItemBuilder.create().setId(SMOKE_GUN).setAmmoCount(30);
      if (VISUALS) {
         builder.putAttachment(AttachmentType.SCOPE, class_2960.method_60654("tacz:scope_acog_ta31"));
      }

      return builder.build(registries);
   }

   private static void meshParity() throws ReflectiveOperationException {
      Class<?> meshType = Class.forName("com.example.taczmeshloader.core.PolyMesh");
      boolean mixed = Arrays.stream(meshType.getDeclaredMethods()).anyMatch(m -> m.getName().contains("taczt$"));
      if (!mixed) {
         throw new IllegalStateException("Mesh optimizer did not inject");
      }

      JsonObject json = JsonParser.parseString(
            "{\"positions\":[[0,0,0],[16,4,0],[0,16,8]],\"normals\":[[0,0,1]],\"uvs\":[[0,0],[1,0],[0,1]],\"normalized_uvs\":true,\"polys\":[[[0,0,0],[1,0,1],[2,0,2]]]}"
         )
         .getAsJsonObject();
      Object mesh = meshType.getConstructor(JsonObject.class, float.class, float.class, float[].class)
         .newInstance(json, 16.0F, 16.0F, new float[]{0.0F, 0.0F, 0.0F});
      String[] names = new String[]{"bakedX", "bakedY", "bakedZ", "bakedNX", "bakedNY", "bakedNZ", "bakedU", "bakedV"};
      float[][] data = new float[8][];

      for (int i = 0; i < names.length; i++) {
         Field f = meshType.getDeclaredField(names[i]);
         f.setAccessible(true);
         data[i] = (float[])f.get(mesh);
      }

      Method method = meshType.getMethod(
         "compileConsumer", class_4665.class, class_4588.class, int.class, int.class, float.class, float.class, float.class, float.class
      );

      for (int sample = 0; sample < 32; sample++) {
         class_4587 pose = new class_4587();
         pose.method_22904(0.25, -0.7, 0.3);
         pose.method_22907(new Quaternionf().rotateXYZ(0.1F * sample, 0.2F, 0.4F));
         pose.method_22905(1.0F + sample * 0.03F, 0.7F, 1.4F);
         List<Object[]> vertices = new ArrayList<>();
         class_4588 collector = (class_4588)Proxy.newProxyInstance(meshType.getClassLoader(), new Class[]{class_4588.class}, (proxy, m, args) -> {
            if (args != null && args.length == 11) {
               vertices.add((Object[])args.clone());
            }

            return m.getReturnType() == void.class ? null : proxy;
         });
         method.invoke(mesh, pose.method_23760(), collector, 15728880, 655360, 0.2F, 0.5F, 0.7F, 0.0F);
         if (vertices.size() != 4) {
            throw new IllegalStateException("Missing mesh vertices");
         }

         for (int i = 0; i < 4; i++) {
            Vector3f p = pose.method_23760().method_23761().transformPosition(data[0][i], data[1][i], data[2][i], new Vector3f());
            Vector3f n = pose.method_23760().method_56820(-data[3][i], -data[4][i], -data[5][i], new Vector3f());
            Object[] v = vertices.get(i);
            float[] actual = new float[]{(Float)v[0], (Float)v[1], (Float)v[2], (Float)v[4], (Float)v[5], (Float)v[8], (Float)v[9], (Float)v[10]};
            float[] expected = new float[]{p.x, p.y, p.z, data[6][i], data[7][i], n.x, n.y, n.z};

            for (int j = 0; j < 8; j++) {
               if (Math.abs(actual[j] - expected[j]) > 1.0E-5F) {
                  throw new IllegalStateException("Mesh parity mismatch");
               }
            }

            if ((Integer)v[3] != 3375026 || (Integer)v[6] != 655360 || (Integer)v[7] != 15728880) {
               throw new IllegalStateException("Mesh attributes changed");
            }
         }
      }

      TacztForge.logBenchmark("MESH_PARITY_PASS transformedFixtures=32 vertices=128 stencilAlpha=0");
   }
}

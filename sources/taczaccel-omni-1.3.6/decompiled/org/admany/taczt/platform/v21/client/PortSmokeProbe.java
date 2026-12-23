package org.admany.taczt.platform.v21.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import org.admany.taczt.platform.v21.TacztForge;
import org.admany.taczt.platform.v21.client.gpu.GpuGunRenderer;
import org.admany.taczt.platform.v21.client.gpu.IrisGpuBridge;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

public final class PortSmokeProbe {
   private static final boolean ENABLED = Boolean.getBoolean("taczt.smoke");
   private static final boolean PERFORMANCE = Boolean.getBoolean("taczt.smoke.perf");
   private static final boolean VISUALS = Boolean.getBoolean("taczt.smoke.visuals");
   private static final ResourceLocation SMOKE_GUN = ResourceLocation.parse(System.getProperty("taczt.smoke.gun", "tacz:m4a1"));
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
         Minecraft mc = Minecraft.getInstance();
         String screen = mc.screen == null ? "none" : mc.screen.getClass().getName();
         if (!screen.equals(lastScreen)) {
            lastScreen = screen;
            TacztForge.logBenchmark("PORT_SMOKE_SCREEN " + screen);
         }

         if (mc.screen instanceof AccessibilityOnboardingScreen onboarding) {
            onboarding.onClose();
         }

         if (!opened && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            opened = true;
            mc.createWorldOpenFlows().openWorld("TaCZ Omni Smoke", () -> {
               throw new IllegalStateException("Smoke world failed to load");
            });
         }

         if (mc.level != null && mc.player != null) {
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

               ItemStack smokeStack = buildSmokeGun(mc.level.registryAccess());
               if (smokeStack.isEmpty() || !(smokeStack.getItem() instanceof GunItemDataAccessor accessor) || !SMOKE_GUN.equals(accessor.getGunId(smokeStack))) {
                  throw new IllegalStateException("Smoke gun did not build: requested=" + SMOKE_GUN + " stack=" + smokeStack);
               }

               mc.player.getInventory().setItem(0, smokeStack);
               if (VISUALS) {
                  mc.player.getInventory().setItem(1, AttachmentItemBuilder.create().setId(ResourceLocation.parse("tacz:scope_acog_ta31")).build());
               }

               mc.player.getInventory().selected = 0;
               TacztForge.logBenchmark("PORT_SMOKE_GUN requested=" + SMOKE_GUN + " clientStack=" + accessor.getGunId(smokeStack));
               IntegratedServer server = mc.getSingleplayerServer();
               UUID playerId = mc.player.getUUID();
               if (server != null) {
                  server.execute(() -> {
                     ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                     if (player != null) {
                        player.getInventory().setItem(0, buildSmokeGun(server.registryAccess()));
                        if (VISUALS) {
                           player.getInventory().setItem(1, AttachmentItemBuilder.create().setId(ResourceLocation.parse("tacz:scope_acog_ta31")).build());
                        }

                        player.getInventory().selected = 0;
                        player.inventoryMenu.broadcastChanges();
                        if (VISUALS) {
                           ServerLevel world = server.overworld();
                           world.setDayTime(6000L);
                           world.setWeatherParameters(1000000, 0, false, false);
                           player.setGameMode(GameType.CREATIVE);

                           for (int column = -2; column <= 2; column++) {
                              BlockPos pos = new BlockPos(column * 2, 119, -8);
                              world.setBlock(pos.north(), Blocks.STONE.defaultBlockState(), 3);
                              ItemFrame frame = new ItemFrame(world, pos, Direction.SOUTH);
                              frame.setItem(buildSmokeGun(server.registryAccess()), false);
                              frame.setInvisible(true);
                              frame.setInvulnerable(true);
                              world.addFreshEntity(frame);
                           }

                           player.connection.teleport(0.5, 119.0, 4.5, 180.0F, 0.0F);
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
            } else if (mc.screen == null) {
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
                     ItemStack held = mc.player.getMainHandItem();
                     ResourceLocation heldGun = held.getItem() instanceof GunItemDataAccessor accessor ? accessor.getGunId(held) : null;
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

   private static void visualFrame(Minecraft mc) {
      if (visualPhase >= 1) {
         if (visualPhase <= 2) {
            mc.player.setPos(0.5, 119.0, 4.5);
            mc.player.setYRot(180.0F);
            mc.player.setXRot(0.0F);
            mc.player.yRotO = 180.0F;
            mc.player.xRotO = 0.0F;
            mc.player.setDeltaMovement(0.0, 0.0, 0.0);
         }

         if (System.nanoTime() >= visualDeadline) {
            if (visualPhase == 1) {
               Screenshot.grab(
                  mc.gameDirectory,
                  "taczt-item-frame-gun-wall.png",
                  mc.getMainRenderTarget(),
                  message -> TacztForge.logBenchmark("PORT_VISUAL_SCREENSHOT itemFrames " + message.getString())
               );
               TacztForge.logBenchmark("PORT_VISUAL_CAPTURE itemFrames count=5 shaderPack=" + (IrisGpuBridge.activeBridge() != null));
               visualPhase = 2;
               visualDeadline = System.nanoTime() + 3000000000L;
            } else if (visualPhase == 2) {
               mc.setScreen(new GunRefitScreen());
               visualPhase = 3;
               visualDeadline = System.nanoTime() + 3000000000L;
            } else if (visualPhase == 3) {
               if (!RefitTransform.changeRefitScreenView(AttachmentType.SCOPE)) {
                  throw new IllegalStateException("Could not select scope preview transform");
               }

               mc.setScreen(new GunRefitScreen());
               visualPhase = 4;
               visualDeadline = System.nanoTime() + 3000000000L;
            } else if (visualPhase == 4) {
               Screenshot.grab(
                  mc.gameDirectory,
                  "taczt-gun-refit-preview.png",
                  mc.getMainRenderTarget(),
                  message -> TacztForge.logBenchmark("PORT_VISUAL_SCREENSHOT gunRefit " + message.getString())
               );
               TacztForge.logBenchmark("PORT_VISUAL_CAPTURE gunRefit screen=" + mc.screen.getClass().getName());
               visualPhase = 5;
               visualDeadline = System.nanoTime() + 3000000000L;
            } else {
               mc.setScreen(null);
               TacztForge.logBenchmark("PORT_VISUAL_PASS itemFrames=5 gunRefit=true");
               stop(mc);
            }
         }
      }
   }

   private static void stop(Minecraft mc) {
      stopping = true;
      IntegratedServer server = mc.getSingleplayerServer();
      if (server != null) {
         server.halt(false);
      }

      if (mc.level != null) {
         mc.disconnect(new TitleScreen());
      }

      mc.stop();
   }

   private static ItemStack buildSmokeGun(Provider registries) {
      GunItemBuilder builder = GunItemBuilder.create().setId(SMOKE_GUN).setAmmoCount(30);
      if (VISUALS) {
         builder.putAttachment(AttachmentType.SCOPE, ResourceLocation.parse("tacz:scope_acog_ta31"));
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
         "compileConsumer", Pose.class, VertexConsumer.class, int.class, int.class, float.class, float.class, float.class, float.class
      );

      for (int sample = 0; sample < 32; sample++) {
         PoseStack pose = new PoseStack();
         pose.translate(0.25, -0.7, 0.3);
         pose.mulPose(new Quaternionf().rotateXYZ(0.1F * sample, 0.2F, 0.4F));
         pose.scale(1.0F + sample * 0.03F, 0.7F, 1.4F);
         List<Object[]> vertices = new ArrayList<>();
         VertexConsumer collector = (VertexConsumer)Proxy.newProxyInstance(meshType.getClassLoader(), new Class[]{VertexConsumer.class}, (proxy, m, args) -> {
            if (args != null && args.length == 11) {
               vertices.add((Object[])args.clone());
            }

            return m.getReturnType() == void.class ? null : proxy;
         });
         method.invoke(mesh, pose.last(), collector, 15728880, 655360, 0.2F, 0.5F, 0.7F, 0.0F);
         if (vertices.size() != 4) {
            throw new IllegalStateException("Missing mesh vertices");
         }

         for (int i = 0; i < 4; i++) {
            Vector3f p = pose.last().pose().transformPosition(data[0][i], data[1][i], data[2][i], new Vector3f());
            Vector3f n = pose.last().transformNormal(-data[3][i], -data[4][i], -data[5][i], new Vector3f());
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

package org.admany.taczt.platform.v21.client.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.compat.iris.IrisCompat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import org.admany.taczt.platform.v21.PlatformMods;
import org.admany.taczt.platform.v21.TacztForge;
import org.admany.taczt.platform.v21.client.RenderReloadLifecycle;
import org.admany.taczt.platform.v21.client.TacztClientBenchmark;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

public final class GpuGunRenderer {
   private static GpuGunRenderer.Mode mode = parseMode(System.getProperty("taczt.render.gpu", "AUTO"));
   private static boolean scopeGeometry = Boolean.parseBoolean(System.getProperty("taczt.render.scopeGpu", "true"));
   private static final long[] REASONS = new long[GpuGunRenderer.Fallback.values().length];
   private static final ArrayDeque<GpuGunRenderer.Session> FREE_SESSIONS = new ArrayDeque<>();
   private static final ArrayDeque<GunGpuBackend.Mesh> RETIRED = new ArrayDeque<>();
   private static final AtomicBoolean INVALID = new AtomicBoolean();
   private static final IdentityHashMap<Object, GunGpuBackend.Mesh> MESHES = new IdentityHashMap<>();
   private static final IdentityHashMap<Object, EnumMap<ItemDisplayContext, AutoBackendPolicy>> AUTO_POLICIES = new IdentityHashMap<>();
   private static AutoBackendPolicy framePolicy;
   private static boolean framePolicyGpu;
   private static boolean autoMeasuring;
   private static long renderFrame;
   private static long frameClock;
   private static GpuGunRenderer.AutoScene autoScene;
   private static final boolean SHADER_GUI_GPU = Boolean.getBoolean("taczt.render.shaderGuiGpu");
   private static final boolean SHADER_SMALL_SCOPE_GPU = Boolean.parseBoolean(System.getProperty("taczt.render.shaderSmallScopeGpu", "true"));
   private static final Set<Object> REJECTED = Collections.newSetFromMap(new IdentityHashMap<>());
   private static final Set<String> CAPTURE_DIAGNOSTICS = new HashSet<>();
   private static final IdentityHashMap<Object, List<BedrockPart>> REQUESTS = new IdentityHashMap<>();
   private static final ArrayDeque<GpuGunRenderer.Session> SESSIONS = new ArrayDeque<>();
   private static GunGpuBackend backend;
   private static GpuGunRenderer.Batch pending;
   private static boolean frame;
   private static boolean unavailable;
   private static boolean nativeShaderFrame;
   private static int itemFrames;
   private static long cachedBytes;
   private static boolean described;
   private static final int MIN_GPU_VERTICES = Math.max(0, Integer.getInteger("taczt.render.minGpuVertices", 4096));
   private static final boolean VALIDATE_TOPOLOGY = Boolean.getBoolean("taczt.render.validateTopology");
   public static long captures;
   public static long fallbacks;
   public static long staticUploads;
   public static long paletteBytes;
   public static long modelCalls;

   public static boolean scopeGeometryEnabled() {
      if (!scopeGeometry || mode == GpuGunRenderer.Mode.OFF || nativeShaderFrame || IrisCompat.isRenderShadow()) {
         return false;
      } else {
         return mode != GpuGunRenderer.Mode.AUTO ? true : !SESSIONS.isEmpty() && SESSIONS.peek().policy != null && SESSIONS.peek().policy.gpu();
      }
   }

   public static void scopeGeometry(boolean enabled) {
      RenderSystem.assertOnRenderThread();
      scopeGeometry = enabled;
   }

   private static GpuGunRenderer.Mode parseMode(String value) {
      try {
         return GpuGunRenderer.Mode.valueOf(value.toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException ignored) {
         return GpuGunRenderer.Mode.AUTO;
      }
   }

   public static long directDraws() {
      return backend == null ? 0L : backend.directDraws;
   }

   private GpuGunRenderer() {
   }

   public static void use(GpuGunRenderer.Mode value) {
      flush();
      mode = value;
      framePolicy = null;
      frameClock = 0L;
   }

   public static GpuGunRenderer.Mode mode() {
      return mode;
   }

   public static boolean nativeShaderRendering() {
      return nativeShaderFrame;
   }

   public static boolean isRenderingItemFrame() {
      return itemFrames > 0;
   }

   public static boolean useNativeMeshLoaderPath() {
      if (nativeShaderFrame || IrisCompat.isRenderShadow()) {
         return true;
      }

      if (SESSIONS.isEmpty()) {
         return false;
      }

      GpuGunRenderer.Session session = SESSIONS.peek();
      return GpuRenderPolicy.nativeDisplayContext(mode, session.context == ItemDisplayContext.GUI, itemFrames > 0);
   }

   public static void invalidate() {
      INVALID.set(true);
   }

   public static void enterFrame() {
      itemFrames++;
   }

   public static void leaveFrame() {
      itemFrames = Math.max(0, itemFrames - 1);
   }

   public static void frameBoundary() {
      renderFrame++;
      if (mode == GpuGunRenderer.Mode.AUTO && !nativeShaderFrame) {
         long now = System.nanoTime();
         if (framePolicy != null && frameClock != 0L && (!framePolicy.complete() || !TacztClientBenchmark.isRunning())) {
            framePolicy.record(now - frameClock, framePolicyGpu);
         }

         framePolicy = null;
         autoMeasuring = autoCalibrationPending();
         frameClock = now;
      } else {
         autoMeasuring = false;
         framePolicy = null;
         frameClock = 0L;
      }
   }

   public static boolean autoCalibrationPending() {
      for (EnumMap<ItemDisplayContext, AutoBackendPolicy> contexts : AUTO_POLICIES.values()) {
         for (AutoBackendPolicy policy : contexts.values()) {
            if (policy.activeIn(renderFrame) && !policy.complete()) {
               return true;
            }
         }
      }

      return false;
   }

   public static void beginFrame() {
      if (INVALID.getAndSet(false)) {
         close();
      }

      while (!RETIRED.isEmpty()) {
         RETIRED.removeFirst().close();
      }

      IrisGpuBridge activeIris = IrisGpuBridge.activeBridge();
      boolean shaderGpu = GpuRenderPolicy.shaderGpuEnabled(
         System.getProperty("taczt.render.irisDirect"),
         System.getProperty("taczt.render.shaderGpu"),
         Boolean.getBoolean("taczt.render.autoShaderGpu"),
         activeIris == null ? null : activeIris.packName()
      );
      boolean shadersActive = IrisCompat.isUsingRenderPack();
      nativeShaderFrame = shadersActive && (activeIris == null || GpuRenderPolicy.nativeShaderFrame(mode, true, shaderGpu));
      if (nativeShaderFrame) {
         if (backend != null) {
            close();
         }

         autoMeasuring = false;
         framePolicy = null;
         frameClock = 0L;
      } else if (mode != GpuGunRenderer.Mode.OFF
         && !unavailable
         && Boolean.parseBoolean(System.getProperty("taczt.optimizations.enabled", "true"))
         && !RenderReloadLifecycle.isReloading()) {
         if (mode == GpuGunRenderer.Mode.AUTO) {
            Minecraft mc = Minecraft.getInstance();
            boolean aiming = mc.player != null && IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(1.0F) > 0.5F;
            GpuGunRenderer.AutoScene scene = new GpuGunRenderer.AutoScene(
               mc.getWindow().getWidth(),
               mc.getWindow().getHeight(),
               (Integer)mc.options.renderDistance().get(),
               (Integer)mc.options.fov().get(),
               aiming,
               !mc.options.hideGui,
               mc.screen != null
            );
            if (!scene.equals(autoScene)) {
               AUTO_POLICIES.clear();
               framePolicy = null;
               autoScene = scene;
            }
         }

         if (backend != null
            && (backend.iris != IrisGpuBridge.activeBridge() || backend.iris != null && !Objects.equals(backend.shaderPack, backend.iris.packName()))) {
            close();
         }

         if (Minecraft.getInstance().level != null) {
            if (backend == null) {
               PlatformMods mods = PlatformMods.get();
               ClassLoader loader = GpuGunRenderer.class.getClassLoader();
               if (!GL.getCapabilities().OpenGL40
                  || (mods.isLoaded("oculus") || mods.isLoaded("iris")) && !IrisGpuBridge.available()
                  || mods.isLoaded("acceleratedrendering")
                  || loader.getResource("net/optifine/shaders/Shaders.class") != null) {
                  unavailable = true;
                  return;
               }

               try {
                  backend = new GunGpuBackend(Boolean.parseBoolean(System.getProperty("taczt.render.persistent", "true")));
                  TacztForge.logBenchmark("GPU_READY persistent=" + backend.palette.persistent + " vendor=" + GL11.glGetString(7936));
               } catch (Exception failure) {
                  unavailable = true;
                  TacztForge.logBenchmark("GPU_UNAVAILABLE " + failure);
                  return;
               }
            }

            if (!REQUESTS.isEmpty()) {
               Iterator<Entry<Object, List<BedrockPart>>> iterator = REQUESTS.entrySet().iterator();
               Entry<Object, List<BedrockPart>> entry = iterator.next();
               Object key = entry.getKey();
               List<BedrockPart> roots = entry.getValue();
               iterator.remove();

               try {
                  GunMesh data = new GunMesh(roots);
                  if (cachedBytes + data.vertices.length * 5L <= 67108864L && MESHES.size() < 128) {
                     MESHES.put(key, backend.upload(data));
                     cachedBytes = cachedBytes + data.vertices.length * 5L;
                     staticUploads++;
                  } else {
                     REJECTED.add(key);
                  }
               } catch (IllegalArgumentException failure) {
                  REJECTED.add(key);
               }
            }

            frame = backend.palette.begin();
            if (backend.timers != null) {
               backend.timers.poll();
            }
         }
      }
   }

   private static void fallback(GpuGunRenderer.Fallback reason) {
      fallbacks++;
      REASONS[reason.ordinal()]++;
   }

   public static void begin(Object model, List<BedrockPart> roots, ItemDisplayContext context, RenderType type) {
      begin(model, roots, context, type, false);
   }

   public static void beginScope(Object model, List<BedrockPart> roots, ItemDisplayContext context, RenderType type) {
      begin(model, roots, context, type, true);
   }

   public static String drawLabel() {
      if (SESSIONS.isEmpty()) {
         return "other";
      }

      GpuGunRenderer.Session session = SESSIONS.peek();
      return session.scope ? "scope" : (session.context == ItemDisplayContext.GUI ? "gui" : (session.context.firstPerson() ? "held" : "world"));
   }

   private static void begin(Object model, List<BedrockPart> roots, ItemDisplayContext context, RenderType type, boolean scope) {
      modelCalls++;
      if (mode != GpuGunRenderer.Mode.OFF && !nativeShaderFrame || !SESSIONS.isEmpty()) {
         GpuGunRenderer.Session session = FREE_SESSIONS.pollFirst();
         if (session == null) {
            session = new GpuGunRenderer.Session();
         }

         session.reset(type, context);
         session.scope = scope;
         AutoBackendPolicy inherited = !SESSIONS.isEmpty() && SESSIONS.peek().context == context ? SESSIONS.peek().policy : null;
         SESSIONS.push(session);
         if (frame && !described) {
            described = true;
            TacztForge.logBenchmark("GPU_TYPE name=" + type + " format=" + type.format() + " mode=" + type.mode());
         }

         if (mode == GpuGunRenderer.Mode.AUTO
            && !frame
            && type.format() == DefaultVertexFormat.NEW_ENTITY
            && type.mode() == com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS
            && type.toString().startsWith("RenderType[entity_cutout:")) {
            EnumMap<ItemDisplayContext, AutoBackendPolicy> contexts = AUTO_POLICIES.get(model);
            AutoBackendPolicy policy = contexts == null ? null : contexts.get(context);
            if (policy != null) {
               policy.observeFrame(renderFrame);
            }
         }

         if (!frame || mode == GpuGunRenderer.Mode.OFF || RenderReloadLifecycle.isReloading()) {
            flush();
            fallback(GpuGunRenderer.Fallback.FRAME_UNAVAILABLE);
         } else if (IrisCompat.isRenderShadow()) {
            flush();
            fallback(GpuGunRenderer.Fallback.COMPATIBILITY_CONTEXT);
         } else if (GpuRenderPolicy.nativeDisplayContext(mode, context == ItemDisplayContext.GUI, itemFrames > 0)) {
            flush();
            fallback(GpuGunRenderer.Fallback.COMPATIBILITY_CONTEXT);
         } else if (backend.iris != null && !SHADER_GUI_GPU && context == ItemDisplayContext.GUI) {
            flush();
         } else if (type.format() != DefaultVertexFormat.NEW_ENTITY
            || type.mode() != com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS
            || !type.toString().startsWith("RenderType[entity_cutout:")) {
            flush();
            fallback(GpuGunRenderer.Fallback.RENDER_TYPE);
         } else if (REJECTED.contains(model)) {
            flush();
            fallback(GpuGunRenderer.Fallback.REJECTED_MODEL);
         } else {
            GunGpuBackend.Mesh mesh = MESHES.get(model);
            if (mesh == null) {
               if (REQUESTS.size() < 128) {
                  REQUESTS.put(model, new ArrayList<>(roots));
               }

               flush();
               fallback(GpuGunRenderer.Fallback.CACHE_MISS);
            } else if (backend.iris != null && !SHADER_SMALL_SCOPE_GPU && scope && mesh.data.vertexCount < MIN_GPU_VERTICES) {
               flush();
            } else if (mode == GpuGunRenderer.Mode.AUTO && mesh.data.vertexCount < MIN_GPU_VERTICES) {
               flush();
               fallback(GpuGunRenderer.Fallback.SMALL_MESH);
            } else {
               if (mode == GpuGunRenderer.Mode.AUTO && mesh.data.vertexCount >= MIN_GPU_VERTICES) {
                  session.policy = inherited;
                  if (session.policy == null) {
                     EnumMap<ItemDisplayContext, AutoBackendPolicy> contexts = AUTO_POLICIES.computeIfAbsent(
                        model, key -> new EnumMap<>(ItemDisplayContext.class)
                     );
                     session.policy = contexts.get(context);
                     if (session.policy == null) {
                        session.policy = new AutoBackendPolicy();
                        contexts.put(context, session.policy);
                        autoMeasuring = true;
                     }
                  }

                  session.policy.observeFrame(renderFrame);
                  if (inherited == null && (framePolicy == null || framePolicy.complete() && (!session.policy.complete() || context.firstPerson()))) {
                     framePolicy = session.policy;
                     framePolicyGpu = session.policy.gpu();
                  }

                  if (!session.policy.gpu()) {
                     flush();
                     return;
                  }
               }

               if (!mesh.data.matchesRoots(roots) || VALIDATE_TOPOLOGY && !mesh.data.matches()) {
                  flush();
                  MESHES.remove(model);
                  cachedBytes = cachedBytes - mesh.data.vertices.length * 5L;
                  RETIRED.add(mesh);
                  AUTO_POLICIES.remove(model);
                  if (REQUESTS.size() < 128) {
                     REQUESTS.put(model, new ArrayList<>(roots));
                  }

                  fallback(GpuGunRenderer.Fallback.TOPOLOGY_CHANGED);
               } else {
                  int bytes = mesh.data.paletteBones * 160;
                  int offset = backend.palette.reserve(bytes);
                  if (offset < 0) {
                     flush();
                     fallback(GpuGunRenderer.Fallback.PALETTE_FULL);
                  } else {
                     session.mesh = mesh;
                     session.offset = offset;
                     session.active = true;
                     BufferSource source = Minecraft.getInstance().renderBuffers().bufferSource();
                     if (backend.iris == null) {
                        source.endBatch(type);
                     }

                     paletteBytes += bytes;
                  }
               }
            }
         }
      }
   }

   public static boolean capture(BedrockPart part, Pose pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
      if (SESSIONS.isEmpty()) {
         return false;
      }

      GpuGunRenderer.Session session = SESSIONS.peek();
      if (!session.active) {
         return false;
      }

      Integer bone = session.mesh.data.bones.get(part);
      boolean supportedConsumer = consumer.getClass() == BufferBuilder.class
         || consumer.getClass().getName().equals("me.jellysquid.mods.sodium.client.render.vertex.buffer.SodiumBufferBuilder")
         || consumer instanceof BufferBuilder && consumer.getClass().getName().startsWith("net.irisshaders.batchedentityrendering.");
      if (bone != null
         && supportedConsumer
         && !session.bones.get(bone)
         && (!VALIDATE_TOPOLOGY || session.mesh.data.matchesPart(bone))
         && Float.isFinite(r + g + b + a)
         && !(r < 0.0F)
         && !(g < 0.0F)
         && !(b < 0.0F)
         && !(a < 0.0F)
         && !(r > 1.0F)
         && !(g > 1.0F)
         && !(b > 1.0F)
         && !(a > 1.0F)) {
         int slot = session.mesh.data.paletteSlots[bone];
         if (!session.written && slot >= 0 && backend.iris != null) {
            session.entity = backend.iris.entity();
            session.blockEntity = backend.iris.blockEntity();
            session.item = backend.iris.item();
         }

         session.bones.set(bone);
         if (slot < 0) {
            return true;
         }

         BonePalette.write(backend.palette.memory(), session.offset + slot * 160, pose, light, overlay, r, g, b, a);
         session.written = true;
         session.bones.set(bone);
         return true;
      } else {
         if (Boolean.getBoolean("taczt.benchmark.captureDiagnostics")) {
            String detail = consumer.getClass().getName()
               + " supported="
               + supportedConsumer
               + " bone="
               + bone
               + " duplicate="
               + (bone != null && session.bones.get(bone))
               + " topology="
               + (bone != null && session.mesh.data.matchesPart(bone));
            if (CAPTURE_DIAGNOSTICS.add(detail)) {
               TacztForge.logBenchmark("GPU_CAPTURE_REJECT " + detail);
            }
         }

         finish(false, false);
         fallback(GpuGunRenderer.Fallback.CAPTURE_UNSUPPORTED);
         return false;
      }
   }

   public static void finish(boolean noDelegates) {
      finish(noDelegates, true);
   }

   public static void finishAfterFlush(boolean noDelegates) {
      finish(noDelegates, false);
   }

   private static void finish(boolean noDelegates, boolean flushSource) {
      if (!SESSIONS.isEmpty()) {
         GpuGunRenderer.Session session = SESSIONS.peek();
         if (session.active) {
            session.active = false;
            if (session.written) {
               if (flushSource) {
                  Minecraft.getInstance().renderBuffers().bufferSource().endBatch(session.type);
               }

               Matrix4f view = session.view.set(RenderSystem.getModelViewMatrix());
               Matrix4f projection = session.projection.set(RenderSystem.getProjectionMatrix());
               boolean batch = backend.iris == null
                  && (mode == GpuGunRenderer.Mode.INSTANCED || mode == GpuGunRenderer.Mode.AUTO)
                  && itemFrames > 0
                  && session.context == ItemDisplayContext.FIXED
                  && noDelegates
                  && !GL11.glIsEnabled(2960);
               int stride = session.mesh.data.paletteBones * 160;
               if (batch
                  && pending != null
                  && pending.mesh == session.mesh
                  && pending.type == session.type
                  && pending.view.equals(view)
                  && pending.projection.equals(projection)
                  && session.offset == pending.offset + pending.count * stride
                  && (pending.count + 1L) * session.mesh.data.vertexCount <= 1048576L) {
                  pending.count++;
               } else {
                  flush();
                  if (batch) {
                     pending = new GpuGunRenderer.Batch(session.mesh, session.offset, session.type, view, projection);
                  } else {
                     boolean direct = mode == GpuGunRenderer.Mode.DIRECT || mode == GpuGunRenderer.Mode.AUTO;
                     if (!direct
                        || !backend.drawDirect(session.mesh, session.offset, session.type, view, projection, session.entity, session.blockEntity, session.item)
                        )
                      {
                        if (direct) {
                           REASONS[GpuGunRenderer.Fallback.DIRECT_UNSUPPORTED.ordinal()]++;
                        }

                        backend.draw(session.mesh, session.offset, 1, session.type, view, projection, session.entity, session.blockEntity, session.item);
                     }
                  }
               }

               captures++;
            }
         }
      }
   }

   public static void end() {
      if (!SESSIONS.isEmpty()) {
         if (SESSIONS.peek().active) {
            finish(false);
         }

         GpuGunRenderer.Session session = SESSIONS.pop();
         session.mesh = null;
         session.type = null;
         session.context = null;
         session.policy = null;
         if (FREE_SESSIONS.size() < 32) {
            FREE_SESSIONS.push(session);
         }
      }
   }

   public static void flush() {
      GpuGunRenderer.Batch batch = pending;
      pending = null;
      if (batch != null) {
         backend.draw(batch.mesh, batch.offset, batch.count, batch.type, batch.view, batch.projection);
      }
   }

   public static void endFrame() {
      flush();
      if (frame && backend != null) {
         backend.palette.end();
      }

      frame = false;
      itemFrames = 0;
      SESSIONS.clear();
   }

   public static String stats() {
      return "captures="
         + captures
         + " fallbacks="
         + fallbacks
         + " staticUploads="
         + staticUploads
         + " paletteBytes="
         + paletteBytes
         + " draws="
         + (backend == null ? 0L : backend.draws)
         + " transforms="
         + (backend == null ? 0L : backend.transforms)
         + " instances="
         + (backend == null ? 0L : backend.instances)
         + " models="
         + MESHES.size()
         + " rejected="
         + REJECTED.size();
   }

   public static String diagnostics() {
      int cpuModels = 0;
      int gpuModels = 0;
      int calibrating = 0;
      int inactive = 0;

      for (EnumMap<ItemDisplayContext, AutoBackendPolicy> contexts : AUTO_POLICIES.values()) {
         for (AutoBackendPolicy policy : contexts.values()) {
            if (!policy.activeIn(renderFrame)) {
               inactive++;
            } else if (!policy.complete()) {
               calibrating++;
            } else if (policy.gpu()) {
               gpuModels++;
            } else {
               cpuModels++;
            }
         }
      }

      return stats()
         + " fallbackReasons="
         + Arrays.toString(REASONS)
         + " reasonOrder="
         + Arrays.toString(GpuGunRenderer.Fallback.values())
         + " autoCpuModels="
         + cpuModels
         + " autoGpuModels="
         + gpuModels
         + " autoCalibrating="
         + calibrating
         + " autoInactiveModels="
         + inactive
         + " nativeShader="
         + nativeShaderFrame
         + " directDraws="
         + (backend == null ? 0L : backend.directDraws)
         + " irisGpu="
         + (backend != null && backend.iris != null)
         + " vertices="
         + (backend == null ? 0L : backend.verticesDrawn)
         + " triangles="
         + (backend == null ? 0L : backend.trianglesDrawn)
         + (backend != null && backend.timers != null ? " " + backend.timers.stats() : "");
   }

   public static GpuGunRenderer.Resources resources() {
      return new GpuGunRenderer.Resources(
         MESHES.size(),
         REQUESTS.size(),
         RETIRED.size(),
         SESSIONS.size(),
         cachedBytes,
         backend == null ? 0L : backend.palette.slotBytes * 3L,
         backend == null ? 0L : backend.palette.busyFrames
      );
   }

   public static void close() {
      if (backend != null && (Boolean.getBoolean("taczt.benchmark.auto") || Boolean.getBoolean("taczt.benchmark.gpu"))) {
         TacztForge.logBenchmark("GPU_CLOSE " + stats());
      }

      pending = null;
      SESSIONS.clear();
      FREE_SESSIONS.clear();
      REQUESTS.clear();
      REJECTED.clear();

      for (GunGpuBackend.Mesh mesh : MESHES.values()) {
         mesh.close();
      }

      while (!RETIRED.isEmpty()) {
         RETIRED.removeFirst().close();
      }

      MESHES.clear();
      cachedBytes = 0L;
      AUTO_POLICIES.clear();
      autoMeasuring = false;
      framePolicy = null;
      frameClock = 0L;
      if (backend != null) {
         backend.close();
      }

      backend = null;
      frame = false;
   }

   private record AutoScene(int width, int height, int distance, int fov, boolean aiming, boolean gui, boolean screen) {
   }

   private static final class Batch {
      final GunGpuBackend.Mesh mesh;
      final int offset;
      final RenderType type;
      final Matrix4f view;
      final Matrix4f projection;
      int count = 1;

      Batch(GunGpuBackend.Mesh mesh, int offset, RenderType type, Matrix4f view, Matrix4f projection) {
         this.mesh = mesh;
         this.offset = offset;
         this.type = type;
         this.view = new Matrix4f(view);
         this.projection = new Matrix4f(projection);
      }
   }

   public enum Fallback {
      FRAME_UNAVAILABLE,
      RENDER_TYPE,
      REJECTED_MODEL,
      CACHE_MISS,
      TOPOLOGY_CHANGED,
      PALETTE_FULL,
      CAPTURE_UNSUPPORTED,
      SMALL_MESH,
      DIRECT_UNSUPPORTED,
      COMPATIBILITY_CONTEXT;
   }

   public enum Mode {
      OFF,
      GPU,
      INSTANCED,
      DIRECT,
      AUTO;
   }

   public record Resources(
      int meshes, int pendingMeshes, int retiredMeshes, int activeSessions, long estimatedMeshBytes, long paletteBytes, long paletteBusyFrames
   ) {
   }

   private static final class Session {
      RenderType type;
      ItemDisplayContext context;
      GunGpuBackend.Mesh mesh;
      int offset;
      int entity;
      int blockEntity;
      int item;
      boolean active;
      boolean written;
      boolean scope;
      AutoBackendPolicy policy;
      final BitSet bones = new BitSet();
      final Matrix4f view = new Matrix4f();
      final Matrix4f projection = new Matrix4f();

      void reset(RenderType type, ItemDisplayContext context) {
         this.type = type;
         this.context = context;
         this.mesh = null;
         this.policy = null;
         this.active = false;
         this.written = false;
         this.bones.clear();
         this.entity = this.blockEntity = this.item = 0;
      }
   }
}

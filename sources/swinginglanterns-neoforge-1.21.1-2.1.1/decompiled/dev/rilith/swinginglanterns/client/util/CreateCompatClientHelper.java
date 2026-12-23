package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.physics.LanternAttackClick;
import dev.rilith.swinginglanterns.physics.LanternFrameSpin;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class CreateCompatClientHelper {
   private static final String[] CONTRAPTION_HANDLER_CLASSES = new String[]{
      "com.simibubi.create.content.contraptions.ContraptionHandler",
      "com.simibubi.create.content.contraptions.ContraptionHandlerClient",
      "com.zurrtum.create.content.contraptions.ContraptionHandler",
      "com.zurrtum.create.client.content.contraptions.ContraptionHandlerClient"
   };
   private static final String[] CONTRAPTION_HANDLER_CLIENT_CLASSES = new String[]{
      "com.simibubi.create.content.contraptions.ContraptionHandlerClient", "com.zurrtum.create.client.content.contraptions.ContraptionHandlerClient"
   };
   private static final Map<BlockGetter, CreateCompatClientHelper.FrameHandle> FRAME_CACHE = Collections.synchronizedMap(new WeakHashMap<>());
   private static final Map<BlockGetter, CreateCompatClientHelper.AttackProbe> ATTACK_PROBES = new WeakHashMap<>();
   private static final ConcurrentMap<String, Optional<Class<?>>> CLASS_CACHE = new ConcurrentHashMap<>();
   private static final ConcurrentMap<CreateCompatClientHelper.MethodKey, Optional<Method>> METHOD_CACHE = new ConcurrentHashMap<>();
   private static final ConcurrentMap<CreateCompatClientHelper.FieldKey, Optional<Field>> FIELD_CACHE = new ConcurrentHashMap<>();
   private static final ConcurrentMap<Class<?>, Optional<Constructor<?>>> RENDERED_BLOCKS_CONSTRUCTORS = new ConcurrentHashMap<>();
   private static boolean loggedStaticFilter = false;
   private static final Set<String> REPORTED_ATTACK_STAGES = Collections.synchronizedSet(new HashSet<>());
   private static final Set<String> REPORTED_FRAME_FAILURES = Collections.newSetFromMap(new WeakHashMap<>());
   private static boolean reportedConstructed;
   private static boolean reportedContraption;

   private CreateCompatClientHelper() {
   }

   public static void registerClientContraption(Object clientContraption) {
      if (clientContraption != null) {
         try {
            Object renderLevel = invokeNoArg(clientContraption, "getRenderLevel");
            Object contraption = invokeNoArgOrNull(clientContraption, "getContraption");
            if (contraption == null) {
               contraption = readField(clientContraption, "contraption");
            }

            Object entity = contraption == null ? null : readField(contraption, "entity");
            registerFrame(renderLevel, entity, contraption, clientContraption);
         } catch (ReflectiveOperationException | RuntimeException var4) {
         }
      }
   }

   public static Object filterRenderedBlocks(Object renderedBlocks) {
      return filterRenderedBlocks(null, renderedBlocks);
   }

   public static Object filterRenderedBlocks(Object clientContraption, Object renderedBlocks) {
      if (renderedBlocks == null) {
         return null;
      }

      try {
         Function<BlockPos, BlockState> lookup = (Function<BlockPos, BlockState>)invokeNoArg(renderedBlocks, "lookup");
         Iterable<BlockPos> positions = (Iterable<BlockPos>)invokeNoArg(renderedBlocks, "positions");
         if (lookup != null && positions != null) {
            Function<BlockPos, BlockState> filteredLookup = pos -> filterStaticCreateBlockState(clientContraption, lookup, pos, lookup.apply(pos));
            Constructor<?> constructor = findRenderedBlocksConstructor(renderedBlocks.getClass());
            return constructor == null ? renderedBlocks : constructor.newInstance(filteredLookup, positions);
         } else {
            return renderedBlocks;
         }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
         return renderedBlocks;
      }
   }

   public static BlockState filterStaticCreateBlockState(Function<BlockPos, BlockState> lookup, BlockPos pos, BlockState state) {
      return filterStaticCreateBlockState(null, lookup, pos, state);
   }

   private static BlockState filterStaticCreateBlockState(Object clientContraption, Function<BlockPos, BlockState> lookup, BlockPos pos, BlockState state) {
      if (shouldHideStaticCreateBlock(clientContraption, lookup, pos, state)) {
         logStaticFilter();
         return Blocks.AIR.defaultBlockState();
      } else {
         return state;
      }
   }

   @Deprecated
   public static boolean shouldForceContraptionRender(Object contraptionEntity) {
      return false;
   }

   public static CreateCompatClientHelper.FrameSample sampleFrame(BlockGetter virtualWorld, BlockPos localPos, float partialTick) {
      return virtualWorld != null && localPos != null
         ? sampleFrame(virtualWorld, localPos.getX() + 0.5, localPos.getY() + 0.5, localPos.getZ() + 0.5, partialTick)
         : CreateCompatClientHelper.FrameSample.INVALID;
   }

   private static void reportFrameFailure(Object virtualWorld, String stage, Throwable cause) {
      if (SwingingLanterns.CONFIG != null && SwingingLanterns.CONFIG.debugOverlayKeybindEnabled) {
         String key = virtualWorld == null ? "?" : virtualWorld.getClass().getName();
         synchronized (REPORTED_FRAME_FAILURES) {
            if (!REPORTED_FRAME_FAILURES.add(key + "|" + stage)) {
               return;
            }
         }

         SwingingLanterns.LOGGER.info("[SL-CREATE] nessun frame per {}: fallito a {}{}", new Object[]{key, stage, cause == null ? "" : " (" + cause + ")"});
      }
   }

   public static CreateCompatClientHelper.FrameSample sampleFrame(BlockGetter virtualWorld, double localX, double localY, double localZ, float partialTick) {
      if (virtualWorld != null && Double.isFinite(localX) && Double.isFinite(localY) && Double.isFinite(localZ)) {
         CreateCompatClientHelper.FrameHandle frame = resolveFrame(virtualWorld);
         Object entityObject = frame == null ? null : frame.entity();
         if (entityObject == null) {
            reportFrameFailure(virtualWorld, frame == null ? "resolveFrame (nessun handle)" : "handle senza entita", null);
            return CreateCompatClientHelper.FrameSample.INVALID;
         }

         try {
            Vec3 localPoint = new Vec3(localX, localY, localZ);
            if (invokeCompatible(entityObject, "toGlobalVector", localPoint, partialTick) instanceof Vec3 worldPosition) {
               Vec3 worldVelocity = getContactPointVelocity(entityObject, worldPosition);
               Vec3 localVelocity = worldDirectionToLocal(entityObject, worldVelocity, partialTick);
               Vec3 localGravity = normalizedOrFallback(worldDirectionToLocal(entityObject, new Vec3(0.0, -1.0, 0.0), partialTick), new Vec3(0.0, -1.0, 0.0));
               Entity entity = entityObject instanceof Entity typed ? typed : null;
               Level realWorld = entity == null ? null : entity.getCommandSenderWorld();
               int entityId = entity == null ? -1 : entity.getId();
               boolean valid = isFrameValid(entityObject, entity);
               if (!valid) {
                  reportFrameFailure(virtualWorld, "isFrameValid ha detto no (entita non viva o non pronta)", null);
               }

               return new CreateCompatClientHelper.FrameSample(realWorld, worldPosition, worldVelocity, localVelocity, localGravity, entityId, valid);
            } else {
               reportFrameFailure(virtualWorld, "toGlobalVector non ha restituito un vettore", null);
               return CreateCompatClientHelper.FrameSample.INVALID;
            }
         } catch (ReflectiveOperationException | RuntimeException failure) {
            reportFrameFailure(virtualWorld, "eccezione durante il campionamento", failure);
            return CreateCompatClientHelper.FrameSample.INVALID;
         }
      } else {
         return CreateCompatClientHelper.FrameSample.INVALID;
      }
   }

   public static Vec3 localPointToWorld(BlockGetter virtualWorld, double localX, double localY, double localZ, float partialTick) {
      CreateCompatClientHelper.FrameHandle frame = virtualWorld == null ? null : resolveFrame(virtualWorld);
      Object entityObject = frame == null ? null : frame.entity();
      if (entityObject == null) {
         return null;
      }

      try {
         return invokeCompatible(entityObject, "toGlobalVector", new Vec3(localX, localY, localZ), partialTick) instanceof Vec3 transformed
            ? transformed
            : null;
      } catch (ReflectiveOperationException | RuntimeException ignored) {
         return null;
      }
   }

   public static Vec3 localDirectionToWorld(BlockGetter virtualWorld, Vec3 direction, float partialTick) {
      CreateCompatClientHelper.FrameHandle frame = virtualWorld == null ? null : resolveFrame(virtualWorld);
      Object entityObject = frame == null ? null : frame.entity();
      if (entityObject != null && direction != null) {
         try {
            return invokeCompatible(entityObject, "applyRotation", direction, partialTick) instanceof Vec3 transformed ? transformed : null;
         } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static double[] angularVelocityBody(BlockGetter virtualWorld, Vec3 worldAnchor, float partialTick) {
      CreateCompatClientHelper.FrameHandle frame = virtualWorld == null ? null : resolveFrame(virtualWorld);
      Object entityObject = frame == null ? null : frame.entity();
      if (entityObject != null && worldAnchor != null) {
         Vec3 base = getContactPointVelocity(entityObject, worldAnchor);
         if (base == null) {
            return null;
         }

         double[] columnX = probeColumn(entityObject, worldAnchor, base, 1.0, 0.0, 0.0);
         double[] columnY = probeColumn(entityObject, worldAnchor, base, 0.0, 1.0, 0.0);
         double[] columnZ = probeColumn(entityObject, worldAnchor, base, 0.0, 0.0, 1.0);
         if (columnX != null && columnY != null && columnZ != null) {
            double[] worldSpin = new double[3];
            if (!LanternFrameSpin.deltaRotationToSpin(columnX, columnY, columnZ, worldSpin)) {
               reportFrameFailure(virtualWorld, "la rotazione misurata non e' plausibile", null);
               return null;
            }

            if (worldSpin[0] == 0.0 && worldSpin[1] == 0.0 && worldSpin[2] == 0.0) {
               return worldSpin;
            }

            Vec3 local = worldDirectionToLocal(entityObject, new Vec3(worldSpin[0], worldSpin[1], worldSpin[2]), partialTick);
            return local == null ? null : new double[]{local.x, local.y, local.z};
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static double[] probeColumn(Object entityObject, Vec3 worldAnchor, Vec3 base, double offsetX, double offsetY, double offsetZ) {
      Vec3 probed = getContactPointVelocity(entityObject, new Vec3(worldAnchor.x + offsetX, worldAnchor.y + offsetY, worldAnchor.z + offsetZ));
      return probed == null ? null : new double[]{probed.x - base.x, probed.y - base.y, probed.z - base.z};
   }

   public static Vec3 worldDirectionToLocal(BlockGetter virtualWorld, Vec3 direction, float partialTick) {
      CreateCompatClientHelper.FrameHandle frame = virtualWorld == null ? null : resolveFrame(virtualWorld);
      Object entityObject = frame == null ? null : frame.entity();
      return entityObject != null && direction != null ? worldDirectionToLocal(entityObject, direction, partialTick) : null;
   }

   public static Vec3 contactPointVelocity(BlockGetter virtualWorld, Vec3 worldPosition) {
      CreateCompatClientHelper.FrameHandle frame = virtualWorld == null ? null : resolveFrame(virtualWorld);
      Object entityObject = frame == null ? null : frame.entity();
      return entityObject != null && worldPosition != null ? getContactPointVelocity(entityObject, worldPosition) : null;
   }

   public static synchronized void onAttackClick(int knockbackLevel) {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.player != null && !client.player.isSpectator()) {
         LanternAttackClick.record(knockbackLevel);
         ATTACK_PROBES.clear();
         reportAttack("clic registrato", null);
      }
   }

   private static void reportAttack(String stage, Object detail) {
      if (SwingingLanterns.CONFIG != null && SwingingLanterns.CONFIG.debugOverlayKeybindEnabled) {
         if (REPORTED_ATTACK_STAGES.add(stage)) {
            SwingingLanterns.LOGGER.info("[SL-CREATE] colpo su contraption: {}{}", stage, detail == null ? "" : " (" + detail + ")");
         }
      }
   }

   public static synchronized CreateCompatClientHelper.ContraptionAttack consumeContraptionAttackResult(
      BlockGetter virtualWorld, BlockPos lanternPos, int chainCount
   ) {
      Minecraft client = Minecraft.getInstance();
      if (client == null || virtualWorld == null || lanternPos == null) {
         return null;
      }

      if (!LanternAttackClick.pending()) {
         return null;
      }

      CreateCompatClientHelper.AttackProbe probe = ATTACK_PROBES.get(virtualWorld);
      if (probe == null) {
         probe = findContraptionHit(virtualWorld);
         ATTACK_PROBES.put(virtualWorld, probe == null ? CreateCompatClientHelper.AttackProbe.MISS : probe);
      }

      if (probe == null || probe == CreateCompatClientHelper.AttackProbe.MISS || probe.hitLocalPos() == null) {
         return null;
      }

      if (!isLanternOrChainHit(lanternPos, chainCount, probe.hitLocalPos())) {
         reportAttack("colpito un altro blocco della contraption", probe.hitLocalPos() + " contro lanterna " + lanternPos + " +" + chainCount + " anelli");
         return null;
      }

      boolean lanternHit = lanternPos.equals(probe.hitLocalPos());
      int linkIndex = lanternHit ? -1 : probe.hitLocalPos().getY() - lanternPos.getY() - 1;
      float linkOffset = lanternHit
         ? clamp01((float)(probe.localHitLocation().y - lanternPos.getY()))
         : clamp01((float)(probe.localHitLocation().y - probe.hitLocalPos().getY()));
      if (!LanternAttackClick.claim()) {
         return null;
      }

      reportAttack("colpo assegnato", lanternPos);
      return new CreateCompatClientHelper.ContraptionAttack(
         probe.localDirection(),
         probe.localHitLocation(),
         probe.hitLocalPos(),
         lanternHit,
         linkIndex,
         linkOffset,
         probe.entityId(),
         LanternAttackClick.knockbackLevel()
      );
   }

   @Deprecated
   public static boolean consumeContraptionAttack(BlockGetter virtualWorld, BlockPos lanternPos, int chainCount) {
      return consumeContraptionAttackResult(virtualWorld, lanternPos, chainCount) != null;
   }

   private static boolean shouldHideStaticCreateBlock(Object clientContraption, Function<BlockPos, BlockState> lookup, BlockPos pos, BlockState state) {
      if (LanternChainHelper.isSupportedHangingLantern(state)) {
         return hasDynamicLantern(clientContraption, pos);
      } else if (LanternChainHelper.isChainAnimationEnabled() && LanternChainHelper.isChain(state)) {
         BlockPos connectedLantern = findConnectedLantern(lookup, pos);
         return connectedLantern != null && hasDynamicLantern(clientContraption, connectedLantern);
      } else {
         return false;
      }
   }

   private static BlockPos findConnectedLantern(Function<BlockPos, BlockState> lookup, BlockPos chainPos) {
      MutableBlockPos cursor = chainPos.mutable();

      for (int i = 0; i < 32; i++) {
         cursor.move(0, -1, 0);
         BlockState state = lookup.apply(cursor);
         if (!LanternChainHelper.isChain(state)) {
            return LanternChainHelper.isSupportedHangingLantern(state) ? cursor.immutable() : null;
         }
      }

      return null;
   }

   public static void reportContraptionConstructed(Object clientContraption) {
      if (SwingingLanterns.CONFIG != null && SwingingLanterns.CONFIG.debugOverlayKeybindEnabled) {
         if (!reportedConstructed) {
            reportedConstructed = true;
            SwingingLanterns.LOGGER.info("[SL-CREATE] costruita: {}", clientContraption == null ? "null" : clientContraption.getClass().getName());
         }
      }
   }

   private static void reportContraption(String stage, int scanned, int lanterns, int installed, Throwable cause) {
      if (SwingingLanterns.CONFIG != null && SwingingLanterns.CONFIG.debugOverlayKeybindEnabled) {
         if (!reportedContraption) {
            reportedContraption = true;
            SwingingLanterns.LOGGER
               .info(
                  "[SL-CREATE] contraption: fase={} posizioni={} lanterne={} installate={}{}",
                  new Object[]{stage, scanned, lanterns, installed, cause == null ? "" : " " + cause}
               );
         }
      }
   }

   public static void ensureContraptionLanterns(Object clientContraption) {
      String stage = "chiamato";
      int scanned = 0;
      int lanterns = 0;
      int installed = 0;

      try {
         if (clientContraption == null) {
            stage = "contraption nulla";
            return;
         }

         stage = "getRenderLevel";
         if (!(invokeNoArg(clientContraption, "getRenderLevel") instanceof Level level)) {
            return;
         }

         stage = "getRenderedBlocks";
         Object renderedBlocks = invokeNoArg(clientContraption, "getRenderedBlocks");
         if (renderedBlocks == null) {
            return;
         }

         stage = "positions";
         if (!(invokeNoArg(renderedBlocks, "positions") instanceof Iterable<?> positions)) {
            return;
         }

         stage = "campo renderedBlockEntities";
         if (!(readField(clientContraption, "renderedBlockEntities") instanceof List<?> rendered)) {
            return;
         }

         stage = "campo shouldRenderBlockEntities";
         if (!(readField(clientContraption, "shouldRenderBlockEntities") instanceof BitSet shouldRender)) {
            return;
         }

         stage = "scansione";
         List<Object> renderedList = (List<Object>)rendered;
         Iterator var11 = positions.iterator();

         label88:
         while (true) {
            SwingingLanternBlockEntity lantern;
            while (true) {
               if (!var11.hasNext()) {
                  stage = "completato";
                  break label88;
               }

               if (var11.next() instanceof BlockPos pos) {
                  scanned++;
                  BlockState state = level.getBlockState(pos);
                  if (LanternChainHelper.isSupportedHangingLantern(state)) {
                     lanterns++;
                     if (level.getBlockEntity(pos) == null) {
                        lantern = new SwingingLanternBlockEntity(pos.immutable(), state);
                        lantern.setLevel(level);

                        try {
                           invokeCompatible(level, "setBlockEntity", lantern);
                           break;
                        } catch (ReflectiveOperationException | RuntimeException noSetter) {
                           if (readField(level, "blockEntities") instanceof Map<?, ?> byPosition) {
                              Map<Object, Object> typed = (Map<Object, Object>)byPosition;
                              typed.put(pos.immutable(), lantern);
                              break;
                           }
                        }
                     }
                  }
               }
            }

            shouldRender.set(renderedList.size());
            renderedList.add(lantern);
            installed++;
         }
      } catch (ReflectiveOperationException | RuntimeException failure) {
         reportContraption(stage + " (eccezione)", scanned, lanterns, installed, failure);
         return;
      }

      reportContraption(stage, scanned, lanterns, installed, null);
   }

   private static boolean hasDynamicLantern(Object clientContraption, BlockPos pos) {
      if (clientContraption == null) {
         return false;
      }

      try {
         if (invokeNoArg(clientContraption, "getRenderLevel") instanceof BlockGetter view) {
            if (view.getBlockEntity(pos) instanceof SwingingLanternBlockEntity) {
               return true;
            }

            return view.getBlockEntity(pos) != null && LanternChainHelper.isSupportedHangingLantern(view.getBlockState(pos));
         }
      } catch (ReflectiveOperationException | RuntimeException var4) {
      }

      return false;
   }

   private static void logStaticFilter() {
      if (!loggedStaticFilter) {
         loggedStaticFilter = true;
         SwingingLanterns.LOGGER.info("Swinging Lanterns Create compatibility is hiding static contraption lantern geometry.");
      }
   }

   private static CreateCompatClientHelper.AttackProbe findContraptionHit(BlockGetter virtualWorld) {
      CreateCompatClientHelper.FrameHandle frame = resolveFrame(virtualWorld);
      Object contraptionEntity = frame == null ? null : frame.entity();
      if (contraptionEntity == null) {
         return null;
      }

      Minecraft client = Minecraft.getInstance();
      if (client != null && client.player != null) {
         boolean sawHandler = false;

         for (String className : preferredClientHandlerClasses(contraptionEntity)) {
            try {
               Class<?> handlerClass = loadClass(className);
               if (handlerClass != null) {
                  sawHandler = true;
                  Object rayInputs = invokeStaticCompatible(handlerClass, "getRayInputs", client.player);
                  if (rayInputs == null) {
                     rayInputs = invokeStaticCompatible(handlerClass, "getRayInputs", client, client.player);
                  }

                  if (rayInputs == null) {
                     reportAttack("getRayInputs non ha risposto", className);
                  } else {
                     Object originObject = invokeNoArg(rayInputs, "getFirst");
                     Object targetObject = invokeNoArg(rayInputs, "getSecond");
                     if (originObject instanceof Vec3 origin && targetObject instanceof Vec3 target) {
                        Object hitObject = invokeStaticCompatible(handlerClass, "rayTraceContraption", origin, target, contraptionEntity);
                        if (hitObject instanceof BlockHitResult hit) {
                           BlockPos hitPos = hit.getBlockPos().immutable();
                           Vec3 localHit = hit.getLocation();
                           Vec3 localOrigin = toLocalPoint(contraptionEntity, origin, 1.0F);
                           Vec3 localTarget = toLocalPoint(contraptionEntity, target, 1.0F);
                           if (localOrigin != null && localTarget != null) {
                              Vec3 localDirection = localTarget.subtract(localOrigin);
                              if (localDirection.lengthSqr() > 1.0E-10) {
                                 localDirection = localDirection.normalize();
                              } else {
                                 localDirection = Vec3.ZERO;
                              }

                              int entityId = contraptionEntity instanceof Entity entity ? entity.getId() : -1;
                              return new CreateCompatClientHelper.AttackProbe(hitPos, localHit, localDirection, entityId);
                           }
                        } else {
                           reportAttack(
                              hitObject == null ? "il raggio non ha trovato nulla sulla contraption" : "rayTraceContraption ha restituito un tipo inatteso",
                              origin + " -> " + target
                           );
                        }
                     } else {
                        reportAttack("getRayInputs non ha dato una coppia di vettori", className);
                     }
                  }
               }
            } catch (ReflectiveOperationException | RuntimeException failure) {
               reportAttack("la sonda e' esplosa su " + className, failure);
            }
         }

         if (!sawHandler) {
            reportAttack("nessuna classe handler di Create trovata", contraptionEntity.getClass().getName());
         }

         return null;
      } else {
         return null;
      }
   }

   public static boolean isContraptionEntity(Object entity) {
      if (entity == null) {
         return false;
      }

      for (Class<?> type = entity.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
         String name = type.getName();
         if (name.endsWith("ContraptionEntity") || name.endsWith("GlueEntity")) {
            return true;
         }
      }

      return false;
   }

   private static List<String> preferredClientHandlerClasses(Object entity) {
      String name = entity.getClass().getName();
      return name.startsWith("com.zurrtum.")
         ? List.of(CONTRAPTION_HANDLER_CLIENT_CLASSES[1], CONTRAPTION_HANDLER_CLIENT_CLASSES[0])
         : List.of(CONTRAPTION_HANDLER_CLIENT_CLASSES[0], CONTRAPTION_HANDLER_CLIENT_CLASSES[1]);
   }

   private static CreateCompatClientHelper.FrameHandle resolveFrame(BlockGetter virtualWorld) {
      CreateCompatClientHelper.FrameHandle cached;
      synchronized (FRAME_CACHE) {
         cached = FRAME_CACHE.get(virtualWorld);
      }

      if (cached != null && cached.entity() != null) {
         return cached;
      }

      CreateCompatClientHelper.FrameHandle discovered = discoverFrame(virtualWorld);
      if (discovered != null) {
         synchronized (FRAME_CACHE) {
            FRAME_CACHE.put(virtualWorld, discovered);
         }
      }

      return discovered;
   }

   private static CreateCompatClientHelper.FrameHandle discoverFrame(BlockGetter virtualWorld) {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.level != null) {
         for (String handlerName : CONTRAPTION_HANDLER_CLASSES) {
            try {
               Class<?> handlerClass = loadClass(handlerName);
               if (handlerClass != null) {
                  Object loadedContraptions = readStaticField(handlerClass, "loadedContraptions");
                  if ((loadedContraptions == null ? null : invokeCompatible(loadedContraptions, "get", client.level)) instanceof Map<?, ?> map) {
                     for (Object reference : map.values()) {
                        Object entity = reference instanceof WeakReference<?> weak ? weak.get() : reference;
                        if (entity != null) {
                           Object contraption = invokeNoArg(entity, "getContraption");
                           Object clientContraption = resolveClientContraption(contraption);
                           Object renderLevel = clientContraption == null ? null : invokeNoArg(clientContraption, "getRenderLevel");
                           if (renderLevel == virtualWorld) {
                              return registerFrame(renderLevel, entity, contraption, clientContraption);
                           }
                        }
                     }
                  }
               }
            } catch (ReflectiveOperationException | RuntimeException var16) {
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static Object resolveClientContraption(Object contraption) throws ReflectiveOperationException {
      if (contraption == null) {
         return null;
      }

      if (readField(contraption, "clientContraption") instanceof AtomicReference<?> atomicReference) {
         Object value = atomicReference.get();
         if (value != null) {
            return value;
         }
      }

      return invokeNoArgOrNull(contraption, "getOrCreateClientContraptionLazy");
   }

   private static CreateCompatClientHelper.FrameHandle registerFrame(Object renderLevel, Object entity, Object contraption, Object clientContraption) {
      if (renderLevel instanceof BlockGetter view && entity != null) {
         CreateCompatClientHelper.FrameHandle handle = new CreateCompatClientHelper.FrameHandle(entity, contraption, clientContraption);
         synchronized (FRAME_CACHE) {
            FRAME_CACHE.put(view, handle);
            return handle;
         }
      } else {
         return null;
      }
   }

   private static boolean isFrameValid(Object entityObject, Entity entity) {
      try {
         if (invokeNoArgOrNull(entityObject, "isAliveOrStale") instanceof Boolean alive && !alive) {
            return false;
         }

         if (invokeNoArgOrNull(entityObject, "isReadyForRender") instanceof Boolean readyForRender && !readyForRender) {
            return false;
         }
      } catch (ReflectiveOperationException | RuntimeException var5) {
      }

      return entity == null || entity.isAlive() && !entity.isRemoved();
   }

   private static Vec3 getContactPointVelocity(Object entityObject, Vec3 worldPosition) {
      try {
         if (invokeCompatible(entityObject, "getContactPointMotion", worldPosition) instanceof Vec3 velocity) {
            return velocity;
         }
      } catch (ReflectiveOperationException | RuntimeException var4) {
      }

      return entityObject instanceof Entity entity ? entity.getDeltaMovement() : Vec3.ZERO;
   }

   private static Vec3 worldDirectionToLocal(Object entityObject, Vec3 direction, float partialTick) {
      try {
         if (invokeCompatible(entityObject, "reverseRotation", direction, partialTick) instanceof Vec3 localDirection) {
            return localDirection;
         }
      } catch (ReflectiveOperationException | RuntimeException var6) {
      }

      try {
         Vec3 localOrigin = toLocalPoint(entityObject, Vec3.ZERO, partialTick);
         Vec3 localEnd = toLocalPoint(entityObject, direction, partialTick);
         if (localOrigin != null && localEnd != null) {
            return localEnd.subtract(localOrigin);
         }
      } catch (ReflectiveOperationException | RuntimeException var5) {
      }

      return direction;
   }

   private static Vec3 toLocalPoint(Object entityObject, Vec3 worldPoint, float partialTick) throws ReflectiveOperationException {
      return invokeCompatible(entityObject, "toLocalVector", worldPoint, partialTick) instanceof Vec3 localPoint ? localPoint : null;
   }

   private static boolean isLanternOrChainHit(BlockPos lanternPos, int chainCount, BlockPos hitPos) {
      return lanternPos.equals(hitPos)
         ? true
         : hitPos.getX() == lanternPos.getX()
            && hitPos.getZ() == lanternPos.getZ()
            && hitPos.getY() > lanternPos.getY()
            && hitPos.getY() <= lanternPos.getY() + Math.max(0, chainCount);
   }

   private static Constructor<?> findRenderedBlocksConstructor(Class<?> owner) {
      return RENDERED_BLOCKS_CONSTRUCTORS.computeIfAbsent(owner, type -> {
         try {
            Constructor<?> constructor = type.getDeclaredConstructor(Function.class, Iterable.class);
            constructor.trySetAccessible();
            return Optional.of(constructor);
         } catch (ReflectiveOperationException | RuntimeException ignored) {
            return Optional.empty();
         }
      }).orElse(null);
   }

   private static Class<?> loadClass(String className) {
      return CLASS_CACHE.computeIfAbsent(className, name -> {
         ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
         ClassLoader fallbackLoader = CreateCompatClientHelper.class.getClassLoader();

         try {
            return Optional.of(Class.forName(name, false, contextLoader == null ? fallbackLoader : contextLoader));
         } catch (Throwable firstFailure) {
            if (fallbackLoader != null && fallbackLoader != contextLoader) {
               try {
                  return Optional.of(Class.forName(name, false, fallbackLoader));
               } catch (Throwable var5) {
               }
            }

            return Optional.empty();
         }
      }).orElse(null);
   }

   private static Object invokeNoArg(Object target, String name) throws ReflectiveOperationException {
      Object value = invokeCompatible(target, name);
      if (value == CreateCompatClientHelper.MissingValue.INSTANCE) {
         throw new NoSuchMethodException(target.getClass().getName() + "." + name);
      } else {
         return value;
      }
   }

   private static Object invokeNoArgOrNull(Object target, String name) throws ReflectiveOperationException {
      Object value = invokeCompatible(target, name);
      return value == CreateCompatClientHelper.MissingValue.INSTANCE ? null : value;
   }

   private static Object invokeCompatible(Object target, String name, Object... arguments) throws ReflectiveOperationException {
      if (target == null) {
         return CreateCompatClientHelper.MissingValue.INSTANCE;
      }

      Method method = findCompatibleMethod(target.getClass(), name, arguments);
      return method == null ? CreateCompatClientHelper.MissingValue.INSTANCE : method.invoke(target, arguments);
   }

   private static Object invokeStaticCompatible(Class<?> owner, String name, Object... arguments) throws ReflectiveOperationException {
      Method method = findCompatibleMethod(owner, name, arguments);
      return method == null ? null : method.invoke(null, arguments);
   }

   private static Method findCompatibleMethod(Class<?> owner, String name, Object... arguments) {
      CreateCompatClientHelper.MethodKey key = CreateCompatClientHelper.MethodKey.of(owner, name, arguments);
      return METHOD_CACHE.computeIfAbsent(key, ignored -> {
         for (Method method : owner.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == arguments.length) {
               Class<?>[] parameters = method.getParameterTypes();
               boolean compatible = true;

               for (int i = 0; i < parameters.length; i++) {
                  if (!isParameterCompatible(parameters[i], arguments[i])) {
                     compatible = false;
                     break;
                  }
               }

               if (compatible) {
                  method.trySetAccessible();
                  return Optional.of(method);
               }
            }
         }

         return Optional.empty();
      }).orElse(null);
   }

   private static boolean isParameterCompatible(Class<?> parameter, Object argument) {
      if (argument == null) {
         return !parameter.isPrimitive();
      }

      Class<?> argumentClass = argument.getClass();
      return !parameter.isPrimitive()
         ? parameter.isAssignableFrom(argumentClass)
         : parameter == boolean.class && argumentClass == Boolean.class
            || parameter == byte.class && argumentClass == Byte.class
            || parameter == short.class && argumentClass == Short.class
            || parameter == int.class && argumentClass == Integer.class
            || parameter == long.class && argumentClass == Long.class
            || parameter == float.class && argumentClass == Float.class
            || parameter == double.class && argumentClass == Double.class
            || parameter == char.class && argumentClass == Character.class;
   }

   private static Object readStaticField(Class<?> owner, String name) throws ReflectiveOperationException {
      Field field = findField(owner, name);
      return field == null ? null : field.get(null);
   }

   private static Object readField(Object target, String name) throws ReflectiveOperationException {
      if (target == null) {
         return null;
      }

      Field field = findField(target.getClass(), name);
      return field == null ? null : field.get(target);
   }

   private static Field findField(Class<?> owner, String name) {
      CreateCompatClientHelper.FieldKey key = new CreateCompatClientHelper.FieldKey(owner, name);
      return FIELD_CACHE.computeIfAbsent(key, ignored -> {
         Class<?> cursor = owner;

         while (cursor != null) {
            try {
               Field field = cursor.getDeclaredField(name);
               field.trySetAccessible();
               return Optional.of(field);
            } catch (NoSuchFieldException ignoredException) {
               cursor = cursor.getSuperclass();
            } catch (RuntimeException inaccessible) {
               return Optional.empty();
            }
         }

         return Optional.empty();
      }).orElse(null);
   }

   private static float clamp01(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }

   private static Vec3 normalizedOrFallback(Vec3 value, Vec3 fallback) {
      return value != null && value.lengthSqr() > 1.0E-10 ? value.normalize() : fallback;
   }

   private record AttackProbe(BlockPos hitLocalPos, Vec3 localHitLocation, Vec3 localDirection, int entityId) {
      private static final CreateCompatClientHelper.AttackProbe MISS = new CreateCompatClientHelper.AttackProbe(null, Vec3.ZERO, Vec3.ZERO, -1);
   }

   public record ContraptionAttack(
      Vec3 localDirection, Vec3 localHitLocation, BlockPos hitLocalPos, boolean lanternHit, int linkIndex, float linkOffset, int entityId, int knockbackLevel
   ) {
   }

   private record FieldKey(Class<?> owner, String name) {
   }

   private static final class FrameHandle {
      private final WeakReference<Object> entity;
      private final WeakReference<Object> contraption;
      private final WeakReference<Object> clientContraption;

      private FrameHandle(Object entity, Object contraption, Object clientContraption) {
         this.entity = new WeakReference<>(entity);
         this.contraption = new WeakReference<>(contraption);
         this.clientContraption = new WeakReference<>(clientContraption);
      }

      private Object entity() {
         return this.entity.get();
      }
   }

   public record FrameSample(
      Level realWorld,
      Vec3 worldPosition,
      Vec3 worldContactPointVelocity,
      Vec3 localContactPointVelocity,
      Vec3 localGravityDirection,
      int entityId,
      boolean valid
   ) {
      private static final CreateCompatClientHelper.FrameSample INVALID = new CreateCompatClientHelper.FrameSample(
         null, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, new Vec3(0.0, -1.0, 0.0), -1, false
      );
   }

   private record MethodKey(Class<?> owner, String name, List<Class<?>> argumentTypes) {
      private static CreateCompatClientHelper.MethodKey of(Class<?> owner, String name, Object[] arguments) {
         Class<?>[] types = new Class[arguments.length];

         for (int i = 0; i < arguments.length; i++) {
            types[i] = arguments[i] == null ? CreateCompatClientHelper.NullArgument.class : arguments[i].getClass();
         }

         return new CreateCompatClientHelper.MethodKey(owner, name, List.copyOf(Arrays.asList(types)));
      }
   }

   private enum MissingValue {
      INSTANCE;
   }

   private static final class NullArgument {
   }
}

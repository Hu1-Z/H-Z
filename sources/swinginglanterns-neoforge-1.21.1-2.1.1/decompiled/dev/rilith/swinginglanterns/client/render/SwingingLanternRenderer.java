package dev.rilith.swinginglanterns.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.api.SwingListener;
import dev.rilith.swinginglanterns.api.SwingingType;
import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.client.addon.AddonBodies;
import dev.rilith.swinginglanterns.client.compat.aurora.AuroraWallLanterns;
import dev.rilith.swinginglanterns.client.compat.fwa.FancyWorldAnimationsCompat;
import dev.rilith.swinginglanterns.client.compat.iris.IrisItemIdentityGuard;
import dev.rilith.swinginglanterns.client.compat.macaws.MacawWallLanternDraw;
import dev.rilith.swinginglanterns.client.compat.shine.ShineBloomCompat;
import dev.rilith.swinginglanterns.client.debug.LanternDebugTracker;
import dev.rilith.swinginglanterns.client.util.AddonSwingMath;
import dev.rilith.swinginglanterns.client.util.AddonSwingPose;
import dev.rilith.swinginglanterns.client.util.AssemblyCullBox;
import dev.rilith.swinginglanterns.client.util.ClientFreeChains;
import dev.rilith.swinginglanterns.client.util.ClientLanternRenderHelper;
import dev.rilith.swinginglanterns.client.util.CreateCompatClientHelper;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.client.util.LanternDrawCull;
import dev.rilith.swinginglanterns.client.util.LanternParticleFollow;
import dev.rilith.swinginglanterns.client.util.LanternParticlePosePublisher;
import dev.rilith.swinginglanterns.client.util.LanternParticlePoses;
import dev.rilith.swinginglanterns.client.util.LanternPhaseOffset;
import dev.rilith.swinginglanterns.client.util.LanternRenderClock;
import dev.rilith.swinginglanterns.client.util.SableCompatClientHelper;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.RaycastIgnoreConfig;
import dev.rilith.swinginglanterns.mixin.client.WorldRendererAccessor;
import dev.rilith.swinginglanterns.physics.LanternAttackClick;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import dev.rilith.swinginglanterns.util.LanternStateFacts;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.WeakHashMap;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SwingingLanternRenderer implements BlockEntityRenderer<BlockEntity> {
   private final BlockRenderDispatcher blockRenderManager;
   private static final RandomSource DAMAGE_RANDOM = RandomSource.create();
   private final Map<Block, ItemStack> blockItemIdentityStacks = new IdentityHashMap<>();
   private boolean freeChainBeingDrawn;
   private boolean macawsBeingDrawn;
   private boolean drawCulled;
   private static final double PHASE_SPEED_PER_TICK = 0.1;
   private static final double PHASE_WRAP = Math.PI * 2;
   private static final RenderType DEBUG_RAY_LAYER = RenderType.lines();
   private static final float NIGHT_WIND_BOOST = 1.1F;
   private static final long NIGHT_START_TICK = 13000L;
   private static final long NIGHT_END_TICK = 23000L;
   private static final long EXPOSURE_CACHE_TTL_MS = 20000L;
   private static final long EXPOSURE_CACHE_CLEANUP_MS = 5000L;
   private static final float WEATHER_SPEED_MULTIPLIER = 0.35F;
   private static final float RAIN_WEATHER_BOOST = 0.6F;
   private static final float HIT_WIND_BLEND_MIN = 0.12F;
   private static final float HIT_WIND_BLEND_APPLY_RATE_PER_TICK = 0.16F;
   private static final float HIT_WIND_BLEND_RELEASE_RATE_PER_TICK = 0.025F;
   private static final int SKYLIGHT_INDOOR_THRESHOLD = 4;
   private static final double RAYCAST_ADVANCE_EPSILON = 0.01;
   private static final float CONTRAPTION_MAX_TILT_DEGREES = 8.0F;
   private static final float CONTRAPTION_MIN_TILT_DEGREES = 4.0F;
   private static final float CONTRAPTION_TILT_REDUCTION_PER_CHAIN = 0.6F;
   private static final float DEFAULT_SNOW_WEATHER_BOOST = 0.1F;
   private static final Map<Level, SwingingLanternRenderer.WorldExposureCache> EXPOSURE_CACHES = new WeakHashMap<>();
   private static final float[] ADDON_WIND_DIRECTION = new float[3];
   private static final Vec3[] HORIZONTAL_DIRS = new Vec3[]{
      new Vec3(1.0, 0.0, 0.0), new Vec3(-1.0, 0.0, 0.0), new Vec3(0.0, 0.0, 1.0), new Vec3(0.0, 0.0, -1.0)
   };
   private static final double PHASE_WRAP_PERIODS = 20.0;
   private static final double PHASE_WRAP_RANGE = 125.66370614359172;
   private static final float[] HUNG_SEGMENT_SCRATCH = new float[3];
   private static final double[] CULL_BOX = new double[6];
   private static final double[] BLOCK_CELL = new double[]{0.0, 0.0, 0.0, 1.0, 1.0, 1.0};
   private static final Direction[] QUAD_FACES = new Direction[]{
      Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null
   };
   private static final Map<BakedModel, SwingingLanternRenderer.ModelExtent> MODEL_EXTENTS = new WeakHashMap<>();
   private static final Matrix4f CULL_ASSERT_ENTRY = new Matrix4f();
   private static double[] cullAssertBox;
   private static BlockPos cullAssertPos;

   public SwingingLanternRenderer(Context ctx) {
      this.blockRenderManager = ctx.getBlockRenderDispatcher();
      FancyWorldAnimationsCompat.claimLanterns();
   }

   public void render(BlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      Level world = entity.getLevel();
      AuroraWallLanterns.Info wall = AuroraWallLanterns.takeoverInfo(entity);
      MacawWallLanternDraw.Info macaws = wall == null ? MacawWallLanternDraw.info(entity) : null;
      int freeChainLinks = wall == null && macaws == null ? ClientFreeChains.linksAboveLowest(entity) : -1;
      LanternBodyProfile freeChainBody = freeChainLinks >= 0 ? freeChainBody(entity.getBlockState()) : null;
      boolean freeChain = freeChainBody != null;
      this.freeChainBeingDrawn = freeChain;
      this.macawsBeingDrawn = macaws != null;
      this.drawCulled = false;
      cullAssertBox = null;
      if (world != null && (wall != null || macaws != null || freeChain || isHangingLanternState(entity.getBlockState()))) {
         BlockPos pos = entity.getBlockPos();
         BlockState blockState = wall != null ? wall.lanternState() : entity.getBlockState();
         if (wall == null && blockState.hasProperty(LanternBlock.HANGING)) {
            blockState = (BlockState)blockState.setValue(LanternBlock.HANGING, true);
         }

         boolean virtualRenderWorld = isVirtualRenderWorld(world);
         boolean cullable = LanternDrawCull.isActive()
            && wall == null
            && macaws == null
            && !virtualRenderWorld
            && world == Minecraft.getInstance().level
            && vertexConsumers == mainPassBufferSource()
            && LanternDrawCull.isDrawnWhereItStands(pos);
         if ((virtualRenderWorld || LanternChainHelper.shouldHideStaticLanternEntirely(blockState))
            && (!cullable || !this.isMicroCopyOutsideView(pos, blockState))) {
            this.renderStaticLanternMicroscopically(blockState, matrices, vertexConsumers, light, overlay);
         }

         LanternConfig cfg = SwingingLanterns.CONFIG;
         long worldTime = world.getGameTime();
         float windSmoothing = Mth.clamp(cfg.windSmoothing, 0.0F, 1.0F);
         float directionalLean = Mth.clamp(cfg.windDirectionalLean, 0.0F, 2.0F);
         float rainGradient = world.getRainLevel(tickDelta);
         float thunderGradient = world.getThunderLevel(tickDelta);
         double renderTimeTicks = getRenderTimeTicks();
         SwingingLanternRenderer.ExposureState exposureState = updateWindExposure(
            world, pos, worldTime, renderTimeTicks, windSmoothing, rainGradient, thunderGradient
         );
         boolean followedByParticles = !freeChain && capturePoseForParticles(world, pos, entity.getBlockState(), matrices, virtualRenderWorld);
         boolean swingChains = LanternChainHelper.isChainAnimationEnabled();
         int chainCount = wall == null && macaws == null && swingChains
            ? (freeChain ? freeChainLinks : LanternChainHelper.countChainAbove(world, pos, 32, virtualRenderWorld))
            : 0;
         float chainSpeedScale = getChainSpeedScale(chainCount);
         float baseSpeed = Math.max(0.0F, cfg.speed);
         float speedMultiplier = exposureState.speedMultiplier * chainSpeedScale;
         double effectiveSpeed = baseSpeed * speedMultiplier;
         updateWindPhase(exposureState, renderTimeTicks, baseSpeed, speedMultiplier);
         float angle = (float)exposureState.windPhase + LanternPhaseOffset.forPosition(pos.getX(), pos.getY(), pos.getZ());
         float windFactor = getEffectiveWindFactor(world, exposureState) * (freeChain ? (float)freeChainBody.windResponse() : 1.0F);
         float dirX = exposureState.windDirX;
         float dirZ = exposureState.windDirZ;
         float leanFactor = exposureState.leanFactor;
         float chainLeanScale = getChainLeanScale(chainCount);
         float dirStrength = Mth.clamp((Math.abs(dirX) + Math.abs(dirZ)) * 0.5F, 0.0F, 1.0F);
         float windTiltX = Mth.sin(angle) * cfg.amplitudeX * windFactor;
         float windTiltZ = Mth.cos(angle * 0.85F + 1.2F) * cfg.amplitudeZ * windFactor;
         float windRotationFactor = windFactor * Mth.clamp(cfg.windRotationMultiplier, 0.0F, 2.0F);
         float windYaw = Mth.sin(angle * 0.5F + 0.8F) * cfg.yawAmplitude * windRotationFactor;
         float windSpin = Mth.sin(angle * 1.2F + 2.0F) * cfg.spinAmplitude * windRotationFactor;
         float yawRadians = (float)Math.toRadians(windYaw);
         float cosYaw = Mth.cos(yawRadians);
         float sinYaw = Mth.sin(yawRadians);
         float localDirX = dirX * cosYaw + dirZ * sinYaw;
         float localDirZ = -dirX * sinYaw + dirZ * cosYaw;
         float leanScale = directionalLean * leanFactor * chainLeanScale;
         if (leanFactor > 0.0F && dirStrength > 0.0F) {
            windTiltX += localDirZ * cfg.amplitudeX * windFactor * leanScale * dirStrength;
            windTiltZ -= localDirX * cfg.amplitudeZ * windFactor * leanScale * dirStrength;
         }

         if (chainCount > 0) {
            float chainTiltScale = getChainTiltScale(chainCount, cfg, windFactor, leanScale, dirStrength);
            windTiltX *= chainTiltScale;
            windTiltZ *= chainTiltScale;
         }

         LanternBodyProfile body = wall != null ? wall.body() : (macaws != null ? macaws.body() : (freeChain ? freeChainBody : LanternBodyProfile.HANGING));
         boolean physicsEnabled = false;
         float windSuppression = 0.0F;
         LanternCollisionPhysics.State collisionPhysics = (LanternCollisionPhysics.State)exposureState.collisionPhysics;
         LanternCollisionPhysics.setBody(collisionPhysics, body);
         LanternCollisionPhysics.setSwingListener(collisionPhysics, null, 0L);
         physicsEnabled = cfg.physicsEnabled;
         if (!physicsEnabled) {
            LanternCollisionPhysics.reset(collisionPhysics);
         }

         windSuppression = physicsEnabled ? Mth.clamp(collisionPhysics.windSuppression(), 0.0F, 1.0F) : 0.0F;
         float targetWindBlend = Mth.lerp(windSuppression, 1.0F, 0.12F);
         float windBlend = updateHitWindBlend(exposureState, renderTimeTicks, targetWindBlend);
         windTiltX *= windBlend;
         windTiltZ *= windBlend;
         windRotationFactor *= windBlend;
         windYaw = Mth.sin(angle * 0.5F + 0.8F) * cfg.yawAmplitude * windRotationFactor;
         windSpin = Mth.sin(angle * 1.2F + 2.0F) * cfg.spinAmplitude * windRotationFactor;
         float swingScale = getChainSwingScale(chainCount);
         float yawScale = Math.max(0.7F, swingScale);
         float spinScale = Math.max(0.6F, swingScale);
         float yaw = windYaw * yawScale;
         float proceduralTiltX = windTiltX * swingScale;
         float proceduralTiltZ = windTiltZ * swingScale;
         float physicsChainTiltX = 0.0F;
         float physicsChainTiltZ = 0.0F;
         float physicsTiltX = 0.0F;
         float physicsTiltZ = 0.0F;
         boolean movingFrameValid = false;
         if (physicsEnabled) {
            LanternCollisionPhysics.State collisionPhysicsx = (LanternCollisionPhysics.State)exposureState.collisionPhysics;
            LanternCollisionPhysics.setWindTarget(collisionPhysicsx, proceduralTiltX, proceduralTiltZ);
            if (virtualRenderWorld) {
               CreateCompatClientHelper.FrameSample frame = CreateCompatClientHelper.sampleFrame(
                  world, pos.getX() + 0.5, pos.getY() + chainCount + 1.0, pos.getZ() + 0.5, tickDelta
               );
               if (frame.valid()) {
                  movingFrameValid = true;
                  Vec3 worldPosition = frame.worldPosition();
                  Vec3 frameVelocity = frame.localContactPointVelocity();
                  Vec3 gravity = frame.localGravityDirection();
                  LanternCollisionPhysics.setMovingFrame(
                     collisionPhysicsx,
                     renderTimeTicks,
                     worldPosition.x,
                     worldPosition.y,
                     worldPosition.z,
                     frameVelocity.x,
                     frameVelocity.y,
                     frameVelocity.z,
                     gravity.x,
                     gravity.y,
                     gravity.z
                  );
                  LanternCollisionPhysics.setMovingFrameContext(collisionPhysicsx, world, frame.realWorld(), frame.entityId(), 1.0F);
                  double[] frameSpin = CreateCompatClientHelper.angularVelocityBody(world, frame.worldPosition(), 1.0F);
                  if (frameSpin != null) {
                     LanternCollisionPhysics.setMovingFrameSpin(collisionPhysicsx, frameSpin[0], frameSpin[1], frameSpin[2]);
                  }
               } else {
                  LanternCollisionPhysics.clearMovingFrame(collisionPhysicsx);
               }
            } else if (SableCompatClientHelper.isAvailable()) {
               SableCompatClientHelper.FrameSample frame = SableCompatClientHelper.sampleFrame(
                  entity, body.pivotX(pos.getX()), body.pivotY(pos.getY(), chainCount), body.pivotZ(pos.getZ()), tickDelta
               );
               if (frame.valid()) {
                  movingFrameValid = true;
                  Vec3 worldPosition = frame.worldPosition();
                  Vec3 frameVelocity = frame.localVelocity();
                  Vec3 gravity = frame.localGravityDown();
                  LanternCollisionPhysics.setMovingFrame(
                     collisionPhysicsx,
                     renderTimeTicks,
                     worldPosition.x,
                     worldPosition.y,
                     worldPosition.z,
                     frameVelocity.x,
                     frameVelocity.y,
                     frameVelocity.z,
                     gravity.x,
                     gravity.y,
                     gravity.z
                  );
                  LanternCollisionPhysics.setMovingFrameContext(collisionPhysicsx, null, world, -1, tickDelta);
                  Vec3 shipSpin = frame.localSpin();
                  if (shipSpin != null) {
                     LanternCollisionPhysics.setMovingFrameSpin(collisionPhysicsx, shipSpin.x, shipSpin.y, shipSpin.z);
                  }

                  LanternCollisionPhysics.setMovingFrameTransform(collisionPhysicsx, frame.transform());
               } else {
                  LanternCollisionPhysics.clearMovingFrame(collisionPhysicsx);
               }
            } else {
               LanternCollisionPhysics.clearMovingFrame(collisionPhysicsx);
            }

            LanternCollisionPhysics.setChainPushScale(collisionPhysicsx, getChainSwingScale(chainCount));
            LanternCollisionPhysics.updateFromEntityCollisions(world, pos, collisionPhysicsx, chainCount, renderTimeTicks, worldTime);
            if (movingFrameValid) {
               Minecraft attackClient = Minecraft.getInstance();
               if (attackClient != null && attackClient.player != null && LanternAttackClick.pending()) {
                  Vec3 attackEye = attackClient.player.getEyePosition();
                  Vec3 attackLook = attackClient.player.getViewVector(tickDelta);
                  double attackReach = 5.0;
                  if (attackClient.hitResult != null) {
                     double blocked = attackClient.hitResult.getLocation().distanceTo(attackEye);
                     if (blocked < attackReach) {
                        attackReach = blocked;
                     }
                  }

                  if (LanternCollisionPhysics.tryClaimLookRayHit(
                     collisionPhysicsx,
                     pos,
                     chainCount,
                     attackEye.x,
                     attackEye.y,
                     attackEye.z,
                     attackLook.x,
                     attackLook.y,
                     attackLook.z,
                     attackReach,
                     LanternAttackClick.knockbackLevel(),
                     worldTime
                  )) {
                     LanternAttackClick.claim();
                  }
               }
            }

            if (virtualRenderWorld) {
               CreateCompatClientHelper.ContraptionAttack attack = CreateCompatClientHelper.consumeContraptionAttackResult(world, pos, chainCount);
               if (attack != null) {
                  LanternCollisionPhysics.applyDirectionalHitImpulse(
                     collisionPhysicsx,
                     chainCount,
                     attack.localDirection().x,
                     attack.localDirection().y,
                     attack.localDirection().z,
                     attack.linkIndex(),
                     attack.linkOffset(),
                     attack.knockbackLevel(),
                     worldTime
                  );
               }
            }

            physicsChainTiltX = collisionPhysicsx.chainAngleX();
            physicsChainTiltZ = collisionPhysicsx.chainAngleZ();
            physicsTiltX = collisionPhysicsx.renderAngleX();
            physicsTiltZ = collisionPhysicsx.renderAngleZ();
         }

         float chainTiltX = physicsEnabled ? physicsChainTiltX : proceduralTiltX;
         float chainTiltZ = physicsEnabled ? physicsChainTiltZ : proceduralTiltZ;
         float tiltX = physicsEnabled ? physicsTiltX : proceduralTiltX;
         float tiltZ = physicsEnabled ? physicsTiltZ : proceduralTiltZ;
         float spin = windSpin * spinScale;
         if (virtualRenderWorld && !physicsEnabled) {
            chainTiltX = clampContraptionTilt(chainTiltX, chainCount);
            chainTiltZ = clampContraptionTilt(chainTiltZ, chainCount);
            tiltX = clampContraptionTilt(tiltX, chainCount);
            tiltZ = clampContraptionTilt(tiltZ, chainCount);
         }

         int previousCrumble = exposureState.lastCrumbleStage;
         int crumbleStage = -1;
         boolean crumbleFromOverlay = false;
         int maxStage = ModelBakery.DESTROY_TYPES.size();
         if (maxStage > 0) {
            int fallbackStage = getFallbackCrumbleStage(pos);
            if (fallbackStage >= 0) {
               crumbleStage = Mth.clamp(fallbackStage, 0, maxStage - 1);
            }
         }

         if (crumbleStage >= 0 && world instanceof ClientLevel clientWorld) {
            long time = clientWorld.getGameTime();
            if (crumbleStage != exposureState.lastCrumbleStage || time - exposureState.lastCrumbleParticleTick >= 4L) {
               spawnHitParticle(clientWorld, pos);
               exposureState.lastCrumbleParticleTick = time;
            }
         }

         exposureState.lastCrumbleStage = crumbleStage;
         if (physicsEnabled && !virtualRenderWorld) {
            LanternCollisionPhysics.State collisionPhysicsx = (LanternCollisionPhysics.State)exposureState.collisionPhysics;
            LanternCollisionPhysics.applyBlockHitImpulse(collisionPhysicsx, pos, chainCount, previousCrumble, crumbleStage, worldTime);
         }

         if (LanternDebugTracker.isOverlayEnabled()) {
            boolean targeted = false;
            if (world instanceof ClientLevel) {
               Minecraft client = Minecraft.getInstance();
               if (client.hitResult instanceof BlockHitResult blockHit) {
                  targeted = blockHit.getBlockPos().equals(pos);
               }
            }

            boolean snowActiveForDebug = rainGradient > 0.0F && isSnowingAt(world, pos);
            boolean thunderActive = thunderGradient > 0.0F && !snowActiveForDebug;
            LanternConfig.WeatherEffectMode weatherMode = cfg.weatherEffectMode == null ? LanternConfig.WeatherEffectMode.OUTDOOR_ONLY : cfg.weatherEffectMode;
            int skylightLevel = -1;
            if (world.dimensionType().hasSkyLight()) {
               skylightLevel = world.getBrightness(LightLayer.SKY, pos);
            }

            boolean skylightCheckEnabled = cfg == null || cfg.windSkylightCheck;
            boolean skylightIndoors = skylightCheckEnabled && skylightLevel >= 0 && skylightLevel < 4;
            float rawOpenness = Mth.clamp(exposureState.debugOpenness, 0.0F, 1.0F);
            boolean outdoors = rawOpenness > 0.0F;
            boolean moveIndoors = cfg.windMoveIndoors;
            boolean applyIndoorSettings = moveIndoors && !outdoors;
            float indoorIntensity = Mth.clamp(cfg.windIndoorIntensity, 0.0F, 2.0F);
            float indoorSpeed = Mth.clamp(cfg.windIndoorSpeed, 0.0F, 2.0F);
            boolean weatherBoostIndoors = cfg.windWeatherBoostIndoors;
            boolean rainActive = rainGradient > 0.0F;
            boolean snowActive = snowActiveForDebug;
            boolean hasCrumblingOverlay = false;
            boolean breakingState = crumbleStage >= 0;
            LanternDebugTracker.pushSample(
               world,
               pos,
               angle,
               tiltX,
               tiltZ,
               yaw,
               spin,
               exposureState.windExposure,
               exposureState.exposureTarget,
               exposureState.debugOpenness,
               exposureState.weatherBoost,
               exposureState.windDirX,
               exposureState.windDirZ,
               exposureState.leanFactor,
               directionalLean,
               baseSpeed,
               speedMultiplier,
               exposureState.targetSpeedMultiplier * chainSpeedScale,
               (float)effectiveSpeed,
               exposureState.debugOriginClearCount,
               exposureState.debugFloorClearCount,
               exposureState.debugHasFloor,
               exposureState.debugUsedFloorRays,
               exposureState.debugRaycastLength,
               exposureState.debugDownRayLength,
               exposureState.debugFloorHitY,
               exposureState.debugHasSkyLight,
               exposureState.debugSkylightBlocked,
               thunderActive,
               rainActive,
               snowActive,
               weatherMode,
               moveIndoors,
               outdoors,
               applyIndoorSettings,
               indoorIntensity,
               indoorSpeed,
               weatherBoostIndoors,
               skylightLevel,
               skylightCheckEnabled,
               skylightIndoors,
               targeted,
               hasCrumblingOverlay,
               crumbleStage,
               breakingState,
               crumbleFromOverlay
            );
         }

         Object renderPhysicsState = physicsEnabled ? exposureState.collisionPhysics : null;
         if (cullable && !movingFrameValid && this.isOutsideView(world, pos, blockState, body, chainCount, renderPhysicsState, matrices)) {
            if (!followedByParticles) {
               return;
            }

            this.drawCulled = true;
         }

         if (chainCount > 0) {
            this.renderChainAndLantern(
               blockState,
               pos,
               world,
               matrices,
               vertexConsumers,
               light,
               overlay,
               chainCount,
               renderPhysicsState,
               yaw,
               chainTiltX,
               chainTiltZ,
               tiltX,
               tiltZ,
               spin,
               crumbleStage,
               movingFrameValid
            );
         } else {
            if (macaws != null) {
               if (!this.drawCulled) {
                  this.renderMacawsModel(macaws.split() ? macaws.bracket() : macaws.whole(), blockState, matrices, vertexConsumers, light, overlay);
               }

               if (!macaws.split()) {
                  return;
               }
            }

            float pivotX = (float)body.pivotOffsetX();
            float pivotY = (float)body.pivotOffsetY();
            float pivotZ = (float)body.pivotOffsetZ();
            matrices.pushPose();
            matrices.translate(pivotX, pivotY, pivotZ);
            applyContraptionGravityCorrection(world, movingFrameValid, matrices);
            if ((physicsEnabled ? exposureState.collisionPhysics : null) instanceof LanternCollisionPhysics.State solvedPose
               && solvedPose.renderSegmentCount() >= 1) {
               applySolvedSegmentRotation(
                  matrices,
                  new Quaternionf(),
                  solvedPose.renderSegmentEndX(0) - solvedPose.renderSegmentStartX(0),
                  solvedPose.renderSegmentEndY(0) - solvedPose.renderSegmentStartY(0),
                  solvedPose.renderSegmentEndZ(0) - solvedPose.renderSegmentStartZ(0)
               );
               matrices.mulPose(Axis.YP.rotationDegrees(yaw));
            } else {
               matrices.mulPose(Axis.YP.rotationDegrees(yaw));
               matrices.mulPose(Axis.ZP.rotationDegrees(tiltZ));
               matrices.mulPose(Axis.XP.rotationDegrees(tiltX));
            }

            matrices.mulPose(Axis.YP.rotationDegrees(spin));
            if (wall != null) {
               LanternParticlePosePublisher.publishBodyAboutPivot(matrices.last().pose(), pivotX, pivotY, pivotZ);
               matrices.mulPose(Axis.YN.rotationDegrees(wall.modelYawDegrees()));
               matrices.translate(-0.5F, -wall.modelDrop(), -0.5F);
            } else {
               matrices.translate(-pivotX, -pivotY, -pivotZ);
               matrices.translate(0.0F, this.bodyLift(), 0.0F);
            }

            if (macaws != null) {
               if (!this.drawCulled) {
                  this.renderMacawsModel(macaws.lantern(), blockState, matrices, vertexConsumers, light, overlay);
               }
            } else {
               this.renderLanternBlock(blockState, pos, world, matrices, vertexConsumers, light, overlay);
            }

            this.renderCrumblingOverlay(blockState, pos, world, matrices, vertexConsumers, crumbleStage);
            matrices.popPose();
         }
      } else {
         if (world != null) {
            clearExposureState(world, entity.getBlockPos());
         }
      }
   }

   private static boolean isHangingLanternState(BlockState state) {
      return LanternChainHelper.isSupportedHangingLantern(state);
   }

   private static LanternBodyProfile freeChainBody(BlockState state) {
      SwingingType<?> type = AddonBodies.activeChainType(state);
      return type == null ? null : AddonBodies.chainProfile(type, state);
   }

   private float bodyLift() {
      return !this.freeChainBeingDrawn && !this.macawsBeingDrawn ? 0.03125F : 0.0F;
   }

   private void renderMacawsModel(BakedModel model, BlockState state, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      if (model != null) {
         BufferSource immediate = mainPassBufferSource();
         MultiBufferSource target = (MultiBufferSource)(immediate == null ? vertexConsumers : immediate);
         VertexConsumer vertexConsumer = target.getBuffer(ItemBlockRenderTypes.getRenderType(state, false));
         this.blockRenderManager.getModelRenderer().renderModel(matrices.last(), vertexConsumer, state, model, 1.0F, 1.0F, 1.0F, light, overlay);
      }
   }

   public static boolean driveAddonBody(
      BlockEntity entity, LanternBodyProfile body, SwingListener listener, float tickDelta, AddonSwingPose pose, int hungLinks
   ) {
      Level world = entity.getLevel();
      if (world != null && body != null && !isVirtualRenderWorld(world)) {
         BlockPos pos = entity.getBlockPos();
         LanternConfig cfg = SwingingLanterns.CONFIG;
         int links = Math.max(0, hungLinks);
         long worldTime = world.getGameTime();
         double renderTimeTicks = getRenderTimeTicks();
         SwingingLanternRenderer.ExposureState exposureState = updateWindExposure(
            world, pos, worldTime, renderTimeTicks, Mth.clamp(cfg.windSmoothing, 0.0F, 1.0F), world.getRainLevel(tickDelta), world.getThunderLevel(tickDelta)
         );
         updateWindPhase(
            exposureState, renderTimeTicks, Math.max(0.0F, cfg.speed), exposureState.speedMultiplier * getChainSpeedScale(links) * body.timeScale()
         );
         float angle = (float)exposureState.windPhase + LanternPhaseOffset.forPosition(pos.getX(), pos.getY(), pos.getZ());
         float windFactor = getEffectiveWindFactor(world, exposureState) * (float)body.windResponse();
         float tiltX = Mth.sin(angle) * cfg.amplitudeX * windFactor;
         float tiltZ = Mth.cos(angle * 0.85F + 1.2F) * cfg.amplitudeZ * windFactor;
         float dirX = exposureState.windDirX;
         float dirZ = exposureState.windDirZ;
         float dirStrength = Mth.clamp((Math.abs(dirX) + Math.abs(dirZ)) * 0.5F, 0.0F, 1.0F);
         float leanScale = Mth.clamp(cfg.windDirectionalLean, 0.0F, 2.0F) * exposureState.leanFactor * getChainLeanScale(links);
         if (exposureState.leanFactor > 0.0F && dirStrength > 0.0F) {
            tiltX += dirZ * cfg.amplitudeX * windFactor * leanScale * dirStrength;
            tiltZ -= dirX * cfg.amplitudeZ * windFactor * leanScale * dirStrength;
         }

         if (links > 0) {
            float chainScale = getChainTiltScale(links, cfg, windFactor, leanScale, dirStrength) * getChainSwingScale(links);
            tiltX *= chainScale;
            tiltZ *= chainScale;
         }

         boolean physicsEnabled = false;
         float windSuppression = 0.0F;
         LanternCollisionPhysics.State collisionPhysics = null;
         collisionPhysics = (LanternCollisionPhysics.State)exposureState.collisionPhysics;
         LanternCollisionPhysics.setBody(collisionPhysics, body);
         LanternCollisionPhysics.setSwingListener(collisionPhysics, listener, pos.asLong());
         LanternCollisionPhysics.setChainPushScale(collisionPhysics, links > 0 ? getChainSwingScale(links) : 1.0F);
         LanternCollisionPhysics.setStruckTwist(collisionPhysics, (float)body.twist(), body.pivotX(pos.getX()), body.pivotZ(pos.getZ()));
         physicsEnabled = cfg.physicsEnabled;
         if (!physicsEnabled) {
            LanternCollisionPhysics.reset(collisionPhysics);
         }

         windSuppression = physicsEnabled ? Mth.clamp(collisionPhysics.windSuppression(), 0.0F, 1.0F) : 0.0F;
         float windBlend = updateHitWindBlend(exposureState, renderTimeTicks, Mth.lerp(windSuppression, 1.0F, 0.12F));
         tiltX *= windBlend;
         tiltZ *= windBlend;
         float twistRadians = body.twist() > 0.0
            ? (float)Math.toRadians(
               (Mth.sin(angle * 0.5F + 0.8F) * cfg.yawAmplitude + Mth.sin(angle * 1.2F + 2.0F) * cfg.spinAmplitude)
                  * windFactor
                  * Mth.clamp(cfg.windRotationMultiplier, 0.0F, 2.0F)
                  * windBlend
                  * (float)body.twist()
            )
            : 0.0F;
         if (physicsEnabled && body.twist() > 0.0) {
            twistRadians += LanternCollisionPhysics.struckTwist(collisionPhysics, renderTimeTicks);
         }

         float pivotX = (float)body.pivotOffsetX();
         float pivotY = (float)body.pivotOffsetY();
         float pivotZ = (float)body.pivotOffsetZ();
         if (physicsEnabled) {
            LanternCollisionPhysics.setWindTarget(collisionPhysics, tiltX, tiltZ);
            LanternCollisionPhysics.clearMovingFrame(collisionPhysics);
            LanternCollisionPhysics.updateFromEntityCollisions(world, pos, collisionPhysics, links, renderTimeTicks, worldTime);
            int previousCrumble = exposureState.lastCrumbleStage;
            int crumbleStage = getFallbackCrumbleStage(pos);
            exposureState.lastCrumbleStage = crumbleStage;
            LanternCollisionPhysics.applyBlockHitImpulse(collisionPhysics, pos, links, previousCrumble, crumbleStage, worldTime);
            if (links > 0) {
               hungPoseFromPhysics(world, pos, collisionPhysics, links, body, pose);
               return withTwist(pose, twistRadians);
            }

            float directionX = collisionPhysics.renderSegmentEndX(0) - collisionPhysics.renderSegmentStartX(0);
            float directionY = collisionPhysics.renderSegmentEndY(0) - collisionPhysics.renderSegmentStartY(0);
            float directionZ = collisionPhysics.renderSegmentEndZ(0) - collisionPhysics.renderSegmentStartZ(0);
            float lengthSquared = directionX * directionX + directionY * directionY + directionZ * directionZ;
            if (collisionPhysics.renderSegmentCount() >= 1 && Float.isFinite(lengthSquared) && lengthSquared > 1.0E-8F) {
               float inverseLength = Mth.invSqrt(lengthSquared);
               pose.set(pivotX, pivotY, pivotZ, directionX * inverseLength, directionY * inverseLength, directionZ * inverseLength);
            } else {
               pose.set(pivotX, pivotY, pivotZ, 0.0F, -1.0F, 0.0F);
            }

            return withTwist(pose, twistRadians);
         } else {
            float[] direction = ADDON_WIND_DIRECTION;
            AddonSwingMath.windDirection(tiltX, tiltZ, body.hingeX(), body.hingeZ(), body.maxAngleRadians(), direction);
            if (links > 0) {
               pose.set(pivotX, (float)body.ownPivotOffsetY(), pivotZ, direction[0], direction[1], direction[2]);
               rigidHungPose(world, pos, links, (float)body.hangerLength(), pose);
            } else {
               pose.set(pivotX, pivotY, pivotZ, direction[0], direction[1], direction[2]);
            }

            return withTwist(pose, twistRadians);
         }
      } else {
         return false;
      }
   }

   private static boolean withTwist(AddonSwingPose pose, float twistRadians) {
      pose.twistRadians = twistRadians;
      return true;
   }

   private static void hungPoseFromPhysics(
      Level world, BlockPos pos, LanternCollisionPhysics.State physics, int links, LanternBodyProfile body, AddonSwingPose pose
   ) {
      float originX = (float)body.pivotOffsetX();
      float originY = (float)body.pivotOffsetY() + links;
      float originZ = (float)body.pivotOffsetZ();
      pose.set((float)body.pivotOffsetX(), (float)body.ownPivotOffsetY(), (float)body.pivotOffsetZ(), 0.0F, -1.0F, 0.0F);
      if (physics.renderSegmentCount() < links + 1) {
         rigidHungPose(world, pos, links, (float)body.hangerLength(), pose);
      } else {
         pose.links(links);
         float[] unit = HUNG_SEGMENT_SCRATCH;

         for (int index = 0; index < links; index++) {
            segmentDirection(physics, index, unit);
            pose.link(
               index,
               originX + physics.renderSegmentStartX(index),
               originY + physics.renderSegmentStartY(index),
               originZ + physics.renderSegmentStartZ(index),
               unit[0],
               unit[1],
               unit[2]
            );
         }

         segmentDirection(physics, links, unit);
         pose.directionX = unit[0];
         pose.directionY = unit[1];
         pose.directionZ = unit[2];
         pose.attachAt(originX + physics.renderSegmentStartX(links), originY + physics.renderSegmentStartY(links), originZ + physics.renderSegmentStartZ(links));
         fillHungLinkLooks(world, pos, links, pose);
      }
   }

   private static void segmentDirection(LanternCollisionPhysics.State physics, int segment, float[] out) {
      float x = physics.renderSegmentEndX(segment) - physics.renderSegmentStartX(segment);
      float y = physics.renderSegmentEndY(segment) - physics.renderSegmentStartY(segment);
      float z = physics.renderSegmentEndZ(segment) - physics.renderSegmentStartZ(segment);
      float lengthSquared = x * x + y * y + z * z;
      if (Float.isFinite(lengthSquared) && !(lengthSquared < 1.0E-8F)) {
         float inverse = 1.0F / (float)Math.sqrt(lengthSquared);
         out[0] = x * inverse;
         out[1] = y * inverse;
         out[2] = z * inverse;
      } else {
         out[0] = 0.0F;
         out[1] = -1.0F;
         out[2] = 0.0F;
      }
   }

   private static void rigidHungPose(Level world, BlockPos pos, int links, float hanger, AddonSwingPose pose) {
      float dx = pose.directionX;
      float dy = pose.directionY;
      float dz = pose.directionZ;
      float originX = pose.pivotX;
      float originY = pose.pivotY + hanger + links;
      float originZ = pose.pivotZ;
      pose.links(links);

      for (int index = 0; index < links; index++) {
         pose.link(index, originX + dx * index, originY + dy * index, originZ + dz * index, dx, dy, dz);
      }

      float reach = links + hanger;
      pose.attachAt(originX + dx * reach, originY + dy * reach, originZ + dz * reach);
      fillHungLinkLooks(world, pos, links, pose);
   }

   private static void fillHungLinkLooks(Level world, BlockPos pos, int links, AddonSwingPose pose) {
      for (int index = 0; index < links; index++) {
         BlockPos chainPos = pos.above(links - index);
         pose.linkState[index] = world.getBlockState(chainPos);
         pose.linkLight[index] = LevelRenderer.getLightColor(world, chainPos);
      }
   }

   public boolean shouldRenderOffScreen(BlockEntity blockEntity) {
      return true;
   }

   public int getViewDistance() {
      int viewDistanceChunks = Minecraft.getInstance().options.getEffectiveRenderDistance();
      double loadedChunkCornerDistance = (viewDistanceChunks + 1) * 16.0 * Math.sqrt(2.0);
      return Math.max(64, (int)Math.ceil(loadedChunkCornerDistance) + 32);
   }

   private static void spawnHitParticle(ClientLevel world, BlockPos pos) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         client.particleEngine.crack(pos, Direction.getRandom(world.getRandom()));
      }
   }

   private void renderCrumblingOverlay(BlockState state, BlockPos pos, Level world, PoseStack matrices, MultiBufferSource vertexConsumers, int stage) {
      if (stage >= 0 && world != null && !this.drawCulled) {
         int maxStage = ModelBakery.DESTROY_TYPES.size();
         if (maxStage != 0) {
            int clampedStage = Mth.clamp(stage, 0, maxStage - 1);
            RenderType renderLayer = (RenderType)ModelBakery.DESTROY_TYPES.get(clampedStage);
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(renderLayer);
            ClientLanternRenderHelper.withFullSizeLanternRender(() -> {
               if (state.getRenderShape() == RenderShape.MODEL) {
                  this.blockRenderManager.renderBreakingTexture(state, pos, world, matrices, vertexConsumer);
               } else {
                  this.renderDamageModel(state, pos, world, matrices, vertexConsumer);
               }
            });
         }
      }
   }

   private void renderDamageModel(BlockState state, BlockPos pos, Level world, PoseStack matrices, VertexConsumer vertexConsumer) {
      BakedModel model = this.blockRenderManager.getBlockModel(state);
      long seed = state.getSeed(pos);
      this.blockRenderManager
         .getModelRenderer()
         .tesselateBlock(world, model, state, pos, matrices, vertexConsumer, true, DAMAGE_RANDOM, seed, OverlayTexture.NO_OVERLAY);
   }

   private void renderChainAndLantern(
      BlockState lanternState,
      BlockPos lanternPos,
      Level world,
      PoseStack matrices,
      MultiBufferSource vertexConsumers,
      int light,
      int overlay,
      int chainCount,
      Object physicsStateObject,
      float yaw,
      float chainTiltX,
      float chainTiltZ,
      float lanternTiltX,
      float lanternTiltZ,
      float spin,
      int crumbleStage,
      boolean movingFrameValid
   ) {
      if (world != null && lanternPos != null) {
         if (physicsStateObject instanceof LanternCollisionPhysics.State physicsState && physicsState.renderSegmentCount() >= chainCount + 1) {
            this.renderPhysicsChainAndLantern(
               lanternState,
               lanternPos,
               world,
               matrices,
               vertexConsumers,
               light,
               overlay,
               chainCount,
               physicsStateObject,
               yaw,
               spin,
               crumbleStage,
               movingFrameValid
            );
         } else {
            float prevChainFactor = 0.0F;
            float prevLanternFactor = 0.0F;
            matrices.pushPose();
            matrices.translate(0.5F, 1.0F + chainCount, 0.5F);
            applyContraptionGravityCorrection(world, movingFrameValid, matrices);
            float lanternOffsetTiltX = lanternTiltX - chainTiltX;
            float lanternOffsetTiltZ = lanternTiltZ - chainTiltZ;

            for (int index = chainCount - 1; index >= 0; index--) {
               float t = (float)(chainCount - index) / chainCount;
               t = Mth.clamp(t, 0.0F, 1.0F);
               float chainFactor = getChainBendFactor(t, chainCount);
               float lanternFactor = getLanternOffsetBendFactor(t, chainCount);
               float deltaChainFactor = chainFactor - prevChainFactor;
               float deltaLanternFactor = lanternFactor - prevLanternFactor;
               prevChainFactor = chainFactor;
               prevLanternFactor = lanternFactor;
               if (deltaChainFactor != 0.0F || deltaLanternFactor != 0.0F) {
                  float stepTiltZ = chainTiltZ * deltaChainFactor + lanternOffsetTiltZ * deltaLanternFactor;
                  float stepTiltX = chainTiltX * deltaChainFactor + lanternOffsetTiltX * deltaLanternFactor;
                  float stepYaw = yaw * deltaChainFactor;
                  float stepSpin = spin * deltaChainFactor;
                  matrices.mulPose(Axis.YP.rotationDegrees(stepYaw));
                  matrices.mulPose(Axis.ZP.rotationDegrees(stepTiltZ));
                  matrices.mulPose(Axis.XP.rotationDegrees(stepTiltX));
                  matrices.mulPose(Axis.YP.rotationDegrees(stepSpin));
               }

               BlockPos chainPos = lanternPos.above(index + 1);
               BlockState chainState = getChainRenderState(world, chainPos);
               if (!this.drawCulled && LanternChainHelper.isVerticalChain(chainState)) {
                  matrices.pushPose();
                  matrices.translate(-0.5F, -1.0F, -0.5F);
                  int chainLight = LevelRenderer.getLightColor(world, chainState, chainPos);
                  this.renderAnimatedChainBlock(chainState, chainPos, world, matrices, vertexConsumers, chainLight, overlay);
                  matrices.popPose();
               }

               matrices.translate(0.0F, -1.0F, 0.0F);
            }

            float remainingLanternFactor = Math.max(0.0F, 1.0F - prevLanternFactor);
            if (remainingLanternFactor > 1.0E-4F) {
               if (Math.abs(lanternOffsetTiltZ) > 1.0E-4F) {
                  matrices.mulPose(Axis.ZP.rotationDegrees(lanternOffsetTiltZ * remainingLanternFactor));
               }

               if (Math.abs(lanternOffsetTiltX) > 1.0E-4F) {
                  matrices.mulPose(Axis.XP.rotationDegrees(lanternOffsetTiltX * remainingLanternFactor));
               }
            }

            matrices.pushPose();
            matrices.translate(-0.5F, -1.0F, -0.5F);
            matrices.translate(0.0F, this.bodyLift(), 0.0F);
            this.renderLanternBlock(lanternState, lanternPos, world, matrices, vertexConsumers, light, overlay);
            this.renderCrumblingOverlay(lanternState, lanternPos, world, matrices, vertexConsumers, crumbleStage);
            matrices.popPose();
            matrices.popPose();
         }
      }
   }

   private void renderPhysicsChainAndLantern(
      BlockState lanternState,
      BlockPos lanternPos,
      Level world,
      PoseStack matrices,
      MultiBufferSource vertexConsumers,
      int light,
      int overlay,
      int chainCount,
      Object physicsStateObject,
      float yaw,
      float spin,
      int crumbleStage,
      boolean movingFrameValid
   ) {
      if (physicsStateObject instanceof LanternCollisionPhysics.State physicsState) {
         matrices.pushPose();
         matrices.translate(0.5F, 1.0F + chainCount, 0.5F);
         applyContraptionGravityCorrection(world, movingFrameValid, matrices);
         Quaternionf segmentRotation = new Quaternionf();

         for (int segment = this.drawCulled ? chainCount : 0; segment < chainCount; segment++) {
            float startX = physicsState.renderSegmentStartX(segment);
            float startY = physicsState.renderSegmentStartY(segment);
            float startZ = physicsState.renderSegmentStartZ(segment);
            float directionX = physicsState.renderSegmentEndX(segment) - startX;
            float directionY = physicsState.renderSegmentEndY(segment) - startY;
            float directionZ = physicsState.renderSegmentEndZ(segment) - startZ;
            BlockPos chainPos = lanternPos.above(chainCount - segment);
            BlockState chainState = getChainRenderState(world, chainPos);
            if (LanternChainHelper.isVerticalChain(chainState)) {
               matrices.pushPose();
               matrices.translate(startX, startY, startZ);
               applySolvedSegmentRotation(matrices, segmentRotation, directionX, directionY, directionZ);
               float twistFactor = getChainBendFactor((float)(segment + 1) / chainCount, chainCount);
               matrices.mulPose(Axis.YP.rotationDegrees((yaw + spin) * twistFactor));
               matrices.translate(-0.5F, -1.0F, -0.5F);
               int chainLight = LevelRenderer.getLightColor(world, chainState, chainPos);
               this.renderAnimatedChainBlock(chainState, chainPos, world, matrices, vertexConsumers, chainLight, overlay);
               matrices.popPose();
            }
         }

         int lanternSegment = chainCount;
         float startX = physicsState.renderSegmentStartX(lanternSegment);
         float startY = physicsState.renderSegmentStartY(lanternSegment);
         float startZ = physicsState.renderSegmentStartZ(lanternSegment);
         float directionX = physicsState.renderSegmentEndX(lanternSegment) - startX;
         float directionY = physicsState.renderSegmentEndY(lanternSegment) - startY;
         float directionZ = physicsState.renderSegmentEndZ(lanternSegment) - startZ;
         matrices.pushPose();
         matrices.translate(startX, startY, startZ);
         applySolvedSegmentRotation(matrices, segmentRotation, directionX, directionY, directionZ);
         matrices.mulPose(Axis.YP.rotationDegrees(yaw + spin));
         matrices.translate(-0.5F, -1.0F, -0.5F);
         matrices.translate(0.0F, this.bodyLift(), 0.0F);
         this.renderLanternBlock(lanternState, lanternPos, world, matrices, vertexConsumers, light, overlay);
         this.renderCrumblingOverlay(lanternState, lanternPos, world, matrices, vertexConsumers, crumbleStage);
         matrices.popPose();
         matrices.popPose();
      }
   }

   private static void applySolvedSegmentRotation(PoseStack matrices, Quaternionf rotation, float directionX, float directionY, float directionZ) {
      float lengthSquared = directionX * directionX + directionY * directionY + directionZ * directionZ;
      if (Float.isFinite(lengthSquared) && !(lengthSquared < 1.0E-8F)) {
         float inverseLength = Mth.invSqrt(lengthSquared);
         rotation.identity().rotationTo(0.0F, -1.0F, 0.0F, directionX * inverseLength, directionY * inverseLength, directionZ * inverseLength);
         matrices.mulPose(rotation);
      }
   }

   private static float getEffectiveWindFactor(Level world, SwingingLanternRenderer.ExposureState exposureState) {
      float windFactor = exposureState.windExposure * exposureState.weatherBoost;
      return isVirtualRenderWorld(world) ? Math.max(windFactor, 1.0F) : windFactor;
   }

   private static BlockState getChainRenderState(Level world, BlockPos chainPos) {
      BlockState state = world.getBlockState(chainPos);
      return isVirtualRenderWorld(world) ? LanternChainHelper.asVerticalChain(state) : state;
   }

   private static boolean isVirtualRenderWorld(Level world) {
      if (world == null) {
         return false;
      } else {
         String className = world.getClass().getName();
         if (!className.contains("VirtualRenderWorld") && !className.contains("SubLevel")) {
            Minecraft client = Minecraft.getInstance();
            return client != null && client.level != null && world != client.level && world.isClientSide();
         } else {
            return true;
         }
      }
   }

   private static float clampContraptionTilt(float tilt, int chainCount) {
      float limit = Mth.clamp(8.0F - Math.max(0, chainCount) * 0.6F, 4.0F, 8.0F);
      return Mth.clamp(tilt, -limit, limit);
   }

   private static void applyContraptionGravityCorrection(Level world, boolean movingFrameValid, PoseStack matrices) {
      if (isVirtualRenderWorld(world) && (!SwingingLanterns.CONFIG.physicsEnabled || !movingFrameValid)) {
         Quaternionf correction = getContraptionGravityCorrection(matrices);
         if (correction != null) {
            matrices.mulPose(correction);
         }
      }
   }

   private static Quaternionf getContraptionGravityCorrection(PoseStack matrices) {
      Matrix3f normal = new Matrix3f(matrices.last().normal());
      if (Math.abs(normal.determinant()) < 1.0E-6F) {
         return null;
      } else {
         normal.invert();
         Vector3f localDown = normal.transform(new Vector3f(0.0F, -1.0F, 0.0F));
         float lengthSquared = localDown.lengthSquared();
         if (Float.isFinite(lengthSquared) && !(lengthSquared < 1.0E-6F)) {
            localDown.normalize();
            return -localDown.y() > 0.9995F ? null : new Quaternionf().rotationTo(0.0F, -1.0F, 0.0F, localDown.x(), localDown.y(), localDown.z());
         } else {
            return null;
         }
      }
   }

   private static float smoothStep(float t) {
      return t * t * (3.0F - 2.0F * t);
   }

   private static float getChainBendFactor(float t, int chainCount) {
      float eased = smoothStep(t);
      float longChain = getRenderLongChainFactor(chainCount);
      float exponent = Mth.lerp(longChain, 1.45F, 1.05F);
      float shaped = (float)Math.pow(eased, exponent);
      return Mth.clamp(shaped, 0.0F, 1.0F);
   }

   private static float getLanternOffsetBendFactor(float t, int chainCount) {
      float eased = smoothStep(t);
      float longChain = getRenderLongChainFactor(chainCount);
      float exponent = Mth.lerp(longChain, 2.4F, 1.85F);
      float shaped = (float)Math.pow(eased, exponent);
      return Mth.clamp(shaped, 0.0F, 1.0F);
   }

   private static float getRenderLongChainFactor(int chainCount) {
      float value = (Math.max(0, chainCount) - 3.0F) / 8.0F;
      return Mth.clamp(value, 0.0F, 1.0F);
   }

   private static float updateHitWindBlend(SwingingLanternRenderer.ExposureState state, double renderTimeTicks, float targetBlend) {
      float clampedTarget = Mth.clamp(targetBlend, 0.12F, 1.0F);
      if (Double.isNaN(state.lastHitWindBlendTime)) {
         state.lastHitWindBlendTime = renderTimeTicks;
         state.hitWindBlend = clampedTarget;
         return clampedTarget;
      }

      double deltaTicks = renderTimeTicks - state.lastHitWindBlendTime;
      if (deltaTicks < 0.0) {
         deltaTicks = 0.0;
      } else if (deltaTicks > 10.0) {
         deltaTicks = 10.0;
      }

      state.lastHitWindBlendTime = renderTimeTicks;
      float current = Mth.clamp(state.hitWindBlend, 0.12F, 1.0F);
      if (!(Math.abs(clampedTarget - current) <= 1.0E-4F) && !(deltaTicks <= 0.0)) {
         float rate = clampedTarget < current ? 0.16F : 0.025F;
         float maxStep = rate * (float)deltaTicks;
         float next;
         if (clampedTarget < current) {
            next = Math.max(clampedTarget, current - maxStep);
         } else {
            next = Math.min(clampedTarget, current + maxStep);
         }

         state.hitWindBlend = next;
         return next;
      } else {
         state.hitWindBlend = clampedTarget;
         return clampedTarget;
      }
   }

   private static boolean capturePoseForParticles(Level world, BlockPos pos, BlockState cachedState, PoseStack matrices, boolean virtualRenderWorld) {
      Minecraft client = Minecraft.getInstance();
      if (!virtualRenderWorld
         && client != null
         && world == client.level
         && client.player != null
         && LanternParticlePosePublisher.withinAnimateTickReach(
            pos.getX(), pos.getY(), pos.getZ(), client.player.getBlockX(), client.player.getBlockY(), client.player.getBlockZ()
         )) {
         LanternParticlePosePublisher.captureEntry(world, pos.asLong(), cachedState.getBlock(), world.getGameTime(), matrices.last().pose());
         return true;
      } else {
         LanternParticlePosePublisher.cancelEntry();
         return false;
      }
   }

   private void renderLanternBlock(BlockState state, BlockPos pos, Level world, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      if (this.freeChainBeingDrawn) {
         this.renderAnimatedChainBlock(state, pos, world, matrices, vertexConsumers, light, overlay);
         ShineBloomCompat.flush();
      } else {
         LanternParticlePosePublisher.publishBody(matrices.last().pose());
         if (!this.drawCulled) {
            if (LanternDrawCull.ASSERT) {
               this.checkCullAssert(matrices, state, "body");
            }

            BufferSource immediate = mainPassBufferSource();
            if (ShineBloomCompat.tessellate(this.blockRenderManager, state, pos, world, matrices, immediate, overlay)) {
               ShineBloomCompat.flush();
            } else {
               MultiBufferSource target = (MultiBufferSource)(immediate == null ? vertexConsumers : immediate);
               if (!this.renderBlockModelWithItemIdentity(state, matrices, target, light, overlay)) {
                  this.renderLanternModelDirect(state, matrices, target, light, overlay);
               }
            }
         }
      }
   }

   private static BufferSource mainPassBufferSource() {
      Minecraft client = Minecraft.getInstance();
      if (client == null) {
         return null;
      } else {
         RenderBuffers clientBuffers = client.renderBuffers();
         if (clientBuffers == null) {
            return null;
         } else {
            return client.levelRenderer instanceof WorldRendererAccessor accessor && accessor.swinginglanterns$getBufferBuilders() != clientBuffers
               ? null
               : clientBuffers.bufferSource();
         }
      }
   }

   private void renderAnimatedChainBlock(
      BlockState state, BlockPos pos, Level world, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay
   ) {
      if (!this.drawCulled) {
         if (LanternDrawCull.ASSERT) {
            this.checkCullAssert(matrices, state, this.freeChainBeingDrawn ? "free chain body or link" : "link");
         }

         BufferSource immediate = mainPassBufferSource();
         if (!ShineBloomCompat.tessellate(this.blockRenderManager, state, pos, world, matrices, immediate, overlay)) {
            MultiBufferSource target = (MultiBufferSource)(immediate == null ? vertexConsumers : immediate);
            if (!this.renderBlockModelWithItemIdentity(state, matrices, target, light, overlay)) {
               this.blockRenderManager.renderSingleBlock(state, matrices, target, light, overlay);
            }
         }
      }
   }

   private boolean renderBlockModelWithItemIdentity(BlockState state, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      Minecraft client = Minecraft.getInstance();
      if (client != null && state.getBlock().asItem() instanceof BlockItem blockItem && blockItem.getBlock() == state.getBlock()) {
         ItemStack stack = this.blockItemIdentityStacks.computeIfAbsent(state.getBlock(), ignored -> new ItemStack(blockItem));
         BakedModel model = this.blockRenderManager.getBlockModel(state);
         if (!stack.isEmpty() && !model.isCustomRenderer()) {
            matrices.pushPose();
            long shaderIdentity = IrisItemIdentityGuard.save();

            try {
               matrices.translate(0.5F, 0.5F, 0.5F);
               client.getItemRenderer().render(stack, ItemDisplayContext.NONE, false, matrices, vertexConsumers, light, overlay, model);
            } finally {
               IrisItemIdentityGuard.restore(shaderIdentity);
               matrices.popPose();
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void renderStaticLanternMicroscopically(BlockState state, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      if (ClientLanternRenderHelper.shouldRenderStaticLanternMicroscopically(state)) {
         ClientLanternRenderHelper.pushStaticLanternMicroScale(matrices);

         try {
            this.renderLanternModelDirect(state, matrices, vertexConsumers, light, overlay);
         } finally {
            matrices.popPose();
         }
      }
   }

   private void renderLanternModelDirect(BlockState state, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         BakedModel model = this.blockRenderManager.getBlockModel(state);
         int color = client.getBlockColors().getColor(state, null, null, 0);
         float red = (color >> 16 & 0xFF) / 255.0F;
         float green = (color >> 8 & 0xFF) / 255.0F;
         float blue = (color & 0xFF) / 255.0F;
         VertexConsumer vertexConsumer = vertexConsumers.getBuffer(ItemBlockRenderTypes.getRenderType(state, false));
         this.blockRenderManager.getModelRenderer().renderModel(matrices.last(), vertexConsumer, state, model, red, green, blue, light, overlay);
      }
   }

   private boolean isOutsideView(
      Level world, BlockPos pos, BlockState blockState, LanternBodyProfile body, int chainCount, Object physicsPose, PoseStack matrices
   ) {
      boolean keepBox = LanternDrawCull.ASSERT;
      if (!keepBox && !LanternDrawCull.isOutside(pos, BLOCK_CELL)) {
         return false;
      }

      if ((LanternStateFacts.of(blockState) & 1024) != 0) {
         return false;
      }

      SwingingLanternRenderer.ModelExtent bodyModel = this.drawnExtent(blockState, this.freeChainBeingDrawn);
      if (bodyModel == null) {
         return false;
      }

      float[] bodyExtent = bodyModel.extent;
      int links = chainCount;
      double linkRadius = 0.0;

      for (int index = 0; index < links; index++) {
         BlockState chainState = getChainRenderState(world, pos.above(index + 1));
         if (LanternChainHelper.isVerticalChain(chainState)) {
            SwingingLanternRenderer.ModelExtent linkModel = this.drawnExtent(chainState, true);
            if (linkModel == null) {
               return false;
            }

            linkRadius = Math.max(linkRadius, linkModel.linkRadius);
         }
      }

      double lift = this.bodyLift();
      double pivotX = body.pivotOffsetX();
      double pivotY = body.pivotOffsetY();
      double pivotZ = body.pivotOffsetZ();
      double[] box = CULL_BOX;
      if (!AssemblyCullBox.assemblyBox(links, 0.0, linkRadius, bodyExtent, lift, pivotX, pivotY, pivotZ, 0.5, box)) {
         return false;
      }

      boolean outside = LanternDrawCull.isOutside(pos, box);
      if ((outside || keepBox) && links > 0 && physicsPose instanceof LanternCollisionPhysics.State pose && pose.renderSegmentCount() >= links + 1) {
         double reach = pose.renderReach(links);
         if (!(reach <= links)) {
            if (!AssemblyCullBox.assemblyBox(links, reach, linkRadius, bodyExtent, lift, pivotX, pivotY, pivotZ, 0.5, box)) {
               return false;
            }

            outside = LanternDrawCull.isOutside(pos, box);
         }
      }

      if (!outside) {
         if (keepBox) {
            beginCullAssert(box, pos, matrices);
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean isMicroCopyOutsideView(BlockPos pos, BlockState blockState) {
      if (!LanternDrawCull.isOutside(pos, BLOCK_CELL)) {
         return false;
      }

      if ((LanternStateFacts.of(blockState) & 1024) != 0) {
         return false;
      }

      SwingingLanternRenderer.ModelExtent model = this.drawnExtent(blockState, false);
      if (model == null) {
         return false;
      }

      float[] extent = model.extent;
      double scale = 1.0E-4F;

      for (int axis = 0; axis < 3; axis++) {
         double low = 0.5 + (extent[axis] - 0.5) * scale;
         double high = 0.5 + (extent[axis + 3] - 0.5) * scale;
         if (!(low >= 0.0) || !(high <= 1.0)) {
            return false;
         }
      }

      return true;
   }

   private SwingingLanternRenderer.ModelExtent drawnExtent(BlockState state, boolean drawnAsChain) {
      BakedModel model = this.blockRenderManager.getBlockModel(state);
      if (model == null || model.getClass() != SimpleBakedModel.class) {
         return null;
      }

      if (drawnAsChain && !hasItemIdentity(state) && state.getRenderShape() == RenderShape.ENTITYBLOCK_ANIMATED) {
         return null;
      }

      SwingingLanternRenderer.ModelExtent measured = MODEL_EXTENTS.get(model);
      if (measured == null) {
         float[] extent = AssemblyCullBox.newExtent();

         for (Direction face : QUAD_FACES) {
            includeQuads(extent, model.getQuads(null, face, RandomSource.create(42L)));
            includeQuads(extent, model.getQuads(state, face, RandomSource.create(42L)));
         }

         measured = new SwingingLanternRenderer.ModelExtent(extent);
         MODEL_EXTENTS.put(model, measured);
      }

      return AssemblyCullBox.isUsable(measured.extent) ? measured : null;
   }

   private static boolean hasItemIdentity(BlockState state) {
      return state.getBlock().asItem() instanceof BlockItem blockItem && blockItem.getBlock() == state.getBlock();
   }

   private static void includeQuads(float[] extent, List<BakedQuad> quads) {
      for (BakedQuad quad : quads) {
         int[] vertexData = quad.getVertices();
         int stride = vertexData.length / 4;
         if (stride < 3) {
            AssemblyCullBox.include(extent, Float.NaN, Float.NaN, Float.NaN);
         } else {
            for (int vertex = 0; vertex < 4; vertex++) {
               int base = vertex * stride;
               AssemblyCullBox.include(
                  extent, Float.intBitsToFloat(vertexData[base]), Float.intBitsToFloat(vertexData[base + 1]), Float.intBitsToFloat(vertexData[base + 2])
               );
            }
         }
      }
   }

   private static void beginCullAssert(double[] box, BlockPos pos, PoseStack matrices) {
      cullAssertBox = (double[])box.clone();
      cullAssertPos = pos.immutable();
      CULL_ASSERT_ENTRY.set(matrices.last().pose()).invert();
   }

   private void checkCullAssert(PoseStack matrices, BlockState partState, String part) {
      if (cullAssertBox != null && partState != null) {
         BakedModel model = this.blockRenderManager.getBlockModel(partState);
         if (model != null) {
            float[] quads = AssemblyCullBox.newExtent();

            for (Direction face : QUAD_FACES) {
               includeQuads(quads, model.getQuads(null, face, RandomSource.create(42L)));
               includeQuads(quads, model.getQuads(partState, face, RandomSource.create(42L)));
            }

            LanternDrawCull.checkDrawnPart(cullAssertBox, CULL_ASSERT_ENTRY, matrices.last().pose(), quads, cullAssertPos, part);
         }
      }
   }

   private static float getChainSwingScale(int chainCount) {
      if (chainCount <= 0) {
         return 1.0F;
      }

      float scale = 1.0F / (1.0F + chainCount * 0.12F);
      return Mth.clamp(scale, 0.3F, 1.0F);
   }

   private static float getChainSpeedScale(int chainCount) {
      if (chainCount <= 0) {
         return 1.0F;
      }

      int capped = Math.min(chainCount, 6);
      float scale = 1.0F / Mth.sqrt(1.0F + capped * 0.25F);
      return Mth.clamp(scale, 0.35F, 1.0F);
   }

   private static float getChainLeanScale(int chainCount) {
      if (chainCount <= 0) {
         return 1.0F;
      }

      float scale = 1.0F / (1.0F + chainCount * 0.45F);
      return Mth.clamp(scale, 0.1F, 1.0F);
   }

   public static void renderWorldRaycastDebug(PoseStack matrices, MultiBufferSource consumers) {
      if (LanternDebugTracker.isOverlayEnabled()) {
         Level world = Minecraft.getInstance().level;
         if (world != null) {
            BlockPos pos = LanternDebugTracker.getRaycastTarget(world);
            if (pos != null) {
               if (!(world.getBlockEntity(pos) instanceof SwingingLanternBlockEntity)) {
                  LanternDebugTracker.clearSamples(world, pos);
               } else {
                  List<SwingingLanternRenderer.DebugLine> lines = collectDebugLines(world, pos);
                  if (!lines.isEmpty()) {
                     Matrix4f baseMatrix = matrices.last().pose();
                     boolean hasTranslation = Math.abs(baseMatrix.m30()) > 0.001F || Math.abs(baseMatrix.m31()) > 0.001F || Math.abs(baseMatrix.m32()) > 0.001F;
                     Vec3 cameraPos = hasTranslation ? Vec3.ZERO : Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                     VertexConsumer vertexConsumer = consumers.getBuffer(DEBUG_RAY_LAYER);

                     for (SwingingLanternRenderer.DebugLine line : lines) {
                        drawDebugLine(matrices.last(), vertexConsumer, line, cameraPos);
                     }
                  }
               }
            }
         }
      }
   }

   private static List<SwingingLanternRenderer.DebugLine> collectDebugLines(Level world, BlockPos pos) {
      Vec3 origin = Vec3.atCenterOf(pos);
      float raycastLength = getRaycastLength();
      double downLength = getDownRayLength(raycastLength);
      List<SwingingLanternRenderer.DebugLine> lines = new ArrayList<>(16);

      for (Vec3 dir : HORIZONTAL_DIRS) {
         Vec3 horizEnd = origin.add(dir.scale(raycastLength));
         BlockHitResult hit = raycastIgnoringSoftBlocks(world, origin, horizEnd, pos);
         boolean clear = hit != null && hit.getType() == Type.MISS;
         Vec3 actualEnd = !clear && hit != null ? hit.getLocation() : horizEnd;
         int r = clear ? 64 : 255;
         int g = clear ? 255 : 64;
         int b = 64;
         lines.add(new SwingingLanternRenderer.DebugLine(origin, actualEnd, r, g, b, 220));
      }

      Vec3 floorStart = origin.add(0.0, 0.01, 0.0);
      SwingingLanternRenderer.FloorHit floorHit = findFloorBelow(world, pos, origin, downLength);
      boolean hasFloor = floorHit != null;
      Vec3 floorActualEnd = hasFloor ? new Vec3(pos.getX() + 0.5, floorHit.hitY(), pos.getZ() + 0.5) : floorStart.add(0.0, -downLength, 0.0);
      lines.add(new SwingingLanternRenderer.DebugLine(floorStart, floorActualEnd, 200, 80, 255, 220));
      if (hasFloor) {
         Vec3 floorPoint = new Vec3(pos.getX() + 0.5, floorHit.hitY() + 0.001, pos.getZ() + 0.5);

         for (Vec3 dir : HORIZONTAL_DIRS) {
            Vec3 horizEnd = floorPoint.add(dir.scale(raycastLength));
            BlockHitResult hit = raycastIgnoringSoftBlocks(world, floorPoint, horizEnd, null);
            boolean clear = hit != null && hit.getType() == Type.MISS;
            Vec3 actualEnd = !clear && hit != null ? hit.getLocation() : horizEnd;
            int r = clear ? 64 : 255;
            int g = clear ? 255 : 64;
            int b = 64;
            lines.add(new SwingingLanternRenderer.DebugLine(floorPoint, actualEnd, r, g, b, 220));
         }
      }

      return lines;
   }

   private static void drawDebugLine(Pose matrixEntry, VertexConsumer vertexConsumer, SwingingLanternRenderer.DebugLine line, Vec3 reference) {
      Vec3 start = line.start;
      Vec3 end = line.end;
      if (reference != Vec3.ZERO) {
         start = start.subtract(reference);
         end = end.subtract(reference);
      }

      Matrix4f positionMatrix = matrixEntry.pose();
      vertexConsumer.addVertex(positionMatrix, (float)start.x, (float)start.y, (float)start.z)
         .setColor(line.r, line.g, line.b, line.a)
         .setNormal(matrixEntry, 0.0F, 1.0F, 0.0F);
      vertexConsumer.addVertex(positionMatrix, (float)end.x, (float)end.y, (float)end.z)
         .setColor(line.r, line.g, line.b, line.a)
         .setNormal(matrixEntry, 0.0F, 1.0F, 0.0F);
   }

   private static float getChainTiltScale(int chainCount, LanternConfig cfg, float windFactor, float leanScale, float dirStrength) {
      if (chainCount > 0 && !(windFactor <= 0.0F)) {
         float limitDeg = getChainPreRenderTiltLimit(chainCount);
         float maxLeanFactor = Mth.clamp(Math.abs(leanScale) * dirStrength, 0.0F, 3.0F);
         float maxX = cfg.amplitudeX * windFactor * (1.0F + maxLeanFactor);
         float maxZ = cfg.amplitudeZ * windFactor * (1.0F + maxLeanFactor);
         float maxTilt = Math.max(maxX, maxZ);
         if (!(maxTilt <= 0.001F) && !(maxTilt <= limitDeg)) {
            float scale = limitDeg / maxTilt;
            return Mth.clamp(scale, 0.05F, 1.0F);
         } else {
            return 1.0F;
         }
      } else {
         return 1.0F;
      }
   }

   private static float getChainRenderedTiltLimit(int chainCount) {
      if (chainCount <= 0) {
         return 34.0F;
      }

      float lanternRadius = 0.21875F;
      float margin = 0.5F - lanternRadius;
      float effectiveLength = chainCount + 0.5F;
      float limitRad = 2.0F * margin / Math.max(0.1F, effectiveLength);
      float limitDeg = (float)Math.toDegrees(limitRad) * 1.55F;
      return Mth.clamp(limitDeg, 5.0F, 30.0F);
   }

   private static float getChainPreRenderTiltLimit(int chainCount) {
      float renderedLimit = getChainRenderedTiltLimit(chainCount);
      float swingScale = getChainSwingScale(chainCount);
      float preRenderLimit = renderedLimit / Math.max(0.001F, swingScale);
      return Mth.clamp(preRenderLimit, renderedLimit, 52.0F);
   }

   private static void updateWindPhase(SwingingLanternRenderer.ExposureState state, double renderTimeTicks, double baseSpeed, double speedMultiplier) {
      if (Double.isNaN(state.lastPhaseTime)) {
         state.lastPhaseTime = renderTimeTicks;
         double clampedSpeed = Math.max(0.0, baseSpeed) * Math.max(0.0, speedMultiplier);
         state.windPhase = wrapPhase(renderTimeTicks * clampedSpeed * 0.1);
      } else {
         double deltaTicks = renderTimeTicks - state.lastPhaseTime;
         if (deltaTicks <= 0.0) {
            state.lastPhaseTime = renderTimeTicks;
         } else {
            if (deltaTicks > 10.0) {
               deltaTicks = 10.0;
            }

            double clampedSpeed = Math.max(0.0, baseSpeed) * Math.max(0.0, speedMultiplier);
            state.windPhase = wrapPhase(state.windPhase + deltaTicks * clampedSpeed * 0.1);
            state.lastPhaseTime = renderTimeTicks;
         }
      }
   }

   private static double wrapPhase(double phase) {
      double wrapped = phase % 125.66370614359172;
      double halfRange = Math.PI * 20;
      if (wrapped >= halfRange) {
         wrapped -= 125.66370614359172;
      } else if (wrapped < -halfRange) {
         wrapped += 125.66370614359172;
      }

      return wrapped;
   }

   private static SwingingLanternRenderer.ExposureState updateWindExposure(
      Level world, BlockPos pos, long worldTime, double renderTimeTicks, float smoothing, float rainGradient, float thunderGradient
   ) {
      float clampedSmoothing = Mth.clamp(smoothing, 0.0F, 1.0F);
      double lerpTime = renderTimeTicks;
      long sampleTimeTicks = (long)Math.floor(renderTimeTicks);
      long nowMs = Util.getMillis();
      pruneExposureCache(world, nowMs);
      SwingingLanternRenderer.ExposureState exposureState = getExposureState(world, pos);
      exposureState.lastUpdateMs = nowMs;
      LanternConfig cfg = SwingingLanterns.CONFIG;
      boolean moveIndoors = cfg != null && cfg.windMoveIndoors;
      boolean weatherBoostIndoors = cfg != null && cfg.windWeatherBoostIndoors;
      boolean nightBoost = cfg != null && cfg.windNightBoost;
      float indoorIntensity = cfg != null ? Mth.clamp(cfg.windIndoorIntensity, 0.0F, 2.0F) : 1.0F;
      float indoorSpeedScale = cfg != null ? Mth.clamp(cfg.windIndoorSpeed, 0.0F, 2.0F) : 1.0F;
      LanternConfig.WeatherEffectMode weatherMode = cfg != null && cfg.weatherEffectMode != null
         ? cfg.weatherEffectMode
         : LanternConfig.WeatherEffectMode.OUTDOOR_ONLY;
      if (weatherMode == LanternConfig.WeatherEffectMode.EVERYWHERE) {
         weatherMode = LanternConfig.WeatherEffectMode.OUTDOOR_ONLY;
      }

      boolean weatherEffectEnabled = weatherMode != LanternConfig.WeatherEffectMode.OFF;
      boolean rainActive = rainGradient > 0.0F;
      boolean snowActive = rainActive && isSnowingAt(world, pos);
      float adjustedThunderGradient = snowActive ? 0.0F : thunderGradient;
      boolean thunderActive = adjustedThunderGradient > 0.0F;
      boolean leanWeatherActive = !snowActive && (rainActive || thunderActive);
      int sampleInterval = getWindSampleInterval();
      if (exposureState.windSampleInterval != sampleInterval) {
         exposureState.windSampleInterval = sampleInterval;
         exposureState.windSampleOffset = Math.floorMod(pos.asLong(), sampleInterval);
         exposureState.lastWindSampleTick = Long.MIN_VALUE;
      }

      boolean shouldSample;
      if (exposureState.lastWindSampleTick == Long.MIN_VALUE) {
         shouldSample = true;
      } else {
         shouldSample = (sampleTimeTicks + exposureState.windSampleOffset) % sampleInterval == 0L && sampleTimeTicks != exposureState.lastWindSampleTick;
      }

      if (shouldSample) {
         SwingingLanternRenderer.WindSample sample = computeWindSample(world, pos);
         if (sample == null) {
            exposureState.debugOpenness = 0.0F;
            exposureState.debugWindDirX = 0.0F;
            exposureState.debugWindDirZ = 0.0F;
            exposureState.debugOriginClearCount = 0;
            exposureState.debugFloorClearCount = 0;
            exposureState.debugHasFloor = false;
            exposureState.debugUsedFloorRays = false;
            exposureState.debugRaycastLength = 0.0F;
            exposureState.debugDownRayLength = 0.0;
            exposureState.debugFloorHitY = Double.NaN;
            exposureState.debugHasSkyLight = false;
            exposureState.debugSkylightBlocked = false;
         } else {
            exposureState.debugOpenness = sample.openness();
            exposureState.debugWindDirX = sample.dirX();
            exposureState.debugWindDirZ = sample.dirZ();
            exposureState.debugOriginClearCount = sample.originClearCount();
            exposureState.debugFloorClearCount = sample.floorClearCount();
            exposureState.debugHasFloor = sample.hasFloor();
            exposureState.debugUsedFloorRays = sample.usedFloorRays();
            exposureState.debugRaycastLength = sample.raycastLength();
            exposureState.debugDownRayLength = sample.downRayLength();
            exposureState.debugFloorHitY = sample.floorHitY();
            exposureState.debugHasSkyLight = sample.hasSkyLight();
            exposureState.debugSkylightBlocked = sample.skylightBlocked();
         }

         exposureState.lastWindSampleTick = sampleTimeTicks;
      }

      float rawExposure = Mth.clamp(exposureState.debugOpenness, 0.0F, 1.0F);
      boolean outdoors = rawExposure > 0.0F;
      boolean indoors = !outdoors;
      boolean applyIndoorSettings = moveIndoors && indoors;
      float targetExposure = outdoors ? rawExposure : (moveIndoors ? indoorIntensity : 0.0F);
      float targetDirX = exposureState.debugWindDirX;
      float targetDirZ = exposureState.debugWindDirZ;
      float targetWeather = 1.0F;
      boolean weatherEffectActive = weatherEffectEnabled && (outdoors || applyIndoorSettings && weatherBoostIndoors);
      if (weatherEffectActive) {
         float snowBoost = cfg != null ? cfg.windSnowBoost : 0.1F;
         snowBoost = Mth.clamp(snowBoost, 0.0F, 0.6F);
         float computedWeather = computeWeatherBoost(rainGradient, adjustedThunderGradient, snowActive, snowBoost);

         targetWeather = switch (weatherMode) {
            case OFF -> 1.0F;
            case OUTDOOR_ONLY, EVERYWHERE -> computedWeather;
         };
      }

      if (nightBoost && isNight(world)) {
         targetWeather *= 1.1F;
      }

      targetWeather = Mth.clamp(targetWeather, 1.0F, 3.0F);
      float targetSpeedMultiplier = computeTargetSpeedMultiplier(targetWeather, weatherEffectActive, thunderActive);
      if (applyIndoorSettings) {
         targetSpeedMultiplier *= indoorSpeedScale;
      }

      float targetLean = weatherEffectEnabled && leanWeatherActive && !indoors ? 1.0F : 0.0F;
      boolean lockLeanToZero = snowActive;
      if (Double.isNaN(exposureState.lastLerpTime)) {
         exposureState.lastLerpTime = lerpTime;
      }

      if (Double.isNaN(exposureState.exposureStartTime)) {
         exposureState.exposureStart = targetExposure;
         exposureState.exposureTarget = targetExposure;
         exposureState.exposureStartTime = lerpTime;
         exposureState.windExposure = targetExposure;
      }

      if (Double.isNaN(exposureState.dirStartTime)) {
         exposureState.dirStartX = targetDirX;
         exposureState.dirStartZ = targetDirZ;
         exposureState.dirTargetX = targetDirX;
         exposureState.dirTargetZ = targetDirZ;
         exposureState.dirStartTime = lerpTime;
         exposureState.windDirX = targetDirX;
         exposureState.windDirZ = targetDirZ;
      }

      if (Double.isNaN(exposureState.leanStartTime)) {
         exposureState.leanStart = targetLean;
         exposureState.leanTarget = targetLean;
         exposureState.leanStartTime = lerpTime;
         exposureState.leanFactor = targetLean;
      }

      if (lockLeanToZero) {
         exposureState.leanStart = 0.0F;
         exposureState.leanTarget = 0.0F;
         exposureState.leanStartTime = lerpTime;
         exposureState.leanFactor = 0.0F;
      }

      if (Math.abs(targetExposure - exposureState.exposureTarget) > 1.0E-4F) {
         exposureState.exposureStart = exposureState.windExposure;
         exposureState.exposureTarget = targetExposure;
         exposureState.exposureStartTime = lerpTime;
      }

      if (Math.abs(targetDirX - exposureState.dirTargetX) > 1.0E-4F || Math.abs(targetDirZ - exposureState.dirTargetZ) > 1.0E-4F) {
         exposureState.dirStartX = exposureState.windDirX;
         exposureState.dirStartZ = exposureState.windDirZ;
         exposureState.dirTargetX = targetDirX;
         exposureState.dirTargetZ = targetDirZ;
         exposureState.dirStartTime = lerpTime;
      }

      if (!lockLeanToZero && Math.abs(targetLean - exposureState.leanTarget) > 1.0E-4F) {
         exposureState.leanStart = exposureState.leanFactor;
         exposureState.leanTarget = targetLean;
         exposureState.leanStartTime = lerpTime;
      }

      double deltaTicks = lerpTime - exposureState.lastLerpTime;
      if (deltaTicks < 0.0) {
         deltaTicks = 0.0;
      } else if (deltaTicks > 10.0) {
         deltaTicks = 10.0;
      }

      float transitionTicks = getExposureTransitionTicks();
      float exposureProgress;
      if (transitionTicks <= 0.0F) {
         exposureProgress = 1.0F;
      } else {
         exposureProgress = (float)((lerpTime - exposureState.exposureStartTime) / transitionTicks);
      }

      exposureProgress = Mth.clamp(exposureProgress, 0.0F, 1.0F);
      float nextExposure = Mth.lerp(exposureProgress, exposureState.exposureStart, exposureState.exposureTarget);
      if (targetExposure == 0.0F && nextExposure < 0.001F) {
         nextExposure = 0.0F;
      }

      float dirProgress;
      if (transitionTicks <= 0.0F) {
         dirProgress = 1.0F;
      } else {
         dirProgress = (float)((lerpTime - exposureState.dirStartTime) / transitionTicks);
      }

      dirProgress = Mth.clamp(dirProgress, 0.0F, 1.0F);
      float nextDirX = Mth.lerp(dirProgress, exposureState.dirStartX, exposureState.dirTargetX);
      float nextDirZ = Mth.lerp(dirProgress, exposureState.dirStartZ, exposureState.dirTargetZ);
      float nextLean;
      if (lockLeanToZero) {
         nextLean = 0.0F;
      } else {
         float leanProgress;
         if (transitionTicks <= 0.0F) {
            leanProgress = 1.0F;
         } else {
            leanProgress = (float)((lerpTime - exposureState.leanStartTime) / transitionTicks);
         }

         leanProgress = Mth.clamp(leanProgress, 0.0F, 1.0F);
         nextLean = Mth.lerp(leanProgress, exposureState.leanStart, exposureState.leanTarget);
      }

      float currentWeather = exposureState.weatherBoost <= 0.0F ? 1.0F : exposureState.weatherBoost;
      currentWeather = Mth.clamp(currentWeather, 1.0F, 3.0F);
      float weatherAlpha = clampedSmoothing <= 0.0F ? 1.0F : (float)(1.0 - Math.pow(1.0 - clampedSmoothing, deltaTicks));
      float nextWeather = weatherAlpha >= 1.0F ? targetWeather : Mth.lerp(weatherAlpha, currentWeather, targetWeather);
      if (targetWeather == 1.0F && Math.abs(nextWeather - 1.0F) < 0.01F) {
         nextWeather = 1.0F;
      }

      exposureState.windExposure = nextExposure;
      exposureState.weatherBoost = nextWeather;
      exposureState.windDirX = Mth.clamp(nextDirX, -1.0F, 1.0F);
      exposureState.windDirZ = Mth.clamp(nextDirZ, -1.0F, 1.0F);
      exposureState.leanFactor = Mth.clamp(nextLean, 0.0F, 1.0F);
      exposureState.lastLerpTime = lerpTime;
      updateSpeedMultiplier(exposureState, lerpTime, targetSpeedMultiplier);
      return exposureState;
   }

   public static void clearClientState() {
      EXPOSURE_CACHES.clear();
      LanternCollisionPhysics.clearClientState();
      LanternRenderClock.reset();
      LanternParticlePoses.clear();
      LanternParticleFollow.clear();
      LanternParticlePosePublisher.cancelEntry();
      LanternDrawCull.clear();
      MODEL_EXTENTS.clear();
      cullAssertBox = null;
      cullAssertPos = null;
   }

   private static double getRenderTimeTicks() {
      Minecraft client = Minecraft.getInstance();
      return LanternRenderClock.ticks(client != null && client.isPaused(), Util.getMillis());
   }

   private static SwingingLanternRenderer.WindSample computeWindSample(Level world, BlockPos pos) {
      float raycastLength = getRaycastLength();
      double downLength = getDownRayLength(raycastLength);
      boolean hasSkyLight = world.dimensionType().hasSkyLight();
      if (!hasSkyLight) {
         return new SwingingLanternRenderer.WindSample(0.0F, 0.0F, 0.0F, 0, 0, false, false, raycastLength, downLength, Double.NaN, false, true);
      }

      LanternConfig cfg = SwingingLanterns.CONFIG;
      boolean skylightCheck = cfg == null || cfg.windSkylightCheck;
      if (skylightCheck) {
         int skylight = world.getBrightness(LightLayer.SKY, pos);
         if (skylight < 4) {
            return new SwingingLanternRenderer.WindSample(0.0F, 0.0F, 0.0F, 0, 0, false, false, raycastLength, downLength, Double.NaN, true, true);
         }
      }

      Vec3 origin = Vec3.atCenterOf(pos);
      SwingingLanternRenderer.WindRaycastSample sample = sampleHorizontalOpenSpace(world, origin, pos, raycastLength, downLength);
      return new SwingingLanternRenderer.WindSample(
         sample.openness(),
         sample.dirX(),
         sample.dirZ(),
         sample.originClearCount(),
         sample.floorClearCount(),
         sample.hasFloor(),
         sample.usedFloorRays(),
         sample.raycastLength(),
         sample.downRayLength(),
         sample.floorHitY(),
         true,
         false
      );
   }

   private static SwingingLanternRenderer.WindRaycastSample sampleHorizontalOpenSpace(
      Level world, Vec3 origin, BlockPos pos, float raycastLength, double downLength
   ) {
      SwingingLanternRenderer.FloorHit floorHit = findFloorBelow(world, pos, origin, downLength);
      boolean hasFloor = floorHit != null;
      double floorHitY = hasFloor ? floorHit.hitY() : Double.NaN;
      int eastOpen = 0;
      int westOpen = 0;
      int southOpen = 0;
      int northOpen = 0;
      int originClearCount = 0;
      int floorClearCount = 0;
      boolean anyClear = false;

      for (Vec3 dir : HORIZONTAL_DIRS) {
         Vec3 horizEnd = origin.add(dir.scale(raycastLength));
         if (isLineClearIgnoringSoftBlocks(world, origin, horizEnd, pos)) {
            anyClear = true;
            originClearCount++;
            if (dir.x > 0.0) {
               eastOpen++;
            } else if (dir.x < 0.0) {
               westOpen++;
            } else if (dir.z > 0.0) {
               southOpen++;
            } else {
               northOpen++;
            }
         }
      }

      boolean usedFloorRays = false;
      if (!anyClear && hasFloor) {
         usedFloorRays = true;
         Vec3 floorPoint = new Vec3(pos.getX() + 0.5, floorHit.hitY() + 0.001, pos.getZ() + 0.5);

         for (Vec3 dir : HORIZONTAL_DIRS) {
            Vec3 horizEnd = floorPoint.add(dir.scale(raycastLength));
            if (isLineClearIgnoringSoftBlocks(world, floorPoint, horizEnd, null)) {
               anyClear = true;
               floorClearCount++;
               if (dir.x > 0.0) {
                  eastOpen++;
               } else if (dir.x < 0.0) {
                  westOpen++;
               } else if (dir.z > 0.0) {
                  southOpen++;
               } else {
                  northOpen++;
               }
            }
         }
      }

      if (!anyClear) {
         return new SwingingLanternRenderer.WindRaycastSample(
            0.0F, 0.0F, 0.0F, originClearCount, floorClearCount, hasFloor, usedFloorRays, raycastLength, downLength, floorHitY
         );
      }

      float perDirMax = hasFloor ? 2.0F : 1.0F;
      float dirX = (eastOpen - westOpen) / perDirMax;
      float dirZ = (southOpen - northOpen) / perDirMax;
      dirX = Mth.clamp(dirX, -1.0F, 1.0F);
      dirZ = Mth.clamp(dirZ, -1.0F, 1.0F);
      return new SwingingLanternRenderer.WindRaycastSample(
         1.0F, dirX, dirZ, originClearCount, floorClearCount, hasFloor, usedFloorRays, raycastLength, downLength, floorHitY
      );
   }

   private static float getRaycastLength() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      float raycastLength = cfg != null ? cfg.windRaycastLength : 12.0F;
      return Mth.clamp(raycastLength, 4.0F, 40.0F);
   }

   private static int getWindSampleInterval() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      LanternConfig.WindSampleRate rate = cfg != null && cfg.windSampleRate != null ? cfg.windSampleRate : LanternConfig.WindSampleRate.MEDIUM;

      int interval = switch (rate) {
         case LOW -> 80;
         case MEDIUM -> 40;
         case HIGH -> 20;
      };
      return Math.max(10, interval);
   }

   private static float getExposureTransitionTicks() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      float seconds = cfg != null ? cfg.windExposureTransitionSeconds : 2.0F;
      seconds = Mth.clamp(seconds, 0.0F, 10.0F);
      return seconds * 20.0F;
   }

   private static double getDownRayLength(float raycastLength) {
      return Math.min(raycastLength, 10.0F);
   }

   private static SwingingLanternRenderer.FloorHit findFloorBelow(Level world, BlockPos originPos, Vec3 origin, double downLength) {
      int maxSteps = (int)Math.ceil(downLength);
      int startY = originPos.getY() - 1;
      int minY = originPos.getY() - maxSteps - 1;

      for (int y = startY; y >= minY; y--) {
         BlockPos checkPos = new BlockPos(originPos.getX(), y, originPos.getZ());
         if (!checkPos.equals(originPos)) {
            BlockState state = world.getBlockState(checkPos);
            VoxelShape shape = state.getCollisionShape(world, checkPos);
            if (!shape.isEmpty()) {
               double maxY = shape.max(net.minecraft.core.Direction.Axis.Y);
               if (!(maxY <= 0.0)) {
                  double hitY = checkPos.getY() + maxY;
                  return new SwingingLanternRenderer.FloorHit(checkPos, hitY);
               }
            }
         }
      }

      return null;
   }

   private static boolean isLineClearIgnoringSoftBlocks(Level world, Vec3 start, Vec3 end, BlockPos ignorePos) {
      BlockHitResult hit = raycastIgnoringSoftBlocks(world, start, end, ignorePos);
      return hit == null ? false : hit.getType() == Type.MISS;
   }

   private static boolean isIgnoredRaycastBlock(Level world, BlockPos pos, BlockPos ignorePos) {
      return ignorePos != null && pos.equals(ignorePos) ? true : isIgnoredRaycastBlock(world.getBlockState(pos));
   }

   private static boolean isIgnoredRaycastBlock(BlockState state) {
      RaycastIgnoreConfig ignoreConfig = SwingingLanterns.RAYCAST_IGNORE_CONFIG;
      return ignoreConfig != null ? ignoreConfig.isIgnored(state) : RaycastIgnoreConfig.isDefaultIgnored(state);
   }

   private static BlockHitResult raycastIgnoringSoftBlocks(Level world, Vec3 start, Vec3 end, BlockPos ignorePos) {
      Vec3 direction = end.subtract(start);
      double maxDistance = direction.length();
      if (maxDistance <= 1.0E-4) {
         return BlockHitResult.miss(end, Direction.UP, BlockPos.containing(end));
      }

      Vec3 directionNorm = direction.normalize();
      Vec3 currentStart = start;
      double travelled = 0.0;

      for (int i = 0; i < 24 && travelled < maxDistance; i++) {
         BlockHitResult hit = raycast(world, currentStart, end);
         if (hit == null || hit.getType() == Type.MISS) {
            return hit;
         }

         BlockPos hitPos = hit.getBlockPos();
         if (!isIgnoredRaycastBlock(world, hitPos, ignorePos)) {
            return hit;
         }

         double advance = advancePastBlock(currentStart, directionNorm, hitPos);
         if (!(advance > 0.0)) {
            double hitDistance = hit.getLocation().distanceTo(currentStart);
            advance = Math.max(0.01, hitDistance + 0.01);
         }

         travelled += advance;
         if (travelled >= maxDistance) {
            return BlockHitResult.miss(end, hit.getDirection(), BlockPos.containing(end));
         }

         currentStart = start.add(directionNorm.scale(travelled));
      }

      return BlockHitResult.miss(end, Direction.UP, BlockPos.containing(end));
   }

   private static BlockHitResult raycastIgnoringBlock(Level world, Vec3 start, Vec3 end, BlockPos ignorePos) {
      return raycastIgnoringBlock(world, start, end, ignorePos, net.minecraft.world.level.ClipContext.Block.OUTLINE);
   }

   private static BlockHitResult raycastIgnoringBlock(
      Level world, Vec3 start, Vec3 end, BlockPos ignorePos, net.minecraft.world.level.ClipContext.Block shapeType
   ) {
      if (ignorePos == null) {
         return raycast(world, start, end, shapeType);
      }

      Vec3 direction = end.subtract(start);
      double maxDistance = direction.length();
      if (maxDistance <= 1.0E-4) {
         return BlockHitResult.miss(end, Direction.UP, BlockPos.containing(end));
      }

      Vec3 directionNorm = direction.normalize();
      Vec3 currentStart = start;
      double travelled = 0.0;

      for (int i = 0; i < 24 && travelled < maxDistance; i++) {
         BlockHitResult hit = raycast(world, currentStart, end, shapeType);
         if (hit == null || hit.getType() == Type.MISS) {
            return hit;
         }

         BlockPos hitPos = hit.getBlockPos();
         if (!hitPos.equals(ignorePos)) {
            return hit;
         }

         double advance = advancePastBlock(currentStart, directionNorm, hitPos);
         if (!(advance > 0.0)) {
            double hitDistance = hit.getLocation().distanceTo(currentStart);
            advance = Math.max(0.01, hitDistance + 0.01);
         }

         travelled += advance;
         if (travelled >= maxDistance) {
            return BlockHitResult.miss(end, hit.getDirection(), BlockPos.containing(end));
         }

         currentStart = currentStart.add(directionNorm.scale(advance));
      }

      return BlockHitResult.miss(end, Direction.UP, BlockPos.containing(end));
   }

   private static double advancePastBlock(Vec3 start, Vec3 directionNorm, BlockPos blockPos) {
      double minX = blockPos.getX();
      double minY = blockPos.getY();
      double minZ = blockPos.getZ();
      double maxX = minX + 1.0;
      double maxY = minY + 1.0;
      double maxZ = minZ + 1.0;
      double tMin = Double.NEGATIVE_INFINITY;
      double tMax = Double.POSITIVE_INFINITY;
      double dirX = directionNorm.x;
      if (Math.abs(dirX) < 1.0E-12) {
         if (start.x < minX || start.x > maxX) {
            return 0.0;
         }
      } else {
         double t1 = (minX - start.x) / dirX;
         double t2 = (maxX - start.x) / dirX;
         double slabMin = Math.min(t1, t2);
         double slabMax = Math.max(t1, t2);
         tMin = Math.max(tMin, slabMin);
         tMax = Math.min(tMax, slabMax);
         if (tMax < tMin) {
            return 0.0;
         }
      }

      double dirY = directionNorm.y;
      if (Math.abs(dirY) < 1.0E-12) {
         if (start.y < minY || start.y > maxY) {
            return 0.0;
         }
      } else {
         double t1 = (minY - start.y) / dirY;
         double t2 = (maxY - start.y) / dirY;
         double slabMin = Math.min(t1, t2);
         double slabMax = Math.max(t1, t2);
         tMin = Math.max(tMin, slabMin);
         tMax = Math.min(tMax, slabMax);
         if (tMax < tMin) {
            return 0.0;
         }
      }

      double dirZ = directionNorm.z;
      if (Math.abs(dirZ) < 1.0E-12) {
         if (start.z < minZ || start.z > maxZ) {
            return 0.0;
         }
      } else {
         double t1 = (minZ - start.z) / dirZ;
         double t2 = (maxZ - start.z) / dirZ;
         double slabMin = Math.min(t1, t2);
         double slabMax = Math.max(t1, t2);
         tMin = Math.max(tMin, slabMin);
         tMax = Math.min(tMax, slabMax);
         if (tMax < tMin) {
            return 0.0;
         }
      }

      return !(tMax < tMin) && !(tMax <= 0.0) ? tMax + 0.01 : 0.0;
   }

   private static BlockHitResult raycast(Level world, Vec3 start, Vec3 end) {
      return raycast(world, start, end, net.minecraft.world.level.ClipContext.Block.COLLIDER);
   }

   private static BlockHitResult raycast(Level world, Vec3 start, Vec3 end, net.minecraft.world.level.ClipContext.Block shapeType) {
      Entity ctx = null;
      if (world instanceof ClientLevel) {
         Minecraft client = Minecraft.getInstance();
         ctx = client.getCameraEntity();
         if (ctx == null) {
            ctx = client.player;
         }
      }

      return ctx == null
         ? new BlockHitResult(end, Direction.UP, BlockPos.containing(end), true)
         : world.clip(new ClipContext(start, end, shapeType, Fluid.NONE, ctx));
   }

   private static float computeWeatherBoost(float rainGradient, float thunderGradient, boolean snowActive, float snowBoost) {
      float rainBoost = snowActive ? snowBoost : 0.6F;
      float boost = 1.0F + rainGradient * rainBoost + thunderGradient * 0.6F;
      return Mth.clamp(boost, 1.0F, 2.2F);
   }

   private static boolean isSnowingAt(Level world, BlockPos pos) {
      Biome biome = (Biome)world.getBiome(pos).value();
      return !biome.hasPrecipitation() ? false : biome.getPrecipitationAt(pos) == Precipitation.SNOW;
   }

   private static float computeTargetSpeedMultiplier(float weatherBoost, boolean weatherEffectEnabled, boolean thunderActive) {
      float speedMultiplier = (float)Math.sqrt(Math.max(1.0F, weatherBoost));
      speedMultiplier *= 1.0F + Math.max(0.0F, weatherBoost - 1.0F) * 0.35F;
      if (thunderActive && weatherEffectEnabled && weatherBoost > 1.0F) {
         speedMultiplier = 2.0F;
      }

      return speedMultiplier;
   }

   private static void updateSpeedMultiplier(SwingingLanternRenderer.ExposureState state, double renderTimeTicks, float targetSpeedMultiplier) {
      if (Double.isNaN(state.speedStartTime)) {
         state.speedStartMultiplier = targetSpeedMultiplier;
         state.targetSpeedMultiplier = targetSpeedMultiplier;
         state.speedStartTime = renderTimeTicks;
         state.speedMultiplier = targetSpeedMultiplier;
      } else {
         if (Math.abs(targetSpeedMultiplier - state.targetSpeedMultiplier) > 1.0E-4F) {
            state.speedStartMultiplier = state.speedMultiplier;
            state.targetSpeedMultiplier = targetSpeedMultiplier;
            state.speedStartTime = renderTimeTicks;
         }

         float transitionTicks = getExposureTransitionTicks();
         float progress = transitionTicks <= 0.0F ? 1.0F : (float)((renderTimeTicks - state.speedStartTime) / transitionTicks);
         progress = Mth.clamp(progress, 0.0F, 1.0F);
         state.speedMultiplier = Mth.lerp(progress, state.speedStartMultiplier, state.targetSpeedMultiplier);
      }
   }

   private static boolean isNight(Level world) {
      long timeOfDay = world.getDayTime() % 24000L;
      return timeOfDay >= 13000L && timeOfDay <= 23000L;
   }

   private static SwingingLanternRenderer.ExposureState getExposureState(Level world, BlockPos pos) {
      SwingingLanternRenderer.WorldExposureCache cache = EXPOSURE_CACHES.get(world);
      if (cache == null) {
         cache = new SwingingLanternRenderer.WorldExposureCache();
         EXPOSURE_CACHES.put(world, cache);
      }

      long key = pos.asLong();
      SwingingLanternRenderer.ExposureState state = (SwingingLanternRenderer.ExposureState)cache.states.get(key);
      if (state == null) {
         state = new SwingingLanternRenderer.ExposureState();
         cache.states.put(key, state);
      }

      return state;
   }

   private static void clearExposureState(Level world, BlockPos pos) {
      SwingingLanternRenderer.WorldExposureCache cache = EXPOSURE_CACHES.get(world);
      if (cache != null) {
         cache.states.remove(pos.asLong());
         if (cache.states.isEmpty()) {
            EXPOSURE_CACHES.remove(world);
         }
      }
   }

   private static void pruneExposureCache(Level world, long nowMs) {
      SwingingLanternRenderer.WorldExposureCache cache = EXPOSURE_CACHES.get(world);
      if (cache != null && pruneStaleStates(cache, nowMs)) {
         EXPOSURE_CACHES.remove(world);
      }
   }

   public static void releaseLevelsLeftBehind(Level current) {
      long nowMs = Util.getMillis();
      EXPOSURE_CACHES.values().removeIf(cache -> pruneStaleStates(cache, nowMs));
      LanternCollisionPhysics.releaseLevelLeftBehind(current);
   }

   private static boolean pruneStaleStates(SwingingLanternRenderer.WorldExposureCache cache, long nowMs) {
      if (nowMs - cache.lastCleanupMs < 5000L) {
         return false;
      }

      cache.lastCleanupMs = nowMs;
      long cutoff = nowMs - 20000L;
      Iterator<SwingingLanternRenderer.ExposureState> iterator = cache.states.values().iterator();

      while (iterator.hasNext()) {
         if (iterator.next().lastUpdateMs < cutoff) {
            iterator.remove();
         }
      }

      return cache.states.isEmpty();
   }

   private static int getFallbackCrumbleStage(BlockPos pos) {
      Minecraft client = Minecraft.getInstance();
      if (client == null) {
         return -1;
      }

      if (client.levelRenderer instanceof WorldRendererAccessor accessor) {
         Long2ObjectMap<SortedSet<BlockDestructionProgress>> progressions = accessor.swinginglanterns$getBlockBreakingProgressions();
         if (progressions == null) {
            return -1;
         } else {
            SortedSet<BlockDestructionProgress> set = (SortedSet<BlockDestructionProgress>)progressions.get(pos.asLong());
            if (set != null && !set.isEmpty()) {
               BlockDestructionProgress info = set.last();
               return info != null ? info.getProgress() : -1;
            } else {
               return -1;
            }
         }
      } else {
         return -1;
      }
   }

   private record DebugLine(Vec3 start, Vec3 end, int r, int g, int b, int a) {
   }

   private static final class ExposureState {
      private float windExposure = 1.0F;
      private float weatherBoost = 1.0F;
      private float speedMultiplier = 1.0F;
      private float targetSpeedMultiplier = 1.0F;
      private float speedStartMultiplier = 1.0F;
      private double speedStartTime = Double.NaN;
      private float hitWindBlend = 1.0F;
      private double lastHitWindBlendTime = Double.NaN;
      private double windPhase = 0.0;
      private double lastPhaseTime = Double.NaN;
      private double lastLerpTime = Double.NaN;
      private float exposureStart = 1.0F;
      private float exposureTarget = 1.0F;
      private double exposureStartTime = Double.NaN;
      private float windDirX = 0.0F;
      private float windDirZ = 0.0F;
      private float dirStartX = 0.0F;
      private float dirStartZ = 0.0F;
      private float dirTargetX = 0.0F;
      private float dirTargetZ = 0.0F;
      private double dirStartTime = Double.NaN;
      private float leanFactor = 0.0F;
      private float leanStart = 0.0F;
      private float leanTarget = 0.0F;
      private double leanStartTime = Double.NaN;
      private int windSampleInterval = 0;
      private int windSampleOffset = 0;
      private long lastWindSampleTick = Long.MIN_VALUE;
      private float debugOpenness = 0.0F;
      private float debugWindDirX = 0.0F;
      private float debugWindDirZ = 0.0F;
      private int debugOriginClearCount = 0;
      private int debugFloorClearCount = 0;
      private boolean debugHasFloor = false;
      private boolean debugUsedFloorRays = false;
      private float debugRaycastLength = 0.0F;
      private double debugDownRayLength = 0.0;
      private double debugFloorHitY = Double.NaN;
      private boolean debugHasSkyLight = false;
      private boolean debugSkylightBlocked = false;
      private int lastCrumbleStage = -1;
      private long lastCrumbleParticleTick = -1L;
      private final Object collisionPhysics = new LanternCollisionPhysics.State();
      private long lastUpdateMs = 0L;
   }

   private record FloorHit(BlockPos pos, double hitY) {
   }

   private static final class ModelExtent {
      private final float[] extent;
      private final double linkRadius;

      private ModelExtent(float[] extent) {
         this.extent = extent;
         this.linkRadius = AssemblyCullBox.linkRadius(extent);
      }
   }

   private record WindRaycastSample(
      float openness,
      float dirX,
      float dirZ,
      int originClearCount,
      int floorClearCount,
      boolean hasFloor,
      boolean usedFloorRays,
      float raycastLength,
      double downRayLength,
      double floorHitY
   ) {
   }

   private record WindSample(
      float openness,
      float dirX,
      float dirZ,
      int originClearCount,
      int floorClearCount,
      boolean hasFloor,
      boolean usedFloorRays,
      float raycastLength,
      double downRayLength,
      double floorHitY,
      boolean hasSkyLight,
      boolean skylightBlocked
   ) {
   }

   private static final class WorldExposureCache {
      private final Long2ObjectOpenHashMap<SwingingLanternRenderer.ExposureState> states = new Long2ObjectOpenHashMap();
      private long lastCleanupMs;
   }
}

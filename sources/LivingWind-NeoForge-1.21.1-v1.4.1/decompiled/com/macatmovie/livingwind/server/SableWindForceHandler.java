package com.macatmovie.livingwind.server;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.mojang.logging.LogUtils;
import dev.ryanhcode.sable.api.physics.force.ForceGroup;
import dev.ryanhcode.sable.api.physics.force.ForceGroups;
import dev.ryanhcode.sable.api.physics.mass.MassData;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelObserver;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.neoforge.event.ForgeSablePrePhysicsTickEvent;
import dev.ryanhcode.sable.neoforge.event.ForgeSableSubLevelContainerReadyEvent;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.slf4j.Logger;

public final class SableWindForceHandler implements SubLevelObserver {
   private static final Logger LOG = LogUtils.getLogger();
   private static final TagKey<Block> ENVELOPES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("aeronautics", "envelope"));
   private static final TagKey<Block> SAILS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("create", "windmill_sails"));
   private static final TagKey<Block> BALLOONS = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("livingwind", "sable_balloon_wind_catchers")
   );
   private static final double BASE_PRESSURE = 3.0E-6;
   private static final double SABLE_WIND_SCALE = 50.0;
   private static final double MAX_FORCE = 5000.0;
   private static final long MAX_PROFILE_SCAN_VOLUME = 300000L;
   private static final ForceGroup WIND_GROUP = new ForceGroup(
      Component.translatable("livingwind.sable.force.name"), Component.translatable("livingwind.sable.force.description"), 7651296, true
   );
   private static volatile SableWindForceHandler activeInstance;
   private final Map<SubLevelPhysicsSystem, ServerLevel> levelsByPhysics = new ConcurrentHashMap<>();
   private final Map<UUID, SableWindForceHandler.SailProfile> profiles = new ConcurrentHashMap<>();
   private final Map<ServerLevel, WindSnapshot> windByLevel = new ConcurrentHashMap<>();
   private final boolean kineticBearingInstalled = ModList.get().isLoaded("aeronautics_utility_objects");
   private final boolean marineSailPhysicsInstalled = ModList.get().isLoaded("create_submarine")
      || ModList.get().isLoaded("deepseas")
      || ModList.get().isLoaded("aeronauticswinds")
      || ModList.get().isLoaded("highseas")
      || ModList.get().isLoaded("create_high_seas");
   private boolean disabled;
   private int failures;

   private SableWindForceHandler() {
   }

   public static void start(IEventBus modBus) {
      SableWindForceHandler instance = new SableWindForceHandler();
      modBus.addListener(RegisterEvent.class, instance::registerForceGroup);
      NeoForge.EVENT_BUS.addListener(ForgeSableSubLevelContainerReadyEvent.class, instance::onReady);
      NeoForge.EVENT_BUS.addListener(ForgeSablePrePhysicsTickEvent.class, instance::onPrePhysicsTick);
      NeoForge.EVENT_BUS.addListener(Unload.class, instance::onLevelUnload);
      NeoForge.EVENT_BUS.addListener(Post.class, instance::onLevelTick);
      activeInstance = instance;
   }

   public static void onSableBlockChanged(ServerLevel level, LevelChunk chunk, BlockState oldState, BlockState newState) {
      SableWindForceHandler handler = activeInstance;
      if (handler != null && !handler.disabled && !handler.profiles.isEmpty() && oldState != newState) {
         if (oldState.isAir() != newState.isAir()
            || oldState.is(ENVELOPES) != newState.is(ENVELOPES)
            || oldState.is(SAILS) != newState.is(SAILS)
            || oldState.is(BALLOONS) != newState.is(BALLOONS)) {
            ServerSubLevelContainer container = SubLevelContainer.getContainer(level);
            if (container != null) {
               LevelPlot plot = container.getPlot(chunk.getPos());
               if (plot != null) {
                  handler.profiles.remove(plot.getSubLevel().getUniqueId());
               }
            }
         }
      }
   }

   private void registerForceGroup(RegisterEvent event) {
      event.register(ForceGroups.REGISTRY_KEY, LivingWind.id("aeronautics_wind"), () -> WIND_GROUP);
   }

   private void onReady(ForgeSableSubLevelContainerReadyEvent event) {
      if (event.getLevel() instanceof ServerLevel level) {
         SubLevelContainer container = event.getContainer();
         if (container instanceof ServerSubLevelContainer server) {
            this.levelsByPhysics.put(server.physicsSystem(), level);
            container.addObserver(this);
         }
      }
   }

   private void onLevelTick(Post event) {
      if (event.getLevel() instanceof ServerLevel level) {
         if (!(Boolean)WindConfig.AERONAUTICS_WIND_ENABLED.get()) {
            this.windByLevel.remove(level);
         } else {
            this.windByLevel.put(level, WindApi.get(level));
         }
      }
   }

   private void onLevelUnload(Unload event) {
      if (event.getLevel() instanceof ServerLevel level) {
         this.levelsByPhysics.values().removeIf(associated -> associated == level);
         this.windByLevel.remove(level);
         if (this.levelsByPhysics.isEmpty()) {
            this.profiles.clear();
         }
      }
   }

   public void onSubLevelRemoved(SubLevel subLevel, SubLevelRemovalReason reason) {
      this.profiles.remove(subLevel.getUniqueId());
      if (this.kineticBearingInstalled) {
         AeronauticsKineticBearingWind.onRotorRemoved(subLevel);
      }
   }

   private void onPrePhysicsTick(ForgeSablePrePhysicsTickEvent event) {
      if (!this.disabled && (Boolean)WindConfig.AERONAUTICS_WIND_ENABLED.get()) {
         double setting = (Double)WindConfig.AERONAUTICS_WIND_MULTIPLIER.get();
         if (!(setting <= 0.0)) {
            try {
               ServerLevel level = this.levelsByPhysics.get(event.getPhysicsSystem());
               if (level == null) {
                  return;
               }

               WindSnapshot wind = this.windByLevel.get(level);
               if (wind == null) {
                  return;
               }

               if (wind.strength() <= 0.001F) {
                  return;
               }

               ServerSubLevelContainer container = SubLevelContainer.getContainer(level);
               if (container == null) {
                  return;
               }

               for (ServerSubLevel ship : container.getAllSubLevels()) {
                  this.apply(ship, level, wind, setting);
               }
            } catch (RuntimeException | LinkageError error) {
               if (++this.failures <= 3) {
                  LOG.warn("Living Wind: Sable force update failed (attempt {}).", this.failures, error);
               }

               if (this.failures >= 3) {
                  this.disabled = true;
                  LOG.error("Living Wind: disabled Sable force integration after repeated failures.");
               }
            }
         }
      }
   }

   private void apply(ServerSubLevel ship, ServerLevel level, WindSnapshot wind, double setting) {
      if (!this.kineticBearingInstalled || !AeronauticsKineticBearingWind.isDrivenRotor(ship, level.getGameTime())) {
         SableWindForceHandler.SailProfile profile = this.profiles.computeIfAbsent(ship.getUniqueId(), ignored -> inspect(ship));
         if (profile != SableWindForceHandler.SailProfile.EMPTY && (!this.marineSailPhysicsInstalled || profile.hasEnvelope())) {
            MassData mass = ship.getMassTracker();
            if (mass != null && !(mass.getMass() <= 0.0) && mass.getCenterOfMass() != null) {
               Pose3dc pose = ship.logicalPose();
               Vector3d localPosition = profile.center();
               Vec3 worldPosition = pose.transformPosition(new Vec3(localPosition.x, localPosition.y, localPosition.z));
               double strength = wind.strength() * altitudeMultiplier(level, worldPosition.y);
               if (!(strength <= 0.0)) {
                  Vector3dc localDirection = normalizedLocalWind(pose, wind.directionDegrees());
                  if (localDirection != null) {
                     double area = profile.areaFacing(localDirection);
                     double referenceWind = strength * 50.0;
                     double force = SableWindMath.pressure(3.0E-6, setting, referenceWind, area, profile.coverage(), 5000.0);
                     if (force > 0.0 && Double.isFinite(force)) {
                        ship.getOrCreateQueuedForceGroup(WIND_GROUP).applyAndRecordPointForce(localPosition, new Vector3d(localDirection).mul(force));
                     }
                  }
               }
            }
         }
      }
   }

   private static Vector3dc normalizedLocalWind(Pose3dc pose, float directionDegrees) {
      Vec3 worldDirection = new Vec3(SableWindMath.windX(directionDegrees), 0.0, SableWindMath.windZ(directionDegrees));
      Vec3 local = pose.transformNormalInverse(worldDirection);
      double length = local.length();
      return !(length > 1.0E-6) ? null : new Vector3d(local.x / length, local.y / length, local.z / length);
   }

   private static double altitudeMultiplier(ServerLevel level, double y) {
      if ((Boolean)WindConfig.ALTITUDE_SCALING_ENABLED.get() && level.dimension() == Level.OVERWORLD) {
         double lowY = ((Integer)WindConfig.ALTITUDE_MIN_Y.get()).intValue();
         double highY = ((Integer)WindConfig.ALTITUDE_MAX_Y.get()).intValue();
         double fraction = highY <= lowY ? (y >= highY ? 1.0 : 0.0) : Math.max(0.0, Math.min(1.0, (y - lowY) / (highY - lowY)));
         return (Double)WindConfig.ALTITUDE_MIN_MULTIPLIER.get() * (1.0 - fraction) + (Double)WindConfig.ALTITUDE_MAX_MULTIPLIER.get() * fraction;
      } else {
         return 1.0;
      }
   }

   private static SableWindForceHandler.SailProfile inspect(ServerSubLevel ship) {
      BoundingBox3ic bounds = ship.getPlot().getBoundingBox();
      long sx = (long)bounds.maxX() - bounds.minX() + 1L;
      long sy = (long)bounds.maxY() - bounds.minY() + 1L;
      long sz = (long)bounds.maxZ() - bounds.minZ() + 1L;
      if (sx > 0L && sy > 0L && sz > 0L && sx * sy * sz <= 300000L) {
         MutableBlockPos pos = new MutableBlockPos();
         int total = 0;
         int catchers = 0;
         int envelopeCount = 0;
         double xSum = 0.0;
         double ySum = 0.0;
         double zSum = 0.0;

         for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
            for (int y = bounds.minY(); y <= bounds.maxY(); y++) {
               for (int z = bounds.minZ(); z <= bounds.maxZ(); z++) {
                  BlockState state = ship.getLevel().getBlockState(pos.set(x, y, z));
                  if (!state.isAir()) {
                     total++;
                     boolean envelope = state.is(ENVELOPES);
                     boolean balloon = state.is(BALLOONS);
                     if (envelope || balloon || state.is(SAILS)) {
                        if (envelope || balloon) {
                           envelopeCount++;
                        }

                        catchers++;
                        xSum += x + 0.5;
                        ySum += y + 0.5;
                        zSum += z + 0.5;
                     }
                  }
               }
            }
         }

         return catchers != 0 && total != 0
            ? new SableWindForceHandler.SailProfile(
               (double)catchers / total, envelopeCount > 0, sx * 0.5, sy * 0.5, sz * 0.5, new Vector3d(xSum / catchers, ySum / catchers, zSum / catchers)
            )
            : SableWindForceHandler.SailProfile.EMPTY;
      } else {
         return SableWindForceHandler.SailProfile.EMPTY;
      }
   }

   private record SailProfile(double coverage, boolean hasEnvelope, double hx, double hy, double hz, Vector3d center) {
      private static final SableWindForceHandler.SailProfile EMPTY = new SableWindForceHandler.SailProfile(0.0, false, 0.0, 0.0, 0.0, new Vector3d());

      double areaFacing(Vector3dc wind) {
         return SableWindMath.projectedArea(this.hx, this.hy, this.hz, wind.x(), wind.y(), wind.z());
      }
   }
}

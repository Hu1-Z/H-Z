package com.macatmovie.livingwind.server;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.mojang.logging.LogUtils;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.plot.PlotChunkHolder;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import org.joml.Vector3d;
import org.slf4j.Logger;

public final class AeronauticsKineticBearingWind {
   private static final TagKey<Block> SAILS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("create", "windmill_sails"));
   private static final TagKey<Block> SYMMETRIC_SAILS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("simulated", "symmetric_sails"));
   private static final Logger LOG = LogUtils.getLogger();
   private static final MethodHandle ATTACHED_ROTOR_ID = findAttachedRotorIdGetter();
   private static final AtomicBoolean REPORTED_ROTOR_ACCESS_FAILURE = new AtomicBoolean();
   private static final int MAX_SCAN_SAILS = 2048;
   private static final Direction[] SAIL_FACES = Direction.values();
   private static final Direction[] SYMMETRIC_NORMALS = new Direction[]{Direction.EAST, Direction.UP, Direction.SOUTH};
   private static final int MAX_SCAN_CHUNKS = 64;
   private static final long REFRESH_TICKS = 200L;
   private static final double BASE_MAX_TORQUE = 48000.0;
   private static final double MAX_TORQUE = 480000.0;
   private static final double TORQUE_PER_SAIL_RADIUS = 90.0;
   private static final double DRAG_PER_SAIL_RADIUS_SQUARED = 7.5;
   private static final double WIND_SPEED_METERS_PER_SECOND = 16.0;
   private static final double MAX_WIND_DRIVEN_OMEGA = Math.PI * 8.0 / 3.0;
   private static final double BASE_ANGULAR_ACCELERATION = 2.0;
   private static final double EXTRA_ACCELERATION_PER_STRENGTH = 2.5;
   private static final double MAX_ANGULAR_ACCELERATION = 6.0;
   private static final Map<ServerLevel, WindSnapshot> WIND = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ACTIVE_ROTORS = new ConcurrentHashMap<>();

   private AeronauticsKineticBearingWind() {
   }

   private static MethodHandle findAttachedRotorIdGetter() {
      try {
         Class<?> base = Class.forName(
            "dev.simulated_team.simulated.content.blocks.swivel_bearing.SwivelBearingBlockEntity", false, AeronauticsKineticBearingWind.class.getClassLoader()
         );
         return MethodHandles.publicLookup().findVirtual(base, "getSubLevelID", MethodType.methodType(UUID.class));
      } catch (ReflectiveOperationException | LinkageError exception) {
         LOG.warn("Living Wind: Transmission & Linkage rotor ID lookup is unavailable; skipping bearing wind drive safely.", exception);
         return null;
      }
   }

   private static boolean matchesAttachedRotor(BlockEntity bearing, ServerSubLevel rotor) {
      if (ATTACHED_ROTOR_ID == null) {
         return false;
      }

      try {
         return rotor.getUniqueId().equals((UUID)ATTACHED_ROTOR_ID.invoke((BlockEntity)bearing));
      } catch (Throwable failure) {
         if (REPORTED_ROTOR_ACCESS_FAILURE.compareAndSet(false, true)) {
            LOG.warn("Living Wind: cannot identify attached kinetic bearing rotor; skipping wind drive.", failure);
         }

         return false;
      }
   }

   public static void start() {
      NeoForge.EVENT_BUS.addListener(Post.class, AeronauticsKineticBearingWind::afterTick);
      NeoForge.EVENT_BUS.addListener(Unload.class, AeronauticsKineticBearingWind::onUnload);
   }

   private static void afterTick(Post event) {
      if (event.getLevel() instanceof ServerLevel server) {
         if ((Boolean)WindConfig.AERONAUTICS_KINETIC_BEARING_ENABLED.get()) {
            WIND.put(server, WindApi.get(server));
         } else {
            WIND.remove(server);
         }
      }
   }

   private static void onUnload(Unload event) {
      if (event.getLevel() instanceof ServerLevel server) {
         WIND.remove(server);
         ACTIVE_ROTORS.clear();
      }
   }

   public static boolean isDrivenRotor(ServerSubLevel ship, long gameTick) {
      Long last = ACTIVE_ROTORS.get(ship.getUniqueId());
      return last != null && gameTick >= last && gameTick - last <= 4L;
   }

   public static void onRotorRemoved(SubLevel ship) {
      ACTIVE_ROTORS.remove(ship.getUniqueId());
   }

   private static Direction axisOf(BlockEntity bearing) {
      BlockState state = bearing.getBlockState();

      for (Property<?> property : state.getProperties()) {
         if (property.getName().equals("facing")) {
            Comparable<?> facing = (Comparable<?>)state.getValues().get(property);
            if (facing instanceof Direction direction) {
               return direction;
            }
         }
      }

      return Direction.NORTH;
   }

   private static AeronauticsKineticBearingWind.RotorProfile inspect(ServerSubLevel ship, Vector3d axis, Vector3d pivot) {
      int count = 0;
      int directionalCount = 0;
      int symmetricCount = 0;
      int scannedChunks = 0;
      int[] faces = new int[SAIL_FACES.length];
      double[] moments = new double[SAIL_FACES.length];
      int[] symmetricFaces = new int[SAIL_FACES.length];
      double[] symmetricMoments = new double[SAIL_FACES.length];
      double radiusSquaredSum = 0.0;

      label151:
      for (PlotChunkHolder holder : ship.getPlot().getLoadedChunks()) {
         if (++scannedChunks > 64) {
            break;
         }

         LevelChunk chunk = holder.getChunk();
         if (chunk != null && !chunk.isEmpty()) {
            LevelChunkSection[] sections = chunk.getSections();

            for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
               LevelChunkSection section = sections[sectionIndex];
               if (section != null && !section.hasOnlyAir() && section.maybeHas(statex -> statex.is(SAILS) || statex.is(SYMMETRIC_SAILS))) {
                  int baseX = chunk.getPos().getMinBlockX();
                  int baseY = SectionPos.sectionToBlockCoord(chunk.getMinSection() + sectionIndex);
                  int baseZ = chunk.getPos().getMinBlockZ();

                  for (int x = 0; x < 16; x++) {
                     for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                           BlockState state = section.getBlockState(x, y, z);
                           boolean symmetric = state.is(SYMMETRIC_SAILS) && state.hasProperty(BlockStateProperties.AXIS);
                           if (symmetric || state.is(SAILS) && state.hasProperty(BlockStateProperties.FACING)) {
                              Direction normal;
                              if (symmetric) {
                                 normal = switch ((Axis)state.getValue(BlockStateProperties.AXIS)) {
                                    case X -> Direction.EAST;
                                    case Y -> Direction.UP;
                                    case Z -> Direction.SOUTH;
                                    default -> throw new MatchException(null, null);
                                 };
                              } else {
                                 normal = (Direction)state.getValue(BlockStateProperties.FACING);
                              }

                              int index = normal.ordinal();
                              double rx = baseX + x + 0.5 - pivot.x;
                              double ry = baseY + y + 0.5 - pivot.y;
                              double rz = baseZ + z + 0.5 - pivot.z;
                              double axialOffset = rx * axis.x + ry * axis.y + rz * axis.z;
                              double radialSq = rx * rx + ry * ry + rz * rz - axialOffset * axialOffset;
                              if (radialSq < 0.0) {
                                 radialSq = 0.0;
                              }

                              radiusSquaredSum += radialSq;
                              double moment = axis.x * (rz * normal.getStepY() - ry * normal.getStepZ())
                                 + axis.y * (rx * normal.getStepZ() - rz * normal.getStepX())
                                 + axis.z * (ry * normal.getStepX() - rx * normal.getStepY());
                              if (symmetric) {
                                 symmetricFaces[index]++;
                                 symmetricMoments[index] += moment;
                                 symmetricCount++;
                              } else {
                                 faces[index]++;
                                 moments[index] += moment;
                                 directionalCount++;
                              }

                              if (++count >= 2048) {
                                 break;
                              }
                           }
                        }

                        if (count >= 2048) {
                           break;
                        }
                     }

                     if (count >= 2048) {
                        break;
                     }
                  }

                  if (count >= 2048) {
                     if (count >= 2048) {
                        break label151;
                     }
                     continue label151;
                  }
               }
            }
            break;
         }
      }

      if (count < 2) {
         return AeronauticsKineticBearingWind.RotorProfile.NONE;
      }

      double radius = Math.min(12.0, Math.sqrt(radiusSquaredSum / count));
      double maxMoment = count * radius;

      for (int i = 0; i < moments.length; i++) {
         moments[i] = Math.max(-maxMoment, Math.min(maxMoment, moments[i]));
         symmetricMoments[i] = Math.max(-maxMoment, Math.min(maxMoment, symmetricMoments[i]));
      }

      double maximumMoment = 0.0;

      for (Direction face : SAIL_FACES) {
         int i = face.ordinal();
         maximumMoment += Math.abs(moments[i]) + Math.abs(symmetricMoments[i]);
         if (Math.abs(axis.y) < 0.5) {
            double alongAxle = axis.x * face.getStepX() + axis.y * face.getStepY() + axis.z * face.getStepZ();
            if (Math.abs(alongAxle) > 0.95) {
               maximumMoment += (faces[i] + symmetricFaces[i]) * radius * 0.65;
            }
         }
      }

      return new AeronauticsKineticBearingWind.RotorProfile(
         count, directionalCount, symmetricCount, radius, faces, moments, symmetricFaces, symmetricMoments, maximumMoment
      );
   }

   public static final class RotorCache {
      private long lastScanTick = Long.MIN_VALUE;
      private long lastDiagnosticsTick = Long.MIN_VALUE;
      private ServerSubLevel cachedShip;
      private ServerSubLevel cachedParent;
      private RigidBodyHandle cachedParentHandle;
      private AeronauticsKineticBearingWind.RotorProfile profile = AeronauticsKineticBearingWind.RotorProfile.NONE;
      private final Vector3d worldAxis = new Vector3d();
      private final Vector3d worldPivot = new Vector3d();
      private final Vector3d localWind = new Vector3d();
      private final Vector3d worldWind = new Vector3d();
      private final Vector3d localAxis = new Vector3d();
      private final Vector3d angularVelocity = new Vector3d();
      private final Vector3d parentAngularVelocity = new Vector3d();
      private final Vector3d parentLinearVelocity = new Vector3d();
      private final Vector3d parentPointVelocity = new Vector3d();
      private final Vector3d impulse = new Vector3d();
      private final Vector3d inertiaDirection = new Vector3d();

      public void physicsTick(BlockEntity bearing, ServerSubLevel ship, RigidBodyHandle handle, double timeStep) {
         if (bearing.getLevel() instanceof ServerLevel level
            && handle.isValid()
            && timeStep > 0.0
            && !(timeStep > 0.2)
            && (Boolean)WindConfig.AERONAUTICS_KINETIC_BEARING_ENABLED.get()) {
            WindSnapshot wind = AeronauticsKineticBearingWind.WIND.get(level);
            if (wind != null && AeronauticsKineticBearingWind.matchesAttachedRotor(bearing, ship)) {
               Direction bearingFacing = AeronauticsKineticBearingWind.axisOf(bearing);
               this.worldAxis.set(bearingFacing.getStepX(), bearingFacing.getStepY(), bearingFacing.getStepZ());
               SubLevel containing = Sable.HELPER.getContaining(bearing);
               if (containing != null) {
                  containing.logicalPose().transformNormal(this.worldAxis, this.worldAxis);
               }

               if (!(this.worldAxis.lengthSquared() < 1.0E-8)) {
                  this.worldAxis.normalize();
                  ship.logicalPose().transformNormalInverse(this.worldAxis, this.localAxis);
                  if (!(this.localAxis.lengthSquared() < 1.0E-8)) {
                     this.localAxis.normalize();
                     this.worldPivot.set(bearing.getBlockPos().getX() + 0.5, bearing.getBlockPos().getY() + 0.5, bearing.getBlockPos().getZ() + 0.5);
                     if (containing != null) {
                        containing.logicalPose().transformPosition(this.worldPivot, this.worldPivot);
                     }

                     RigidBodyHandle parentHandle = containing instanceof ServerSubLevel parent && parent != ship ? this.getParentHandle(parent) : null;
                     if (parentHandle == null) {
                        this.cachedParent = null;
                        this.cachedParentHandle = null;
                     }

                     long tick = level.getGameTime();
                     if (this.needsRefresh(ship, tick)) {
                        Vector3d pivotLocal = ship.logicalPose().transformPositionInverse(this.worldPivot, new Vector3d());
                        this.profile = AeronauticsKineticBearingWind.inspect(ship, this.localAxis, pivotLocal);
                        this.cachedShip = ship;
                        this.lastScanTick = tick;
                        if ((Boolean)WindConfig.AERONAUTICS_KINETIC_BEARING_DEBUG.get()) {
                           AeronauticsKineticBearingWind.LOG
                              .info(
                                 "Living Wind rotor at {}: body {}, {} sails ({} regular, {} symmetric), radius {}, regular N/S/E/W/U/D: {}/{}/{}/{}/{}/{}, symmetric axes X/Y/Z: {}/{}/{}",
                                 new Object[]{
                                    bearing.getBlockPos(),
                                    ship.getUniqueId(),
                                    this.profile.sails,
                                    this.profile.directionalSails,
                                    this.profile.symmetricSails,
                                    String.format(Locale.ROOT, "%.2f", this.profile.radius),
                                    this.profile.faces[Direction.NORTH.ordinal()],
                                    this.profile.faces[Direction.SOUTH.ordinal()],
                                    this.profile.faces[Direction.EAST.ordinal()],
                                    this.profile.faces[Direction.WEST.ordinal()],
                                    this.profile.faces[Direction.UP.ordinal()],
                                    this.profile.faces[Direction.DOWN.ordinal()],
                                    this.profile.symmetricFaces[Direction.EAST.ordinal()],
                                    this.profile.symmetricFaces[Direction.UP.ordinal()],
                                    this.profile.symmetricFaces[Direction.SOUTH.ordinal()]
                                 }
                              );
                        }
                     }

                     if (this.profile.sails >= 2 && !(this.profile.radius < 0.5)) {
                        AeronauticsKineticBearingWind.ACTIVE_ROTORS.put(ship.getUniqueId(), tick);
                        double ambientStrength = Math.max(
                           0.0, Math.min(3.0, wind.strength() * WindApi.altitudeMultiplier(level, (int)Math.floor(this.worldPivot.y)))
                        );
                        double radians = Math.toRadians(wind.directionDegrees());
                        this.worldWind.set(-Math.sin(radians) * ambientStrength, 0.0, Math.cos(radians) * ambientStrength);
                        double parentSpeed = 0.0;
                        if (parentHandle != null) {
                           parentHandle.getLinearVelocity(this.parentLinearVelocity);
                           parentHandle.getAngularVelocity(this.parentAngularVelocity);
                           this.parentPointVelocity.set(this.worldPivot).sub(containing.logicalPose().position());
                           this.parentAngularVelocity.cross(this.parentPointVelocity, this.parentPointVelocity);
                           this.parentPointVelocity.add(this.parentLinearVelocity);
                           if (!Double.isFinite(this.parentPointVelocity.lengthSquared())) {
                              return;
                           }

                           parentSpeed = this.parentPointVelocity.length();
                           this.worldWind.sub(this.parentPointVelocity.mul(0.0625));
                        }

                        if (Double.isFinite(this.worldWind.lengthSquared())) {
                           double strength = Math.min(3.0, this.worldWind.length());
                           if (!(strength < 1.0E-6)) {
                              ship.logicalPose().transformNormalInverse(this.worldWind, this.localWind);
                              if (!(this.localWind.lengthSquared() < 1.0E-8)) {
                                 this.localWind.normalize();
                                 double turningMoment = 0.0;

                                 for (Direction face : AeronauticsKineticBearingWind.SAIL_FACES) {
                                    int n = this.profile.faces[face.ordinal()];
                                    if (n != 0) {
                                       double incoming = -(
                                          this.localWind.x * face.getStepX() + this.localWind.y * face.getStepY() + this.localWind.z * face.getStepZ()
                                       );
                                       if (!(incoming <= 0.0)) {
                                          double pressureAtFace = incoming * incoming;
                                          turningMoment += this.profile.moments[face.ordinal()] * pressureAtFace;
                                          if (Math.abs(this.localAxis.y) < 0.5) {
                                             double normalAlongAxle = this.localAxis.x * face.getStepX()
                                                + this.localAxis.y * face.getStepY()
                                                + this.localAxis.z * face.getStepZ();
                                             if (Math.abs(normalAlongAxle) > 0.95) {
                                                turningMoment += n * this.profile.radius * normalAlongAxle * pressureAtFace * 0.65;
                                             }
                                          }
                                       }
                                    }
                                 }

                                 for (Direction normal : AeronauticsKineticBearingWind.SYMMETRIC_NORMALS) {
                                    int n = this.profile.symmetricFaces[normal.ordinal()];
                                    if (n != 0) {
                                       double incoming = -(
                                          this.localWind.x * normal.getStepX() + this.localWind.y * normal.getStepY() + this.localWind.z * normal.getStepZ()
                                       );
                                       double signedPressure = incoming * Math.abs(incoming);
                                       turningMoment += this.profile.symmetricMoments[normal.ordinal()] * signedPressure;
                                       if (Math.abs(this.localAxis.y) < 0.5) {
                                          double normalAlongAxle = this.localAxis.x * normal.getStepX()
                                             + this.localAxis.y * normal.getStepY()
                                             + this.localAxis.z * normal.getStepZ();
                                          if (Math.abs(normalAlongAxle) > 0.95) {
                                             turningMoment += n * this.profile.radius * normalAlongAxle * signedPressure * 0.65;
                                          }
                                       }
                                    }
                                 }

                                 double directionalEfficiency = this.profile.maximumMoment > 1.0E-8
                                    ? Math.min(1.0, Math.abs(turningMoment) / this.profile.maximumMoment)
                                    : 0.0;
                                 double pressure = 0.3 * strength + 0.7 * strength * strength;
                                 double driveTorque = 90.0 * turningMoment * pressure * (Double)WindConfig.AERONAUTICS_KINETIC_BEARING_MULTIPLIER.get();
                                 if (Double.isFinite(driveTorque)) {
                                    double omega = handle.getAngularVelocity(this.angularVelocity).dot(this.worldAxis)
                                       - (parentHandle != null ? this.parentAngularVelocity.dot(this.worldAxis) : 0.0);
                                    if (Math.abs(omega) >= Math.PI * 8.0 / 3.0 && Math.signum(omega) == Math.signum(driveTorque)) {
                                       driveTorque = 0.0;
                                    }

                                    double dragTorque = 7.5 * this.profile.sails * this.profile.radius * this.profile.radius * omega * Math.abs(omega);
                                    double rawTorque = driveTorque - dragTorque;
                                    double higherWindFraction = Math.min(1.0, Math.max(0.0, (strength - 0.5) / 1.5));
                                    double torqueLimit = 48000.0 + 432000.0 * higherWindFraction;
                                    boolean torqueLimited = Math.abs(rawTorque) > torqueLimit;
                                    double torque = Math.max(-torqueLimit, Math.min(torqueLimit, rawTorque));
                                    if (Double.isFinite(torque)) {
                                       double angularImpulse = torque * timeStep;
                                       if (ship.getMassTracker() != null && ship.getMassTracker().getInverseInertiaTensor() != null) {
                                          ship.getMassTracker().getInverseInertiaTensor().transform(this.localAxis, this.inertiaDirection);
                                          double inverseInertia = this.localAxis.dot(this.inertiaDirection);
                                          if (inverseInertia > 1.0E-12 && Double.isFinite(inverseInertia)) {
                                             double excessStrength = Math.max(0.0, strength - 0.5);
                                             double strengthAccelerationLimit = Math.min(6.0, 2.0 + 2.5 * excessStrength);
                                             double directionFactor = Math.min(1.0, directionalEfficiency * 1.5);
                                             double maxAcceleration = 2.0 + (strengthAccelerationLimit - 2.0) * directionFactor;
                                             double maxImpulse = maxAcceleration * timeStep / inverseInertia;
                                             boolean accelerationLimited = Math.abs(angularImpulse) > maxImpulse;
                                             angularImpulse = Math.max(-maxImpulse, Math.min(maxImpulse, angularImpulse));
                                             if ((Boolean)WindConfig.AERONAUTICS_KINETIC_BEARING_DEBUG.get()
                                                && (
                                                   this.lastDiagnosticsTick == Long.MIN_VALUE
                                                      || tick < this.lastDiagnosticsTick
                                                      || tick - this.lastDiagnosticsTick >= 100L
                                                )) {
                                                this.lastDiagnosticsTick = tick;
                                                AeronauticsKineticBearingWind.LOG
                                                   .info(
                                                      "Living Wind rotor drive at {}: shipMounted={}, worldY={}, wind={}, windDir={}, localWind=({},{},{}), worldAxis=({},{},{}), shipHubSpeed={}m/s, relativeRPM={}, moment={}, alignment={}, drive={}, drag={}, net={}, accelLimit={}, torqueCapped={}, accelCapped={}",
                                                      new Object[]{
                                                         bearing.getBlockPos(),
                                                         parentHandle != null,
                                                         String.format(Locale.ROOT, "%.1f", this.worldPivot.y),
                                                         String.format(Locale.ROOT, "%.2f", strength),
                                                         String.format(Locale.ROOT, "%.0f", wind.directionDegrees()),
                                                         String.format(Locale.ROOT, "%.2f", this.localWind.x),
                                                         String.format(Locale.ROOT, "%.2f", this.localWind.y),
                                                         String.format(Locale.ROOT, "%.2f", this.localWind.z),
                                                         String.format(Locale.ROOT, "%.2f", this.worldAxis.x),
                                                         String.format(Locale.ROOT, "%.2f", this.worldAxis.y),
                                                         String.format(Locale.ROOT, "%.2f", this.worldAxis.z),
                                                         String.format(Locale.ROOT, "%.2f", parentSpeed),
                                                         String.format(Locale.ROOT, "%.2f", omega * 60.0 / (Math.PI * 2)),
                                                         String.format(Locale.ROOT, "%.1f", turningMoment),
                                                         String.format(Locale.ROOT, "%.2f", directionFactor),
                                                         String.format(Locale.ROOT, "%.0f", driveTorque),
                                                         String.format(Locale.ROOT, "%.0f", dragTorque),
                                                         String.format(Locale.ROOT, "%.0f", torque),
                                                         String.format(Locale.ROOT, "%.2f", maxAcceleration),
                                                         torqueLimited,
                                                         accelerationLimited
                                                      }
                                                   );
                                             }

                                             if (Math.abs(angularImpulse) > 1.0E-12) {
                                                handle.applyAngularImpulse(this.impulse.set(this.localAxis).mul(angularImpulse));
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      private RigidBodyHandle getParentHandle(ServerSubLevel parent) {
         if (this.cachedParent != parent || this.cachedParentHandle == null || !this.cachedParentHandle.isValid()) {
            this.cachedParent = parent;
            this.cachedParentHandle = RigidBodyHandle.of(parent);
         }

         return this.cachedParentHandle != null && this.cachedParentHandle.isValid() ? this.cachedParentHandle : null;
      }

      private boolean needsRefresh(ServerSubLevel ship, long tick) {
         return ship != this.cachedShip || tick < this.lastScanTick || tick - this.lastScanTick >= 200L;
      }
   }

   private record RotorProfile(
      int sails,
      int directionalSails,
      int symmetricSails,
      double radius,
      int[] faces,
      double[] moments,
      int[] symmetricFaces,
      double[] symmetricMoments,
      double maximumMoment
   ) {
      private static final AeronauticsKineticBearingWind.RotorProfile NONE = new AeronauticsKineticBearingWind.RotorProfile(
         0, 0, 0, 0.0, new int[6], new double[6], new int[6], new double[6], 0.0
      );
   }
}

package dev.lopyluna.dndesires.compat.sable;

import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType.AirFlowParticleAccess;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import dev.lopyluna.dndesires.register.DesiresFanProcessingTypes;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FanSailParticles {
   private static final int TRACK_TTL = 80;
   private static final Map<String, FanSailParticles.TrackedFanSail> TRACKED = new HashMap<>();

   public static void track(Level level, BlockPos pos, BlockState state) {
      if (level.isClientSide) {
         if (getProcessingType(state) != null) {
            if (Sable.HELPER.getContaining(level, pos) != null) {
               TRACKED.put(key(level, pos), new FanSailParticles.TrackedFanSail(level, pos.immutable(), state, 80));
            }
         }
      }
   }

   public static void tick() {
      Iterator<FanSailParticles.TrackedFanSail> iterator = TRACKED.values().iterator();

      while (iterator.hasNext()) {
         FanSailParticles.TrackedFanSail tracked = iterator.next();
         Level level = tracked.level().get();
         if (level != null && level.isClientSide && tracked.ttl() > 0) {
            tracked.decrementTtl();
            spawn(level, tracked.pos(), tracked.state(), level.random);
         } else {
            iterator.remove();
         }
      }
   }

   public static void clear() {
      TRACKED.clear();
   }

   private static void spawn(final Level level, BlockPos pos, BlockState state, final RandomSource random) {
      if (!(random.nextFloat() >= 0.25)) {
         FanProcessingType type = getProcessingType(state);
         if (type != null) {
            SubLevel subLevel = Sable.HELPER.getContaining(level, pos);
            if (subLevel != null) {
               double subLevelSpeed = Sable.HELPER.getVelocity(level, VecHelper.getCenterOf(pos)).length();
               int morphPasses = Mth.clamp(Mth.ceil(subLevelSpeed * 0.5), 0, 10);
               if (morphPasses > 0) {
                  Vec3 localCenter = VecHelper.getCenterOf(pos);

                  for (int i = 0; i < morphPasses; i++) {
                     Vec3 localOffset = VecHelper.offsetRandomly(Vec3.ZERO, random, 0.6F);
                     final Vec3 spawnPos = Sable.HELPER.projectOutOfSubLevel(level, localCenter.add(localOffset));

                     final class ParticleAccess implements AirFlowParticleAccess {
                        private int color = 15658734;
                        private float alpha = 0.25F;

                        public void setColor(int color) {
                           this.color = color;
                        }

                        public void setAlpha(float alpha) {
                           this.alpha = alpha;
                        }

                        public void spawnExtraParticle(ParticleOptions options, float speedMultiplier) {
                           if (!(options instanceof BlockParticleOption)) {
                              level.addParticle(options, spawnPos.x, spawnPos.y, spawnPos.z, 0.0, 0.0, 0.0);
                           }
                        }

                        private void spawnMainParticle() {
                           float clampedAlpha = Mth.clamp(this.alpha, 0.0F, 1.0F);
                           if (!(clampedAlpha <= 0.0F) && !(random.nextFloat() > clampedAlpha)) {
                              level.addParticle(
                                 new DustParticleOptions(new Color(this.color).asVectorF(), 0.75F + clampedAlpha * 0.25F),
                                 spawnPos.x,
                                 spawnPos.y,
                                 spawnPos.z,
                                 0.0,
                                 0.0,
                                 0.0
                              );
                           }
                        }
                     }

                     ParticleAccess particleAccess = new ParticleAccess();
                     type.morphAirFlow(particleAccess, random);
                     particleAccess.spawnMainParticle();
                  }
               }
            }
         }
      }
   }

   @Nullable
   private static FanProcessingType getProcessingType(BlockState state) {
      Block block = state.getBlock();
      if (DesiresBlocks.SPLASHING_SAIL.is(block)) {
         return AllFanProcessingTypes.SPLASHING;
      } else if (DesiresBlocks.HAUNTING_SAIL.is(block)) {
         return AllFanProcessingTypes.HAUNTING;
      } else if (DesiresBlocks.SMOKING_SAIL.is(block)) {
         return AllFanProcessingTypes.SMOKING;
      } else if (DesiresBlocks.BLASTING_SAIL.is(block)) {
         return AllFanProcessingTypes.BLASTING;
      } else if (DesiresBlocks.SEETHING_SAIL.is(block)) {
         return DesiresFanProcessingTypes.SEETHING_TYPE;
      } else if (DesiresBlocks.FREEZING_SAIL.is(block)) {
         return DesiresFanProcessingTypes.FREEZING_TYPE;
      } else if (DesiresBlocks.SANDING_SAIL.is(block)) {
         return DesiresFanProcessingTypes.SANDING_TYPE;
      } else {
         return DesiresBlocks.DRAGON_BREATHING_SAIL.is(block) ? DesiresFanProcessingTypes.DRAGON_BREATHING_TYPE : null;
      }
   }

   private static String key(Level level, BlockPos pos) {
      return System.identityHashCode(level) + ":" + pos.asLong();
   }

   private record TrackedFanSail(WeakReference<Level> level, BlockPos pos, BlockState state, int[] ttlBox) {
      private TrackedFanSail(Level level, BlockPos pos, BlockState state, int ttl) {
         this(new WeakReference<>(level), pos, state, new int[]{ttl});
      }

      private int ttl() {
         return this.ttlBox[0];
      }

      private void decrementTtl() {
         this.ttlBox[0]--;
      }
   }
}

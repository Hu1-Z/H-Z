package net.karto.mc2.mc2_interactivefoliage.gpu;

import com.github.razorplay01.sway.client.SwayData;
import com.github.razorplay01.sway.config.SwayConfig;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SnowShakeParticles {
   private static final float PUSHED = 0.05F;
   private static final int MOST_PARTICLES = 5;
   private static final int FEWEST_PARTICLES = 2;
   private static final float CRUMB_SHARE = 0.25F;
   private static final int COOLDOWN_TICKS = 20;
   private static final double PUSH_SPEED = 0.035;
   private static final double LIFT_SPEED = 0.02;
   private static final double SPREAD_SPEED = 0.012;
   private static final double TALL_PLANT_REACH = 0.3;
   private static Set<BlockPos> pushed = new HashSet<>();
   private static final Map<BlockPos, Long> LAST_SHAKE = new HashMap<>();

   private SnowShakeParticles() {
   }

   public static void tick() {
      ClientLevel level = Minecraft.getInstance().level;
      Map<BlockPos, SwayData> forces = GpuFoliageInteraction.swayForces();
      if (level != null && SnowRealMagicCompat.isAvailable() && !forces.isEmpty()) {
         long now = level.getGameTime();
         Set<BlockPos> pushedNow = new HashSet<>();

         for (Entry<BlockPos, SwayData> entry : forces.entrySet()) {
            SwayData force = entry.getValue();
            if (force != null && !(force.intensity < 0.05F)) {
               BlockPos pos = entry.getKey();
               pushedNow.add(pos);
               if (!pushed.contains(pos)) {
                  BlockState plant = SnowRealMagicCompat.plantIn(level, pos, level.getBlockState(pos));
                  if (plant != null && GpuFoliageSplit.isFoliage(plant)) {
                     Long last = LAST_SHAKE.get(pos);
                     if (last == null || now - last >= 20L) {
                        LAST_SHAKE.put(pos, now);
                        shake(level, pos, plant, force);
                     }
                  }
               }
            }
         }

         pushed = pushedNow;
         if ((now & 63L) == 0L) {
            LAST_SHAKE.values().removeIf(time -> now - time >= 20L);
         }
      } else {
         pushed.clear();
      }
   }

   private static void shake(ClientLevel level, BlockPos pos, BlockState plant, SwayData force) {
      RandomSource random = level.getRandom();
      float strength = Math.min(1.0F, force.intensity / Math.max(0.01F, SwayConfig.INSTANCE.intensity));
      int count = Math.max(2, Math.round(5.0F * strength));
      double top = pos.getY() + topOf(level, pos, plant);
      ParticleOptions crumb = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW.defaultBlockState());

      for (int i = 0; i < count; i++) {
         double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
         double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
         double y = top - random.nextDouble() * 0.35;
         double vx = force.nx * 0.035 + (random.nextDouble() - 0.5) * 0.012;
         double vz = force.nz * 0.035 + (random.nextDouble() - 0.5) * 0.012;
         double vy = 0.02 * random.nextDouble();
         level.addParticle((ParticleOptions)(random.nextFloat() < 0.25F ? crumb : ParticleTypes.SNOWFLAKE), x, y, z, vx, vy, vz);
      }
   }

   private static double topOf(ClientLevel level, BlockPos pos, BlockState plant) {
      if (plant.hasProperty(DoublePlantBlock.HALF)) {
         BlockPos above = pos.above();
         BlockState upper = level.getBlockState(above);
         if (upper.getBlock() == plant.getBlock()) {
            return 1.0 + Math.min(0.3, heightOf(level, above, upper));
         }
      }

      return heightOf(level, pos, plant);
   }

   private static double heightOf(ClientLevel level, BlockPos pos, BlockState state) {
      VoxelShape shape = state.getShape(level, pos);
      return shape.isEmpty() ? 0.8 : shape.max(Axis.Y);
   }
}

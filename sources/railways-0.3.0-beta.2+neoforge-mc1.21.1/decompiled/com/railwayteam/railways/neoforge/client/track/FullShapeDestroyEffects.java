package com.railwayteam.railways.neoforge.client.track;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

public class FullShapeDestroyEffects implements IClientBlockExtensions {
   public static final FullShapeDestroyEffects INSTANCE = new FullShapeDestroyEffects();
   private static final int DESTROY_PARTICLE_COUNT = 64;

   private FullShapeDestroyEffects() {
   }

   public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
      if (state.getRenderShape() == RenderShape.INVISIBLE) {
         return true;
      }

      spawnParticlesFromShape(state, level, pos, level.getRandom(), 64);
      return true;
   }

   private static void spawnParticlesFromShape(BlockState state, Level level, BlockPos pos, RandomSource random, int count) {
      VoxelShape shape = state.getShape(level, pos);
      List<AABB> aabbs = new ArrayList<>(shape.toAabbs());
      if (aabbs.isEmpty()) {
         aabbs.add(shape.bounds());
      }

      double totalVolume = 0.0;
      double[] cumulative = new double[aabbs.size()];

      for (int i = 0; i < aabbs.size(); i++) {
         AABB bb = aabbs.get(i);
         double v = bb.getXsize() * bb.getYsize() * bb.getZsize();
         v = Math.max(v, 1.0E-6);
         totalVolume += v;
         cumulative[i] = totalVolume;
      }

      BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, state);

      for (int i = 0; i < count; i++) {
         AABB bb = pickAabbWeighted(aabbs, cumulative, totalVolume, random);
         double x = pos.getX() + Mth.lerp(random.nextDouble(), bb.minX, bb.maxX);
         double y = pos.getY() + Mth.lerp(random.nextDouble(), bb.minY, bb.maxY);
         double z = pos.getZ() + Mth.lerp(random.nextDouble(), bb.minZ, bb.maxZ);
         double vx = (random.nextDouble() - 0.5) * 0.15;
         double vy = (random.nextDouble() - 0.5) * 0.15;
         double vz = (random.nextDouble() - 0.5) * 0.15;
         level.addParticle(particle, x, y, z, vx, vy, vz);
      }
   }

   private static AABB pickAabbWeighted(List<AABB> aabbs, double[] cumulative, double totalVolume, RandomSource random) {
      double r = random.nextDouble() * totalVolume;
      int idx = Arrays.binarySearch(cumulative, r);
      if (idx < 0) {
         idx = -idx - 1;
      }

      idx = Mth.clamp(idx, 0, aabbs.size() - 1);
      return aabbs.get(idx);
   }
}

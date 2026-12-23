package com.tacz.guns.client.particle;

import com.tacz.guns.compat.sable.SableCompat;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.particles.BulletHoleOption;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class HitBlockEffectHandler {
   private static final int MAX_SAME_STEP_SOUND_PER_TICK = 1;
   private static final double MAX_HIT_STEP_SOUND_DISTANCE_SQR = 4096.0;
   private static final Map<SoundEvent, HitBlockEffectHandler.SoundLimit> STEP_SOUND_LIMITS = new HashMap<>();

   private HitBlockEffectHandler() {
   }

   public static void handle(
      ClientLevel level, Vec3 hitPos, Direction direction, BlockPos blockPos, String ammoId, String gunId, String gunDisplayId, boolean incendiary
   ) {
      BlockState state = level.getBlockState(blockPos);
      if (!state.is((Block)ModBlocks.TARGET.get()) && !shouldRemove(level, blockPos, hitPos)) {
         Vec3 worldHitPos = SableCompat.toWorldPosition(level, hitPos);
         HitSurfaceParticleSpawner.spawn(level, worldHitPos, direction, blockPos, ammoId, gunId, gunDisplayId, incendiary);
         playHitBlockStepSound(level, state, worldHitPos.x, worldHitPos.y, worldHitPos.z);
         if (BulletHoleParticle.isBulletHoleEnabled(ammoId, gunId, gunDisplayId)) {
            level.addParticle(
               new BulletHoleOption(direction, blockPos, ammoId, gunId, gunDisplayId, incendiary), true, hitPos.x, hitPos.y, hitPos.z, 0.0, 0.0, 0.0
            );
         }
      }
   }

   private static void playHitBlockStepSound(ClientLevel level, BlockState state, double x, double y, double z) {
      if (canHearHitBlockStepSound(x, y, z)) {
         SoundType soundType = state.getSoundType();
         SoundEvent stepSound = soundType.getStepSound();
         if (canPlayStepSound(level, stepSound)) {
            float volume = soundType.getVolume() * 0.6F;
            float pitch = soundType.getPitch() * (0.9F + level.random.nextFloat() * 0.2F);
            level.playLocalSound(x, y, z, stepSound, SoundSource.BLOCKS, volume, pitch, false);
         }
      }
   }

   private static boolean canHearHitBlockStepSound(double x, double y, double z) {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft.player == null ? false : minecraft.player.distanceToSqr(x, y, z) <= 4096.0;
   }

   private static boolean canPlayStepSound(ClientLevel level, SoundEvent sound) {
      long gameTime = level.getGameTime();
      HitBlockEffectHandler.SoundLimit limit = STEP_SOUND_LIMITS.get(sound);
      if (limit == null || limit.gameTime != gameTime) {
         STEP_SOUND_LIMITS.put(sound, new HitBlockEffectHandler.SoundLimit(gameTime, 1));
         return true;
      }

      if (limit.count >= 1) {
         return false;
      }

      limit.count++;
      return true;
   }

   private static boolean shouldRemove(ClientLevel level, BlockPos blockPos, Vec3 hitPos) {
      BlockState blockState = level.getBlockState(blockPos);
      if (blockState.isAir()) {
         return true;
      }

      VoxelShape shape = blockState.getCollisionShape(level, blockPos);
      if (shape.isEmpty()) {
         return true;
      }

      AABB baseBlockBoundingBox = shape.bounds();
      AABB blockBoundingBox = baseBlockBoundingBox.move(blockPos);
      Vec3 localHitPos = SableCompat.toLocalPosition(level, blockPos, hitPos);
      boolean intersects = blockBoundingBox.intersects(
         localHitPos.x - 0.1, localHitPos.y - 0.1, localHitPos.z - 0.1, localHitPos.x + 0.1, localHitPos.y + 0.1, localHitPos.z + 0.1
      );
      return !intersects;
   }

   private static class SoundLimit {
      private final long gameTime;
      private int count;

      private SoundLimit(long gameTime, int count) {
         this.gameTime = gameTime;
         this.count = count;
      }
   }
}

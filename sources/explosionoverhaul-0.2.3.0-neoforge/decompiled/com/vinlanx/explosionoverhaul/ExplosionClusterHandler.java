package com.vinlanx.explosionoverhaul;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ExplosionClusterHandler {
   public static float calculateClusteredPower(Level level, Vec3 explosionPos, float initialPower) {
      if (!(Boolean)Config.COMMON.enableExplosionClustering.get()) {
         return initialPower;
      }

      double searchRadius = getSearchRadius(initialPower);
      AABB searchBox = new AABB(
         explosionPos.x - searchRadius,
         explosionPos.y - searchRadius,
         explosionPos.z - searchRadius,
         explosionPos.x + searchRadius,
         explosionPos.y + searchRadius,
         explosionPos.z + searchRadius
      );
      List<PrimedTnt> tntEntities = level.getEntitiesOfClass(PrimedTnt.class, searchBox);
      List<Creeper> creepers = level.getEntitiesOfClass(Creeper.class, searchBox);
      List<AbstractMinecart> minecarts = level.getEntitiesOfClass(AbstractMinecart.class, searchBox);
      List<BlockPos> tntBlocks = new ArrayList<>();
      BlockPos centerPos = BlockPos.containing(explosionPos);
      int radiusBlocks = (int)Math.ceil(searchRadius);

      for (int x = -radiusBlocks; x <= radiusBlocks; x++) {
         for (int y = -radiusBlocks; y <= radiusBlocks; y++) {
            for (int z = -radiusBlocks; z <= radiusBlocks; z++) {
               BlockPos pos = centerPos.offset(x, y, z);
               BlockState state = level.getBlockState(pos);
               if (state.getBlock() == Blocks.TNT) {
                  tntBlocks.add(pos);
               }
            }
         }
      }

      boolean hasTntMinecart = minecarts.stream().anyMatch(c -> c.getType() == EntityType.TNT_MINECART);
      if (tntEntities.isEmpty() && tntBlocks.isEmpty() && creepers.isEmpty() && !hasTntMinecart) {
         return initialPower;
      }

      List<ExplosionClusterHandler.ExplosionSource> sources = new ArrayList<>();
      sources.add(new ExplosionClusterHandler.ExplosionSource(explosionPos, initialPower));

      for (PrimedTnt tnt : tntEntities) {
         if (!tnt.position().equals(explosionPos)) {
            sources.add(new ExplosionClusterHandler.ExplosionSource(tnt.position(), 4.0F));
         }
      }

      for (Creeper creeper : creepers) {
         if (!creeper.position().equals(explosionPos)) {
            sources.add(new ExplosionClusterHandler.ExplosionSource(creeper.position(), 3.0F));
         }
      }

      for (AbstractMinecart cart : minecarts) {
         if (cart.getType() == EntityType.TNT_MINECART && !cart.position().equals(explosionPos)) {
            sources.add(new ExplosionClusterHandler.ExplosionSource(cart.position(), 4.0F));
         }
      }

      for (BlockPos pos : tntBlocks) {
         Vec3 blockPos = Vec3.atCenterOf(pos);
         if (!blockPos.equals(explosionPos)) {
            sources.add(new ExplosionClusterHandler.ExplosionSource(blockPos, 4.0F));
         }
      }

      ExplosionClusterHandler.ExplosionSource mainSource = sources.stream().max((a, b) -> Float.compare(a.power, b.power)).orElse(sources.get(0));
      float totalPower = mainSource.power;

      for (ExplosionClusterHandler.ExplosionSource source : sources) {
         if (source != mainSource) {
            float addition = getPowerAddition(source.power);
            totalPower += addition;
         }
      }

      for (PrimedTnt tnt : tntEntities) {
         if (!tnt.position().equals(explosionPos)) {
            tnt.discard();
         }
      }

      for (Creeper creeper : creepers) {
         if (!creeper.position().equals(explosionPos)) {
            creeper.discard();
         }
      }

      for (AbstractMinecart cart : minecarts) {
         if (cart.getType() == EntityType.TNT_MINECART && !cart.position().equals(explosionPos)) {
            cart.discard();
         }
      }

      for (BlockPos pos : tntBlocks) {
         Vec3 blockPos = Vec3.atCenterOf(pos);
         if (!blockPos.equals(explosionPos)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
         }
      }

      float maxPower = ((Integer)Config.COMMON.maxClusterPower.get()).floatValue();
      return Math.min(totalPower, maxPower);
   }

   private static double getSearchRadius(float power) {
      if (power <= 4.0F) {
         return 3.0;
      } else if (power <= 10.0F) {
         return 5.0;
      } else if (power <= 25.0F) {
         return 10.0;
      } else {
         return power <= 35.0F ? 14.0 : 20.0;
      }
   }

   private static float getPowerAddition(float power) {
      if (power <= 4.0F) {
         return 2.0F;
      } else if (power <= 10.0F) {
         return 5.0F;
      } else if (power <= 25.0F) {
         return 10.0F;
      } else {
         return power <= 35.0F ? 15.0F : 15.0F;
      }
   }

   private static class ExplosionSource {
      Vec3 position;
      float power;

      ExplosionSource(Vec3 position, float power) {
         this.position = position;
         this.power = power;
      }
   }
}

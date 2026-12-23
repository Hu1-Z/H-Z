package top.npcpathfindinglegacy.pathfinding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import noppes.npcs.entity.EntityNPCInterface;
import top.npcpathfindinglegacy.NpcPathfindingConfig;

final class TerrainSampler {
   private final EntityNPCInterface npc;
   private final Level level;

   TerrainSampler(EntityNPCInterface npc, Level level) {
      this.npc = npc;
      this.level = level;
   }

   boolean loaded(BlockPos pos) {
      return pos != null && pos.getY() >= this.level.getMinBuildHeight() && pos.getY() < this.level.getMaxBuildHeight() && this.level.hasChunkAt(pos);
   }

   int classify(BlockPos pos) {
      if (!this.loaded(pos)) {
         return 0;
      }

      BlockState state = this.level.getBlockState(pos);
      if (!NpcPathfindingConfig.isBlacklisted(state.getBlock())
         && !state.getFluidState().is(FluidTags.LAVA)
         && !state.is(Blocks.FIRE)
         && !state.is(Blocks.SOUL_FIRE)
         && !state.is(Blocks.CACTUS)
         && !state.is(Blocks.MAGMA_BLOCK)
         && !state.is(Blocks.SWEET_BERRY_BUSH)
         && !state.is(Blocks.WITHER_ROSE)
         && (!state.is(Blocks.CAMPFIRE) && !state.is(Blocks.SOUL_CAMPFIRE) || !(Boolean)state.getValue(CampfireBlock.LIT))) {
         boolean ladder = state.is(BlockTags.CLIMBABLE) || state.isLadder(this.level, pos, this.npc);
         boolean water = state.getFluidState().is(FluidTags.WATER);
         VoxelShape shape = state.getCollisionShape(this.level, pos);
         int flags = ladder ? 4 : 0;
         if (water) {
            if (this.npc.ais != null && this.npc.ais.canSwim) {
               flags |= 9;
            }

            return flags;
         } else {
            boolean snow = GroundSurface.snowHeight(this.level, pos) >= 0.0;
            if (shape.isEmpty() || snow || ladder || this.interactableDoor(state) || NpcPathfindingConfig.isWhitelisted(state.getBlock())) {
               flags |= 1;
            }

            if (!shape.isEmpty() && !snow) {
               if (TerrainSnapshot.hasSupportTop(shape.bounds().maxY)) {
                  flags |= 2;
               }

               if (!ladder) {
                  if (state.isFaceSturdy(this.level, pos, Direction.NORTH)) {
                     flags |= 16;
                  }

                  if (state.isFaceSturdy(this.level, pos, Direction.SOUTH)) {
                     flags |= 32;
                  }

                  if (state.isFaceSturdy(this.level, pos, Direction.WEST)) {
                     flags |= 64;
                  }

                  if (state.isFaceSturdy(this.level, pos, Direction.EAST)) {
                     flags |= 128;
                  }
               }
            }

            return flags;
         }
      } else {
         return 0;
      }
   }

   boolean bodyClear(BlockPos feet) {
      int height = this.bodyHeight();
      int radius = this.bodyRadius();
      double floor = GroundSurface.bodyY(this.level, feet);

      for (int y = 0; y < height; y++) {
         for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
               BlockPos cell = feet.offset(dx, y, dz);
               double snow = GroundSurface.snowHeight(this.level, cell);
               if ((this.classify(cell) & 1) == 0 || snow > 0.0 && cell.getY() + snow > floor + 1.0E-6) {
                  return false;
               }
            }
         }
      }

      double snow = GroundSurface.snowHeight(this.level, feet);
      if (snow > 0.0) {
         double base = feet.getY() + snow;
         int top = (int)Math.floor(base + this.npc.getBbHeight() - 1.0E-6);

         for (int y = feet.getY(); y <= top; y++) {
            for (int dx = -radius; dx <= radius; dx++) {
               for (int dz = -radius; dz <= radius; dz++) {
                  BlockPos pos = feet.offset(dx, y - feet.getY(), dz);
                  if ((this.classify(pos) & 1) == 0
                     || GroundSurface.snowHeight(this.level, pos) > 0.0 && pos.getY() + GroundSurface.snowHeight(this.level, pos) > base + 1.0E-6) {
                     return false;
                  }
               }
            }
         }
      }

      return true;
   }

   boolean standable(BlockPos feet, boolean ladders) {
      if (!this.bodyClear(feet)) {
         return false;
      }

      int flags = this.classify(feet);
      int support = this.classify(feet.below());
      return (support & 2) != 0 || (flags & 8) != 0 || ladders && ((flags | support) & 4) != 0;
   }

   boolean ladder(BlockPos feet) {
      return ((this.classify(feet) | this.classify(feet.below())) & 4) != 0;
   }

   double standY(BlockPos feet) {
      if (GroundSurface.snowHeight(this.level, feet) >= 0.0) {
         return GroundSurface.bodyY(this.level, feet);
      } else {
         BlockPos support = feet.below();
         if (this.loaded(support) && (this.classify(support) & 2) != 0) {
            VoxelShape shape = this.level.getBlockState(support).getCollisionShape(this.level, support);
            return shape.isEmpty() ? feet.getY() : support.getY() + shape.max(Axis.Y);
         } else {
            return feet.getY();
         }
      }
   }

   BlockPos feetPosition() {
      return this.feetPosition(this.npc);
   }

   BlockPos feetPosition(Entity entity) {
      double actualY = entity.getBoundingBox().minY;
      BlockPos pos = BlockPos.containing(entity.getX(), actualY + 0.05, entity.getZ());
      if (entity.onGround() && (this.classify(pos) & 2) != 0) {
         pos = pos.above();
      }

      if (entity.onGround() && !this.standable(pos, true)) {
         BlockPos best = pos;
         double limit = Double.MAX_VALUE;

         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               BlockPos side = pos.offset(dx, 0, dz);
               if (this.standable(side, true) && !(Math.abs(this.standY(side) - actualY) > 0.1)) {
                  AABB body = entity.getBoundingBox();
                  if (!(body.maxX <= side.getX()) && !(body.minX >= side.getX() + 1) && !(body.maxZ <= side.getZ()) && !(body.minZ >= side.getZ() + 1)) {
                     double x = side.getX() + 0.5 - entity.getX();
                     double z = side.getZ() + 0.5 - entity.getZ();
                     double distance = x * x + z * z;
                     if (distance < limit) {
                        limit = distance;
                        best = side;
                     }
                  }
               }
            }
         }

         pos = best;
      }

      return pos;
   }

   private boolean interactableDoor(BlockState state) {
      return state.is(BlockTags.WOODEN_DOORS) && this.npc.ais != null && (this.npc.ais.doorInteract == 0 || this.npc.ais.doorInteract == 1);
   }

   boolean interactableDoor(BlockPos pos) {
      return this.loaded(pos) && this.interactableDoor(this.level.getBlockState(pos)) && !(Boolean)this.level.getBlockState(pos).getValue(DoorBlock.OPEN);
   }

   Direction wallDirection(BlockPos feet) {
      Direction[] directions = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
      int[] faces = new int[]{32, 16, 128, 64};

      for (int i = 0; i < directions.length; i++) {
         BlockPos side = feet.relative(directions[i]);
         if (((this.classify(side) | this.classify(side.above())) & faces[i]) != 0) {
            return directions[i];
         }
      }

      return null;
   }

   BlockPos resolveTarget(BlockPos requested, boolean wallMode) {
      if (this.loaded(requested) && !this.standable(requested, !wallMode)) {
         BlockPos best = null;
         double score = Double.MAX_VALUE;

         for (int radius = 0; radius <= 2; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
               for (int dz = -radius; dz <= radius; dz++) {
                  if (radius <= 0 || Math.max(Math.abs(dx), Math.abs(dz)) == radius) {
                     for (int dy = -3; dy <= 3; dy++) {
                        BlockPos candidate = requested.offset(dx, dy, dz);
                        if (this.standable(candidate, !wallMode)) {
                           double cost = candidate.distSqr(requested) + Math.abs(dy) * 0.35;
                           if (cost < score) {
                              score = cost;
                              best = candidate;
                           }
                        }
                     }
                  }
               }
            }

            if (best != null) {
               return best;
            }
         }

         return requested;
      } else {
         return requested;
      }
   }

   int bodyHeight() {
      return Math.max(1, Math.min(8, (int)Math.ceil(this.npc.getBbHeight())));
   }

   int bodyRadius() {
      return Math.max(0, Math.min(4, (int)Math.ceil((this.npc.getBbWidth() - 1.0F) / 2.0)));
   }

   boolean groundLineClear(Vec3 from, Vec3 to) {
      if (Math.abs(from.y - to.y) > 0.05) {
         return false;
      }

      int samples = Math.max(1, (int)Math.ceil(from.distanceTo(to) * 5.0));

      for (int i = 0; i <= samples; i++) {
         Vec3 point = from.lerp(to, (double)i / samples);
         BlockPos feet = BlockPos.containing(point.x, point.y + 0.05, point.z);
         if (!this.standable(feet, false) || Math.abs(this.standY(feet) - point.y) > 0.05) {
            return false;
         }

         AABB body = new AABB(
            point.x - this.npc.getBbWidth() / 2.0F,
            point.y + 1.0E-5,
            point.z - this.npc.getBbWidth() / 2.0F,
            point.x + this.npc.getBbWidth() / 2.0F,
            point.y + this.npc.getBbHeight(),
            point.z + this.npc.getBbWidth() / 2.0F
         );

         for (int x = (int)Math.floor(body.minX); x <= (int)Math.floor(body.maxX); x++) {
            for (int z = (int)Math.floor(body.minZ); z <= (int)Math.floor(body.maxZ); z++) {
               if (!this.loaded(new BlockPos(x, feet.getY(), z))) {
                  return false;
               }
            }
         }

         if (!this.level.noCollision(this.npc, body)) {
            return false;
         }
      }

      return true;
   }

   TerrainSampler.Builder begin(BlockPos start, BlockPos goal) {
      return new TerrainSampler.Builder(start, goal);
   }

   final class Builder {
      private final GridPos minimum;
      private final int sizeX;
      private final int sizeY;
      private final int sizeZ;
      private final int height;
      private final int radius;
      private final boolean swimming;
      private final byte[] blocks;
      private final byte[] sightBlocked;
      private final short[] supportHeights;
      private final double width;
      private final double actualHeight;
      private int cursor;

      Builder(BlockPos start, BlockPos goal) {
         int minX = Math.max(start.getX() - 32, Math.min(start.getX(), goal.getX()) - 8);
         int maxX = Math.min(start.getX() + 32, Math.max(start.getX(), goal.getX()) + 8);
         int minZ = Math.max(start.getZ() - 32, Math.min(start.getZ(), goal.getZ()) - 8);
         int maxZ = Math.min(start.getZ() + 32, Math.max(start.getZ(), goal.getZ()) + 8);
         int minY = Math.max(
            TerrainSampler.this.level.getMinBuildHeight(),
            Math.max(start.getY() - 26, Math.min(start.getY(), goal.getY()) - NpcPathfindingConfig.maxDropHeight - 2)
         );
         int maxY = Math.min(
            TerrainSampler.this.level.getMaxBuildHeight() - 1,
            Math.min(start.getY() + 30, Math.max(start.getY(), goal.getY()) + 5 + TerrainSampler.this.bodyHeight())
         );
         this.minimum = new GridPos(minX, minY, minZ);
         this.sizeX = maxX - minX + 1;
         this.sizeY = Math.max(1, maxY - minY + 1);
         this.sizeZ = maxZ - minZ + 1;
         this.height = TerrainSampler.this.bodyHeight();
         this.radius = TerrainSampler.this.bodyRadius();
         this.swimming = TerrainSampler.this.npc.ais != null && TerrainSampler.this.npc.ais.canSwim;
         this.blocks = new byte[this.sizeX * this.sizeY * this.sizeZ];
         this.width = TerrainSampler.this.npc.getBbWidth();
         this.actualHeight = TerrainSampler.this.npc.getBbHeight();
         int mode = ((IDataAIPathfinding)TerrainSampler.this.npc.ais).npcpathfindinglegacy$getMode();
         this.sightBlocked = mode != 4 && mode != 5 ? null : new byte[this.blocks.length];
         this.supportHeights = new short[this.blocks.length];
      }

      boolean capture(int count) {
         int end = Math.min(this.blocks.length, this.cursor + count);
         MutableBlockPos pos = new MutableBlockPos();

         while (this.cursor < end) {
            int x = this.cursor % this.sizeX;
            int z = this.cursor / this.sizeX % this.sizeZ;
            int y = this.cursor / (this.sizeX * this.sizeZ);
            pos.set(this.minimum.x() + x, this.minimum.y() + y, this.minimum.z() + z);
            this.blocks[this.cursor] = (byte)TerrainSampler.this.classify(pos);
            if (this.sightBlocked != null) {
               this.sightBlocked[this.cursor] = (byte)(
                  TerrainSampler.this.loaded(pos) && TerrainSampler.this.level.getBlockState(pos).getCollisionShape(TerrainSampler.this.level, pos).isEmpty()
                     ? 0
                     : 1
               );
            }

            double snow = GroundSurface.snowHeight(TerrainSampler.this.level, pos);
            if (snow >= 0.0) {
               this.supportHeights[this.cursor] = (short)(-1L - Math.round(snow * 1000.0));
            }

            if (this.supportHeights != null && (this.blocks[this.cursor] & 2) != 0) {
               this.supportHeights[this.cursor] = (short)Math.round(
                  TerrainSampler.this.level.getBlockState(pos).getCollisionShape(TerrainSampler.this.level, pos).max(Axis.Y) * 1000.0
               );
            }

            this.cursor++;
         }

         return this.cursor == this.blocks.length;
      }

      TerrainSnapshot freeze() {
         if (this.cursor != this.blocks.length) {
            throw new IllegalStateException("Incomplete snapshot");
         } else {
            return new TerrainSnapshot(
               this.minimum,
               this.sizeX,
               this.sizeY,
               this.sizeZ,
               this.height,
               this.radius,
               this.swimming,
               this.blocks,
               this.width,
               this.actualHeight,
               this.sightBlocked,
               this.supportHeights
            );
         }
      }
   }
}

package dev.lootzones;

import dev.lootchest.admin.LootChestAdmin;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandler;

final class Placement {
   static final String OWNER = "lootzones:owner";
   private static final int FLAGS = 18;
   final Zone zone;
   private final UUID requester;
   private final boolean refill;
   private final int sizeX;
   private final int sizeZ;
   private final int volume;
   private final int stride;
   private int cursor;
   private int scanned;
   private int checked;
   private int placed;
   private int refilled;
   private int unloaded;
   String error;

   Placement(ServerLevel var1, Zone var2, ServerPlayer var3, boolean var4) {
      this.zone = var2;
      this.requester = var3 == null ? null : var3.getUUID();
      this.refill = var4;
      this.sizeX = var2.max.getX() - var2.min.getX() + 1;
      this.sizeZ = var2.max.getZ() - var2.min.getZ() + 1;
      this.volume = (int)Zone.volume(var2.min, var2.max);
      this.cursor = var1.random.nextInt(this.volume);
      int var5 = 1 + var1.random.nextInt(this.volume);

      while (gcd(var5, this.volume) != 1) {
         var5--;
      }

      this.stride = var5;
   }

   private static int gcd(int var0, int var1) {
      while (var1 != 0) {
         int var2 = var0 % var1;
         var0 = var1;
         var1 = var2;
      }

      return var0;
   }

   boolean step(ServerLevel var1) {
      int var2 = 4;

      while (this.checked < this.zone.anchors.size() && var2 > 0) {
         BlockPos var3 = this.zone.anchors.get(this.checked);
         var2--;
         if (!this.loaded(var1, var3)) {
            this.unloaded++;
         } else {
            if (!this.owned(var1, var3)) {
               this.zone.anchors.remove(this.checked);
               continue;
            }

            if (this.refill && this.checked < this.zone.count) {
               IItemHandler var4 = LootChestAdmin.inventory(var1, var1.getBlockEntity(var3));
               if (var4 != null) {
                  this.fill(var1, var3, var4);
                  this.refilled++;
               }
            }
         }

         this.checked++;
      }

      if (this.checked < this.zone.anchors.size()) {
         return false;
      }

      int var8 = 4096;

      while (this.zone.anchors.size() < this.zone.count && this.scanned < this.volume && var2 > 0 && var8-- > 0) {
         int var9 = this.cursor;
         this.cursor = (this.cursor + this.stride) % this.volume;
         this.scanned++;
         BlockPos var5 = this.zone.min.offset(var9 % this.sizeX, var9 / (this.sizeX * this.sizeZ), var9 / this.sizeX % this.sizeZ);
         if (this.free(var1, var5)) {
            Direction var6 = Direction.NORTH;
            if (this.zone.paired) {
               if (var1.random.nextBoolean()) {
                  var6 = Direction.WEST;
               }

               if (!this.free(var1, var5.relative(var6.getClockWise()))) {
                  var6 = var6 == Direction.NORTH ? Direction.WEST : Direction.NORTH;
                  if (!this.free(var1, var5.relative(var6.getClockWise()))) {
                     continue;
                  }
               }
            }

            Map var7 = LootChestAdmin.structure(this.zone.block, var5, var6);
            if (var7.isEmpty() || this.fits(var1, var7)) {
               var2--;
               if (!this.place(var1, var5, var6, var7)) {
                  this.error = "Блок не предоставляет доступный инвентарь или не поддерживает установку.";
                  return true;
               }

               this.placed++;
               this.checked++;
            }
         }
      }

      return this.zone.anchors.size() >= this.zone.count || this.scanned >= this.volume;
   }

   private boolean free(ServerLevel var1, BlockPos var2) {
      if (!this.zone.contains(var2)
         || !var1.getWorldBorder().isWithinBounds(var2)
         || !var1.hasChunkAt(var2)
         || var2.getY() <= var1.getMinBuildHeight()
         || var2.getY() + 1 >= var1.getMaxBuildHeight()) {
         return false;
      }

      if (var1.getBlockState(var2).isAir()
         && var1.getFluidState(var2).isEmpty()
         && var1.getBlockState(var2.above()).isAir()
         && var1.getBlockEntity(var2) == null) {
         BlockPos var3 = var2.below();
         BlockState var4 = var1.getBlockState(var3);
         if (this.zone.sky != 0) {
            ChunkSkyLightSources var5 = var1.getChunkAt(var2).getSkyLightSources();
            boolean var6 = var1.dimensionType().hasSkyLight() && var2.getY() >= var5.getLowestSourceY(var2.getX() & 15, var2.getZ() & 15);
            if (var6 != (this.zone.sky == 1)) {
               return false;
            }
         }

         boolean var10 = var4.is(Blocks.GRASS_BLOCK);
         if ((!var10 || !this.zone.denyGrass)
            && (var10 || !this.zone.denyDirt || !var4.is(BlockTags.DIRT))
            && (!this.zone.denySand || !var4.is(BlockTags.SAND))) {
            if (var4.getFluidState().isEmpty()
               && var4.isFaceSturdy(var1, var3, Direction.UP)
               && var4.isCollisionShapeFullBlock(var1, var3)
               && !var4.is(this.zone.block)) {
               for (Direction var7 : Plane.HORIZONTAL) {
                  BlockPos var8 = var2.relative(var7);
                  if (!var1.hasChunkAt(var8)) {
                     return false;
                  }

                  BlockState var9 = var1.getBlockState(var8);
                  if (var9.is(this.zone.block) || var9.getBlock() instanceof ChestBlock) {
                     return false;
                  }
               }

               return var1.getEntities((Entity)null, new AABB(var2), var0 -> var0.isAlive() && !var0.isSpectator()).isEmpty();
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean fits(ServerLevel var1, Map<BlockPos, BlockState> var2) {
      for (BlockPos var4 : var2.keySet()) {
         if (!this.zone.contains(var4)
            || !var1.hasChunkAt(var4)
            || !var1.getWorldBorder().isWithinBounds(var4)
            || !var1.getBlockState(var4).isAir()
            || !var1.getFluidState(var4).isEmpty()
            || var1.getBlockEntity(var4) != null
            || !var1.getBlockState(var4.above()).isAir()
            || !var1.getEntities((Entity)null, new AABB(var4), var0 -> var0.isAlive() && !var0.isSpectator()).isEmpty()) {
            return false;
         }

         if (!var2.containsKey(var4.below()) && !this.free(var1, var4)) {
            return false;
         }
      }

      return true;
   }

   private boolean place(ServerLevel var1, BlockPos var2, Direction var3, Map<BlockPos, BlockState> var4) {
      BlockState var5 = var4.getOrDefault(var2, this.zone.block.defaultBlockState());
      LinkedHashMap var6 = new LinkedHashMap();
      BlockPos var7 = var2.relative(var3.getClockWise());
      if (Zone.canPair(this.zone.block)) {
         var5 = (BlockState)((BlockState)var5.setValue(ChestBlock.FACING, var3))
            .setValue(ChestBlock.TYPE, this.zone.paired ? ChestType.LEFT : ChestType.SINGLE);
      }

      if (!var5.canSurvive(var1, var2)) {
         return false;
      }

      BlockState var8 = var1.getBlockState(var2);
      BlockState var9 = this.zone.paired ? var1.getBlockState(var7) : null;
      boolean var10 = false;
      boolean var11 = false;
      boolean var12 = false;

      try {
         var10 = var1.setBlock(var2, var5, 18);
         if (var10 && var1.getBlockState(var2).equals(var5)) {
            for (Entry var14 : var4.entrySet()) {
               BlockPos var15 = (BlockPos)var14.getKey();
               if (!var2.equals(var15)) {
                  BlockState var16 = var1.getBlockState(var15);
                  if (!var16.isAir() || !var1.setBlock(var15, (BlockState)var14.getValue(), 18)) {
                     return false;
                  }

                  var6.put(var15, var16);
               }
            }

            if (this.zone.paired) {
               if (!var1.getBlockState(var7).equals(var9)) {
                  return false;
               }

               BlockState var21 = (BlockState)var5.setValue(ChestBlock.TYPE, ChestType.RIGHT);
               var11 = var1.setBlock(var7, var21, 18);
               if (!var11 || !var1.getBlockState(var7).equals(var21) || var1.getBlockEntity(var7) == null) {
                  return false;
               }
            }

            if (this.zone.paired && !(this.zone.block instanceof ChestBlock)) {
               this.zone.block.setPlacedBy(var1, var7, var1.getBlockState(var7), null, new ItemStack(this.zone.block));
            }

            BlockEntity var22 = var1.getBlockEntity(var2);
            if (var22 != null && var1.getBlockState(var2).equals(var5)) {
               IItemHandler var23 = LootChestAdmin.inventory(var1, var22);
               if (var23 != null && var23.getSlots() != 0) {
                  for (int var24 = 0; var24 < var23.getSlots(); var24++) {
                     if (!var23.getStackInSlot(var24).isEmpty()) {
                        return false;
                     }
                  }

                  this.mark(var22);
                  if (this.zone.paired) {
                     this.mark(var1.getBlockEntity(var7));
                  }

                  this.zone.anchors.add(var2);
                  var12 = true;
                  this.fill(var1, var2, var23);
                  return true;
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } finally {
         if (!var12) {
            var6.forEach((var2x, var3x) -> {
               if (var1.getBlockState(var2x).is(this.zone.block)) {
                  var1.setBlock(var2x, var3x, 18);
               }
            });
            if (var11 && var1.getBlockState(var7).is(this.zone.block)) {
               var1.setBlock(var7, var9, 18);
            }

            if (var10 && var1.getBlockState(var2).is(this.zone.block)) {
               var1.setBlock(var2, var8, 18);
            }
         }
      }
   }

   private void mark(BlockEntity var1) {
      var1.getPersistentData().putUUID("lootzones:owner", this.zone.id);
      ZoneData var2 = ZoneData.get((ServerLevel)var1.getLevel());
      var1.getPersistentData().putLong("lootzones:birth", var2.epoch);
      var2.markers.add(var1.getBlockPos());
      var1.setChanged();
   }

   private boolean marked(ServerLevel var1, BlockPos var2) {
      BlockEntity var3 = var1.getBlockEntity(var2);
      return var3 != null
         && var3.getBlockState().is(this.zone.block)
         && var3.getPersistentData().hasUUID("lootzones:owner")
         && this.zone.id.equals(var3.getPersistentData().getUUID("lootzones:owner"));
   }

   private boolean loaded(ServerLevel var1, BlockPos var2) {
      if (!var1.hasChunkAt(var2)) {
         return false;
      }

      BlockState var3 = var1.getBlockState(var2);
      return !Zone.canPair(var3.getBlock())
         || var3.getValue(ChestBlock.TYPE) == ChestType.SINGLE
         || var1.hasChunkAt(var2.relative(ChestBlock.getConnectedDirection(var3)));
   }

   private boolean owned(ServerLevel var1, BlockPos var2) {
      if (!this.marked(var1, var2)) {
         return false;
      } else {
         BlockState var3 = var1.getBlockState(var2);
         if (!Zone.canPair(this.zone.block)) {
            return true;
         } else if (!this.zone.paired) {
            return var3.getValue(ChestBlock.TYPE) == ChestType.SINGLE;
         } else if (var3.getValue(ChestBlock.TYPE) != ChestType.LEFT) {
            return false;
         } else {
            BlockPos var4 = var2.relative(ChestBlock.getConnectedDirection(var3));
            if (this.zone.contains(var4) && this.marked(var1, var4)) {
               BlockState var5 = var1.getBlockState(var4);
               return var5.getValue(ChestBlock.TYPE) == ChestType.RIGHT && var5.getValue(ChestBlock.FACING) == var3.getValue(ChestBlock.FACING);
            } else {
               return false;
            }
         }
      }
   }

   private void fill(ServerLevel var1, BlockPos var2, IItemHandler var3) {
      this.zone.loot.generate(var3, var1.random);
      var1.getBlockEntity(var2).setChanged();
      if (this.zone.paired) {
         BlockPos var4 = var2.relative(ChestBlock.getConnectedDirection(var1.getBlockState(var2)));
         var1.getBlockEntity(var4).setChanged();
      }
   }

   void report(ServerLevel var1) {
      if (this.requester != null) {
         ServerPlayer var2 = var1.getServer().getPlayerList().getPlayer(this.requester);
         if (var2 != null) {
            String var3 = "Создано " + this.placed + ", обновлено " + this.refilled + ". Всего " + this.zone.anchors.size() + "/" + this.zone.count + ".";
            if (this.unloaded > 0) {
               var3 = var3 + " Вне загруженных чанков " + this.unloaded + ".";
            }

            if (this.error != null) {
               var3 = var3 + " " + this.error;
            } else if (this.zone.anchors.size() < this.zone.count) {
               var3 = var3 + " Недостаточно свободных мест в загруженных чанках.";
            }

            LootZones.message(var2, var3);
         }
      }
   }
}

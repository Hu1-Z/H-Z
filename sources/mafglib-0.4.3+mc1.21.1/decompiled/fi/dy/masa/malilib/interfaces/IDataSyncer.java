package fi.dy.masa.malilib.interfaces;

import fi.dy.masa.malilib.mixin.entity.IMixinAbstractHorseEntity;
import fi.dy.masa.malilib.mixin.entity.IMixinPiglinEntity;
import fi.dy.masa.malilib.util.InventoryUtils;
import fi.dy.masa.malilib.util.WorldUtils;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.apache.commons.lang3.tuple.Pair;

public interface IDataSyncer {
   @Nullable
   default Level getWorld() {
      return Minecraft.getInstance() == null ? null : WorldUtils.getBestWorld(Minecraft.getInstance());
   }

   @Nullable
   default ClientLevel getClientWorld() {
      return Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level;
   }

   default void reset(boolean isLogout) {
   }

   default void onGameInit() {
   }

   default void onWorldPre() {
   }

   default void onWorldJoin() {
   }

   @Nullable
   default CompoundTag getFromBlockEntityCacheNbt(BlockPos pos) {
      return null;
   }

   @Nullable
   default BlockEntity getFromBlockEntityCache(BlockPos pos) {
      return null;
   }

   @Nullable
   default CompoundTag getFromEntityCacheNbt(int entityId) {
      return null;
   }

   @Nullable
   default Entity getFromEntityCache(int entityId) {
      return null;
   }

   @Nullable
   default Pair<BlockEntity, CompoundTag> requestBlockEntity(Level world, BlockPos pos) {
      if (world == null) {
         world = this.getWorld();
      }

      if (world == null) {
         return null;
      }

      if (world.getBlockState(pos).getBlock() instanceof EntityBlock) {
         BlockEntity be = world.getChunkAt(pos).getBlockEntity(pos);
         if (be != null) {
            CompoundTag nbt = be.saveWithFullMetadata(world.registryAccess());
            return Pair.of(be, nbt);
         }
      }

      return null;
   }

   @Nullable
   default Pair<Entity, CompoundTag> requestEntity(Level world, int entityId) {
      if (world == null) {
         world = this.getWorld();
      }

      if (world == null) {
         return null;
      }

      Entity entity = world.getEntity(entityId);
      CompoundTag nbt = new CompoundTag();
      return entity != null && entity.saveAsPassenger(nbt) ? Pair.of(entity, nbt) : null;
   }

   @Nullable
   default Container getBlockInventory(Level world, BlockPos pos, boolean useNbt) {
      if (world == null) {
         world = this.getWorld();
      }

      if (world == null) {
         return null;
      }

      Pair<BlockEntity, CompoundTag> pair = this.requestBlockEntity(world, pos);
      Container inv = null;
      if (pair == null) {
         return null;
      }

      if (useNbt) {
         inv = InventoryUtils.getNbtInventory((CompoundTag)pair.getRight(), -1, world.registryAccess());
      } else {
         BlockEntity be = (BlockEntity)pair.getLeft();
         BlockState state = world.getBlockState(pos);
         if (state.is(BlockTags.AIR) || !state.hasBlockEntity()) {
            return null;
         }

         if (be instanceof Container inv1) {
            if (be instanceof ChestBlockEntity && state.hasProperty(ChestBlock.TYPE)) {
               ChestType type = (ChestType)state.getValue(ChestBlock.TYPE);
               if (type != ChestType.SINGLE) {
                  BlockPos posAdj = pos.relative(ChestBlock.getConnectedDirection(state));
                  if (!world.hasChunkAt(posAdj)) {
                     return null;
                  }

                  BlockState stateAdj = world.getBlockState(posAdj);
                  Pair<BlockEntity, CompoundTag> pairAdj = this.requestBlockEntity(world, posAdj);
                  if (pairAdj == null) {
                     return inv1;
                  }

                  if (stateAdj.getBlock() == state.getBlock()
                     && pairAdj.getLeft() instanceof ChestBlockEntity inv2
                     && stateAdj.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                     && stateAdj.getValue(ChestBlock.FACING) == state.getValue(ChestBlock.FACING)) {
                     Container invRight = (Container)(type == ChestType.RIGHT ? inv1 : inv2);
                     Container invLeft = (Container)(type == ChestType.RIGHT ? inv2 : inv1);
                     inv = new CompoundContainer(invRight, invLeft);
                  }
               } else {
                  inv = inv1;
               }
            } else {
               inv = inv1;
            }
         }
      }

      return inv;
   }

   @Nullable
   default Container getEntityInventory(Level world, int entityId, boolean useNbt) {
      if (world == null) {
         world = this.getWorld();
      }

      if (world == null) {
         return null;
      }

      Pair<Entity, CompoundTag> pair = this.requestEntity(world, entityId);
      Container inv = null;
      if (pair == null) {
         return null;
      }

      if (useNbt) {
         return InventoryUtils.getNbtInventory((CompoundTag)pair.getRight(), -1, world.registryAccess());
      }

      Entity entity = (Entity)pair.getLeft();
      if (entity instanceof Container) {
         inv = (Container)entity;
      } else if (entity instanceof Player player) {
         inv = new SimpleContainer((ItemStack[])player.getInventory().items.toArray(new ItemStack[36]));
      } else if (entity instanceof Villager) {
         inv = ((Villager)entity).getInventory();
      } else if (entity instanceof AbstractHorse) {
         inv = ((IMixinAbstractHorseEntity)entity).malilib_getHorseInventory();
      } else if (entity instanceof Piglin) {
         inv = ((IMixinPiglinEntity)entity).malilib_getInventory();
      }

      return inv;
   }

   default BlockEntity handleBlockEntityData(BlockPos pos, CompoundTag nbt, @Nullable ResourceLocation type) {
      return null;
   }

   default Entity handleEntityData(int entityId, CompoundTag nbt) {
      return null;
   }

   default void handleBulkEntityData(int transactionId, CompoundTag nbt) {
   }

   default void handleVanillaQueryNbt(int transactionId, CompoundTag nbt) {
   }
}

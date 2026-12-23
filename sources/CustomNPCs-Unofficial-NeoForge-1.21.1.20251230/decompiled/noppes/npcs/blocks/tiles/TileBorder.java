package noppes.npcs.blocks.tiles;

import com.google.common.base.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import noppes.npcs.CustomBlocks;
import noppes.npcs.blocks.BlockBorder;
import noppes.npcs.controllers.data.Availability;

public class TileBorder extends TileNpcEntity implements Predicate {
   public Availability availability = new Availability();
   public AABB boundingbox;
   public int rotation = 0;
   public int height = 10;
   public String message = "availability.areaNotAvailble";

   public TileBorder(BlockPos pos, BlockState state) {
      super(CustomBlocks.tile_border, pos, state);
   }

   @Override
   protected void loadAdditional(CompoundTag compound, Provider registries) {
      super.loadAdditional(compound, registries);
      this.readExtraNBT(compound);
      if (this.getLevel() != null) {
         this.getLevel()
            .setBlockAndUpdate(this.getBlockPos(), (BlockState)CustomBlocks.border.defaultBlockState().setValue(BlockBorder.ROTATION, this.rotation));
      }
   }

   public void readExtraNBT(CompoundTag compound) {
      this.availability.load(this.level.registryAccess(), compound.getCompound("BorderAvailability"));
      this.rotation = compound.getInt("BorderRotation");
      this.height = compound.getInt("BorderHeight");
      this.message = compound.getString("BorderMessage");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      this.writeExtraNBT(tag);
      super.saveAdditional(tag, registries);
   }

   public void writeExtraNBT(CompoundTag compound) {
      compound.put("BorderAvailability", this.availability.save(this.level.registryAccess(), new CompoundTag()));
      compound.putInt("BorderRotation", this.rotation);
      compound.putInt("BorderHeight", this.height);
      compound.putString("BorderMessage", this.message);
   }

   public static void tick(Level level, BlockPos pos, BlockState state, TileBorder tile) {
      if (!level.isClientSide) {
         AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + tile.height + 1, pos.getZ() + 1);

         for (Entity entity : level.getEntitiesOfClass(Entity.class, box, tile)) {
            if (entity instanceof ThrownEnderpearl pearl) {
               if (pearl.getOwner() instanceof Player && !tile.availability.isAvailable((Player)pearl.getOwner())) {
                  entity.setRemoved(RemovalReason.DISCARDED);
               }
            } else {
               Player player = (Player)entity;
               if (!tile.availability.isAvailable(player)) {
                  BlockPos pos2 = new BlockPos(tile.worldPosition);
                  if (tile.rotation == 2) {
                     pos2 = pos2.south();
                  } else if (tile.rotation == 0) {
                     pos2 = pos2.north();
                  } else if (tile.rotation == 1) {
                     pos2 = pos2.east();
                  } else if (tile.rotation == 3) {
                     pos2 = pos2.west();
                  }

                  while (!level.isEmptyBlock(pos2)) {
                     pos2 = pos2.above();
                  }

                  player.teleportTo(pos2.getX() + 0.5, pos2.getY(), pos2.getZ() + 0.5);
                  if (!tile.message.isEmpty()) {
                     player.displayClientMessage(Component.translatable(tile.message), true);
                  }
               }
            }
         }
      }
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag compound = new CompoundTag();
      compound.putInt("x", this.worldPosition.getX());
      compound.putInt("y", this.worldPosition.getY());
      compound.putInt("z", this.worldPosition.getZ());
      compound.putInt("Rotation", this.rotation);
      return compound;
   }

   public boolean isEntityApplicable(Entity var1) {
      return var1 instanceof ServerPlayer || var1 instanceof ThrownEnderpearl;
   }

   public boolean apply(Object ob) {
      return this.isEntityApplicable((Entity)ob);
   }
}

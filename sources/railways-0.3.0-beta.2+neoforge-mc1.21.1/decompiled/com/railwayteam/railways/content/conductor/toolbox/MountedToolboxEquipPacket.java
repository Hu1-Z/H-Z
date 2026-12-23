package com.railwayteam.railways.content.conductor.toolbox;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.toolbox.neoforge.MountedToolboxEquipPacketImpl;
import com.railwayteam.railways.mixin.AccessorToolboxBlockEntity;
import com.railwayteam.railways.mixin.AccessorToolboxInventory;
import com.railwayteam.railways.multiloader.C2SPacket;
import com.railwayteam.railways.util.EntityUtils;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandler;
import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MountedToolboxEquipPacket implements C2SPacket {
   private Integer toolboxCarrierId = null;
   private final int slot;
   private final int hotbarSlot;

   public MountedToolboxEquipPacket(ConductorEntity toolboxCarrier, int slot, int hotbarSlot) {
      this.toolboxCarrierId = toolboxCarrier.getId();
      this.slot = slot;
      this.hotbarSlot = hotbarSlot;
   }

   public MountedToolboxEquipPacket(FriendlyByteBuf buffer) {
      if (buffer.readBoolean()) {
         this.toolboxCarrierId = buffer.readInt();
      }

      this.slot = buffer.readVarInt();
      this.hotbarSlot = buffer.readVarInt();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeBoolean(this.toolboxCarrierId != null);
      if (this.toolboxCarrierId != null) {
         buffer.writeInt(this.toolboxCarrierId);
      }

      buffer.writeVarInt(this.slot);
      buffer.writeVarInt(this.hotbarSlot);
   }

   @Override
   public void handle(ServerPlayer player) {
      Level world = player.level();
      if (this.toolboxCarrierId == null) {
         ToolboxHandler.unequip(player, this.hotbarSlot, false);
         ToolboxHandler.syncData(player);
      } else {
         Entity entity = world.getEntity(this.toolboxCarrierId);
         double maxRange = ToolboxHandler.getMaxRange(player);
         if (!(player.distanceToSqr(entity) > maxRange * maxRange)) {
            if (entity instanceof ConductorEntity conductorEntity) {
               ToolboxHandler.unequip(player, this.hotbarSlot, false);
               if (this.slot >= 0 && this.slot < 8) {
                  MountedToolbox toolbox = conductorEntity.getToolbox();
                  if (toolbox != null) {
                     ItemStack held = player.getInventory().getItem(this.hotbarSlot);
                     if (!held.isEmpty()) {
                        ToolboxInventory inv = ((AccessorToolboxBlockEntity)toolbox).getInventory();
                        AccessorToolboxInventory invAccess = (AccessorToolboxInventory)inv;
                        ItemStack filterStack = invAccess.getFilters().get(this.slot);
                        if (!ToolboxInventory.canItemsShareCompartment(held, filterStack)) {
                           inv.inLimitedMode($ -> doEquip(player, this.hotbarSlot, held, inv));
                        }
                     }

                     CompoundTag playerData = EntityUtils.getPersistentData(player);
                     CompoundTag compound = playerData.getCompound("CreateToolboxData");
                     String key = String.valueOf(this.hotbarSlot);
                     CompoundTag data = new CompoundTag();
                     data.putInt("Slot", this.slot);
                     data.putUUID("EntityUUID", conductorEntity.getUUID());
                     data.put("Pos", NbtUtils.writeBlockPos(new BlockPos(0, 1000, 0)));
                     compound.put(key, data);
                     playerData.put("CreateToolboxData", compound);
                     toolbox.connectPlayer(this.slot, player, this.hotbarSlot);
                     ToolboxHandler.syncData(player);
                  }
               } else {
                  ToolboxHandler.syncData(player);
               }
            }
         }
      }
   }

   public static void doEquip(ServerPlayer player, int hotbarSlot, ItemStack held, ToolboxInventory inv) {
      MountedToolboxEquipPacketImpl.doEquip(player, hotbarSlot, held, inv);
   }
}

package net.geforcemods.securitycraft.network.server;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.api.ILinkedAction;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.LinkableBlockEntity;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ToggleModule implements CustomPacketPayload {
   public static final Type<ToggleModule> TYPE = new Type(SecurityCraft.resLoc("toggle_module"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ToggleModule> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, ToggleModule>() {
      public ToggleModule decode(RegistryFriendlyByteBuf buf) {
         return buf.readBoolean()
            ? new ToggleModule(buf.readBlockPos(), (ModuleType)buf.readEnum(ModuleType.class))
            : new ToggleModule(buf.readVarInt(), (ModuleType)buf.readEnum(ModuleType.class));
      }

      public void encode(RegistryFriendlyByteBuf buf, ToggleModule packet) {
         boolean hasPos = packet.pos != null;
         buf.writeBoolean(hasPos);
         if (hasPos) {
            buf.writeBlockPos(packet.pos);
         } else {
            buf.writeVarInt(packet.entityId);
         }

         buf.writeEnum(packet.moduleType);
      }
   };
   private BlockPos pos;
   private ModuleType moduleType;
   private int entityId;

   public ToggleModule(BlockPos pos, ModuleType moduleType) {
      this.pos = pos;
      this.moduleType = moduleType;
   }

   public ToggleModule(int entityId, ModuleType moduleType) {
      this.entityId = entityId;
      this.moduleType = moduleType;
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      Player player = ctx.player();
      Level level = player.level();
      IModuleInventory moduleInv = this.getModuleInventory(level);
      if (!player.isSpectator() && moduleInv != null && !(moduleInv instanceof IOwnable ownable && !ownable.isOwnedBy(player))) {
         if (moduleInv.isModuleEnabled(this.moduleType)) {
            moduleInv.removeModule(this.moduleType, true);
            if (moduleInv instanceof LinkableBlockEntity linkable) {
               linkable.propagate(new ILinkedAction.ModuleRemoved(this.moduleType, true), linkable);
            }
         } else {
            moduleInv.insertModule(moduleInv.getModule(this.moduleType), true);
            if (moduleInv instanceof LinkableBlockEntity linkable) {
               ItemStack stack = moduleInv.getModule(this.moduleType);
               linkable.propagate(new ILinkedAction.ModuleInserted(stack, (ModuleItem)stack.getItem(), true), linkable);
            }
         }

         if (moduleInv instanceof BlockEntity be) {
            player.level().sendBlockUpdated(this.pos, be.getBlockState(), be.getBlockState(), 3);
         }
      }
   }

   private IModuleInventory getModuleInventory(Level level) {
      if (this.pos != null) {
         if (level.getBlockEntity(this.pos) instanceof IModuleInventory be) {
            return be;
         }
      } else if (level.getEntity(this.entityId) instanceof IModuleInventory entity) {
         return entity;
      }

      return null;
   }
}

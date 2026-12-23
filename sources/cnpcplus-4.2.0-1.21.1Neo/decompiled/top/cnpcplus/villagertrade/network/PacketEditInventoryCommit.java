package top.cnpcplus.villagertrade.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.LoggerFactory;

public class PacketEditInventoryCommit implements CustomPacketPayload {
   public static final Type<PacketEditInventoryCommit> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "villager_edit_inventory"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketEditInventoryCommit> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), PacketEditInventoryCommit::decode
   );
   private final List<PacketEditInventoryCommit.Entry> changes;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public PacketEditInventoryCommit(List<PacketEditInventoryCommit.Entry> changes) {
      this.changes = changes;
   }

   public void encode(RegistryFriendlyByteBuf buf) {
      if (this.changes.size() > 41) {
         throw new IllegalArgumentException("Too many inventory changes");
      }

      buf.writeVarInt(this.changes.size());

      for (PacketEditInventoryCommit.Entry e : this.changes) {
         buf.writeVarInt(e.index());
         ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, e.stack());
      }
   }

   public static PacketEditInventoryCommit decode(RegistryFriendlyByteBuf buf) {
      int n = buf.readVarInt();
      if (n >= 0 && n <= 41) {
         List<PacketEditInventoryCommit.Entry> list = new ArrayList<>(n);

         for (int i = 0; i < n; i++) {
            int index = buf.readVarInt();
            if (index < 0 || index > 40) {
               throw new IllegalArgumentException("Invalid inventory slot: " + index);
            }

            list.add(new PacketEditInventoryCommit.Entry(index, (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)));
         }

         return new PacketEditInventoryCommit(list);
      } else {
         throw new IllegalArgumentException("Invalid inventory change count: " + n);
      }
   }

   public static void handle(PacketEditInventoryCommit msg, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player && player.hasPermissions(2)) {
            if (player.level().getServer() != null && !player.level().getServer().isDedicatedServer()) {
               Inventory inv = player.getInventory();
               int armorBase = inv.items.size();
               int offhandBase = armorBase + inv.armor.size();

               for (PacketEditInventoryCommit.Entry e : msg.changes) {
                  int idx = e.index();
                  ItemStack stack = e.stack();
                  if (stack.getCount() > stack.getMaxStackSize()) {
                     stack.setCount(stack.getMaxStackSize());
                  }

                  if (idx >= 0 && idx < armorBase) {
                     inv.items.set(idx, stack);
                  } else if (idx >= armorBase && idx < offhandBase) {
                     inv.armor.set(idx - armorBase, stack);
                  } else if (idx == offhandBase && !inv.offhand.isEmpty()) {
                     inv.offhand.set(0, stack);
                  }
               }

               player.inventoryMenu.broadcastChanges();
            } else {
               LoggerFactory.getLogger("cnpcplus").debug("[vt] inv commit rejected (dedicated)");
            }
         }
      });
   }

   public record Entry(int index, ItemStack stack) {
   }
}

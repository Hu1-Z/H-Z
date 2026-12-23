package net.mehvahdjukaar.supplementaries.common.network;

import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.items.SelectableContainerItem;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record ServerBoundCycleSelectableContainerItemPacket(int amount, SlotReference slotReference, boolean setSlot) implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ServerBoundCycleSelectableContainerItemPacket> CODEC = Message.makeType(
      Supplementaries.res("c2s_cycle_selectable_container_item"), ServerBoundCycleSelectableContainerItemPacket::new
   );

   public ServerBoundCycleSelectableContainerItemPacket(RegistryFriendlyByteBuf buf) {
      this(buf.readInt(), (SlotReference)SlotReference.STREAM_CODEC.decode(buf), buf.readBoolean());
   }

   public ServerBoundCycleSelectableContainerItemPacket(int amount, SlotReference slot) {
      this(amount, slot, false);
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeInt(this.amount);
      SlotReference.STREAM_CODEC.encode(buf, this.slotReference);
      buf.writeBoolean(this.setSlot);
   }

   public void handle(Context context) {
      if (context.getPlayer() instanceof ServerPlayer player) {
         ItemStack stack = this.slotReference.get(player);
         if (stack.getItem() instanceof SelectableContainerItem<?, ?> item) {
            item.modify(stack, data -> {
               if (this.setSlot) {
                  if (this.amount < 0 || this.amount >= data.getSlots()) {
                     return false;
                  }

                  data.setSelectedSlot(this.amount);
               } else {
                  data.cycle(this.amount);
               }

               return true;
            });
         } else {
            Supplementaries.error();
         }
      } else {
         Supplementaries.error();
      }
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}

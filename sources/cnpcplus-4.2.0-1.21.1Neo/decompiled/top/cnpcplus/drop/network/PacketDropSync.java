package top.cnpcplus.drop.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.cnpcplus.drop.DropRecipeData;
import top.cnpcplus.drop.client.DropClientSync;

public record PacketDropSync(List<DropRecipeData> data) implements CustomPacketPayload {
   public static final Type<PacketDropSync> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "drop_sync"));
   private static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> STACK = ItemStack.OPTIONAL_STREAM_CODEC;
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketDropSync> STREAM_CODEC = StreamCodec.of((buf, packet) -> {
      int count = Math.min(packet.data.size(), 256);
      buf.writeVarInt(count);

      for (int i = 0; i < count; i++) {
         DropRecipeData d = packet.data.get(i);
         buf.writeNbt(d.toMetadataNBT(buf.registryAccess()));

         for (ItemStack input : d.inputs) {
            STACK.encode(buf, input);
         }

         STACK.encode(buf, d.result);
      }
   }, buf -> {
      int count = buf.readVarInt();
      if (count >= 0 && count <= 256) {
         List<DropRecipeData> list = new ArrayList<>(count);

         for (int i = 0; i < count; i++) {
            CompoundTag metadata = buf.readNbt();
            if (metadata == null) {
               throw new IllegalArgumentException("Missing drop recipe metadata");
            }

            DropRecipeData d = DropRecipeData.fromMetadataNBT(buf.registryAccess(), metadata);

            for (int slot = 0; slot < 4; slot++) {
               d.inputs[slot] = (ItemStack)STACK.decode(buf);
            }

            d.result = (ItemStack)STACK.decode(buf);
            list.add(d);
         }

         return new PacketDropSync(list);
      } else {
         throw new IllegalArgumentException("Invalid drop recipe count: " + count);
      }
   });

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketDropSync packet, IPayloadContext context) {
      if (context.flow().isClientbound()) {
         context.enqueueWork(() -> DropClientSync.accept(packet.data));
      }
   }
}

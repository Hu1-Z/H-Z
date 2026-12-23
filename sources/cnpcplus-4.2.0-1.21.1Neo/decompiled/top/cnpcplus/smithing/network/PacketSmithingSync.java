package top.cnpcplus.smithing.network;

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
import top.cnpcplus.smithing.SmithingRecipeData;
import top.cnpcplus.smithing.client.SmithingClientSync;

public record PacketSmithingSync(List<SmithingRecipeData> data) implements CustomPacketPayload {
   public static final Type<PacketSmithingSync> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "smithing_sync"));
   private static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> STACK = ItemStack.OPTIONAL_STREAM_CODEC;
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketSmithingSync> STREAM_CODEC = StreamCodec.of((buf, packet) -> {
      int count = Math.min(packet.data.size(), 256);
      buf.writeVarInt(count);

      for (int i = 0; i < count; i++) {
         SmithingRecipeData d = packet.data.get(i);
         buf.writeVarInt(d.id);
         buf.writeUtf(d.name == null ? "" : d.name, 64);
         buf.writeBoolean(d.nameOnly);
         buf.writeBoolean(d.shapeless);
         buf.writeNbt(d.availability.save(buf.registryAccess(), new CompoundTag()));
         STACK.encode(buf, d.template);
         STACK.encode(buf, d.base);
         STACK.encode(buf, d.addition);
         STACK.encode(buf, d.result);
      }
   }, buf -> {
      int count = buf.readVarInt();
      if (count >= 0 && count <= 256) {
         List<SmithingRecipeData> list = new ArrayList<>(count);

         for (int i = 0; i < count; i++) {
            SmithingRecipeData d = new SmithingRecipeData();
            d.id = buf.readVarInt();
            d.name = buf.readUtf(64);
            d.nameOnly = buf.readBoolean();
            d.shapeless = buf.readBoolean();
            d.availability.load(buf.registryAccess(), buf.readNbt());
            d.template = (ItemStack)STACK.decode(buf);
            d.base = (ItemStack)STACK.decode(buf);
            d.addition = (ItemStack)STACK.decode(buf);
            d.result = (ItemStack)STACK.decode(buf);
            list.add(d);
         }

         return new PacketSmithingSync(list);
      } else {
         throw new IllegalArgumentException("Invalid smithing recipe count: " + count);
      }
   });

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketSmithingSync packet, IPayloadContext context) {
      if (context.flow().isClientbound()) {
         context.enqueueWork(() -> SmithingClientSync.accept(packet.data));
      }
   }
}

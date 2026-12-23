package top.cnpcplus.anvil.network;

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
import top.cnpcplus.anvil.AnvilRecipeData;
import top.cnpcplus.anvil.client.AnvilClientSync;

public record PacketAnvilSync(List<AnvilRecipeData> data) implements CustomPacketPayload {
   public static final Type<PacketAnvilSync> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "anvil_sync"));
   private static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> STACK = ItemStack.OPTIONAL_STREAM_CODEC;
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketAnvilSync> STREAM_CODEC = StreamCodec.of((buf, packet) -> {
      int count = Math.min(packet.data.size(), 256);
      buf.writeVarInt(count);

      for (int i = 0; i < count; i++) {
         AnvilRecipeData d = packet.data.get(i);
         buf.writeVarInt(d.id);
         buf.writeUtf(d.name == null ? "" : d.name, 64);
         buf.writeInt(d.expCost);
         buf.writeBoolean(d.nameOnly);
         buf.writeBoolean(d.shapeless);
         buf.writeNbt(d.availability.save(buf.registryAccess(), new CompoundTag()));
         STACK.encode(buf, d.inputA);
         STACK.encode(buf, d.inputB);
         STACK.encode(buf, d.result);
      }
   }, buf -> {
      int count = buf.readVarInt();
      if (count >= 0 && count <= 256) {
         List<AnvilRecipeData> list = new ArrayList<>(count);

         for (int i = 0; i < count; i++) {
            AnvilRecipeData d = new AnvilRecipeData();
            d.id = buf.readVarInt();
            d.name = buf.readUtf(64);
            d.expCost = Math.max(-32767, Math.min(32767, buf.readInt()));
            d.nameOnly = buf.readBoolean();
            d.shapeless = buf.readBoolean();
            d.availability.load(buf.registryAccess(), buf.readNbt());
            d.inputA = (ItemStack)STACK.decode(buf);
            d.inputB = (ItemStack)STACK.decode(buf);
            d.result = (ItemStack)STACK.decode(buf);
            list.add(d);
         }

         return new PacketAnvilSync(list);
      } else {
         throw new IllegalArgumentException("Invalid anvil recipe count: " + count);
      }
   });

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketAnvilSync packet, IPayloadContext context) {
      if (context.flow().isClientbound()) {
         context.enqueueWork(() -> AnvilClientSync.accept(packet.data));
      }
   }
}

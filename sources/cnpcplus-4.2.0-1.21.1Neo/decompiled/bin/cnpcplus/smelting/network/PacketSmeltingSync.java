package bin.cnpcplus.smelting.network;

import bin.cnpcplus.smelting.SmeltingClientData;
import bin.cnpcplus.smelting.SmeltingRecipeData;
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
import top.cnpcplus.client.gui.SubGuiQuestSettings;

public record PacketSmeltingSync(List<SmeltingRecipeData> recipes, int selectedId) implements CustomPacketPayload {
   public static final Type<PacketSmeltingSync> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "smelting_sync"));
   private static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> STACK = ItemStack.OPTIONAL_STREAM_CODEC;
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketSmeltingSync> STREAM_CODEC = StreamCodec.of((buf, packet) -> {
      int count = Math.min(packet.recipes.size(), 256);
      buf.writeVarInt(count);

      for (int i = 0; i < count; i++) {
         SmeltingRecipeData d = packet.recipes.get(i);
         buf.writeVarInt(d.id);
         buf.writeUtf(d.name == null ? "" : d.name, 256);
         buf.writeFloat(d.cookTime);
         buf.writeFloat(d.xp);
         buf.writeBoolean(d.blastAllowed);
         buf.writeBoolean(d.smokerAllowed);
         buf.writeBoolean(d.genericFuelAllowed);
         buf.writeBoolean(d.nameOnly);
         buf.writeNbt(d.availability.save(buf.registryAccess(), new CompoundTag()));
         STACK.encode(buf, d.input);
         STACK.encode(buf, d.fuel);
         STACK.encode(buf, d.output);
      }

      buf.writeVarInt(packet.selectedId);
   }, buf -> {
      List<SmeltingRecipeData> list = new ArrayList<>();
      int count = buf.readVarInt();
      if (count >= 0 && count <= 256) {
         for (int i = 0; i < count; i++) {
            SmeltingRecipeData d = new SmeltingRecipeData();
            d.id = buf.readVarInt();
            d.name = buf.readUtf(256);
            d.cookTime = buf.readFloat();
            d.xp = buf.readFloat();
            d.blastAllowed = buf.readBoolean();
            d.smokerAllowed = buf.readBoolean();
            d.genericFuelAllowed = buf.readBoolean();
            d.nameOnly = buf.readBoolean();
            d.availability.load(buf.registryAccess(), buf.readNbt());
            d.input = (ItemStack)STACK.decode(buf);
            d.fuel = (ItemStack)STACK.decode(buf);
            d.output = (ItemStack)STACK.decode(buf);
            list.add(d);
         }

         return new PacketSmeltingSync(list, buf.readVarInt());
      } else {
         throw new IllegalArgumentException("Invalid smelting recipe count: " + count);
      }
   });

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketSmeltingSync packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         SmeltingClientData.set(packet.recipes, packet.selectedId);
         SubGuiQuestSettings.refreshCraftRecipes();
      });
   }
}

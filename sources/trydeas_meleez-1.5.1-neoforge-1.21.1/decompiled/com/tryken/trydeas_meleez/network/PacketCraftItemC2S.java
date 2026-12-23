package com.tryken.trydeas_meleez.network;

import com.tryken.trydeas_meleez.container.InventorTableContainer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketCraftItemC2S(ResourceLocation itemToCraftId) implements CustomPacketPayload {
   public static final Type<PacketCraftItemC2S> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "craft_item"));
   public static final StreamCodec<FriendlyByteBuf, PacketCraftItemC2S> STREAM_CODEC = StreamCodec.composite(
      ResourceLocation.STREAM_CODEC, PacketCraftItemC2S::itemToCraftId, PacketCraftItemC2S::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketCraftItemC2S msg, IPayloadContext context) {
      context.enqueueWork(() -> {
         ServerPlayer player = (ServerPlayer)context.player();
         if (player != null) {
            if (player.containerMenu instanceof InventorTableContainer menu) {
               menu.onCraftButtonPressed(msg.itemToCraftId());
            }
         }
      });
   }
}

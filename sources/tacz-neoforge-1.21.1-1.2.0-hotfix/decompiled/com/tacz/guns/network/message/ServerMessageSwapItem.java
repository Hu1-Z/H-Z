package com.tacz.guns.network.message;

import com.tacz.guns.api.client.event.SwapItemWithOffHand;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ServerMessageSwapItem implements CustomPacketPayload {
   public static final ServerMessageSwapItem INSTANCE = new ServerMessageSwapItem();
   public static final Type<ServerMessageSwapItem> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "server_swap_item"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageSwapItem> STREAM_CODEC = StreamCodec.unit(INSTANCE);

   private ServerMessageSwapItem() {
   }

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(ServerMessageSwapItem message, IPayloadContext context) {
      NeoForge.EVENT_BUS.post(new SwapItemWithOffHand());
   }
}

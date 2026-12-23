package com.concorddeco.platform;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class Channel {
   private final String name;
   private final String protocol;
   private static final List<Channel> CHANNELS = new ArrayList<>();
   private final List<Channel.Entry<?>> entries = new ArrayList<>();

   private Channel(String name, String protocol) {
      this.name = name;
      this.protocol = protocol;
      CHANNELS.add(this);
   }

   public static Channel create(String name, String protocol) {
      return new Channel(name, protocol);
   }

   public <M> void toServer(Class<M> type, BiConsumer<M, FriendlyByteBuf> encode, Function<FriendlyByteBuf, M> decode, Channel.Handler<M> handler) {
      this.add(type, encode, decode, handler, true);
   }

   public <M> void toClient(Class<M> type, BiConsumer<M, FriendlyByteBuf> encode, Function<FriendlyByteBuf, M> decode, Channel.Handler<M> handler) {
      this.add(type, encode, decode, handler, false);
   }

   private <M> void add(Class<M> type, BiConsumer<M, FriendlyByteBuf> encode, Function<FriendlyByteBuf, M> decode, Channel.Handler<M> handler, boolean toServer) {
      Type<Channel.Payload> id = new Type(Ids.of("concord_deco", this.name + "/" + this.entries.size()));
      this.entries.add(new Channel.Entry<>(type, id, encode, decode, handler, toServer));
   }

   private Channel.Payload wrap(Object message) {
      for (Channel.Entry<?> entry : this.entries) {
         if (entry.type().isInstance(message)) {
            return new Channel.Payload(message, entry.id());
         }
      }

      throw new IllegalArgumentException("Not a message of channel " + this.name + ": " + message);
   }

   public void sendToServer(Object message) {
      PacketDistributor.sendToServer(this.wrap(message), new CustomPacketPayload[0]);
   }

   public void sendToPlayer(ServerPlayer player, Object message) {
      PacketDistributor.sendToPlayer(player, this.wrap(message), new CustomPacketPayload[0]);
   }

   public void sendToTracking(ServerLevel level, BlockPos pos, Object message) {
      PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(pos), this.wrap(message), new CustomPacketPayload[0]);
   }

   public void sendToTracking(LevelChunk chunk, Object message) {
      PacketDistributor.sendToPlayersTrackingChunk((ServerLevel)chunk.getLevel(), chunk.getPos(), this.wrap(message), new CustomPacketPayload[0]);
   }

   public void sendToDimension(ServerLevel level, Object message) {
      PacketDistributor.sendToPlayersInDimension(level, this.wrap(message), new CustomPacketPayload[0]);
   }

   public static void init(IEventBus modEventBus) {
      modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> {
         for (Channel channel : CHANNELS) {
            PayloadRegistrar registrar = event.registrar(channel.protocol);

            for (Channel.Entry<?> entry : channel.entries) {
               channel.register(registrar, entry);
            }
         }
      });
   }

   private <M> void register(PayloadRegistrar registrar, Channel.Entry<M> entry) {
      StreamCodec<RegistryFriendlyByteBuf, Channel.Payload> codec = StreamCodec.of(
         (buffer, payload) -> entry.encode().accept(entry.type().cast(payload.message()), buffer),
         buffer -> new Channel.Payload(entry.decode().apply(buffer), entry.id())
      );
      if (entry.toServer()) {
         registrar.playToServer(
            entry.id(), codec, (payload, context) -> entry.handler().handle(entry.type().cast(payload.message()), (ServerPlayer)context.player())
         );
      } else {
         registrar.playToClient(entry.id(), codec, (payload, context) -> entry.handler().handle(entry.type().cast(payload.message()), null));
      }
   }

   public static void writeComponent(FriendlyByteBuf buffer, Component component) {
      ComponentSerialization.TRUSTED_STREAM_CODEC.encode((RegistryFriendlyByteBuf)buffer, component);
   }

   public static Component readComponent(FriendlyByteBuf buffer) {
      return (Component)ComponentSerialization.TRUSTED_STREAM_CODEC.decode((RegistryFriendlyByteBuf)buffer);
   }

   private record Entry<M>(
      Class<M> type,
      Type<Channel.Payload> id,
      BiConsumer<M, FriendlyByteBuf> encode,
      Function<FriendlyByteBuf, M> decode,
      Channel.Handler<M> handler,
      boolean toServer
   ) {
   }

   @FunctionalInterface
   public interface Handler<M> {
      void handle(M var1, @Nullable ServerPlayer var2);
   }

   private record Payload(Object message, Type<Channel.Payload> type) implements CustomPacketPayload {
   }
}

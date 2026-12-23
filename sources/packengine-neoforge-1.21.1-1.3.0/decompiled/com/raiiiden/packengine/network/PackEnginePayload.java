package com.raiiiden.packengine.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record PackEnginePayload<T>(PackEnginePayload.Kind<T> kind, T message) implements CustomPacketPayload {
   public static final List<PackEnginePayload.Kind<?>> KINDS;
   private static final Map<Class<?>, PackEnginePayload.Kind<?>> BY_CLASS = new HashMap<>();

   private static <T> PackEnginePayload.Kind<T> kind(PackEngineNetwork.Message<T> message) {
      Type<PackEnginePayload<T>> type = new Type(ResourceLocation.fromNamespaceAndPath("packengine", message.name()));
      PackEnginePayload.Kind<T>[] self = new PackEnginePayload.Kind[1];
      StreamCodec<FriendlyByteBuf, PackEnginePayload<T>> codec = StreamCodec.of(
         (buf, payload) -> message.encoder().accept((T)payload.message(), buf), buf -> new PackEnginePayload<>(self[0], message.decoder().apply(buf))
      );
      self[0] = new PackEnginePayload.Kind<>(message, type, codec);
      return self[0];
   }

   public static <T> PackEnginePayload<T> wrap(T message) {
      PackEnginePayload.Kind<T> kind = (PackEnginePayload.Kind<T>)BY_CLASS.get(message.getClass());
      if (kind == null) {
         throw new IllegalArgumentException("Not a PackEngine message: " + message.getClass());
      } else {
         return new PackEnginePayload<>(kind, message);
      }
   }

   public Type<? extends CustomPacketPayload> type() {
      return this.kind.type();
   }

   static {
      List<PackEnginePayload.Kind<?>> kinds = new ArrayList<>();

      for (PackEngineNetwork.Message<?> message : PackEngineNetwork.MESSAGES) {
         PackEnginePayload.Kind<?> kind = kind(message);
         kinds.add(kind);
         BY_CLASS.put(message.type(), kind);
      }

      KINDS = Collections.unmodifiableList(kinds);
   }

   public record Kind<T>(PackEngineNetwork.Message<T> message, Type<PackEnginePayload<T>> type, StreamCodec<FriendlyByteBuf, PackEnginePayload<T>> codec) {
      public void handle(PackEnginePayload<T> payload) {
         this.message.handler().accept(payload.message());
      }
   }
}

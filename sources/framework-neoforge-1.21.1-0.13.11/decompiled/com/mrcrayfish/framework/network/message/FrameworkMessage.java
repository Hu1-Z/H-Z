package com.mrcrayfish.framework.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import java.util.function.BiConsumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.jetbrains.annotations.Nullable;

public class FrameworkMessage<T, B extends FriendlyByteBuf> {
   private final Type<FrameworkPayload<T>> type;
   private final Class<T> messageClass;
   private final StreamCodec<B, FrameworkPayload<T>> codec;
   private final BiConsumer<T, MessageContext> handler;
   @Nullable
   private final PacketFlow flow;

   public FrameworkMessage(
      Type<FrameworkPayload<T>> type,
      Class<T> messageClass,
      StreamCodec<B, FrameworkPayload<T>> codec,
      BiConsumer<T, MessageContext> handler,
      @Nullable PacketFlow flow
   ) {
      this.type = type;
      this.messageClass = messageClass;
      this.codec = codec;
      this.handler = handler;
      this.flow = flow;
   }

   public FrameworkPayload<T> writePayload(T msg) {
      return new FrameworkPayload<>(this.type, msg);
   }

   public Type<FrameworkPayload<T>> type() {
      return this.type;
   }

   public Class<T> messageClass() {
      return this.messageClass;
   }

   public StreamCodec<B, FrameworkPayload<T>> codec() {
      return this.codec;
   }

   public BiConsumer<T, MessageContext> handler() {
      return this.handler;
   }

   @Nullable
   public PacketFlow flow() {
      return this.flow;
   }
}

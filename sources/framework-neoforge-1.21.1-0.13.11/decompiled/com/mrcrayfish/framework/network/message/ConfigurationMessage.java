package com.mrcrayfish.framework.network.message;

import com.mrcrayfish.framework.api.network.FrameworkResponse;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

public class ConfigurationMessage<T> extends FrameworkMessage<T, FriendlyByteBuf> {
   public static final Marker MARKER = MarkerFactory.getMarker("FRAMEWORK_CONFIGURATION");

   public ConfigurationMessage(
      Type<FrameworkPayload<T>> type,
      Class<T> messageClass,
      StreamCodec<FriendlyByteBuf, FrameworkPayload<T>> codec,
      BiFunction<T, Consumer<Runnable>, FrameworkResponse> handler,
      PacketFlow flow
   ) {
      super(type, messageClass, codec, (msg, context) -> {
         FrameworkResponse response = handler.apply(msg, context::execute);
         if (response.isError()) {
            context.disconnect(Component.literal("Connection closed - " + response.message()));
         } else {
            context.setHandled(true);
         }
      }, flow);
   }
}

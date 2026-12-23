package com.mrcrayfish.framework.api.network;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public interface FrameworkNetworkBuilder {
   <T> FrameworkNetworkBuilder registerPlayMessage(String var1, Class<T> var2, StreamCodec<RegistryFriendlyByteBuf, T> var3, BiConsumer<T, MessageContext> var4);

   <T> FrameworkNetworkBuilder registerPlayMessage(
      String var1, Class<T> var2, StreamCodec<RegistryFriendlyByteBuf, T> var3, BiConsumer<T, MessageContext> var4, @Nullable PacketFlow var5
   );

   <T> FrameworkNetworkBuilder registerConfigurationMessage(
      String var1, Class<T> var2, StreamCodec<FriendlyByteBuf, T> var3, BiFunction<T, Consumer<Runnable>, FrameworkResponse> var4, Supplier<List<T>> var5
   );

   <T> FrameworkNetworkBuilder registerConfigurationMessage(
      String var1,
      Class<T> var2,
      StreamCodec<FriendlyByteBuf, T> var3,
      BiFunction<T, Consumer<Runnable>, FrameworkResponse> var4,
      Supplier<List<T>> var5,
      @Nullable PacketFlow var6
   );

   FrameworkNetworkBuilder optional();

   FrameworkNetwork build();

   static ResourceLocation createMessageId(ResourceLocation id, String name) {
      return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), id.getPath() + "/" + name);
   }
}

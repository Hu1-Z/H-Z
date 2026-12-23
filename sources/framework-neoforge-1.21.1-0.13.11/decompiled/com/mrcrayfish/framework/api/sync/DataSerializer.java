package com.mrcrayfish.framework.api.sync;

import io.netty.buffer.ByteBuf;
import java.util.function.BiFunction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public final class DataSerializer<T> {
   private final StreamCodec<? super RegistryFriendlyByteBuf, T> codec;
   private final BiFunction<T, Provider, Tag> writeTag;
   private final BiFunction<Tag, Provider, T> readTag;

   public <E extends ByteBuf> DataSerializer(
      StreamCodec<? super RegistryFriendlyByteBuf, T> codec, BiFunction<T, Provider, Tag> writeTag, BiFunction<Tag, Provider, T> readTag
   ) {
      this.codec = codec;
      this.writeTag = writeTag;
      this.readTag = readTag;
   }

   public StreamCodec<? super RegistryFriendlyByteBuf, T> getCodec() {
      return this.codec;
   }

   public BiFunction<T, Provider, Tag> getTagWriter() {
      return this.writeTag;
   }

   public BiFunction<Tag, Provider, T> getTagReader() {
      return this.readTag;
   }
}

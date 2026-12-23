package com.github.rinorsi.cadeditor.common.network;

import net.minecraft.network.FriendlyByteBuf;

public interface PacketSerializer<T> {
   void write(T var1, FriendlyByteBuf var2);

   T read(FriendlyByteBuf var1);

   static <T> PacketSerializer<T> empty(T instance) {
      return new PacketSerializer<T>() {
         @Override
         public void write(T obj, FriendlyByteBuf buf) {
         }

         @Override
         public T read(FriendlyByteBuf buf) {
            return instance;
         }
      };
   }
}

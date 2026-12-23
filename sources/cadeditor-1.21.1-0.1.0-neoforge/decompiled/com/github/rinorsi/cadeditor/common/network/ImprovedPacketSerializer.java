package com.github.rinorsi.cadeditor.common.network;

import net.minecraft.network.FriendlyByteBuf;

public interface ImprovedPacketSerializer<T> extends PacketSerializer<T> {
   void read(T var1, FriendlyByteBuf var2);

   T createInstance();

   @Override
   default T read(FriendlyByteBuf buf) {
      T obj = this.createInstance();
      this.read(obj, buf);
      return obj;
   }
}

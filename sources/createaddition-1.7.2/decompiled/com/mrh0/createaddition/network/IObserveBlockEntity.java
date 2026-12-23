package com.mrh0.createaddition.network;

import net.minecraft.server.level.ServerPlayer;

public interface IObserveBlockEntity {
   void onObserved(ServerPlayer var1, ObservePacketPayload var2);
}

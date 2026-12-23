package com.railwayteam.railways.multiloader;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public interface C2SPacket {
   void write(FriendlyByteBuf var1);

   void handle(ServerPlayer var1);
}

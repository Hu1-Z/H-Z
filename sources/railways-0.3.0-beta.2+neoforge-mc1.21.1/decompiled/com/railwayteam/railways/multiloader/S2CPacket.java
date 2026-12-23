package com.railwayteam.railways.multiloader;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public interface S2CPacket {
   void write(FriendlyByteBuf var1);

   @OnlyIn(Dist.CLIENT)
   void handle(Minecraft var1);
}

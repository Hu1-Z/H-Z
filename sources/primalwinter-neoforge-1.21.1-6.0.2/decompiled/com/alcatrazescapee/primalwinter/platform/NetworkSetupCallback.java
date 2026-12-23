package com.alcatrazescapee.primalwinter.platform;

import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public interface NetworkSetupCallback {
   <T extends CustomPacketPayload> void registerS2C(Type<T> var1, StreamCodec<ByteBuf, T> var2, Consumer<T> var3);
}

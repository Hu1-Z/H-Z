package com.alcatrazescapee.primalwinter.util;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record ConfigPacket(Collection<ResourceKey<Level>> winterDimensions) implements CustomPacketPayload {
   public static final Type<ConfigPacket> TYPE = new Type(Helpers.identifier("config"));
   public static final StreamCodec<ByteBuf, ConfigPacket> CODEC = ResourceKey.streamCodec(Registries.DIMENSION)
      .apply(ByteBufCodecs.collection(ArrayList::new))
      .map(ConfigPacket::new, ConfigPacket::winterDimensions);

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}

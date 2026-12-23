package com.copycatsplus.copycats.network;

import com.copycatsplus.copycats.Copycats;
import java.util.Locale;
import net.createmod.catnip.net.base.BasePacketPayload;
import net.createmod.catnip.net.base.CatnipPacketRegistry;
import net.createmod.catnip.net.base.BasePacketPayload.PacketTypeProvider;
import net.createmod.catnip.net.base.CatnipPacketRegistry.PacketType;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.platform.services.NetworkHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public enum CCPackets implements PacketTypeProvider {
   CONFIG_SYNC(ConfigSyncPacket.class, ConfigSyncPacket.STREAM_CODEC),
   FILL_COPYCAT(FillCopycatPacket.class, FillCopycatPacket.STREAM_CODEC);

   private final PacketType<?> type;

   <T extends BasePacketPayload> CCPackets(Class<T> clazz, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
      String name = this.name().toLowerCase(Locale.ROOT);
      this.type = new PacketType(new Type(Copycats.asResource(name)), clazz, codec);
   }

   public <T extends CustomPacketPayload> Type<T> getType() {
      return this.type.type();
   }

   public static NetworkHelper network() {
      return CatnipServices.NETWORK;
   }

   public static void register() {
      CatnipPacketRegistry packetRegistry = new CatnipPacketRegistry("copycats", 3);

      for (CCPackets packet : values()) {
         packetRegistry.registerPacket(packet.type);
      }

      packetRegistry.registerAllPackets();
   }
}

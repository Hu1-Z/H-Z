package dev.lopyluna.dndesires.register;

import dev.lopyluna.dndesires.DnDesires;
import dev.lopyluna.dndesires.content.blocks.kinetics.multimeter.GaugeObservedPacket;
import dev.lopyluna.dndesires.content.items.handheld_drill.HandheldDrillKeyPacket;
import dev.lopyluna.dndesires.content.items.handheld_saw.HandheldSawKeyPacket;
import java.util.Locale;
import net.createmod.catnip.net.base.BasePacketPayload;
import net.createmod.catnip.net.base.CatnipPacketRegistry;
import net.createmod.catnip.net.base.BasePacketPayload.PacketTypeProvider;
import net.createmod.catnip.net.base.CatnipPacketRegistry.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public enum DesiresPackets implements PacketTypeProvider {
   HANDHELD_SAW_KEY(HandheldSawKeyPacket.class, HandheldSawKeyPacket.STREAM_CODEC),
   HANDHELD_DRILL_KEY(HandheldDrillKeyPacket.class, HandheldDrillKeyPacket.STREAM_CODEC),
   OBSERVER_MULTIMETER(GaugeObservedPacket.class, GaugeObservedPacket.STREAM_CODEC);

   private final PacketType<?> type;

   <T extends BasePacketPayload> DesiresPackets(Class<T> clazz, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
      String name = this.name().toLowerCase(Locale.ROOT);
      this.type = new PacketType(new Type(DnDesires.loc(name)), clazz, codec);
   }

   public <T extends CustomPacketPayload> Type<T> getType() {
      return this.type.type();
   }

   public static void register() {
      CatnipPacketRegistry packetRegistry = new CatnipPacketRegistry("dndesires", 1);

      for (DesiresPackets packet : values()) {
         packetRegistry.registerPacket(packet.type);
      }

      packetRegistry.registerAllPackets();
   }
}

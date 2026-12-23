package net.mehvahdjukaar.supplementaries.common.network;

import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.misc.songs.SongsManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;

public record ClientBoundSetSongPacket(String song, UUID id) implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundSetSongPacket> CODEC = Message.makeType(
      Supplementaries.res("s2c_set_song"), ClientBoundSetSongPacket::new
   );

   public ClientBoundSetSongPacket(RegistryFriendlyByteBuf buf) {
      this(buf.readUtf(), buf.readUUID());
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeUtf(this.song);
      buf.writeUUID(this.id);
   }

   public void handle(Context context) {
      SongsManager.setCurrentlyPlaying(this.id, this.song);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}

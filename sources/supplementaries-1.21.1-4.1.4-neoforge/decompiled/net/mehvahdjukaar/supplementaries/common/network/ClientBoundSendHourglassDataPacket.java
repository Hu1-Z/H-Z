package net.mehvahdjukaar.supplementaries.common.network;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.hourglass.HourglassTimeData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;

public class ClientBoundSendHourglassDataPacket implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundSendHourglassDataPacket> CODEC = Message.makeType(
      Supplementaries.res("sync_hourglass"), ClientBoundSendHourglassDataPacket::new
   );
   protected final List<HourglassTimeData> hourglassTimes;

   public ClientBoundSendHourglassDataPacket(Collection<HourglassTimeData> data) {
      this.hourglassTimes = List.copyOf(data);
   }

   public ClientBoundSendHourglassDataPacket(RegistryFriendlyByteBuf buf) {
      int size = buf.readInt();
      this.hourglassTimes = new ArrayList<>(size);

      for (int i = 0; i < size; i++) {
         this.hourglassTimes.add((HourglassTimeData)HourglassTimeData.STREAM_CODEC.decode(buf));
      }
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeInt(this.hourglassTimes.size());

      for (HourglassTimeData entry : this.hourglassTimes) {
         HourglassTimeData.STREAM_CODEC.encode(buf, entry);
      }
   }

   public void handle(Context context) {
      ClientReceivers.handleSyncHourglassData(this);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}

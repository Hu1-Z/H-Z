package net.mehvahdjukaar.supplementaries.common.network;

import java.util.HashSet;
import java.util.Set;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.misc.mob_container.DataDefinedCatchableMob;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import org.jetbrains.annotations.Nullable;

public class ClientBoundSendCapturedMobsPacket implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundSendCapturedMobsPacket> CODEC = Message.makeType(
      Supplementaries.res("s2c_sync_captured_mobs"), ClientBoundSendCapturedMobsPacket::new
   );
   protected final Set<DataDefinedCatchableMob> mobSet;
   @Nullable
   protected final DataDefinedCatchableMob fish;

   public ClientBoundSendCapturedMobsPacket(Set<DataDefinedCatchableMob> mobMap, @Nullable DataDefinedCatchableMob fish) {
      this.mobSet = mobMap;
      this.fish = fish;
   }

   public ClientBoundSendCapturedMobsPacket(RegistryFriendlyByteBuf buf) {
      int size = buf.readVarInt();
      this.mobSet = new HashSet<>();

      for (int i = 0; i < size; i++) {
         DataDefinedCatchableMob r = (DataDefinedCatchableMob)DataDefinedCatchableMob.STREAM_CODEC.decode(buf);
         this.mobSet.add(r);
      }

      if (buf.readBoolean()) {
         this.fish = (DataDefinedCatchableMob)DataDefinedCatchableMob.STREAM_CODEC.decode(buf);
      } else {
         this.fish = null;
      }
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeVarInt(this.mobSet.size());

      for (DataDefinedCatchableMob entry : this.mobSet) {
         DataDefinedCatchableMob.STREAM_CODEC.encode(buf, entry);
      }

      if (this.fish != null) {
         buf.writeBoolean(true);
         DataDefinedCatchableMob.STREAM_CODEC.encode(buf, this.fish);
      } else {
         buf.writeBoolean(false);
      }
   }

   public void handle(Context context) {
      ClientReceivers.handleSyncCapturedMobs(this);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}

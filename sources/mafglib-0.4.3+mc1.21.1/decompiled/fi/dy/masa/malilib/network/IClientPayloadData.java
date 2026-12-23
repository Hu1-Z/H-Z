package fi.dy.masa.malilib.network;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;

public interface IClientPayloadData {
   int getVersion();

   int getPacketType();

   int getTotalSize();

   boolean isEmpty();

   @Nullable
   static <T extends IClientPayloadData> T fromPacket(FriendlyByteBuf input) {
      return null;
   }

   void toPacket(FriendlyByteBuf var1);

   void clear();
}

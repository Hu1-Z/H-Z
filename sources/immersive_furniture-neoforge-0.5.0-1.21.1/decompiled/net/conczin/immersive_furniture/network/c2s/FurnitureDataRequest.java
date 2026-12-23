package net.conczin.immersive_furniture.network.c2s;

import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.FurnitureDataManager;
import net.conczin.immersive_furniture.network.ImmersivePayload;
import net.conczin.immersive_furniture.network.Network;
import net.conczin.immersive_furniture.network.s2c.FurnitureDataResponse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public record FurnitureDataRequest(String hash) implements ImmersivePayload {
   public static final Type<FurnitureDataRequest> TYPE = new Type(Common.locate("furniture_data_request"));
   public static final StreamCodec<FriendlyByteBuf, FurnitureDataRequest> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.STRING_UTF8, FurnitureDataRequest::hash, FurnitureDataRequest::new
   );

   @Override
   public void handle(Player e) {
      if (e instanceof ServerPlayer sp) {
         FurnitureData data = FurnitureDataManager.getHashData(this.hash);
         if (data != null) {
            Network.sendToPlayer(new FurnitureDataResponse(this.hash, data), sp);
         } else {
            Common.logger.warn("Client requested missing furniture data for hash {}.", this.hash);
         }
      }
   }

   public Type<FurnitureDataRequest> type() {
      return TYPE;
   }
}

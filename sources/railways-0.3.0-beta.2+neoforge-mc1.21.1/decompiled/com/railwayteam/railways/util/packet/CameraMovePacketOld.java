package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.multiloader.C2SPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

public class CameraMovePacketOld implements C2SPacket {
   final int id;
   final float yRot;
   final float xRot;

   public CameraMovePacketOld(ConductorEntity entity, float yRot, float xRot) {
      this.id = entity.getId();
      this.yRot = yRot;
      this.xRot = xRot;
   }

   public CameraMovePacketOld(FriendlyByteBuf buf) {
      this.id = buf.readVarInt();
      this.yRot = buf.readFloat();
      this.xRot = buf.readFloat();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeVarInt(this.id);
      buffer.writeFloat(this.yRot);
      buffer.writeFloat(this.xRot);
   }

   @Override
   public void handle(ServerPlayer sender) {
      if (sender.level().getEntity(this.id) instanceof ConductorEntity conductor && sender.getCamera() == conductor) {
         conductor.setYRot(this.yRot % 360.0F);
         conductor.setXRot(Mth.clamp(this.xRot, -90.0F, 90.0F) % 360.0F);
      }
   }
}

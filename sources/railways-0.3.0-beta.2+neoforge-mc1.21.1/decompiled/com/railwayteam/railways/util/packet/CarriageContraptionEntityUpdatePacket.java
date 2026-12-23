package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.mixin.AccessorCarriageContraptionEntity;
import com.railwayteam.railways.mixin_interfaces.IUpdateCount;
import com.railwayteam.railways.multiloader.S2CPacket;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class CarriageContraptionEntityUpdatePacket implements S2CPacket {
   final int id;
   final int carriageIndex;
   final UUID trainId;

   public CarriageContraptionEntityUpdatePacket(CarriageContraptionEntity target, Train train) {
      this.id = target.getId();
      this.carriageIndex = target.carriageIndex;
      this.trainId = train.id;
   }

   public CarriageContraptionEntityUpdatePacket(FriendlyByteBuf buf) {
      this.id = buf.readInt();
      this.carriageIndex = buf.readInt();
      this.trainId = buf.readUUID();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeInt(this.id);
      buffer.writeInt(this.carriageIndex);
      buffer.writeUUID(this.trainId);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handle(Minecraft mc) {
      Level level = mc.level;
      if (level != null && level.getEntity(this.id) instanceof CarriageContraptionEntity cce) {
         cce.trainId = this.trainId;
         ((AccessorCarriageContraptionEntity)cce).railways$setCarriage(null);
         cce.carriageIndex = this.carriageIndex;
         ((AccessorCarriageContraptionEntity)cce).railways$bindCarriage();
         ((IUpdateCount)cce).railways$markUpdate();
      }
   }
}

package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.railwayteam.railways.mixin.AccessorTrainRelocator;
import com.railwayteam.railways.multiloader.S2CPacket;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.trains.entity.Train;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public class ShadowTrainRestorePacket implements S2CPacket {
   private final UUID trainId;

   public ShadowTrainRestorePacket(UUID trainId) {
      this.trainId = trainId;
   }

   public ShadowTrainRestorePacket(FriendlyByteBuf buf) {
      this.trainId = buf.readUUID();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeUUID(this.trainId);
   }

   @Override
   public void handle(Minecraft mc) {
      mc.execute(() -> {
         if (mc.player != null) {
            if (this.trainId != null) {
               Train train = (Train)CreateClient.RAILWAYS.trains.get(this.trainId);
               if (train != null) {
                  ShadowRealm.clientShadowRestoringTrain = train;
               }

               ShadowRealm.clientShadowRestoringTrainId = this.trainId;
               AccessorTrainRelocator.railways$setRelocatingTrain(this.trainId);
               AccessorTrainRelocator.railways$setRelocatingOrigin(BlockPos.containing(mc.player.position()));
               AccessorTrainRelocator.railways$setRelocatingEntityId(-1);
            }
         }
      });
   }
}

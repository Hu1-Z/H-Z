package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.multiloader.C2SPacket;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class HonkTrainPacket implements C2SPacket {
   final UUID trainId;
   final boolean isHonk;

   public HonkTrainPacket(UUID trainId, boolean isHonk) {
      this.trainId = trainId;
      this.isHonk = isHonk;
   }

   public HonkTrainPacket(FriendlyByteBuf buf) {
      this.trainId = buf.readUUID();
      this.isHonk = buf.readBoolean();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeUUID(this.trainId);
      buffer.writeBoolean(this.isHonk);
   }

   @Override
   public void handle(ServerPlayer sender) {
      Train train = (Train)Create.RAILWAYS.trains.get(this.trainId);
      if (train != null) {
         try {
            String[] candidates = new String[]{"honk", "playHonk", "setHonk", "setHornState"};
            boolean invoked = false;

            for (String name : candidates) {
               try {
                  Method m = Train.class.getMethod(name, boolean.class);
                  m.invoke(train, this.isHonk);
                  invoked = true;
                  break;
               } catch (NoSuchMethodException var15) {
               }
            }

            if (!invoked) {
               try {
                  Method determine = null;

                  try {
                     determine = Train.class.getMethod("determineHonk", Level.class);
                  } catch (NoSuchMethodException e1) {
                     try {
                        determine = Train.class.getMethod("determineHonk", ServerLevel.class);
                     } catch (NoSuchMethodException e2) {
                        determine = null;
                     }
                  }

                  if (determine != null) {
                     if (this.isHonk) {
                        determine.invoke(train, sender.serverLevel());
                     } else {
                        try {
                           Method stop = Train.class.getMethod("stopHonk");
                           stop.invoke(train);
                        } catch (NoSuchMethodException var11) {
                        }
                     }
                  } else {
                     try {
                        Method determineNoArgs = Train.class.getMethod("determineHonk");
                        if (this.isHonk) {
                           determineNoArgs.invoke(train);
                        }
                     } catch (NoSuchMethodException ignored) {
                        Railways.LOGGER.warn("HonkTrainPacket: unable to find a suitable method to trigger train honk for train {}", this.trainId);
                     }
                  }
               } catch (ReflectiveOperationException e) {
                  Railways.LOGGER.warn("HonkTrainPacket: reflection error when triggering train honk for train {}: {}", this.trainId, e.toString());
               }
            }
         } catch (ReflectiveOperationException e) {
            Railways.LOGGER.warn("HonkTrainPacket: reflection error when triggering train honk for train {}: {}", this.trainId, e.toString());
         }
      }
   }
}

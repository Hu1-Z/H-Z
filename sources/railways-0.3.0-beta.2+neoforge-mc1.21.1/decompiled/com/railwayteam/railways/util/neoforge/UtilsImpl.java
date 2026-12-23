package com.railwayteam.railways.util.neoforge;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.util.packet.HonkTrainPacket;
import com.simibubi.create.content.trains.entity.Train;
import java.nio.file.Path;
import java.util.UUID;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

public class UtilsImpl {
   public static Path configDir() {
      return FMLPaths.CONFIGDIR.get();
   }

   public static boolean isDevEnv() {
      return !FMLLoader.isProduction();
   }

   public static void sendCreatePacketToServer(Object packet) {
      Railways.LOGGER.warn("sendCreatePacketToServer not implemented for 1.21.1 (Create networking API pending)");
   }

   public static void sendHonkPacket(Train train, boolean isHonk) {
      try {
         UUID id = train.id;
         HonkTrainPacket packet = new HonkTrainPacket(id, isHonk);
         CRPackets.PACKETS.send(packet);
      } catch (Throwable t) {
         Railways.LOGGER.warn("sendHonkPacket: failed to send honk packet (falling back to no-op): {}", t.toString());
      }
   }

   public static Path modsDir() {
      return FMLPaths.MODSDIR.get();
   }
}

package com.railwayteam.railways.compat.create;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.MountedStorageSyncPacket;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;

public final class MountedStorageSyncDeferral {
   private static final int TTL_TICKS = 200;
   private static final Map<Integer, MountedStorageSyncDeferral.Pending> PENDING_BY_ENTITY = new LinkedHashMap<>();

   private MountedStorageSyncDeferral() {
   }

   public static void defer(MountedStorageSyncPacket packet) {
      PENDING_BY_ENTITY.put(packet.contraptionId(), new MountedStorageSyncDeferral.Pending(packet, 200));
   }

   public static void clientTick(Minecraft mc) {
      if (!PENDING_BY_ENTITY.isEmpty()) {
         if (mc.level != null) {
            Iterator<Entry<Integer, MountedStorageSyncDeferral.Pending>> iterator = PENDING_BY_ENTITY.entrySet().iterator();

            while (iterator.hasNext()) {
               Entry<Integer, MountedStorageSyncDeferral.Pending> entry = iterator.next();
               MountedStorageSyncDeferral.Pending pending = entry.getValue();
               if (mc.level.getEntity(entry.getKey()) instanceof AbstractContraptionEntity ace && ace.getContraption() != null) {
                  ace.getContraption().getStorage().handleSync(pending.packet, ace);
                  iterator.remove();
               } else {
                  pending.ticksRemaining--;
                  if (pending.ticksRemaining <= 0) {
                     iterator.remove();
                  }
               }
            }
         }
      }
   }

   private static final class Pending {
      private final MountedStorageSyncPacket packet;
      private int ticksRemaining;

      private Pending(MountedStorageSyncPacket packet, int ticksRemaining) {
         this.packet = packet;
         this.ticksRemaining = ticksRemaining;
      }
   }
}

package bin.cnpcplus.leakfix;

import bin.cnpcplus.mixin.leakfix.MarkDataAccessor;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import noppes.npcs.controllers.data.MarkData;

public final class MarkDataCleanup {
   private MarkDataCleanup() {
   }

   @SubscribeEvent
   public static void onEntityLeave(EntityLeaveLevelEvent event) {
      if (!event.getLevel().isClientSide()) {
         if (event.getEntity() instanceof LivingEntity) {
            Map<Integer, MarkData> dataMap = MarkDataAccessor.cnpcplus$dataMap();
            dataMap.remove(event.getEntity().getId());
         }
      }
   }
}

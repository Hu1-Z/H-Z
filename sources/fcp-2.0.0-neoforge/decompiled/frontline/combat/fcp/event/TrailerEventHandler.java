package frontline.combat.fcp.event;

import frontline.combat.fcp.entity.vehicle.Trailers.AbstractTrailerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

@EventBusSubscriber(modid = "fcp")
public class TrailerEventHandler {
   private static final double SEARCH_RADIUS = 32.0;

   @SubscribeEvent
   public static void onLivingDeath(LivingDeathEvent event) {
      detachTrailersFor(event.getEntity());
   }

   @SubscribeEvent
   public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
      RemovalReason reason = event.getEntity().getRemovalReason();
      if (reason != RemovalReason.UNLOADED_TO_CHUNK && reason != RemovalReason.UNLOADED_WITH_PLAYER) {
         detachTrailersFor(event.getEntity());
      }
   }

   private static void detachTrailersFor(Entity leaving) {
      Level level = leaving.level();
      if (!level.isClientSide()) {
         level.getEntitiesOfClass(AbstractTrailerEntity.class, leaving.getBoundingBox().inflate(32.0), trailer -> trailer.isDrivenBy(leaving))
            .forEach(AbstractTrailerEntity::detach);
      }
   }
}

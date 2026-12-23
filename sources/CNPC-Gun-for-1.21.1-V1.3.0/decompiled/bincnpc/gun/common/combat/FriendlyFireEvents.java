package bincnpc.gun.common.combat;

import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent.Detonate;

@EventBusSubscriber(modid = "cnpcgun")
public final class FriendlyFireEvents {
   private FriendlyFireEvents() {
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void hurt(LivingIncomingDamageEvent event) {
      if (FriendlyFire.blocksDamage(event.getSource(), event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void explosion(Detonate event) {
      if (!event.getLevel().isClientSide && event.getLevel().getServer() != null && event.getLevel().getServer().isSameThread()) {
         Entity source = event.getExplosion().getDirectSourceEntity();
         Entity owner = event.getExplosion().getIndirectSourceEntity();
         event.getAffectedEntities().removeIf(victim -> FriendlyFire.isProtected(source, victim) || FriendlyFire.isProtected(owner, victim));
      }
   }
}

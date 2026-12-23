package tocraft.craftedcore.event.common;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import tocraft.craftedcore.event.Event;
import tocraft.craftedcore.event.EventFactory;

public final class EntityEvents {
   public static final Event<EntityEvents.Interact> INTERACT_WITH_PLAYER = EventFactory.createWithInteractionResult();
   public static final Event<EntityEvents.LivingDeath> LIVING_DEATH = EventFactory.createWithInteractionResult();
   public static final Event<EntityEvents.LivingBreathe> LIVING_BREATHE = EventFactory.createWithCallback(callbacks -> (entity, canBreathe) -> {
      boolean canBreatheNow = canBreathe;

      for (EntityEvents.LivingBreathe callback : callbacks) {
         canBreatheNow = callback.breathe(entity, canBreatheNow);
      }

      return canBreatheNow;
   });

   @FunctionalInterface
   public interface Interact {
      InteractionResult interact(Player var1, Entity var2, InteractionHand var3);
   }

   @FunctionalInterface
   public interface LivingBreathe {
      boolean breathe(LivingEntity var1, boolean var2);
   }

   @FunctionalInterface
   public interface LivingDeath {
      InteractionResult die(LivingEntity var1, DamageSource var2);
   }
}

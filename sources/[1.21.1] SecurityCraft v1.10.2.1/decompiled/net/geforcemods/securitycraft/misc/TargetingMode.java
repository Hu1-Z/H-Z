package net.geforcemods.securitycraft.misc;

import java.util.function.Predicate;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

public enum TargetingMode {
   PLAYERS("gui.securitycraft:srat.targets3"),
   PLAYERS_AND_MOBS("gui.securitycraft:srat.targets1"),
   MOBS("gui.securitycraft:srat.targets2");

   private final String translationKey;

   TargetingMode(String translationKey) {
      this.translationKey = translationKey;
   }

   public Component translate() {
      return Component.translatable(this.translationKey);
   }

   public boolean allowsPlayers() {
      return this == PLAYERS || this == PLAYERS_AND_MOBS;
   }

   public boolean allowsMobs() {
      return this == MOBS || this == PLAYERS_AND_MOBS;
   }

   public <T extends IOwnable> boolean canAttackEntity(LivingEntity entity, T be, Predicate<LivingEntity> isInvisible) {
      if (entity != null && !(be instanceof IModuleInventory moduleInv && moduleInv.isAllowed(entity))) {
         boolean isPlayer = entity instanceof Player;
         return isPlayer && this.allowsPlayers() || !isPlayer && this.allowsMobs()
            ? (!isPlayer || (!be.isOwnedBy(entity) || !be.ignoresOwner()) && !((Player)entity).isCreative())
               && entity.canBeSeenByAnyone()
               && !isInvisible.test(entity)
               && !(entity instanceof OwnableEntity ownableEntity && be.allowsOwnableEntity(ownableEntity))
            : false;
      } else {
         return false;
      }
   }
}

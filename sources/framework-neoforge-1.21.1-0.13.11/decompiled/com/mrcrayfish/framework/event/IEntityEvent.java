package com.mrcrayfish.framework.event;

import com.mrcrayfish.framework.api.event.IFrameworkEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public interface IEntityEvent extends IFrameworkEvent {
   interface JoinLevel extends IEntityEvent {
      void handle(Entity var1, Level var2, boolean var3);
   }

   interface LeaveLevel extends IEntityEvent {
      void handle(Entity var1, Level var2);
   }

   interface LivingEntityDeath extends IEntityEvent {
      boolean handle(LivingEntity var1, DamageSource var2);
   }
}

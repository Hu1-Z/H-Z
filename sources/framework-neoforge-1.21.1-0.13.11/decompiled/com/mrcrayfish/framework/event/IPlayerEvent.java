package com.mrcrayfish.framework.event;

import com.mrcrayfish.framework.api.event.IFrameworkEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IPlayerEvent extends IFrameworkEvent {
   interface ChangeDimension extends IPlayerEvent {
      void handle(Player var1, ResourceKey<Level> var2, ResourceKey<Level> var3);
   }

   interface Copy extends IPlayerEvent {
      void handle(Player var1, Player var2, boolean var3);
   }

   interface CraftItem extends IPlayerEvent {
      void handle(Player var1, ItemStack var2, Container var3);
   }

   interface Death extends IEntityEvent {
      boolean handle(Player var1, DamageSource var2);
   }

   interface EndTrackingEntity extends IPlayerEvent {
      void handle(Entity var1, Player var2);
   }

   interface LoggedIn extends IPlayerEvent {
      void handle(Player var1);
   }

   interface LoggedOut extends IPlayerEvent {
      void handle(Player var1);
   }

   interface PickupExperience extends IPlayerEvent {
      boolean handle(Player var1, ExperienceOrb var2);
   }

   interface PickupItem extends IPlayerEvent {
      boolean handle(Player var1, ItemEntity var2);
   }

   interface Respawn extends IPlayerEvent {
      void handle(Player var1, boolean var2);
   }

   interface StartTrackingEntity extends IPlayerEvent {
      void handle(Entity var1, Player var2);
   }
}

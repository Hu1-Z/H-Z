package com.tacz.guns.api.event.common;

import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;

public class AttachmentPropertyEvent extends Event {
   private final LivingEntity shooter;
   private final ItemStack gunItem;
   private final AttachmentCacheProperty cacheProperty;

   public AttachmentPropertyEvent(LivingEntity shooter, ItemStack gunItem, AttachmentCacheProperty attachmentProperty) {
      this.shooter = shooter;
      this.gunItem = gunItem;
      this.cacheProperty = attachmentProperty;
   }

   public LivingEntity getShooter() {
      return this.shooter;
   }

   public ItemStack getGunItem() {
      return this.gunItem;
   }

   public AttachmentCacheProperty getCacheProperty() {
      return this.cacheProperty;
   }
}

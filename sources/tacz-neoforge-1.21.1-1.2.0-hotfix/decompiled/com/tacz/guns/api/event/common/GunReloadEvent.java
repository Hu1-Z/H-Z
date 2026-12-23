package com.tacz.guns.api.event.common;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;

public class GunReloadEvent extends Event implements ICancellableEvent {
   private final LivingEntity entity;
   private final ItemStack gunItemStack;
   private final LogicalSide logicalSide;

   public GunReloadEvent(LivingEntity entity, ItemStack gunItemStack, LogicalSide side) {
      this.entity = entity;
      this.gunItemStack = gunItemStack;
      this.logicalSide = side;
   }

   public LivingEntity getEntity() {
      return this.entity;
   }

   public ItemStack getGunItemStack() {
      return this.gunItemStack;
   }

   public LogicalSide getLogicalSide() {
      return this.logicalSide;
   }
}

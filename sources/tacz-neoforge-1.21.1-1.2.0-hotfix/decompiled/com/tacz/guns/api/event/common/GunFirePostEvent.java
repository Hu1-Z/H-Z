package com.tacz.guns.api.event.common;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.LogicalSide;

public class GunFirePostEvent extends Event {
   private final LivingEntity shooter;
   private final ItemStack gunItemStack;
   private final LogicalSide logicalSide;

   public GunFirePostEvent(LivingEntity shooter, ItemStack gunItemStack, LogicalSide side) {
      this.shooter = shooter;
      this.gunItemStack = gunItemStack;
      this.logicalSide = side;
   }

   public LivingEntity getShooter() {
      return this.shooter;
   }

   public ItemStack getGunItemStack() {
      return this.gunItemStack;
   }

   public LogicalSide getLogicalSide() {
      return this.logicalSide;
   }
}

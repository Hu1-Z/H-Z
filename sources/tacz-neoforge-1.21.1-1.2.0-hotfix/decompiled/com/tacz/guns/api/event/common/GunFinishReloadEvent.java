package com.tacz.guns.api.event.common;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.LogicalSide;
import org.jetbrains.annotations.Nullable;

public class GunFinishReloadEvent extends Event {
   private final LivingEntity entity;
   private final ItemStack gunItemStack;
   private final LogicalSide logicalSide;

   public GunFinishReloadEvent(LivingEntity entity, ItemStack gunItemStack, LogicalSide side) {
      this.entity = entity;
      this.gunItemStack = gunItemStack;
      this.logicalSide = side;
   }

   @Nullable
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

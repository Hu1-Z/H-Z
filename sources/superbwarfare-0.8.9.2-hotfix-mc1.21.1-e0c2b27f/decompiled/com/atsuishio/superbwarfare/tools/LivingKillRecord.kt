package com.atsuishio.superbwarfare.tools

import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

public class LivingKillRecord(attacker: LivingEntity, target: Entity, stack: ItemStack, headshot: Boolean, damageType: ResourceKey<DamageType>) {
   public final var attacker: LivingEntity
      internal set

   public final var target: Entity
      internal set

   public final var stack: ItemStack
      internal set

   public final var headshot: Boolean
      internal set

   public final var damageType: ResourceKey<DamageType>
      internal set

   public final var tick: Int
      internal set

   public final var freeze: Boolean
      internal set

   public final var fastRemove: Boolean
      internal set

   init {
      this.attacker = attacker
      this.target = target
      this.stack = stack
      this.headshot = headshot
      this.damageType = damageType
   }
}

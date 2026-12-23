package com.atsuishio.superbwarfare.perk.js

import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.monster.Vex

public class TargetProxy(target: Entity) {
   public final val target: Entity

   init {
      this.target = target
   }

   public fun getArmor(): Double {
      return if (this.target is LivingEntity) (this.target as LivingEntity).getAttributeValue(Attributes.ARMOR) else 0.0
   }

   public fun isUndead(): Boolean {
      return this.target is LivingEntity && (this.target as LivingEntity).getType().is(EntityTypeTags.UNDEAD)
   }

   public fun isRaider(): Boolean {
      return this.target.getType().is(EntityTypeTags.RAIDERS) || this.target is Vex
   }

   public fun isMonster(): Boolean {
      return this.target is Monster
   }

   public fun getHealth(): Float {
      val var1: Entity = this.target
      return if ((this.target as? LivingEntity) != null) (this.target as? LivingEntity).getHealth() else 0.0F
   }

   public fun isAquatic(): Boolean {
      return this.target.getType().is(EntityTypeTags.AQUATIC)
   }
}

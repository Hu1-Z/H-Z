package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity.Type
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.level.Level
import org.jetbrains.annotations.NotNull

public class MediumRocketItem(damage: Float, radius: Float, explosionDamage: Float, fireProbability: Float, fireTime: Int, type: Type, spreadAmount: Int) : Item(
         Properties().stacksTo(4)
      ),
   DispenserLaunchable {
   private final val damage: Float
   private final val radius: Float
   private final val explosionDamage: Float
   private final val fireProbability: Float
   private final val fireTime: Int

   @JvmField
   @NotNull
   public final val type: Type

   private final val spreadAmount: Int

   init {
      this.damage = damage
      this.radius = radius
      this.explosionDamage = explosionDamage
      this.fireProbability = fireProbability
      this.fireTime = fireTime
      this.type = type
      this.spreadAmount = spreadAmount
   }

   public fun createProjectile(level: Level, pos: Position): MediumRocketEntity {
      val var10002: Any = ModEntities.MEDIUM_ROCKET.get()
      return MediumRocketEntity(
         var10002 as EntityType<out MediumRocketEntity>,
         pos.x(),
         pos.y(),
         pos.z(),
         level,
         this.damage,
         this.radius,
         this.explosionDamage,
         this.fireProbability,
         this.fireTime,
         this.type,
         this.spreadAmount,
         15
      )
   }

   public open fun getLaunchBehavior(): AbstractProjectileDispenseBehavior {
      return object : AbstractProjectileDispenseBehavior {
         protected override fun getPower(): Float {
            return 6.0F
         }

         protected override fun getProjectile(level: Level, position: Position, stack: ItemStack): Projectile {
            return MediumRocketItem.this.createProjectile(level, position) as Projectile
         }

         protected override fun playSound(source: BlockSource) {
            source.level().playSound(null, source.pos(), ModSounds.MEDIUM_ROCKET_FIRE.get() as SoundEvent, SoundSource.BLOCKS, 4.0F, 1.0F)
         }
      }
   }
}

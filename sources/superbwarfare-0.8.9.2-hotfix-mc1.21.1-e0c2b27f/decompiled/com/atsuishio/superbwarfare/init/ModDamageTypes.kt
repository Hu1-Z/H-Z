package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.Mod
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.RegistryAccess
import net.minecraft.core.Holder.Reference
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import org.jetbrains.annotations.NotNull

public object ModDamageTypes {
   @JvmField
   @NotNull
   public final val GUN_FIRE: ResourceKey<DamageType> = INSTANCE.registerDamageType("gunfire")

   @JvmField
   @NotNull
   public final val GUN_FIRE_ABSOLUTE: ResourceKey<DamageType> = INSTANCE.registerDamageType("gunfire_absolute")

   @JvmField
   @NotNull
   public final val GUN_FIRE_HEADSHOT: ResourceKey<DamageType> = INSTANCE.registerDamageType("gunfire_headshot")

   @JvmField
   @NotNull
   public final val GUN_FIRE_HEADSHOT_ABSOLUTE: ResourceKey<DamageType> = INSTANCE.registerDamageType("gunfire_headshot_absolute")

   @JvmField
   @NotNull
   public final val LASER: ResourceKey<DamageType> = INSTANCE.registerDamageType("laser")

   @JvmField
   @NotNull
   public final val LASER_HEADSHOT: ResourceKey<DamageType> = INSTANCE.registerDamageType("laser_headshot")

   @JvmField
   @NotNull
   public final val BURN: ResourceKey<DamageType> = INSTANCE.registerDamageType("burn")

   @JvmField
   @NotNull
   public final val SHOCK: ResourceKey<DamageType> = INSTANCE.registerDamageType("shock")

   @JvmField
   @NotNull
   public final val PROJECTILE_HIT: ResourceKey<DamageType> = INSTANCE.registerDamageType("projectile_hit")

   @JvmField
   @NotNull
   public final val PROJECTILE_HIT_HEADSHOT: ResourceKey<DamageType> = INSTANCE.registerDamageType("projectile_hit_headshot")

   @JvmField
   @NotNull
   public final val PROJECTILE_EXPLOSION: ResourceKey<DamageType> = INSTANCE.registerDamageType("projectile_explosion")

   @JvmField
   @NotNull
   public final val REPAIR_TOOL: ResourceKey<DamageType> = INSTANCE.registerDamageType("repair_tool")

   @JvmField
   @NotNull
   public final val SUPER_STAR_HIT: ResourceKey<DamageType> = INSTANCE.registerDamageType("super_star_hit")

   @JvmField
   @NotNull
   public final val SUPER_STAR_SLASH: ResourceKey<DamageType> = INSTANCE.registerDamageType("super_star_slash")

   @JvmField
   @NotNull
   public final val MINE: ResourceKey<DamageType> = INSTANCE.registerDamageType("mine")

   @JvmField
   @NotNull
   public final val BEAST: ResourceKey<DamageType> = INSTANCE.registerDamageType("beast")

   @JvmField
   @NotNull
   public final val CUSTOM_EXPLOSION: ResourceKey<DamageType> = INSTANCE.registerDamageType("custom_explosion")

   @JvmField
   @NotNull
   public final val DRONE_HIT: ResourceKey<DamageType> = INSTANCE.registerDamageType("drone_hit")

   @JvmField
   @NotNull
   public final val LASER_STATIC: ResourceKey<DamageType> = INSTANCE.registerDamageType("laser_static")

   @JvmField
   @NotNull
   public final val VEHICLE_STRIKE: ResourceKey<DamageType> = INSTANCE.registerDamageType("vehicle_strike")

   @JvmField
   @NotNull
   public final val AIR_CRASH: ResourceKey<DamageType> = INSTANCE.registerDamageType("air_crash")

   @JvmField
   @NotNull
   public final val LUNGE_MINE: ResourceKey<DamageType> = INSTANCE.registerDamageType("lunge_mine")

   @JvmField
   @NotNull
   public final val VEHICLE_EXPLOSION: ResourceKey<DamageType> = INSTANCE.registerDamageType("vehicle_explosion")

   @JvmField
   @NotNull
   public final val GRAPESHOT_HIT: ResourceKey<DamageType> = INSTANCE.registerDamageType("grapeshot_hit")

   @JvmField
   @NotNull
   public final val PHOSPHORUS_FIRE: ResourceKey<DamageType> = INSTANCE.registerDamageType("phosphorus_fire")

   @JvmField
   @NotNull
   public final val AMMO_CONSUMPTION: ResourceKey<DamageType> = INSTANCE.registerDamageType("ammo_consumption")

   @JvmStatic
   public fun causeGunFireDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(GUN_FIRE)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeGunFireHeadshotDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(GUN_FIRE_HEADSHOT)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeMineDamage(registryAccess: RegistryAccess, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(MINE)
      return ModDamageTypes.DamageMessages(var10002, attacker)
   }

   @JvmStatic
   public fun causeShockDamage(registryAccess: RegistryAccess, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(SHOCK)
      return ModDamageTypes.DamageMessages(var10002, attacker)
   }

   @JvmStatic
   public fun causeBurnDamage(registryAccess: RegistryAccess, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(BURN)
      return ModDamageTypes.DamageMessages(var10002, attacker)
   }

   @JvmStatic
   public fun causeRepairToolDamage(registryAccess: RegistryAccess, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(REPAIR_TOOL)
      return ModDamageTypes.DamageMessages(var10002, attacker)
   }

   @JvmStatic
   public fun causeProjectileExplosionDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(PROJECTILE_EXPLOSION)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeProjectileHitDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(PROJECTILE_HIT)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeProjectileHitHeadshotDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(PROJECTILE_HIT_HEADSHOT)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeGunFireAbsoluteDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(GUN_FIRE_ABSOLUTE)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeGunFireHeadshotAbsoluteDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(GUN_FIRE_HEADSHOT_ABSOLUTE)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeGrapeShotHitDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(GRAPESHOT_HIT)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeSuperStarHitDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(SUPER_STAR_HIT)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeSuperStarSlashDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(SUPER_STAR_SLASH)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeCustomExplosionDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(CUSTOM_EXPLOSION)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeDroneHitDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(DRONE_HIT)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeLaserDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(LASER)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeLaserStaticDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(LASER_STATIC)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeLaserHeadshotDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(LASER_HEADSHOT)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeVehicleStrikeDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(VEHICLE_STRIKE)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeAirCrashDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(AIR_CRASH)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeLungeMineDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(LUNGE_MINE)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeVehicleExplosionDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(VEHICLE_EXPLOSION)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeBeastDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(BEAST)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causePhosphorusFireDamage(registryAccess: RegistryAccess, directEntity: Entity?, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(PHOSPHORUS_FIRE)
      return ModDamageTypes.DamageMessages(var10002, directEntity, attacker)
   }

   @JvmStatic
   public fun causeAmmoConsumptionDamage(registryAccess: RegistryAccess, attacker: Entity?): DamageSource {
      val var10002: Reference = (registryAccess.registry(Registries.DAMAGE_TYPE).get() as Registry).getHolderOrThrow(AMMO_CONSUMPTION)
      return ModDamageTypes.DamageMessages(var10002, attacker)
   }

   public fun registerDamageType(name: String): ResourceKey<DamageType> {
      val var10000: ResourceKey = ResourceKey.create(Registries.DAMAGE_TYPE, Mod.Companion.loc(name))
      return var10000
   }

   private class DamageMessages : DamageSource {
      public constructor(typeReference: Reference<DamageType>) : super(typeReference as Holder)
      public constructor(typeReference: Reference<DamageType>, entity: Entity?) : super(typeReference as Holder, entity)
      public constructor(typeReference: Reference<DamageType>, directEntity: Entity?, attacker: Entity?) : super(
            typeReference as Holder, directEntity, attacker
         )
      public open fun getLocalizedDeathMessage(pLivingEntity: LivingEntity): Component {
         var var10000: Entity = this.getEntity()
         if (var10000 == null) {
            var10000 = this.getDirectEntity()
         }

         if (var10000 == null) {
            val var17: MutableComponent = Component.translatable("death.attack.${this.getMsgId()}", arrayOf(pLivingEntity.getDisplayName()))
            return var17 as Component
         } else if (var10000 !is LivingEntity) {
            val var15: MutableComponent = Component.translatable(
               "death.attack.${this.getMsgId()}.entity", arrayOf(pLivingEntity.getDisplayName(), var10000.getDisplayName())
            )
            return var15 as Component
         } else {
            val item: ItemStack = (var10000 as LivingEntity).getMainHandItem()
            val var12: Component
            if (!item.isEmpty() && item.has(DataComponents.CUSTOM_NAME)) {
               val var7: MutableComponent = Component.translatable(
                  "death.attack.${this.getMsgId()}.item",
                  arrayOf(pLivingEntity.getDisplayName(), (var10000 as LivingEntity).getDisplayName(), item.getDisplayName())
               )
               var12 = var7 as Component
            } else {
               val var5: MutableComponent = Component.translatable(
                  "death.attack.${this.getMsgId()}.entity", arrayOf(pLivingEntity.getDisplayName(), (var10000 as LivingEntity).getDisplayName())
               )
               var12 = var5 as Component
            }

            return var12
         }
      }
   }
}

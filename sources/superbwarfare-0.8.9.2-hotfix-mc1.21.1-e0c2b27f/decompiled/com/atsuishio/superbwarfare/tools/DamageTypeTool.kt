package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModTags
import net.minecraft.core.RegistryAccess
import net.minecraft.core.Holder.Reference
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType

public object DamageTypeTool {
   @JvmStatic
   public fun isGunDamage(source: DamageSource): Boolean {
      return source.is(ModTags.DamageTypes.GUN_DAMAGE)
   }

   @JvmStatic
   public fun isGunDamage(damageType: ResourceKey<DamageType>, registryAccess: RegistryAccess): Boolean {
      val holder: Reference = registryAccess.registryOrThrow(Registries.DAMAGE_TYPE).getHolder(damageType).orElse(null) as Reference
      return holder != null && holder.is(ModTags.DamageTypes.GUN_DAMAGE)
   }

   @JvmStatic
   public fun isHeadshotDamage(source: DamageSource): Boolean {
      return source.is(ModDamageTypes.GUN_FIRE_HEADSHOT)
         || source.is(ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE)
         || source.is(ModDamageTypes.PROJECTILE_HIT_HEADSHOT)
         || source.is(ModDamageTypes.LASER_HEADSHOT)
      }

   @JvmStatic
   public fun isGunFireDamage(source: DamageSource): Boolean {
      return source.is(ModDamageTypes.GUN_FIRE)
         || source.is(ModDamageTypes.GUN_FIRE_ABSOLUTE)
         || source.is(ModDamageTypes.SHOCK)
         || source.is(ModDamageTypes.BURN)
         || source.is(ModDamageTypes.LASER)
      }

   @JvmStatic
   public fun isModDamage(source: DamageSource): Boolean {
      val var10000: Any = source.typeHolder().unwrapKey().map({ p0: Any ->
         `$tmp0`(p0) as java.lang.Boolean
      }).orElseGet({ 
         false
      })
      return var10000 as java.lang.Boolean
   }

   @JvmStatic
   public fun isCompatGunDamage(damageType: ResourceKey<DamageType>, registryAccess: RegistryAccess): Boolean {
      return isGunDamage(damageType, registryAccess)
         || damageType == ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("tacz", "bullet"))
         || damageType == ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("tacz", "bullet_void"))
         || damageType == ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("tacz", "bullet_ignore_armor"))
         || damageType == ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("tacz", "bullet_void_ignore_armor"))
      }
}

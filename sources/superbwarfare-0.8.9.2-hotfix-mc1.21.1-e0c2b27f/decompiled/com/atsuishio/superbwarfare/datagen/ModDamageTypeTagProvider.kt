package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModTags
import java.util.concurrent.CompletableFuture
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.DamageTypeTagsProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.DamageTypeTags
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.damagesource.DamageTypes
import net.neoforged.neoforge.common.data.ExistingFileHelper

public class ModDamageTypeTagProvider(pOutput: PackOutput, pLookupProvider: CompletableFuture<Provider>, existingFileHelper: ExistingFileHelper) : DamageTypeTagsProvider(
      pOutput, pLookupProvider, "superbwarfare", existingFileHelper
   ) {
   protected open fun addTags(pProvider: Provider) {
      this.tag(ModTags.DamageTypes.PROJECTILE)
         .add(
            arrayOf(
               ModDamageTypes.GUN_FIRE,
               ModDamageTypes.GUN_FIRE_HEADSHOT,
               DamageTypes.ARROW,
               DamageTypes.TRIDENT,
               DamageTypes.THROWN,
               ModDamageTypes.SUPER_STAR_HIT,
               ModDamageTypes.SUPER_STAR_SLASH
            )
         )
         .addOptional(ResourceLocation.fromNamespaceAndPath("tacz", "bullet"))
         .addOptional(ResourceLocation.fromNamespaceAndPath("tacz", "bullet_void"))
         .addOptional(ResourceLocation.fromNamespaceAndPath("virtuarealcraft", "rain_crystal"))
         .addOptional(ResourceLocation.fromNamespaceAndPath("virtuarealcraft", "rain_shower_butterfly"))
         .addOptional(ResourceLocation.fromNamespaceAndPath("virtuarealcraft", "sparkle_butterfly"))
         .addOptional(ResourceLocation.fromNamespaceAndPath("dreamaticvoyage", "blood_crystal"))
         .addOptional(ResourceLocation.fromNamespaceAndPath("dreamaticvoyage", "leviy_beam"))
         this.tag(ModTags.DamageTypes.PROJECTILE_ABSOLUTE)
         .add(arrayOf(ModDamageTypes.GUN_FIRE_ABSOLUTE, ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE))
         .addOptional(ResourceLocation.fromNamespaceAndPath("tacz", "bullet_ignore_armor"))
         .addOptional(ResourceLocation.fromNamespaceAndPath("tacz", "bullet_void_ignore_armor"))
         .addOptional(ResourceLocation.fromNamespaceAndPath("dreamaticvoyage", "leviy_beam_absolute"))
         this.tag(ModTags.DamageTypes.VEHICLE_IGNORE).addOptional(ResourceLocation.fromNamespaceAndPath("sona", "injury"))
      this.tag(ModTags.DamageTypes.VEHICLE_NOT_ABSORB)
         .add(
            arrayOf(
               DamageTypes.EXPLOSION,
               DamageTypes.PLAYER_EXPLOSION,
               ModDamageTypes.CUSTOM_EXPLOSION,
               ModDamageTypes.MINE,
               ModDamageTypes.PROJECTILE_EXPLOSION,
               ModDamageTypes.AMMO_CONSUMPTION
            )
         )
         this.tag(ModTags.DamageTypes.VEHICLE_IMMUNE)
         .add(arrayOf(DamageTypes.CACTUS, DamageTypes.SWEET_BERRY_BUSH, DamageTypes.IN_WALL))
         .addOptional(ResourceLocation.fromNamespaceAndPath("iceandfire", "gorgon"))
         this.tag(ModTags.DamageTypes.GUN_DAMAGE)
         .add(
            arrayOf(
               ModDamageTypes.GUN_FIRE,
               ModDamageTypes.GUN_FIRE_HEADSHOT,
               ModDamageTypes.GUN_FIRE_ABSOLUTE,
               ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE,
               ModDamageTypes.LASER,
               ModDamageTypes.LASER_HEADSHOT,
               ModDamageTypes.SHOCK,
               ModDamageTypes.BURN,
               ModDamageTypes.REPAIR_TOOL,
               ModDamageTypes.PROJECTILE_HIT,
               ModDamageTypes.PROJECTILE_EXPLOSION,
               ModDamageTypes.SUPER_STAR_HIT,
               ModDamageTypes.SUPER_STAR_SLASH,
               ModDamageTypes.PHOSPHORUS_FIRE,
               ModDamageTypes.CUSTOM_EXPLOSION,
               ModDamageTypes.PROJECTILE_EXPLOSION
            )
         )
         this.tag(ModTags.DamageTypes.SBW_GUN_FIRE_DAMAGE)
         .add(arrayOf(ModDamageTypes.GUN_FIRE, ModDamageTypes.GUN_FIRE_HEADSHOT, ModDamageTypes.GUN_FIRE_ABSOLUTE, ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE))
         this.tag(DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS)
         .add(
            arrayOf(
               ModDamageTypes.PROJECTILE_EXPLOSION,
               ModDamageTypes.CUSTOM_EXPLOSION,
               ModDamageTypes.PROJECTILE_HIT,
               ModDamageTypes.GRAPESHOT_HIT,
               ModDamageTypes.LASER,
               ModDamageTypes.LASER_HEADSHOT,
               ModDamageTypes.LASER_STATIC,
               ModDamageTypes.REPAIR_TOOL,
               ModDamageTypes.SUPER_STAR_HIT,
               ModDamageTypes.SUPER_STAR_SLASH,
               ModDamageTypes.PHOSPHORUS_FIRE
            )
         )
         this.tag(DamageTypeTags.BYPASSES_ARMOR)
         .add(
            arrayOf(
               ModDamageTypes.GUN_FIRE_ABSOLUTE,
               ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE,
               ModDamageTypes.SHOCK,
               ModDamageTypes.PROJECTILE_HIT,
               ModDamageTypes.GRAPESHOT_HIT,
               ModDamageTypes.LASER,
               ModDamageTypes.LASER_HEADSHOT,
               ModDamageTypes.LASER_STATIC,
               ModDamageTypes.VEHICLE_STRIKE,
               ModDamageTypes.VEHICLE_EXPLOSION,
               ModDamageTypes.AIR_CRASH,
               ModDamageTypes.REPAIR_TOOL,
               ModDamageTypes.SUPER_STAR_HIT,
               ModDamageTypes.SUPER_STAR_SLASH,
               ModDamageTypes.PHOSPHORUS_FIRE,
               ModDamageTypes.AMMO_CONSUMPTION
            )
         )
         this.tag(DamageTypeTags.BYPASSES_EFFECTS).add(arrayOf(ModDamageTypes.SHOCK, ModDamageTypes.PHOSPHORUS_FIRE, ModDamageTypes.AMMO_CONSUMPTION))
      this.tag(DamageTypeTags.BYPASSES_ENCHANTMENTS)
         .add(
            arrayOf(
               ModDamageTypes.GUN_FIRE_ABSOLUTE,
               ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE,
               ModDamageTypes.SHOCK,
               ModDamageTypes.PROJECTILE_HIT,
               ModDamageTypes.GRAPESHOT_HIT,
               ModDamageTypes.LASER,
               ModDamageTypes.LASER_HEADSHOT,
               ModDamageTypes.LASER_STATIC,
               ModDamageTypes.VEHICLE_STRIKE,
               ModDamageTypes.VEHICLE_EXPLOSION,
               ModDamageTypes.AIR_CRASH,
               ModDamageTypes.SUPER_STAR_HIT,
               ModDamageTypes.SUPER_STAR_SLASH,
               ModDamageTypes.PHOSPHORUS_FIRE,
               ModDamageTypes.AMMO_CONSUMPTION
            )
         )
         this.tag(DamageTypeTags.IS_EXPLOSION)
         .add(arrayOf(ModDamageTypes.PROJECTILE_EXPLOSION, ModDamageTypes.CUSTOM_EXPLOSION, ModDamageTypes.LUNGE_MINE, ModDamageTypes.AMMO_CONSUMPTION))
         this.tag(DamageTypeTags.NO_KNOCKBACK)
         .add(
            arrayOf(
               ModDamageTypes.AMMO_CONSUMPTION,
               ModDamageTypes.GUN_FIRE,
               ModDamageTypes.GUN_FIRE_HEADSHOT,
               ModDamageTypes.GUN_FIRE_ABSOLUTE,
               ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE,
               ModDamageTypes.LASER,
               ModDamageTypes.LASER_STATIC,
               ModDamageTypes.LASER_HEADSHOT,
               ModDamageTypes.BURN,
               ModDamageTypes.SHOCK,
               ModDamageTypes.PROJECTILE_HIT,
               ModDamageTypes.REPAIR_TOOL,
               ModDamageTypes.SUPER_STAR_HIT,
               ModDamageTypes.SUPER_STAR_SLASH,
               ModDamageTypes.AIR_CRASH,
               ModDamageTypes.PHOSPHORUS_FIRE
            )
         )
         this.tag(DamageTypeTags.IS_FIRE).add(ModDamageTypes.BURN)
      this.tag(ModTags.DamageTypes.BYPASSES_VEHICLE).add(ModDamageTypes.REPAIR_TOOL)
      this.tag(ModTags.DamageTypes.NO_HURT_EFFECT).add(ModDamageTypes.AMMO_CONSUMPTION)
      this.tag(Companion.otherModTag("cataclysm", "bypasses_hurt_time"))
         .add(
            arrayOf(
               ModDamageTypes.GUN_FIRE_ABSOLUTE,
               ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE,
               ModDamageTypes.AIR_CRASH,
               ModDamageTypes.BURN,
               ModDamageTypes.REPAIR_TOOL,
               ModDamageTypes.PROJECTILE_HIT,
               ModDamageTypes.GRAPESHOT_HIT,
               ModDamageTypes.CUSTOM_EXPLOSION,
               ModDamageTypes.DRONE_HIT,
               ModDamageTypes.LASER,
               ModDamageTypes.LASER_HEADSHOT,
               ModDamageTypes.LASER_STATIC,
               ModDamageTypes.LUNGE_MINE,
               ModDamageTypes.MINE,
               ModDamageTypes.PROJECTILE_EXPLOSION,
               ModDamageTypes.SHOCK,
               ModDamageTypes.VEHICLE_EXPLOSION,
               ModDamageTypes.VEHICLE_STRIKE,
               ModDamageTypes.SUPER_STAR_HIT,
               ModDamageTypes.SUPER_STAR_SLASH,
               ModDamageTypes.PHOSPHORUS_FIRE
            )
         )
      }

   public companion object {
      public fun otherModTag(modId: String, name: String): TagKey<DamageType> {
         val var10000: TagKey = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(modId, name))
         return var10000
      }
   }
}

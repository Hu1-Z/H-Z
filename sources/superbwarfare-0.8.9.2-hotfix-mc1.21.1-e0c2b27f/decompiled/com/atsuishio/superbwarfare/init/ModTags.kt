package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.perk.Perk
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.BlockTags
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import org.jetbrains.annotations.NotNull

public object ModTags {
   @JvmStatic
   public fun commonItemTag(name: String): TagKey<Item> {
      val var10000: TagKey = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", name))
      return var10000
   }

   @JvmStatic
   public fun commonBlockTag(name: String): TagKey<Block> {
      val var10000: TagKey = BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", name))
      return var10000
   }

   @JvmStatic
   public fun modItemTag(name: String): TagKey<Item> {
      val var10000: TagKey = ItemTags.create(Mod.Companion.loc(name))
      return var10000
   }

   @JvmStatic
   public fun modBlockTag(name: String): TagKey<Block> {
      val var10000: TagKey = BlockTags.create(Mod.Companion.loc(name))
      return var10000
   }

   @JvmStatic
   public fun modDamageTag(name: String): TagKey<DamageType> {
      val var10000: TagKey = TagKey.create(Registries.DAMAGE_TYPE, Mod.Companion.loc(name))
      return var10000
   }

   @JvmStatic
   public fun modEntityTag(name: String): TagKey<EntityType<*>> {
      val var10000: TagKey = TagKey.create(Registries.ENTITY_TYPE, Mod.Companion.loc(name))
      return var10000
   }

   public object Blocks {
      @JvmField
      @NotNull
      public final val SOFT_COLLISION: TagKey<Block> = ModTags.modBlockTag("soft_collision")

      @JvmField
      @NotNull
      public final val NORMAL_COLLISION: TagKey<Block> = ModTags.modBlockTag("normal_collision")

      @JvmField
      @NotNull
      public final val HARD_COLLISION: TagKey<Block> = ModTags.modBlockTag("hard_collision")

      @JvmField
      @NotNull
      public final val BULLET_IGNORE: TagKey<Block> = ModTags.modBlockTag("bullet_ignore")

      @JvmField
      @NotNull
      public final val BULLET_CAN_DESTROY: TagKey<Block> = ModTags.modBlockTag("bullet_can_destroy")

      @JvmField
      @NotNull
      public final val CANNON_SHOT_CAN_DESTROY: TagKey<Block> = ModTags.modBlockTag("cannon_shot_can_destroy")

      @JvmField
      @NotNull
      public final val AUTO_LANDING: TagKey<Block> = ModTags.modBlockTag("auto_landing")

      @JvmField
      @NotNull
      public final val VEHICLE_PASS_THROUGH: TagKey<Block> = ModTags.modBlockTag("vehicle_pass_through")

      @JvmField
      @NotNull
      public final val MINEABLE_WITH_MILITARY_SHOVEL: TagKey<Block> = ModTags.modBlockTag("mineable/military_shovel")
   }

   public object DamageTypes {
      @JvmField
      @NotNull
      public final val PROJECTILE: TagKey<DamageType> = ModTags.modDamageTag("projectile")

      @JvmField
      @NotNull
      public final val PROJECTILE_ABSOLUTE: TagKey<DamageType> = ModTags.modDamageTag("projectile_absolute")

      @JvmField
      @NotNull
      public final val VEHICLE_IGNORE: TagKey<DamageType> = ModTags.modDamageTag("vehicle_ignore")

      @JvmField
      @NotNull
      public final val VEHICLE_NOT_ABSORB: TagKey<DamageType> = ModTags.modDamageTag("vehicle_not_absorb")

      @JvmField
      @NotNull
      public final val VEHICLE_IMMUNE: TagKey<DamageType> = ModTags.modDamageTag("vehicle_immune")

      @JvmField
      @NotNull
      public final val GUN_DAMAGE: TagKey<DamageType> = ModTags.modDamageTag("gun_damage")

      @JvmField
      @NotNull
      public final val SBW_GUN_FIRE_DAMAGE: TagKey<DamageType> = ModTags.modDamageTag("sbw_gun_fire_damage")

      @JvmField
      @NotNull
      public final val BYPASSES_VEHICLE: TagKey<DamageType> = ModTags.modDamageTag("bypasses_vehicle")

      @JvmField
      @NotNull
      public final val NO_HURT_EFFECT: TagKey<DamageType> = ModTags.modDamageTag("no_hurt_effect")
   }

   public object EntityTypes {
      @JvmField
      @NotNull
      public final val AERIAL_BOMB: TagKey<EntityType<*>> = ModTags.modEntityTag("aerial_bomb")

      @JvmField
      @NotNull
      public final val DESTROYABLE_PROJECTILE: TagKey<EntityType<*>> = ModTags.modEntityTag("destroyable_projectile")

      @JvmField
      @NotNull
      public final val DECOY: TagKey<EntityType<*>> = ModTags.modEntityTag("decoy")

      @JvmField
      @NotNull
      public final val NO_EXPERIENCE: TagKey<EntityType<*>> = ModTags.modEntityTag("no_experience")

      @JvmField
      @NotNull
      public final val CAN_REPAIR: TagKey<EntityType<*>> = ModTags.modEntityTag("can_repair")

      @JvmField
      @NotNull
      public final val MINE: TagKey<EntityType<*>> = ModTags.modEntityTag("mine")

      @JvmField
      @NotNull
      public final val AT_ROCKET: TagKey<EntityType<*>> = ModTags.modEntityTag("at_rocket")

      @JvmField
      @NotNull
      public final val AA_MISSILE: TagKey<EntityType<*>> = ModTags.modEntityTag("aa_missile")

      @JvmField
      @NotNull
      public final val SEEK_BLACKLIST: TagKey<EntityType<*>> = ModTags.modEntityTag("seek_blacklist")

      @JvmField
      @NotNull
      public final val BIOGAS_GENERATOR_WHITELIST: TagKey<EntityType<*>> = ModTags.modEntityTag("biogas_generator_whitelist")
   }

   public object Items {
      @JvmField
      @NotNull
      public final val GUN: TagKey<Item> = ModTags.modItemTag("gun")

      @JvmField
      @NotNull
      public final val SMG: TagKey<Item> = ModTags.modItemTag("smg")

      @JvmField
      @NotNull
      public final val RIFLE: TagKey<Item> = ModTags.modItemTag("rifle")

      @JvmField
      @NotNull
      public final val SNIPER_RIFLE: TagKey<Item> = ModTags.modItemTag("sniper_rifle")

      @JvmField
      @NotNull
      public final val SHOTGUN: TagKey<Item> = ModTags.modItemTag("shotgun")

      @JvmField
      @NotNull
      public final val MACHINE_GUN: TagKey<Item> = ModTags.modItemTag("machine_gun")

      @JvmField
      @NotNull
      public final val LAUNCHER: TagKey<Item> = ModTags.modItemTag("launcher")

      @JvmField
      @NotNull
      public final val MILITARY_ARMOR: TagKey<Item> = ModTags.modItemTag("military_armor")

      @JvmField
      @NotNull
      public final val MILITARY_ARMOR_HEAVY: TagKey<Item> = ModTags.modItemTag("military_armor_heavy")

      @JvmField
      @NotNull
      public final val INGOTS_CEMENTED_CARBIDE: TagKey<Item> = ModTags.modItemTag("ingots/cemented_carbide")

      @JvmField
      @NotNull
      public final val STORAGE_BLOCK_CEMENTED_CARBIDE: TagKey<Item> = ModTags.modItemTag("storage_blocks/cemented_carbide")

      @JvmField
      @NotNull
      public final val BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint")

      @JvmField
      @NotNull
      public final val COMMON_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/common")

      @JvmField
      @NotNull
      public final val RARE_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/rare")

      @JvmField
      @NotNull
      public final val EPIC_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/epic")

      @JvmField
      @NotNull
      public final val LEGENDARY_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/legendary")

      @JvmField
      @NotNull
      public final val SUPERB_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/superb")

      @JvmField
      @NotNull
      public final val VIRTUAL_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/virtual")

      @JvmField
      @NotNull
      public final val CANNON_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/cannon")

      @JvmField
      @NotNull
      public final val ENLARGED_COMMON_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/enlarged/common")

      @JvmField
      @NotNull
      public final val ENLARGED_RARE_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/enlarged/rare")

      @JvmField
      @NotNull
      public final val ENLARGED_EPIC_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/enlarged/epic")

      @JvmField
      @NotNull
      public final val ENLARGED_LEGENDARY_BLUEPRINT: TagKey<Item> = ModTags.modItemTag("blueprint/enlarged/legendary")

      @JvmField
      @NotNull
      public final val AMMO_PERK: TagKey<Item> = ModTags.modItemTag("perk/ammo")

      @JvmField
      @NotNull
      public final val FUNCTIONAL_PERK: TagKey<Item> = ModTags.modItemTag("perk/functional")

      @JvmField
      @NotNull
      public final val DAMAGE_PERK: TagKey<Item> = ModTags.modItemTag("perk/damage")

      @JvmField
      @NotNull
      public final val RESEARCHABLE_AMMO_PERK: TagKey<Item> = ModTags.modItemTag("perk/researchable/ammo")

      @JvmField
      @NotNull
      public final val RESEARCHABLE_FUNCTIONAL_PERK: TagKey<Item> = ModTags.modItemTag("perk/researchable/functional")

      @JvmField
      @NotNull
      public final val RESEARCHABLE_DAMAGE_PERK: TagKey<Item> = ModTags.modItemTag("perk/researchable/damage")

      @JvmField
      @NotNull
      public final val HAMMER: TagKey<Item> = ModTags.modItemTag("hammer")

      @JvmField
      @NotNull
      public final val WRENCHES: TagKey<Item> = ModTags.commonItemTag("wrenches")

      @JvmField
      @NotNull
      public final val TOOLS_WRENCH: TagKey<Item> = ModTags.commonItemTag("tools/wrench")

      @JvmField
      @NotNull
      public final val TOOLS_CROWBAR: TagKey<Item> = ModTags.commonItemTag("tools/crowbar")

      @JvmField
      @NotNull
      public final val TOOLS_HAMMER: TagKey<Item> = ModTags.commonItemTag("tools/hammer")

      @JvmField
      @NotNull
      public final val RESEARCH_FUEL: TagKey<Item> = ModTags.modItemTag("research_fuel")

      @JvmField
      @NotNull
      public final val ANIMATED_PISTOL: TagKey<Item> = ModTags.modItemTag("animated/pistol")

      @JvmField
      @NotNull
      public final val ANIMATED_SNIPER: TagKey<Item> = ModTags.modItemTag("animated/sniper")

      @JvmField
      @NotNull
      public final val ANIMATED_RIFLE: TagKey<Item> = ModTags.modItemTag("animated/rifle")

      @JvmField
      @NotNull
      public final val ANIMATED_SHOTGUN: TagKey<Item> = ModTags.modItemTag("animated/shotgun")

      @JvmField
      @NotNull
      public final val ANIMATED_SMG: TagKey<Item> = ModTags.modItemTag("animated/smg")

      @JvmField
      @NotNull
      public final val ANIMATED_RPG: TagKey<Item> = ModTags.modItemTag("animated/rpg")

      @JvmField
      @NotNull
      public final val ANIMATED_MG: TagKey<Item> = ModTags.modItemTag("animated/mg")

      @JvmField
      @NotNull
      public final val ANIMATED_MINIGUN: TagKey<Item> = ModTags.modItemTag("animated/minigun")
   }

   public object Perks {
      @JvmField
      @NotNull
      public final val TEST: TagKey<Perk>

      @JvmStatic
      fun {
         val var10000: TagKey = TagKey.create(ModPerks.PERK_KEY, Mod.Companion.loc("test"))
         TEST = var10000
      }
   }
}

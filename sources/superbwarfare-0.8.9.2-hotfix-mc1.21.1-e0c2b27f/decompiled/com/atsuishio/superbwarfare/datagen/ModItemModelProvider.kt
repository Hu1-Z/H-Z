package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.datagen.builder.CustomSeparateModelBuilder
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModItems.Materials
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.renderer.block.model.BlockModel.GuiLight
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder
import net.neoforged.neoforge.client.model.generators.ItemModelProvider
import net.neoforged.neoforge.client.model.generators.ModelBuilder
import net.neoforged.neoforge.client.model.generators.ModelFile
import net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.registries.DeferredHolder

@SourceDebugExtension(["SMAP\nModItemModelProvider.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModItemModelProvider.kt\ncom/atsuishio/superbwarfare/datagen/ModItemModelProvider\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,388:1\n1869#2,2:389\n1869#2,2:391\n1869#2,2:393\n*S KotlinDebug\n*F\n+ 1 ModItemModelProvider.kt\ncom/atsuishio/superbwarfare/datagen/ModItemModelProvider\n*L\n231#1:389,2\n234#1:391,2\n237#1:393,2\n*E\n"])
public class ModItemModelProvider(output: PackOutput, existingFileHelper: ExistingFileHelper) : ItemModelProvider(output, "superbwarfare", existingFileHelper) {
   protected open fun registerModels() {
      gunItem$default(this, ModItems.AA_12, null, 2, null)
      gunItem$default(this, ModItems.AK_12, null, 2, null)
      gunItem$default(this, ModItems.AK_47, null, 2, null)
      gunItem$default(this, ModItems.BOCEK, null, 2, null)
      gunItem$default(this, ModItems.DEVOTION, null, 2, null)
      gunItem$default(this, ModItems.GLOCK_17, null, 2, null)
      this.gunItem(ModItems.GLOCK_18, "glock_17")
      gunItem$default(this, ModItems.HK_416, null, 2, null)
      gunItem$default(this, ModItems.HOMEMADE_SHOTGUN, null, 2, null)
      gunItem$default(this, ModItems.HUNTING_RIFLE, null, 2, null)
      gunItem$default(this, ModItems.INSIDIOUS, null, 2, null)
      gunItem$default(this, ModItems.JAVELIN, null, 2, null)
      gunItem$default(this, ModItems.K_98, null, 2, null)
      gunItem$default(this, ModItems.M_4, null, 2, null)
      gunItem$default(this, ModItems.M_60, null, 2, null)
      gunItem$default(this, ModItems.M_79, null, 2, null)
      gunItem$default(this, ModItems.M_1911, null, 2, null)
      gunItem$default(this, ModItems.M_870, null, 2, null)
      gunItem$default(this, ModItems.M_98B, null, 2, null)
      gunItem$default(this, ModItems.MARLIN, null, 2, null)
      gunItem$default(this, ModItems.MINIGUN, null, 2, null)
      gunItem$default(this, ModItems.MK_14, null, 2, null)
      gunItem$default(this, ModItems.MOSIN_NAGANT, null, 2, null)
      gunItem$default(this, ModItems.MP_443, null, 2, null)
      gunItem$default(this, ModItems.NTW_20, null, 2, null)
      gunItem$default(this, ModItems.QBZ_95, null, 2, null)
      gunItem$default(this, ModItems.RPG, null, 2, null)
      gunItem$default(this, ModItems.RPK, null, 2, null)
      gunItem$default(this, ModItems.SECONDARY_CATACLYSM, null, 2, null)
      gunItem$default(this, ModItems.SENTINEL, null, 2, null)
      gunItem$default(this, ModItems.SKS, null, 2, null)
      gunItem$default(this, ModItems.SVD, null, 2, null)
      gunItem$default(this, ModItems.TASER, null, 2, null)
      gunItem$default(this, ModItems.TRACHELIUM, null, 2, null)
      gunItem$default(this, ModItems.VECTOR, null, 2, null)
      gunItem$default(this, ModItems.MP_5, null, 2, null)
      gunItem$default(this, ModItems.M_2_HB, null, 2, null)
      gunItem$default(this, ModItems.QBZ_191, null, 2, null)
      gunItem$default(this, ModItems.AWM, null, 2, null)
      gunItem$default(this, ModItems.IGLA_9K38, null, 2, null)
      gunItem$default(this, ModItems.REPAIR_TOOL, null, 2, null)
      gunItem$default(this, ModItems.QL_1031, null, 2, null)
      gunItem$default(this, ModItems.SUPER_STAR_SHOOTER, null, 2, null)
      simpleItem$default(this, ModItems.VEHICLE_GUN, null, 2, null)
      (this.withExistingParent(ModItems.EMPTY_GUN.getId().getPath(), ResourceLocation.withDefaultNamespace("item/generated")) as ItemModelBuilder)
         .texture("layer0", Mod.Companion.loc("item/vehicle_gun"))
         simpleItem$default(this, ModItems.MORTAR_SHELL, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_SHELL_AP, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_SHELL_HE, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_SHELL_CM, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_SHELL_WP, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_SHELL_GS, null, 2, null)
      simpleItem$default(this, ModItems.JAVELIN_MISSILE, null, 2, null)
      simpleItem$default(this, ModItems.ANCIENT_CPU, null, 2, null)
      simpleItem$default(this, ModItems.PROPELLER, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_PROPELLER, null, 2, null)
      simpleItem$default(this, ModItems.MOTOR, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_MOTOR, null, 2, null)
      simpleItem$default(this, ModItems.WHEEL, null, 2, null)
      simpleItem$default(this, ModItems.TRACK, null, 2, null)
      simpleItem$default(this, ModItems.DRONE, null, 2, null)
      simpleItem$default(this, ModItems.LIGHT_ARMAMENT_MODULE, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_ARMAMENT_MODULE, null, 2, null)
      simpleItem$default(this, ModItems.HEAVY_ARMAMENT_MODULE, null, 2, null)
      simpleItem$default(this, ModItems.TARGET_DEPLOYER, null, 2, null)
      simpleItem$default(this, ModItems.DPS_GENERATOR_DEPLOYER, null, 2, null)
      simpleItem$default(this, ModItems.MORTAR_DEPLOYER, null, 2, null)
      simpleItem$default(this, ModItems.MORTAR_BARREL, null, 2, null)
      simpleItem$default(this, ModItems.MORTAR_BASE_PLATE, null, 2, null)
      simpleItem$default(this, ModItems.MORTAR_BIPOD, null, 2, null)
      simpleItem$default(this, ModItems.SEEKER, null, 2, null)
      simpleItem$default(this, ModItems.MISSILE_ENGINE, null, 2, null)
      simpleItem$default(this, ModItems.FUSEE, null, 2, null)
      simpleItem$default(this, ModItems.PRIMER, null, 2, null)
      simpleItem$default(this, ModItems.BLU_43_MINE, null, 2, null)
      simpleItem$default(this, ModItems.AP_HEAD, null, 2, null)
      simpleItem$default(this, ModItems.HE_HEAD, null, 2, null)
      simpleItem$default(this, ModItems.CM_HEAD, null, 2, null)
      simpleItem$default(this, ModItems.GS_HEAD, null, 2, null)
      simpleItem$default(this, ModItems.CANNON_CORE, null, 2, null)
      simpleItem$default(this, ModItems.COPPER_PLATE, null, 2, null)
      simpleItem$default(this, ModItems.STEEL_PLATE, null, 2, null)
      simpleItem$default(this, ModItems.SLIME_COVERED_LEATHER, null, 2, null)
      simpleItem$default(this, ModItems.ENGINEERING_PLASTIC, null, 2, null)
      simpleItem$default(this, ModItems.STEEL_INGOT, null, 2, null)
      simpleItem$default(this, ModItems.LEAD_INGOT, null, 2, null)
      simpleItem$default(this, ModItems.TUNGSTEN_INGOT, null, 2, null)
      simpleItem$default(this, ModItems.CEMENTED_CARBIDE_INGOT, null, 2, null)
      simpleItem$default(this, ModItems.HIGH_ENERGY_EXPLOSIVES, null, 2, null)
      simpleItem$default(this, ModItems.GRAIN, null, 2, null)
      simpleItem$default(this, ModItems.IRON_POWDER, null, 2, null)
      simpleItem$default(this, ModItems.TUNGSTEN_POWDER, null, 2, null)
      simpleItem$default(this, ModItems.COAL_POWDER, null, 2, null)
      simpleItem$default(this, ModItems.COAL_IRON_POWDER, null, 2, null)
      simpleItem$default(this, ModItems.RAW_CEMENTED_CARBIDE_POWDER, null, 2, null)
      simpleItem$default(this, ModItems.GALENA, null, 2, null)
      simpleItem$default(this, ModItems.SCHEELITE, null, 2, null)
      simpleItem$default(this, ModItems.DOG_TAG, null, 2, null)
      simpleItem$default(this, ModItems.IFF, null, 2, null)
      simpleItem$default(this, ModItems.TRANSCRIPT, null, 2, null)
      simpleItem$default(this, ModItems.RAW_SILVER, null, 2, null)
      simpleItem$default(this, ModItems.SILVER_INGOT, null, 2, null)
      this.handheldItem(ModItems.BEAST)
      this.handheldItem(ModItems.CROWBAR)
      this.handheldItem(ModItems.DEFUSER)
      simpleItem$default(this, ModItems.FIRING_PARAMETERS, null, 2, null)
      simpleItem$default(this, ModItems.HANDGUN_AMMO, null, 2, null)
      simpleItem$default(this, ModItems.RIFLE_AMMO, null, 2, null)
      simpleItem$default(this, ModItems.SNIPER_AMMO, null, 2, null)
      simpleItem$default(this, ModItems.SHOTGUN_AMMO, null, 2, null)
      simpleItem$default(this, ModItems.HEAVY_AMMO, null, 2, null)
      simpleItem$default(this, ModItems.FLYING_FLARE_AMMO, null, 2, null)
      simpleItem$default(this, ModItems.VEHICLE_SMOKE_AMMO, null, 2, null)
      simpleItem$default(this, ModItems.SMALL_ROCKET, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_ROCKET_AP, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_ROCKET_HE, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_ROCKET_CM, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_ANTI_GROUND_MISSILE, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_ANTI_GROUND_MISSILE, null, 2, null)
      simpleItem$default(this, ModItems.EXTRA_LARGE_ANTI_GROUND_MISSILE, null, 2, null)
      simpleItem$default(this, ModItems.SMALL_SHELL_AP, null, 2, null)
      simpleItem$default(this, ModItems.SMALL_SHELL_HE, null, 2, null)
      simpleItem$default(this, ModItems.SMALL_SHELL_GS, null, 2, null)
      simpleItem$default(this, ModItems.SMALL_SHELL_AA, null, 2, null)
      simpleItem$default(this, ModItems.SWARM_DRONE, null, 2, null)
      simpleItem$default(this, ModItems.SMALL_AERIAL_BOMB, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_AERIAL_BOMB, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_AERIAL_BOMB, null, 2, null)
      simpleItem$default(this, ModItems.SMALL_BATTERY_PACK, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_BATTERY_PACK, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_BATTERY_PACK, null, 2, null)
      simpleItem$default(this, ModItems.MEDICAL_KIT, null, 2, null)
      simpleItem$default(this, ModItems.PARACHUTE, null, 2, null)
      simpleItem$default(this, ModItems.THERMAL_IMAGING_GOGGLES, null, 2, null)
      simpleItem$default(this, ModItems.VEHICLE_DAMAGE_ANALYZER, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_ANTI_AIR_MISSILE, null, 2, null)
      simpleItem$default(this, ModItems.LARGE_ANTI_AIR_MISSILE, null, 2, null)
      simpleItem$default(this, ModItems.LASER_UNIT, null, 2, null)
      simpleItem$default(this, ModItems.VEHICLE_RESET_KIT, null, 2, null)
      this.handheldItem(ModItems.RPG_ROCKET_STANDARD)
      this.handheldItem(ModItems.RPG_ROCKET_TBG)
      simpleItem$default(this, ModItems.MORTAR_SHELL_WP, null, 2, null)
      simpleItem$default(this, ModItems.MORTAR_SHELL_SMOKE, null, 2, null)
      simpleItem$default(this, ModItems.WP_HEAD, null, 2, null)
      simpleItem$default(this, ModItems.TUNGSTEN_ROD, null, 2, null)
      simpleItem$default(this, ModItems.GRENADE_40MM, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_SHELL_AP, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_SHELL_HE, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_SHELL_GS, null, 2, null)
      simpleItem$default(this, ModItems.MEDIUM_SHELL_AA, null, 2, null)
      simpleItem$default(this, ModItems.TACTICAL_TERMINAL, null, 2, null)
      simpleItem$default(this, ModItems.CRUST, null, 2, null)
      this.simpleMaterials(ModItems.IRON_MATERIALS)
      this.simpleMaterials(ModItems.STEEL_MATERIALS)
      this.simpleMaterials(ModItems.CEMENTED_CARBIDE_MATERIALS)
      this.simpleMaterials(ModItems.NETHERITE_MATERIALS)
      this.simpleMaterials(ModItems.CRYSTAL_MATERIALS)
      simpleItem$default(this, ModItems.COMMON_MATERIAL_PACK, null, 2, null)
      simpleItem$default(this, ModItems.RARE_MATERIAL_PACK, null, 2, null)
      simpleItem$default(this, ModItems.EPIC_MATERIAL_PACK, null, 2, null)
      simpleItem$default(this, ModItems.LEGENDARY_MATERIAL_PACK, null, 2, null)
      simpleItem$default(this, ModItems.SUPERB_MATERIAL_PACK, null, 2, null)
      simpleItem$default(this, ModItems.VIRTUAL_MATERIAL_PACK, null, 2, null)
      simpleItem$default(this, ModItems.DATA_CHIP_SUBSTRATE, null, 2, null)
      simpleItem$default(this, ModItems.COMMON_BLUEPRINT_DATA_CHIP, null, 2, null)
      simpleItem$default(this, ModItems.RARE_BLUEPRINT_DATA_CHIP, null, 2, null)
      simpleItem$default(this, ModItems.EPIC_BLUEPRINT_DATA_CHIP, null, 2, null)
      simpleItem$default(this, ModItems.LEGENDARY_BLUEPRINT_DATA_CHIP, null, 2, null)
      simpleItem$default(this, ModItems.SUPERB_BLUEPRINT_DATA_CHIP, null, 2, null)
      simpleItem$default(this, ModItems.VIRTUAL_BLUEPRINT_DATA_CHIP, null, 2, null)
      simpleItem$default(this, ModItems.AMMO_PERK_DATA_CHIP, null, 2, null)
      simpleItem$default(this, ModItems.FUNCTIONAL_PERK_DATA_CHIP, null, 2, null)
      simpleItem$default(this, ModItems.DAMAGE_PERK_DATA_CHIP, null, 2, null)
      simpleItem$default(this, ModItems.DIRECTIONAL_RESEARCH_MODULE, null, 2, null)
      simpleItem$default(this, ModItems.ENLARGEMENT_RESEARCH_MODULE, null, 2, null)
      simpleItem$default(this, ModItems.EFFECTIVE_RESEARCH_MODULE, null, 2, null)
      simpleItem$default(this, ModItems.BOOST_RESEARCH_MODULE, null, 2, null)
      this.handheldItem(ModItems.VEHICLE_KEY)
      this.handheldItem(ModItems.CREATIVE_VEHICLE_KEY)
      this.handheldItem(ModItems.TOWLINE)
      this.handheldItem(ModItems.TOW_BAR)
      simpleItem$default(this, ModItems.CATAPULT_SHUTTLE, null, 2, null)
      this.handheldItem(ModItems.CEMENTED_CARBIDE_SWORD)
      this.handheldItem(ModItems.CEMENTED_CARBIDE_PICKAXE)
      this.handheldItem(ModItems.CEMENTED_CARBIDE_AXE)
      this.handheldItem(ModItems.CEMENTED_CARBIDE_SHOVEL)
      this.handheldItem(ModItems.CEMENTED_CARBIDE_HOE)
      simpleItem$default(this, ModItems.SHORTCUT_PACK, null, 2, null)
      simpleItem$default(this, ModItems.EMPTY_PERK, null, 2, null)
      var var10000: java.util.Collection = ModPerks.AMMO_PERKS.getEntries()

      for (`element$iv` in var10000) {
         val var10001: Any = ModItems.PERK_ITEMS.get(`element$iv` as DeferredHolder)
         simpleItem$default(this, var10001 as DeferredHolder, null, 2, null)
      }

      var10000 = ModPerks.FUNC_PERKS.getEntries()

      for (var13 in var10000) {
         val var21: Any = ModItems.PERK_ITEMS.get(var13 as DeferredHolder)
         simpleItem$default(this, var21 as DeferredHolder, null, 2, null)
      }

      var10000 = ModPerks.DAMAGE_PERKS.getEntries()

      for (var14 in var10000) {
         val var22: Any = ModItems.PERK_ITEMS.get(var14 as DeferredHolder)
         simpleItem$default(this, var22 as DeferredHolder, null, 2, null)
      }

      simpleItem$default(this, ModItems.RU_HELMET_6B47, null, 2, null)
      simpleItem$default(this, ModItems.RU_CHEST_6B43, null, 2, null)
      simpleItem$default(this, ModItems.US_HELMET_PASGT, null, 2, null)
      simpleItem$default(this, ModItems.US_CHEST_IOTV, null, 2, null)
      simpleItem$default(this, ModItems.GE_HELMET_M_35, null, 2, null)
      simpleItem$default(this, ModItems.HANDSOME_GOGGLES, null, 2, null)
      this.gunBlueprintItem(ModItems.TRACHELIUM_BLUEPRINT)
      this.gunBlueprintItem(ModItems.GLOCK_17_BLUEPRINT)
      this.gunBlueprintItem(ModItems.GLOCK_18_BLUEPRINT)
      this.gunBlueprintItem(ModItems.MP_443_BLUEPRINT)
      this.gunBlueprintItem(ModItems.HUNTING_RIFLE_BLUEPRINT)
      this.gunBlueprintItem(ModItems.M_79_BLUEPRINT)
      this.gunBlueprintItem(ModItems.RPG_BLUEPRINT)
      this.gunBlueprintItem(ModItems.BOCEK_BLUEPRINT)
      this.gunBlueprintItem(ModItems.M_4_BLUEPRINT)
      this.gunBlueprintItem(ModItems.AA_12_BLUEPRINT)
      this.gunBlueprintItem(ModItems.HK_416_BLUEPRINT)
      this.gunBlueprintItem(ModItems.RPK_BLUEPRINT)
      this.gunBlueprintItem(ModItems.SKS_BLUEPRINT)
      this.gunBlueprintItem(ModItems.NTW_20_BLUEPRINT)
      this.gunBlueprintItem(ModItems.VECTOR_BLUEPRINT)
      this.gunBlueprintItem(ModItems.MINIGUN_BLUEPRINT)
      this.gunBlueprintItem(ModItems.MK_14_BLUEPRINT)
      this.gunBlueprintItem(ModItems.SENTINEL_BLUEPRINT)
      this.gunBlueprintItem(ModItems.M_60_BLUEPRINT)
      this.gunBlueprintItem(ModItems.SVD_BLUEPRINT)
      this.gunBlueprintItem(ModItems.MARLIN_BLUEPRINT)
      this.gunBlueprintItem(ModItems.M_870_BLUEPRINT)
      this.gunBlueprintItem(ModItems.AWM_BLUEPRINT)
      this.gunBlueprintItem(ModItems.M_98B_BLUEPRINT)
      this.gunBlueprintItem(ModItems.AK_12_BLUEPRINT)
      this.gunBlueprintItem(ModItems.AK_47_BLUEPRINT)
      this.gunBlueprintItem(ModItems.DEVOTION_BLUEPRINT)
      this.gunBlueprintItem(ModItems.TASER_BLUEPRINT)
      this.gunBlueprintItem(ModItems.M_1911_BLUEPRINT)
      this.gunBlueprintItem(ModItems.QBZ_95_BLUEPRINT)
      this.gunBlueprintItem(ModItems.K_98_BLUEPRINT)
      this.gunBlueprintItem(ModItems.MOSIN_NAGANT_BLUEPRINT)
      this.gunBlueprintItem(ModItems.JAVELIN_BLUEPRINT)
      this.cannonBlueprintItem(ModItems.MK_42_BLUEPRINT)
      this.cannonBlueprintItem(ModItems.MLE_1934_BLUEPRINT)
      this.cannonBlueprintItem(ModItems.ANNIHILATOR_BLUEPRINT)
      this.cannonBlueprintItem(ModItems.HPJ_11_BLUEPRINT)
      this.cannonBlueprintItem(ModItems.BL_132_BLUEPRINT)
      this.gunBlueprintItem(ModItems.M_2_HB_BLUEPRINT)
      this.gunBlueprintItem(ModItems.SECONDARY_CATACLYSM_BLUEPRINT)
      this.gunBlueprintItem(ModItems.INSIDIOUS_BLUEPRINT)
      this.gunBlueprintItem(ModItems.MP_5_BLUEPRINT)
      this.gunBlueprintItem(ModItems.QBZ_191_BLUEPRINT)
      this.gunBlueprintItem(ModItems.IGLA_BLUEPRINT)
      this.gunBlueprintItem(ModItems.QL_1031_BLUEPRINT)
      this.gunBlueprintItem(ModItems.SUPER_STAR_SHOOTER_BLUEPRINT)
      this.evenSimplerBlockItem(ModBlocks.BARBED_WIRE)
      this.evenSimplerBlockItem(ModBlocks.JUMP_PAD)
      this.evenSimplerBlockItem(ModBlocks.REFORGING_TABLE)
      this.evenSimplerBlockItem(ModBlocks.CHARGING_STATION)
      this.evenSimplerBlockItem(ModBlocks.CREATIVE_CHARGING_STATION)
      this.evenSimplerBlockItem(ModBlocks.VEHICLE_DEPLOYER)
      this.evenSimplerBlockItem(ModBlocks.AIRCRAFT_CATAPULT)
      this.evenSimplerBlockItem(ModBlocks.CATAPULT_CONTROLLER)
      this.evenSimplerBlockItem(ModBlocks.SUPERB_ITEM_INTERFACE)
      this.evenSimplerBlockItem(ModBlocks.CREATIVE_SUPERB_ITEM_INTERFACE)
      this.evenSimplerBlockItem(ModBlocks.BIOGAS_GENERATOR)
      simpleItem$default(this, ModItems.FUMO_25, null, 2, null)
   }

   private fun simpleMaterials(materials: Materials) {
      simpleItem$default(this, materials.action, null, 2, null)
      simpleItem$default(this, materials.barrel, null, 2, null)
      simpleItem$default(this, materials.trigger, null, 2, null)
      simpleItem$default(this, materials.spring, null, 2, null)
   }

   private fun simpleItem(item: DeferredHolder<Item, out Item>, location: String = ""): ItemModelBuilder {
      val var10000: ModelBuilder = (this.withExistingParent(item.getId().getPath(), ResourceLocation.withDefaultNamespace("item/generated")) as ItemModelBuilder)
         .texture("layer0", Mod.Companion.loc("item/$location${item.getId().getPath()}"))
         return var10000 as ItemModelBuilder
   }

   private fun simpleItem(item: DeferredHolder<Item, out Item>, location: String, renderType: String): ItemModelBuilder {
      val var10000: ModelBuilder = ((this.withExistingParent(item.getId().getPath(), ResourceLocation.withDefaultNamespace("item/generated")) as ItemModelBuilder)
            .texture("layer0", Mod.Companion.loc("item/$location${item.getId().getPath()}")) as ItemModelBuilder)
         .renderType(renderType)
         return var10000 as ItemModelBuilder
   }

   public fun <T : Block> evenSimplerBlockItem(block: DeferredHolder<Block, T>) {
      this.withExistingParent(
         "superbwarfare:${BuiltInRegistries.BLOCK.getKey(block.get()).getPath()}",
         this.modLoc("block/${BuiltInRegistries.BLOCK.getKey(block.get()).getPath()}")
      )
   }

   private fun gunBlueprintItem(item: DeferredHolder<Item, out Item>): ItemModelBuilder {
      val var10000: ModelBuilder = (this.withExistingParent(item.getId().getPath(), ResourceLocation.withDefaultNamespace("item/generated")) as ItemModelBuilder)
         .texture("layer0", Mod.Companion.loc("item/gun_blueprint"))
         return var10000 as ItemModelBuilder
   }

   private fun cannonBlueprintItem(item: DeferredHolder<Item, out Item>): ItemModelBuilder {
      val var10000: ModelBuilder = (this.withExistingParent(item.getId().getPath(), ResourceLocation.withDefaultNamespace("item/generated")) as ItemModelBuilder)
         .texture("layer0", Mod.Companion.loc("item/cannon_blueprint"))
         return var10000 as ItemModelBuilder
   }

   private fun handheldItem(item: DeferredHolder<Item, out Item>): ItemModelBuilder {
      val var10000: ModelBuilder = (this.withExistingParent(item.getId().getPath(), ResourceLocation.withDefaultNamespace("item/handheld")) as ItemModelBuilder)
         .texture("layer0", Mod.Companion.loc("item/${item.getId().getPath()}"))
         return var10000 as ItemModelBuilder
   }

   private fun gunIcon(item: DeferredHolder<Item, out Item>, name: String): ItemModelBuilder {
      val var10000: ModelBuilder = (this.withExistingParent("${item.getId().getPath()}_icon", ResourceLocation.withDefaultNamespace("item/generated")) as ItemModelBuilder)
         .texture("layer0", Mod.Companion.loc("item/$name_icon"))
         return var10000 as ItemModelBuilder
   }

   private fun gunBase(item: DeferredHolder<Item, out Item>, name: String): ItemModelBuilder {
      val var10000: ModelBuilder = ((this.getBuilder("${item.getId().getPath()}_base") as ItemModelBuilder)
            .parent(UncheckedModelFile(this.modLoc("displaysettings/$name.item")) as ModelFile) as ItemModelBuilder)
         .texture("layer0", Mod.Companion.loc("item/$name"))
         return var10000 as ItemModelBuilder
   }

   private fun customSeparatedGunModel(item: DeferredHolder<Item, out Item>, name: String): ItemModelBuilder {
      val var10000: java.lang.String = this.modLoc("item/$name_base").toString()
      val var6: java.lang.String = this.modLoc("item/$name_icon").toString()
      val var7: CustomSeparateModelBuilder = (((this.getBuilder(item.getId().getPath()) as ItemModelBuilder).guiLight(GuiLight.FRONT) as ItemModelBuilder)
            .customLoader({ parent: ItemModelBuilder, existingFileHelper: ExistingFileHelper ->
               val var10000: CustomSeparateModelBuilder.Companion = CustomSeparateModelBuilder.Companion
               val var10001: ModelBuilder = parent as ModelBuilder
               var10000.begin(var10001, existingFileHelper)
            }) as CustomSeparateModelBuilder)
         .base(var10000)
         .perspective(ItemDisplayContext.GUI, var6)
         val var10002: ResourceLocation = this.modLoc("item/$name_icon")
      val var5: ModelBuilder = var7.texture("particle", var10002).end()
      return var5 as ItemModelBuilder
   }

   @JvmOverloads
   public fun gunItem(item: DeferredHolder<Item, out Item>, name: String = item.getId().getPath()) {
      this.gunIcon(item, name)
      this.gunBase(item, name)
      this.customSeparatedGunModel(item, name)
   }

   @JvmOverloads
   fun gunItem(item: DeferredHolder<Item, out Item>) {
      gunItem$default(this, item, null, 2, null)
   }
}

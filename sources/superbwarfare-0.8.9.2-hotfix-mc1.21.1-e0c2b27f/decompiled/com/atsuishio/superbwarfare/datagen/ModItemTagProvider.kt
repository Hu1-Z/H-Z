package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.misc.PerkItem
import java.util.concurrent.CompletableFuture
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.data.tags.TagsProvider.TagLookup
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.common.Tags.Items
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.registries.DeferredHolder

@SourceDebugExtension(["SMAP\nModItemTagProvider.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModItemTagProvider.kt\ncom/atsuishio/superbwarfare/datagen/ModItemTagProvider\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,411:1\n1869#2,2:412\n1869#2,2:414\n*S KotlinDebug\n*F\n+ 1 ModItemTagProvider.kt\ncom/atsuishio/superbwarfare/datagen/ModItemTagProvider\n*L\n225#1:412,2\n386#1:414,2\n*E\n"])
public class ModItemTagProvider(packOutput: PackOutput,
   providerCompletableFuture: CompletableFuture<Provider>,
   tagLookupCompletableFuture: CompletableFuture<TagLookup<Block>>,
   existingFileHelper: ExistingFileHelper
) : ItemTagsProvider(packOutput, providerCompletableFuture, tagLookupCompletableFuture, "superbwarfare", existingFileHelper) {
   protected open fun addTags(pProvider: Provider) {
      this.tag(Items.DUSTS)
         .addTags(
            arrayOf(
               ModTags.commonItemTag("dusts/coal_coke"),
               ModTags.commonItemTag("dusts/coal"),
               ModTags.commonItemTag("dusts/iron"),
               ModTags.commonItemTag("dusts/tungsten"),
               ModTags.commonItemTag("dusts/scheelite")
            )
         )
         this.tag(ModTags.commonItemTag("dusts/coal_coke")).add(ModItems.COAL_POWDER.get())
      this.tag(ModTags.commonItemTag("dusts/coal")).add(ModItems.COAL_POWDER.get())
      this.tag(ModTags.commonItemTag("dusts/iron")).add(ModItems.IRON_POWDER.get())
      this.tag(ModTags.commonItemTag("dusts/tungsten")).add(ModItems.TUNGSTEN_POWDER.get())
      this.tag(ModTags.commonItemTag("dusts/scheelite")).add(ModItems.TUNGSTEN_POWDER.get())
      this.tag(Items.INGOTS)
         .addTags(
            arrayOf(
               ModTags.commonItemTag("ingots/lead"),
               ModTags.commonItemTag("ingots/steel"),
               ModTags.commonItemTag("ingots/tungsten"),
               ModTags.commonItemTag("ingots/silver"),
               ModTags.commonItemTag("ingots/scheelite")
            )
         )
         this.tag(ModTags.commonItemTag("ingots/lead")).add(ModItems.LEAD_INGOT.get())
      this.tag(ModTags.commonItemTag("ingots/steel")).add(ModItems.STEEL_INGOT.get())
      this.tag(ModTags.commonItemTag("ingots/tungsten")).add(ModItems.TUNGSTEN_INGOT.get())
      this.tag(ModTags.commonItemTag("ingots/scheelite")).add(ModItems.TUNGSTEN_INGOT.get())
      this.tag(ModTags.commonItemTag("ingots/silver")).add(ModItems.SILVER_INGOT.get())
      this.tag(ModTags.Items.INGOTS_CEMENTED_CARBIDE).add(ModItems.CEMENTED_CARBIDE_INGOT.get())
      this.tag(Items.STORAGE_BLOCKS)
         .addTags(
            arrayOf(
               ModTags.commonItemTag("storage_blocks/lead"),
               ModTags.commonItemTag("storage_blocks/steel"),
               ModTags.commonItemTag("storage_blocks/tungsten"),
               ModTags.commonItemTag("storage_blocks/silver"),
               ModTags.commonItemTag("storage_blocks/raw_lead"),
               ModTags.commonItemTag("storage_blocks/raw_tungsten"),
               ModTags.commonItemTag("storage_blocks/raw_silver"),
               ModTags.commonItemTag("storage_blocks/raw_scheelite")
            )
         )
         this.tag(ModTags.commonItemTag("storage_blocks/lead")).add(ModItems.LEAD_BLOCK.get())
      this.tag(ModTags.commonItemTag("storage_blocks/steel")).add(ModItems.STEEL_BLOCK.get())
      this.tag(ModTags.commonItemTag("storage_blocks/tungsten")).add(ModItems.TUNGSTEN_BLOCK.get())
      this.tag(ModTags.commonItemTag("storage_blocks/scheelite")).add(ModItems.TUNGSTEN_BLOCK.get())
      this.tag(ModTags.commonItemTag("storage_blocks/silver")).add(ModItems.SILVER_BLOCK.get())
      this.tag(ModTags.commonItemTag("storage_blocks/raw_lead")).add(ModItems.RAW_GALENA_BLOCK.get())
      this.tag(ModTags.commonItemTag("storage_blocks/raw_tungsten")).add(ModItems.RAW_SCHEELITE_BLOCK.get())
      this.tag(ModTags.commonItemTag("storage_blocks/raw_scheelite")).add(ModItems.RAW_SCHEELITE_BLOCK.get())
      this.tag(ModTags.commonItemTag("storage_blocks/raw_silver")).add(ModItems.RAW_SILVER_BLOCK.get())
      this.tag(ModTags.Items.STORAGE_BLOCK_CEMENTED_CARBIDE).add(ModItems.CEMENTED_CARBIDE_BLOCK.get())
      this.tag(Items.ORES)
         .addTags(
            arrayOf(
               ModTags.commonItemTag("ores/lead"),
               ModTags.commonItemTag("ores/tungsten"),
               ModTags.commonItemTag("ores/scheelite"),
               ModTags.commonItemTag("ores/silver")
            )
         )
         this.tag(ModTags.commonItemTag("ores/lead")).add(arrayOf(ModItems.GALENA_ORE.get(), ModItems.DEEPSLATE_GALENA_ORE.get()))
      this.tag(ModTags.commonItemTag("ores/tungsten")).add(arrayOf(ModItems.SCHEELITE_ORE.get(), ModItems.DEEPSLATE_SCHEELITE_ORE.get()))
      this.tag(ModTags.commonItemTag("ores/scheelite")).add(arrayOf(ModItems.SCHEELITE_ORE.get(), ModItems.DEEPSLATE_SCHEELITE_ORE.get()))
      this.tag(ModTags.commonItemTag("ores/silver")).add(arrayOf(ModItems.SILVER_ORE.get(), ModItems.DEEPSLATE_SILVER_ORE.get()))
      this.tag(Items.RAW_MATERIALS)
         .addTags(
            arrayOf(
               ModTags.commonItemTag("raw_materials/lead"),
               ModTags.commonItemTag("raw_materials/tungsten"),
               ModTags.commonItemTag("raw_materials/scheelite"),
               ModTags.commonItemTag("raw_materials/silver")
            )
         )
         this.tag(ModTags.commonItemTag("raw_materials/lead")).add(ModItems.GALENA.get())
      this.tag(ModTags.commonItemTag("raw_materials/tungsten")).add(ModItems.SCHEELITE.get())
      this.tag(ModTags.commonItemTag("raw_materials/scheelite")).add(ModItems.SCHEELITE.get())
      this.tag(ModTags.commonItemTag("raw_materials/silver")).add(ModItems.RAW_SILVER.get())
      this.tag(Items.ORE_RATES_SINGULAR)
         .add(
            arrayOf(
               ModItems.GALENA_ORE.get(),
               ModItems.DEEPSLATE_GALENA_ORE.get(),
               ModItems.SCHEELITE_ORE.get(),
               ModItems.DEEPSLATE_SCHEELITE_ORE.get(),
               ModItems.SILVER_ORE.get(),
               ModItems.DEEPSLATE_SILVER_ORE.get()
            )
         )
         this.tag(Items.ORES_IN_GROUND_STONE).add(arrayOf(ModItems.GALENA_ORE.get(), ModItems.SCHEELITE_ORE.get(), ModItems.SILVER_ORE.get()))
      this.tag(Items.ORES_IN_GROUND_DEEPSLATE)
         .add(arrayOf(ModItems.DEEPSLATE_GALENA_ORE.get(), ModItems.DEEPSLATE_SCHEELITE_ORE.get(), ModItems.DEEPSLATE_SILVER_ORE.get()))
         this.tag(ModTags.commonItemTag("plates"))
         .addTags(arrayOf(ModTags.commonItemTag("plates/copper"), ModTags.commonItemTag("plates/steel"), ModTags.commonItemTag("plates/plastic")))
         this.tag(ModTags.commonItemTag("plates/copper")).add(ModItems.COPPER_PLATE.get())
      this.tag(ModTags.commonItemTag("plates/steel")).add(ModItems.STEEL_PLATE.get())
      this.tag(ModTags.commonItemTag("plates/plastic")).add(ModItems.ENGINEERING_PLASTIC.get())
      this.tag(ModTags.commonItemTag("tools/crowbar")).add(ModItems.CROWBAR.get())
      this.tag(ModTags.Items.HAMMER)
         .add(
            arrayOf(
               ModItems.HAMMER.get(),
               ModItems.GOLDEN_HAMMER.get(),
               ModItems.STEEL_HAMMER.get(),
               ModItems.DIAMOND_HAMMER.get(),
               ModItems.CEMENTED_CARBIDE_HAMMER.get(),
               ModItems.NETHERITE_HAMMER.get()
            )
         )
         this.tag(ModTags.Items.TOOLS_HAMMER).addTag(ModTags.Items.HAMMER)
      this.tag(Items.ARMORS)
         .add(
            arrayOf(
               ModItems.RU_HELMET_6B47.get(),
               ModItems.US_HELMET_PASGT.get(),
               ModItems.GE_HELMET_M_35.get(),
               ModItems.RU_CHEST_6B43.get(),
               ModItems.US_CHEST_IOTV.get()
            )
         )
         this.tag(ItemTags.CHEST_ARMOR).add(arrayOf(ModItems.RU_CHEST_6B43.get(), ModItems.US_CHEST_IOTV.get()))
      this.tag(ItemTags.CHEST_ARMOR_ENCHANTABLE).add(arrayOf(ModItems.RU_CHEST_6B43.get(), ModItems.US_CHEST_IOTV.get()))
      this.tag(ItemTags.HEAD_ARMOR).add(arrayOf(ModItems.RU_HELMET_6B47.get(), ModItems.US_HELMET_PASGT.get(), ModItems.GE_HELMET_M_35.get()))
      this.tag(ItemTags.HEAD_ARMOR_ENCHANTABLE).add(arrayOf(ModItems.RU_HELMET_6B47.get(), ModItems.US_HELMET_PASGT.get(), ModItems.GE_HELMET_M_35.get()))
      this.tag(ModTags.Items.RESEARCH_FUEL)
         .add(
            arrayOf(
               net.minecraft.world.item.Items.GUNPOWDER,
               net.minecraft.world.item.Items.GLOWSTONE_DUST,
               net.minecraft.world.item.Items.REDSTONE,
               net.minecraft.world.item.Items.SUGAR
            )
         )
         this.tag(ModTags.Items.ANIMATED_PISTOL)
         .add(
            arrayOf(
               ModItems.TASER.get(),
               ModItems.GLOCK_17.get(),
               ModItems.GLOCK_18.get(),
               ModItems.MP_443.get(),
               ModItems.M_1911.get(),
               ModItems.TRACHELIUM.get(),
               ModItems.REPAIR_TOOL.get()
            )
         )
         this.tag(ModTags.Items.ANIMATED_SNIPER).add(arrayOf(ModItems.MOSIN_NAGANT.get(), ModItems.SVD.get(), ModItems.AWM.get(), ModItems.NTW_20.get()))
      this.tag(ModTags.Items.ANIMATED_RIFLE)
         .add(
            arrayOf(
               ModItems.AK_47.get(),
               ModItems.AK_12.get(),
               ModItems.SKS.get(),
               ModItems.M_4.get(),
               ModItems.HK_416.get(),
               ModItems.QBZ_95.get(),
               ModItems.QBZ_191.get(),
               ModItems.INSIDIOUS.get(),
               ModItems.MK_14.get(),
               ModItems.MARLIN.get(),
               ModItems.K_98.get(),
               ModItems.M_98B.get(),
               ModItems.SENTINEL.get(),
               ModItems.HUNTING_RIFLE.get(),
               ModItems.QL_1031.get()
            )
         )
         this.tag(ModTags.Items.ANIMATED_SHOTGUN)
         .add(arrayOf(ModItems.HOMEMADE_SHOTGUN.get(), ModItems.M_870.get(), ModItems.AA_12.get(), ModItems.M_79.get(), ModItems.SECONDARY_CATACLYSM.get()))
         this.tag(ModTags.Items.ANIMATED_SMG).add(arrayOf(ModItems.MP_5.get(), ModItems.VECTOR.get()))
      this.tag(ModTags.Items.ANIMATED_RPG).add(arrayOf(ModItems.RPG.get(), ModItems.JAVELIN.get(), ModItems.IGLA_9K38.get()))
      this.tag(ModTags.Items.ANIMATED_MG).add(arrayOf(ModItems.DEVOTION.get(), ModItems.RPK.get(), ModItems.M_60.get(), ModItems.M_2_HB.get()))
      this.tag(ModTags.Items.ANIMATED_MINIGUN).add(ModItems.MINIGUN.get())
      var var94: java.util.Collection = ModItems.GUNS.getEntries()

      for (`element$iv` in var94) {
         this.tag(ModTags.Items.GUN).add((`element$iv` as DeferredHolder).get())
      }

      this.tag(ModTags.Items.SMG).add(arrayOf(ModItems.VECTOR.get(), ModItems.MP_5.get()))
      this.tag(ModTags.Items.RIFLE)
         .add(
            arrayOf(
               ModItems.M_4.get(),
               ModItems.HK_416.get(),
               ModItems.SKS.get(),
               ModItems.MK_14.get(),
               ModItems.MARLIN.get(),
               ModItems.AK_47.get(),
               ModItems.AK_12.get(),
               ModItems.QBZ_95.get(),
               ModItems.QBZ_191.get()
            )
         )
         this.tag(ModTags.Items.SNIPER_RIFLE)
         .add(
            arrayOf(
               ModItems.HUNTING_RIFLE.get(),
               ModItems.SENTINEL.get(),
               ModItems.NTW_20.get(),
               ModItems.SVD.get(),
               ModItems.M_98B.get(),
               ModItems.K_98.get(),
               ModItems.MOSIN_NAGANT.get(),
               ModItems.AWM.get(),
               ModItems.QL_1031.get()
            )
         )
         this.tag(ModTags.Items.SHOTGUN).add(arrayOf(ModItems.HOMEMADE_SHOTGUN.get(), ModItems.M_870.get(), ModItems.AA_12.get()))
      this.tag(ModTags.Items.MACHINE_GUN).add(arrayOf(ModItems.MINIGUN.get(), ModItems.M_2_HB.get()))
      this.tag(ModTags.Items.LAUNCHER)
         .add(
            arrayOf(
               ModItems.RPG.get(),
               ModItems.JAVELIN.get(),
               ModItems.IGLA_9K38.get(),
               ModItems.M_79.get(),
               ModItems.SECONDARY_CATACLYSM.get(),
               ModItems.SUPER_STAR_SHOOTER.get()
            )
         )
         this.tag(ModTags.Items.MILITARY_ARMOR).add(arrayOf(ModItems.RU_CHEST_6B43.get(), ModItems.US_CHEST_IOTV.get()))
      this.tag(ModTags.Items.BLUEPRINT)
         .addTags(
            arrayOf(
               ModTags.Items.COMMON_BLUEPRINT,
               ModTags.Items.RARE_BLUEPRINT,
               ModTags.Items.EPIC_BLUEPRINT,
               ModTags.Items.LEGENDARY_BLUEPRINT,
               ModTags.Items.CANNON_BLUEPRINT
            )
         )
         this.tag(ModTags.Items.COMMON_BLUEPRINT)
         .add(
            arrayOf(
               ModItems.GLOCK_17_BLUEPRINT.get(),
               ModItems.MP_443_BLUEPRINT.get(),
               ModItems.MARLIN_BLUEPRINT.get(),
               ModItems.TASER_BLUEPRINT.get(),
               ModItems.M_1911_BLUEPRINT.get()
            )
         )
         this.tag(ModTags.Items.RARE_BLUEPRINT)
         .add(
            arrayOf(
               ModItems.GLOCK_18_BLUEPRINT.get(),
               ModItems.M_79_BLUEPRINT.get(),
               ModItems.M_4_BLUEPRINT.get(),
               ModItems.SKS_BLUEPRINT.get(),
               ModItems.M_870_BLUEPRINT.get(),
               ModItems.AK_47_BLUEPRINT.get(),
               ModItems.K_98_BLUEPRINT.get(),
               ModItems.MOSIN_NAGANT_BLUEPRINT.get(),
               ModItems.M_2_HB_BLUEPRINT.get(),
               ModItems.HK_416_BLUEPRINT.get(),
               ModItems.AK_12_BLUEPRINT.get(),
               ModItems.QBZ_95_BLUEPRINT.get(),
               ModItems.RPG_BLUEPRINT.get(),
               ModItems.HUNTING_RIFLE_BLUEPRINT.get(),
               ModItems.MP_5_BLUEPRINT.get()
            )
         )
         this.tag(ModTags.Items.EPIC_BLUEPRINT)
         .add(
            arrayOf(
               ModItems.BOCEK_BLUEPRINT.get(),
               ModItems.RPK_BLUEPRINT.get(),
               ModItems.VECTOR_BLUEPRINT.get(),
               ModItems.MK_14_BLUEPRINT.get(),
               ModItems.M_60_BLUEPRINT.get(),
               ModItems.SVD_BLUEPRINT.get(),
               ModItems.M_98B_BLUEPRINT.get(),
               ModItems.DEVOTION_BLUEPRINT.get(),
               ModItems.INSIDIOUS_BLUEPRINT.get(),
               ModItems.QBZ_191_BLUEPRINT.get(),
               ModItems.AWM_BLUEPRINT.get(),
               ModItems.IGLA_BLUEPRINT.get(),
               ModItems.SENTINEL_BLUEPRINT.get()
            )
         )
         this.tag(ModTags.Items.LEGENDARY_BLUEPRINT)
         .add(
            arrayOf(
               ModItems.AA_12_BLUEPRINT.get(),
               ModItems.NTW_20_BLUEPRINT.get(),
               ModItems.MINIGUN_BLUEPRINT.get(),
               ModItems.JAVELIN_BLUEPRINT.get(),
               ModItems.MK_42_BLUEPRINT.get(),
               ModItems.MLE_1934_BLUEPRINT.get(),
               ModItems.ANNIHILATOR_BLUEPRINT.get(),
               ModItems.HPJ_11_BLUEPRINT.get(),
               ModItems.BL_132_BLUEPRINT.get()
            )
         )
         this.tag(ModTags.Items.SUPERB_BLUEPRINT).add(ModItems.SUPER_STAR_SHOOTER_BLUEPRINT.get())
      this.tag(ModTags.Items.VIRTUAL_BLUEPRINT)
         .add(arrayOf(ModItems.TRACHELIUM_BLUEPRINT.get(), ModItems.SECONDARY_CATACLYSM_BLUEPRINT.get(), ModItems.QL_1031_BLUEPRINT.get()))
         this.tag(ModTags.Items.CANNON_BLUEPRINT)
         .add(
            arrayOf(
               ModItems.MK_42_BLUEPRINT.get(),
               ModItems.MLE_1934_BLUEPRINT.get(),
               ModItems.ANNIHILATOR_BLUEPRINT.get(),
               ModItems.HPJ_11_BLUEPRINT.get(),
               ModItems.BL_132_BLUEPRINT.get()
            )
         )
         this.tag(ModTags.Items.ENLARGED_COMMON_BLUEPRINT).addTags(arrayOf(ModTags.Items.COMMON_BLUEPRINT, ModTags.Items.RARE_BLUEPRINT))
      this.tag(ModTags.Items.ENLARGED_RARE_BLUEPRINT).addTags(arrayOf(ModTags.Items.RARE_BLUEPRINT, ModTags.Items.EPIC_BLUEPRINT))
      this.tag(ModTags.Items.ENLARGED_EPIC_BLUEPRINT).addTags(arrayOf(ModTags.Items.EPIC_BLUEPRINT, ModTags.Items.LEGENDARY_BLUEPRINT))
      this.tag(ModTags.Items.ENLARGED_LEGENDARY_BLUEPRINT).addTags(arrayOf(ModTags.Items.LEGENDARY_BLUEPRINT, ModTags.Items.SUPERB_BLUEPRINT))
      this.tag(ItemTags.SWORDS)
         .add(
            arrayOf(
               ModItems.MILITARY_SHOVEL.get(),
               ModItems.KNIFE.get(),
               ModItems.T_BATON.get(),
               ModItems.ELECTRIC_BATON.get(),
               ModItems.STEEL_PIPE.get(),
               ModItems.CROWBAR.get(),
               ModItems.CEMENTED_CARBIDE_SWORD.get()
            )
         )
         .addTag(ModTags.Items.HAMMER)
         this.tag(ItemTags.SWORD_ENCHANTABLE)
         .add(
            arrayOf(
               ModItems.MILITARY_SHOVEL.get(),
               ModItems.KNIFE.get(),
               ModItems.T_BATON.get(),
               ModItems.ELECTRIC_BATON.get(),
               ModItems.STEEL_PIPE.get(),
               ModItems.CROWBAR.get(),
               ModItems.CEMENTED_CARBIDE_SWORD.get()
            )
         )
         .addTag(ModTags.Items.HAMMER)
         this.tag(ItemTags.AXES).add(arrayOf(ModItems.MILITARY_SHOVEL.get(), ModItems.CEMENTED_CARBIDE_AXE.get()))
      this.tag(ItemTags.SHOVELS).add(arrayOf(ModItems.MILITARY_SHOVEL.get(), ModItems.CEMENTED_CARBIDE_SHOVEL.get()))
      this.tag(ItemTags.HOES).add(arrayOf(ModItems.MILITARY_SHOVEL.get(), ModItems.CEMENTED_CARBIDE_HOE.get()))
      this.tag(ItemTags.PICKAXES).add(ModItems.CEMENTED_CARBIDE_PICKAXE.get())
      this.tag(ItemTags.MINING_ENCHANTABLE)
         .add(
            arrayOf(
               ModItems.MILITARY_SHOVEL.get(),
               ModItems.CEMENTED_CARBIDE_AXE.get(),
               ModItems.CEMENTED_CARBIDE_SHOVEL.get(),
               ModItems.CEMENTED_CARBIDE_PICKAXE.get()
            )
         )
         this.tag(ItemTags.VANISHING_ENCHANTABLE)
         .add(
            arrayOf(
               ModItems.MILITARY_SHOVEL.get(),
               ModItems.CEMENTED_CARBIDE_AXE.get(),
               ModItems.CEMENTED_CARBIDE_SHOVEL.get(),
               ModItems.CEMENTED_CARBIDE_PICKAXE.get(),
               ModItems.CEMENTED_CARBIDE_HOE.get(),
               ModItems.CEMENTED_CARBIDE_SWORD.get()
            )
         )
         this.tag(ItemTags.DURABILITY_ENCHANTABLE)
         .add(
            arrayOf(
               ModItems.MILITARY_SHOVEL.get(),
               ModItems.CEMENTED_CARBIDE_AXE.get(),
               ModItems.CEMENTED_CARBIDE_SHOVEL.get(),
               ModItems.CEMENTED_CARBIDE_PICKAXE.get(),
               ModItems.CEMENTED_CARBIDE_HOE.get(),
               ModItems.CEMENTED_CARBIDE_SWORD.get()
            )
         )
         var94 = ModItems.PERKS.getEntries()

      for (var65 in var94) {
         val item: Item = (var65 as DeferredHolder).get() as Item
         if (item is PerkItem) {
            when (ModItemTagProvider.WhenMappings.$EnumSwitchMapping$0[(item as PerkItem).perk.type.ordinal()]) {
               1 -> {
                  this.tag(ModTags.Items.AMMO_PERK).add(item)
                  if (!((item as PerkItem).perk == ModPerks.INSTANCE.BEAST_BULLET.get())) {
                     this.tag(ModTags.Items.RESEARCHABLE_AMMO_PERK).add(item)
                  }
                  continue
               }
               2 -> {
                  this.tag(ModTags.Items.FUNCTIONAL_PERK).add(item)
                  this.tag(ModTags.Items.RESEARCHABLE_FUNCTIONAL_PERK).add(item)
                  continue
               }
               3 -> {
                  this.tag(ModTags.Items.DAMAGE_PERK).add(item)
                  this.tag(ModTags.Items.RESEARCHABLE_DAMAGE_PERK).add(item)
                  continue
               }
               else -> throw NoWhenBranchMatchedException()
            }
         }
      }
   }
}

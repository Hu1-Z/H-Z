package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.init.ModItems
import java.util.function.BiConsumer
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.LootTable.Builder
import net.minecraft.world.level.storage.loot.entries.NestedLootTable
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition

public class ModCustomLootProvider : LootTableSubProvider {
   public open fun generate(output: BiConsumer<ResourceKey<LootTable>, Builder>) {
      ModCustomLootProviderKt.access$plusAssign(
         output,
         ModCustomLootProviderKt.access$buildLootTable(
            ModCustomLootProviderKt.access$chests("ancient_cpu"),
            { $this$buildLootTable: LootTableBuilder ->
               `$this$buildLootTable`.addSingleItem(
                  ModItems.ANCIENT_CPU, 1.0F, 1.0F, 1, 1, { $this$addSingleItem: net.minecraft.world.level.storage.loot.LootPool.Builder ->
                     `$this$addSingleItem`.when({ 
                        LootItemRandomChanceCondition.randomChance(0.4F).build()
                     })
                     Unit.INSTANCE
                  }
               )
               Unit.INSTANCE
            }
         )
      )
      ModCustomLootProviderKt.access$plusAssign(
         output,
         ModCustomLootProviderKt.access$buildLootTable(
            ModCustomLootProviderKt.access$chests("blue_print_common"),
            { $this$buildLootTable: LootTableBuilder ->
               `$this$buildLootTable`.addMultiItems(
                  1.0F,
                  0.0F,
                  { $this$addMultiItems: LootTableBuilder.MultiItemsBuilder ->
                     `$this$addMultiItems`.withWeight(
                        50,
                        ModItems.TASER_BLUEPRINT,
                        ModItems.GLOCK_17_BLUEPRINT,
                        ModItems.MP_443_BLUEPRINT,
                        ModItems.M_1911_BLUEPRINT,
                        ModItems.MARLIN_BLUEPRINT
                     )
                     `$this$addMultiItems`.withWeight(
                        15,
                        ModItems.GLOCK_18_BLUEPRINT,
                        ModItems.M_79_BLUEPRINT,
                        ModItems.M_4_BLUEPRINT,
                        ModItems.SKS_BLUEPRINT,
                        ModItems.K_98_BLUEPRINT,
                        ModItems.MOSIN_NAGANT_BLUEPRINT,
                        ModItems.AK_47_BLUEPRINT,
                        ModItems.M_870_BLUEPRINT,
                        ModItems.HK_416_BLUEPRINT,
                        ModItems.AK_12_BLUEPRINT,
                        ModItems.QBZ_95_BLUEPRINT,
                        ModItems.RPG_BLUEPRINT,
                        ModItems.M_2_HB_BLUEPRINT,
                        ModItems.MP_5_BLUEPRINT,
                        ModItems.HUNTING_RIFLE_BLUEPRINT
                     )
                     `$this$addMultiItems`.withWeight(
                        1,
                        ModItems.SENTINEL_BLUEPRINT,
                        ModItems.BOCEK_BLUEPRINT,
                        ModItems.RPK_BLUEPRINT,
                        ModItems.VECTOR_BLUEPRINT,
                        ModItems.MK_14_BLUEPRINT,
                        ModItems.M_60_BLUEPRINT,
                        ModItems.SVD_BLUEPRINT,
                        ModItems.M_98B_BLUEPRINT,
                        ModItems.AWM_BLUEPRINT,
                        ModItems.DEVOTION_BLUEPRINT,
                        ModItems.INSIDIOUS_BLUEPRINT,
                        ModItems.QBZ_191_BLUEPRINT,
                        ModItems.IGLA_BLUEPRINT
                     )
                     Unit.INSTANCE
                  }
               )
               `$this$buildLootTable`.addMultiItems(2.0F, 0.0F, { $this$addMultiItems: LootTableBuilder.MultiItemsBuilder ->
                  ModItems.HANDGUN_AMMO_BOX weighted 12 withCount IntRange(1, 2)
                  ModItems.RIFLE_AMMO_BOX weighted 20 withCount IntRange(1, 2)
                  ModItems.SNIPER_AMMO_BOX weighted 10 withCount IntRange(1, 2)
                  ModItems.SHOTGUN_AMMO_BOX weighted 17 withCount IntRange(1, 2)
                  ModItems.GRENADE_40MM weighted 6 withCount IntRange(1, 3)
                  ModItems.RPG_ROCKET_TBG weighted 2 withCount IntRange(1, 2)
                  ModItems.RPG_ROCKET_STANDARD weighted 2 withCount IntRange(1, 2)
                  ModItems.MORTAR_SHELL weighted 6 withCount IntRange(1, 4)
                  ModItems.CLAYMORE_MINE weighted 3 withCount IntRange(1, 3)
                  ModItems.C4_BOMB weighted 1
                  Unit.INSTANCE
               })
               Unit.INSTANCE
            }
         )
      )
      ModCustomLootProviderKt.access$plusAssign(
         output,
         ModCustomLootProviderKt.access$buildLootTable(ModCustomLootProviderKt.access$chests("blue_print_rare"), { $this$buildLootTable: LootTableBuilder ->
            `$this$buildLootTable`.addMultiItems(1.0F, 0.0F, { $this$addMultiItems: LootTableBuilder.MultiItemsBuilder ->
               ModItems.TASER_BLUEPRINT weighted 10
               ModItems.GLOCK_17_BLUEPRINT weighted 10
               ModItems.MP_443_BLUEPRINT weighted 10
               ModItems.M_1911_BLUEPRINT weighted 10
               ModItems.MARLIN_BLUEPRINT weighted 10
               ModItems.GLOCK_18_BLUEPRINT weighted 30
               ModItems.M_79_BLUEPRINT weighted 30
               ModItems.M_4_BLUEPRINT weighted 30
               ModItems.SKS_BLUEPRINT weighted 30
               ModItems.K_98_BLUEPRINT weighted 30
               ModItems.MOSIN_NAGANT_BLUEPRINT weighted 30
               ModItems.AK_47_BLUEPRINT weighted 30
               ModItems.M_870_BLUEPRINT weighted 30
               ModItems.HK_416_BLUEPRINT weighted 30
               ModItems.AK_12_BLUEPRINT weighted 30
               ModItems.QBZ_95_BLUEPRINT weighted 30
               ModItems.RPG_BLUEPRINT weighted 30
               ModItems.M_2_HB_BLUEPRINT weighted 30
               ModItems.HUNTING_RIFLE_BLUEPRINT weighted 30
               ModItems.SENTINEL_BLUEPRINT weighted 10
               ModItems.BOCEK_BLUEPRINT weighted 10
               ModItems.RPK_BLUEPRINT weighted 10
               ModItems.VECTOR_BLUEPRINT weighted 10
               ModItems.MK_14_BLUEPRINT weighted 10
               ModItems.M_60_BLUEPRINT weighted 10
               ModItems.SVD_BLUEPRINT weighted 10
               ModItems.M_98B_BLUEPRINT weighted 10
               ModItems.AWM_BLUEPRINT weighted 10
               ModItems.DEVOTION_BLUEPRINT weighted 10
               ModItems.INSIDIOUS_BLUEPRINT weighted 10
               ModItems.QBZ_191_BLUEPRINT weighted 10
               ModItems.IGLA_BLUEPRINT weighted 7
               ModItems.TRACHELIUM_BLUEPRINT weighted 5
               ModItems.SECONDARY_CATACLYSM_BLUEPRINT weighted 5
               ModItems.QL_1031_BLUEPRINT weighted 5
               ModItems.AA_12_BLUEPRINT weighted 3
               ModItems.NTW_20_BLUEPRINT weighted 3
               ModItems.MINIGUN_BLUEPRINT weighted 3
               ModItems.JAVELIN_BLUEPRINT weighted 3
               ModItems.MK_42_BLUEPRINT weighted 3
               ModItems.MLE_1934_BLUEPRINT weighted 2
               ModItems.HPJ_11_BLUEPRINT weighted 2
               ModItems.BL_132_BLUEPRINT weighted 2
               ModItems.ANNIHILATOR_BLUEPRINT weighted 1
               Unit.INSTANCE
            })
            `$this$buildLootTable`.addMultiItems(2.0F, 0.0F, { $this$addMultiItems: LootTableBuilder.MultiItemsBuilder ->
               ModItems.HANDGUN_AMMO_BOX weighted 12 withCount IntRange(1, 3)
               ModItems.RIFLE_AMMO_BOX weighted 20 withCount IntRange(1, 3)
               ModItems.SNIPER_AMMO_BOX weighted 10 withCount IntRange(1, 3)
               ModItems.SHOTGUN_AMMO_BOX weighted 17 withCount IntRange(1, 3)
               ModItems.GRENADE_40MM weighted 6 withCount IntRange(2, 6)
               ModItems.RPG_ROCKET_TBG weighted 2 withCount IntRange(2, 4)
               ModItems.RPG_ROCKET_STANDARD weighted 2 withCount IntRange(2, 4)
               ModItems.MORTAR_SHELL weighted 6 withCount IntRange(2, 8)
               ModItems.CLAYMORE_MINE weighted 3 withCount IntRange(2, 6)
               ModItems.C4_BOMB weighted 1 withCount IntRange(1, 2)
               Unit.INSTANCE
            })
            Unit.INSTANCE
         })
      )
      ModCustomLootProviderKt.access$plusAssign(
         output,
         ModCustomLootProviderKt.access$buildLootTable(ModCustomLootProviderKt.access$chests("blue_print_epic"), { $this$buildLootTable: LootTableBuilder ->
            `$this$buildLootTable`.addMultiItems(1.0F, 0.0F, { $this$addMultiItems: LootTableBuilder.MultiItemsBuilder ->
               ModItems.SENTINEL_BLUEPRINT weighted 10
               ModItems.BOCEK_BLUEPRINT weighted 10
               ModItems.RPK_BLUEPRINT weighted 10
               ModItems.VECTOR_BLUEPRINT weighted 10
               ModItems.MK_14_BLUEPRINT weighted 10
               ModItems.M_60_BLUEPRINT weighted 10
               ModItems.SVD_BLUEPRINT weighted 10
               ModItems.M_98B_BLUEPRINT weighted 10
               ModItems.AWM_BLUEPRINT weighted 10
               ModItems.DEVOTION_BLUEPRINT weighted 10
               ModItems.INSIDIOUS_BLUEPRINT weighted 10
               ModItems.QBZ_191_BLUEPRINT weighted 10
               ModItems.IGLA_BLUEPRINT weighted 10
               ModItems.TRACHELIUM_BLUEPRINT weighted 15
               ModItems.SECONDARY_CATACLYSM_BLUEPRINT weighted 15
               ModItems.QL_1031_BLUEPRINT weighted 15
               ModItems.AA_12_BLUEPRINT weighted 20
               ModItems.NTW_20_BLUEPRINT weighted 20
               ModItems.MINIGUN_BLUEPRINT weighted 20
               ModItems.JAVELIN_BLUEPRINT weighted 15
               ModItems.MK_42_BLUEPRINT weighted 10
               ModItems.MLE_1934_BLUEPRINT weighted 10
               ModItems.BL_132_BLUEPRINT weighted 7
               ModItems.HPJ_11_BLUEPRINT weighted 5
               ModItems.ANNIHILATOR_BLUEPRINT weighted 5
               Unit.INSTANCE
            })
            `$this$buildLootTable`.addMultiItems(2.0F, 0.0F, { $this$addMultiItems: LootTableBuilder.MultiItemsBuilder ->
               ModItems.HANDGUN_AMMO_BOX weighted 12 withCount IntRange(2, 4)
               ModItems.RIFLE_AMMO_BOX weighted 20 withCount IntRange(2, 4)
               ModItems.SNIPER_AMMO_BOX weighted 10 withCount IntRange(2, 4)
               ModItems.SHOTGUN_AMMO_BOX weighted 17 withCount IntRange(2, 4)
               ModItems.HEAVY_AMMO weighted 10 withCount IntRange(10, 24)
               ModItems.GRENADE_40MM weighted 6 withCount IntRange(4, 12)
               ModItems.RPG_ROCKET_TBG weighted 2 withCount IntRange(4, 8)
               ModItems.RPG_ROCKET_STANDARD weighted 2 withCount IntRange(4, 8)
               ModItems.MORTAR_SHELL weighted 6 withCount IntRange(4, 8)
               ModItems.CLAYMORE_MINE weighted 3 withCount IntRange(4, 12)
               ModItems.C4_BOMB weighted 1 withCount IntRange(2, 4)
               ModItems.JAVELIN_MISSILE weighted 1 withCount IntRange(1, 2)
               Unit.INSTANCE
            })
            Unit.INSTANCE
         })
      )
      ModCustomLootProviderKt.access$plusAssign(
         output,
         ModCustomLootProviderKt.access$buildLootTable(ModCustomLootProviderKt.access$containers("blueprints"), { $this$buildLootTable: LootTableBuilder ->
            `$this$buildLootTable`.addMultiItems(1.0F, 0.0F, { $this$addMultiItems: LootTableBuilder.MultiItemsBuilder ->
               ModItems.GLOCK_17_BLUEPRINT weighted 60
               ModItems.MP_443_BLUEPRINT weighted 60
               ModItems.TASER_BLUEPRINT weighted 60
               ModItems.MARLIN_BLUEPRINT weighted 60
               ModItems.M_1911_BLUEPRINT weighted 60
               ModItems.GLOCK_18_BLUEPRINT weighted 42
               ModItems.M_79_BLUEPRINT weighted 42
               ModItems.M_4_BLUEPRINT weighted 42
               ModItems.SKS_BLUEPRINT weighted 42
               ModItems.M_870_BLUEPRINT weighted 42
               ModItems.AK_47_BLUEPRINT weighted 42
               ModItems.K_98_BLUEPRINT weighted 42
               ModItems.MOSIN_NAGANT_BLUEPRINT weighted 42
               ModItems.HK_416_BLUEPRINT weighted 42
               ModItems.AK_12_BLUEPRINT weighted 42
               ModItems.QBZ_95_BLUEPRINT weighted 42
               ModItems.RPG_BLUEPRINT weighted 42
               ModItems.HUNTING_RIFLE_BLUEPRINT weighted 42
               ModItems.M_2_HB_BLUEPRINT weighted 42
               ModItems.SENTINEL_BLUEPRINT weighted 15
               ModItems.BOCEK_BLUEPRINT weighted 15
               ModItems.RPK_BLUEPRINT weighted 15
               ModItems.VECTOR_BLUEPRINT weighted 15
               ModItems.MK_14_BLUEPRINT weighted 15
               ModItems.M_60_BLUEPRINT weighted 15
               ModItems.SVD_BLUEPRINT weighted 15
               ModItems.M_98B_BLUEPRINT weighted 15
               ModItems.AWM_BLUEPRINT weighted 15
               ModItems.DEVOTION_BLUEPRINT weighted 15
               ModItems.INSIDIOUS_BLUEPRINT weighted 15
               ModItems.QBZ_191_BLUEPRINT weighted 15
               ModItems.IGLA_BLUEPRINT weighted 10
               ModItems.TRACHELIUM_BLUEPRINT weighted 8
               ModItems.SECONDARY_CATACLYSM_BLUEPRINT weighted 8
               ModItems.QL_1031_BLUEPRINT weighted 8
               ModItems.AA_12_BLUEPRINT weighted 5
               ModItems.NTW_20_BLUEPRINT weighted 5
               ModItems.MINIGUN_BLUEPRINT weighted 5
               ModItems.JAVELIN_BLUEPRINT weighted 5
               Unit.INSTANCE
            })
            Unit.INSTANCE
         })
      )
      ModCustomLootProviderKt.access$plusAssign(
         output,
         ModCustomLootProviderKt.access$buildLootTable(
            ModCustomLootProviderKt.access$containers("common"),
            { $this$buildLootTable: LootTableBuilder ->
               `$this$buildLootTable`.addMultiItems(
                  1.0F,
                  0.0F,
                  { $this$addMultiItems: LootTableBuilder.MultiItemsBuilder ->
                     ModItems.EPIC_MATERIAL_PACK weighted 2
                     ModItems.CEMENTED_CARBIDE_BLOCK weighted 2
                     var var10002: Item = Items.EXPERIENCE_BOTTLE
                     var10002 weighted 2 withCount 4
                     ModItems.RARE_MATERIAL_PACK weighted 4 withCount 2
                     ModItems.COMMON_MATERIAL_PACK weighted 6 withCount 3
                     ModItems.STEEL_BLOCK weighted 14
                     val var10001: Item = Items.GOLD_BLOCK
                     var10001 weighted 20
                     ModItems.HANDGUN_AMMO weighted 6 withCount 64
                     ModItems.RIFLE_AMMO weighted 6 withCount 64
                     ModItems.SHOTGUN_AMMO weighted 6 withCount 32
                     ModItems.SNIPER_AMMO weighted 6 withCount 32
                     ModItems.HEAVY_AMMO weighted 6 withCount 16
                     var10002 = Items.COAL_BLOCK
                     var10002 weighted 30 withCount 9
                     Unit.INSTANCE
                  },
                  { $this$addMultiItems: net.minecraft.world.level.storage.loot.LootPool.Builder ->
                     `$this$addMultiItems`.add(
                        NestedLootTable.lootTableReference(ModCustomLootProviderKt.access$special("common/flags")).setWeight(40) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                     )
                     `$this$addMultiItems`.add(
                        NestedLootTable.lootTableReference(ModCustomLootProviderKt.access$special("common/blueprints")).setWeight(50) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                     )
                     Unit.INSTANCE
                  }
               )
               Unit.INSTANCE
            }
         )
      )
      ModCustomLootProviderKt.access$plusAssign(
         output,
         ModCustomLootProviderKt.access$buildLootTable(ModCustomLootProviderKt.access$special("common/flags"), { $this$buildLootTable: LootTableBuilder ->
            var var10001: Item = Items.RED_BANNER
            `$this$buildLootTable`.addSingleItem(var10001, 1)
            var10001 = Items.ORANGE_BANNER
            `$this$buildLootTable`.addSingleItem(var10001, 1)
            var10001 = Items.YELLOW_BANNER
            `$this$buildLootTable`.addSingleItem(var10001, 1)
            var10001 = Items.GREEN_BANNER
            `$this$buildLootTable`.addSingleItem(var10001, 1)
            var10001 = Items.CYAN_BANNER
            `$this$buildLootTable`.addSingleItem(var10001, 1)
            var10001 = Items.BLUE_BANNER
            `$this$buildLootTable`.addSingleItem(var10001, 1)
            var10001 = Items.PURPLE_BANNER
            `$this$buildLootTable`.addSingleItem(var10001, 1)
            var10001 = Items.PINK_BANNER
            `$this$buildLootTable`.addSingleItem(var10001, 1)
            Unit.INSTANCE
         })
      )
      ModCustomLootProviderKt.access$plusAssign(
         output,
         ModCustomLootProviderKt.access$buildLootTable(
            ModCustomLootProviderKt.access$special("common/blueprints"),
            { $this$buildLootTable: LootTableBuilder ->
               `$this$buildLootTable`.addMultiItems(
                  1.0F,
                  0.0F,
                  { $this$addMultiItems: LootTableBuilder.MultiItemsBuilder ->
                     `$this$addMultiItems`.withWeight(
                        4,
                        ModItems.GLOCK_17_BLUEPRINT,
                        ModItems.MP_443_BLUEPRINT,
                        ModItems.M_1911_BLUEPRINT,
                        ModItems.MARLIN_BLUEPRINT,
                        ModItems.TASER_BLUEPRINT
                     )
                     `$this$addMultiItems`.withWeight(
                        2,
                        ModItems.GLOCK_18_BLUEPRINT,
                        ModItems.AK_47_BLUEPRINT,
                        ModItems.QBZ_95_BLUEPRINT,
                        ModItems.SKS_BLUEPRINT,
                        ModItems.MOSIN_NAGANT_BLUEPRINT,
                        ModItems.M_870_BLUEPRINT,
                        ModItems.M_79_BLUEPRINT,
                        ModItems.BOCEK_BLUEPRINT,
                        ModItems.TRACHELIUM_BLUEPRINT,
                        ModItems.VECTOR_BLUEPRINT,
                        ModItems.DEVOTION_BLUEPRINT,
                        ModItems.M_98B_BLUEPRINT,
                        ModItems.AWM_BLUEPRINT
                     )
                     `$this$addMultiItems`.withWeight(
                        1,
                        ModItems.AA_12_BLUEPRINT,
                        ModItems.NTW_20_BLUEPRINT,
                        ModItems.MINIGUN_BLUEPRINT,
                        ModItems.JAVELIN_BLUEPRINT,
                        ModItems.MK_42_BLUEPRINT,
                        ModItems.MLE_1934_BLUEPRINT
                     )
                     Unit.INSTANCE
                  }
               )
               Unit.INSTANCE
            }
         )
      )
   }
}

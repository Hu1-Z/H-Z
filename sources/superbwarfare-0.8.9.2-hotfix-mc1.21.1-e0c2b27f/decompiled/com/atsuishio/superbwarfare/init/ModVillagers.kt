package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.item.container.SmallContainerBlockItem
import com.google.common.collect.ImmutableSet
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.minecraft.world.entity.npc.VillagerProfession
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block
import net.neoforged.bus.api.IEventBus
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.BasicItemListing
import net.neoforged.neoforge.event.village.VillagerTradesEvent
import net.neoforged.neoforge.event.village.WandererTradesEvent
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister

@EventBusSubscriber(modid = "superbwarfare")
public object ModVillagers {
   public final val POI_TYPES: DeferredRegister<PoiType>
   public final val VILLAGER_PROFESSIONS: DeferredRegister<VillagerProfession>
   public final val ARMORY_POI: DeferredHolder<PoiType, PoiType>
   public final val ARMORY: DeferredHolder<VillagerProfession, VillagerProfession>

   public fun register(eventBus: IEventBus) {
      POI_TYPES.register(eventBus)
      VILLAGER_PROFESSIONS.register(eventBus)
   }

   @SubscribeEvent
   public fun addCustomTrades(event: VillagerTradesEvent) {
      if (event.getType() === ARMORY.get()) {
         val trades: Int2ObjectMap = event.getTrades()
         (trades.get(1) as java.util.List)
            .addAll(
               CollectionsKt.listOf(
                  arrayOf(
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.CRUST.get() as ItemLike, 4), 16, 4, 0.05F),
                     BasicItemListing(ItemStack(ModItems.TASER_BLUEPRINT.get() as ItemLike), ItemStack(Items.EMERALD as ItemLike, 2), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.HANDGUN_AMMO.get() as ItemLike, 20), 16, 1, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.RIFLE_AMMO.get() as ItemLike, 15), 16, 1, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.SNIPER_AMMO.get() as ItemLike, 8), 16, 1, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.SHOTGUN_AMMO.get() as ItemLike, 8), 16, 1, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.HEAVY_AMMO.get() as ItemLike, 6), 32, 1, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.SMALL_SHELL_AP.get() as ItemLike, 4), 32, 1, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.SMALL_SHELL_HE.get() as ItemLike, 4), 32, 1, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.SMALL_SHELL_GS.get() as ItemLike, 6), 48, 1, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.SMALL_SHELL_AA.get() as ItemLike, 8), 64, 1, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 1), ItemStack(ModItems.BLU_43_MINE.get() as ItemLike, 8), 32, 1, 0.05F),
                     BasicItemListing(ItemStack(ModItems.HANDGUN_AMMO.get() as ItemLike, 40), ItemStack(Items.EMERALD as ItemLike, 1), 32, 2, 0.05F),
                     BasicItemListing(ItemStack(ModItems.RIFLE_AMMO.get() as ItemLike, 30), ItemStack(Items.EMERALD as ItemLike, 1), 32, 2, 0.05F),
                     BasicItemListing(ItemStack(ModItems.SNIPER_AMMO.get() as ItemLike, 16), ItemStack(Items.EMERALD as ItemLike, 1), 32, 2, 0.05F),
                     BasicItemListing(ItemStack(ModItems.SHOTGUN_AMMO.get() as ItemLike, 16), ItemStack(Items.EMERALD as ItemLike, 1), 32, 2, 0.05F),
                     BasicItemListing(ItemStack(ModItems.HEAVY_AMMO.get() as ItemLike, 12), ItemStack(Items.EMERALD as ItemLike, 1), 64, 2, 0.05F),
                     BasicItemListing(ItemStack(ModItems.SMALL_SHELL_AP.get() as ItemLike, 8), ItemStack(Items.EMERALD as ItemLike, 1), 64, 2, 0.05F),
                     BasicItemListing(ItemStack(ModItems.SMALL_SHELL_HE.get() as ItemLike, 8), ItemStack(Items.EMERALD as ItemLike, 1), 64, 2, 0.05F),
                     BasicItemListing(ItemStack(ModItems.SMALL_SHELL_GS.get() as ItemLike, 12), ItemStack(Items.EMERALD as ItemLike, 1), 64, 2, 0.05F),
                     BasicItemListing(ItemStack(ModItems.SMALL_SHELL_AA.get() as ItemLike, 16), ItemStack(Items.EMERALD as ItemLike, 1), 64, 2, 0.05F),
                     BasicItemListing(ItemStack(ModItems.BLU_43_MINE.get() as ItemLike, 16), ItemStack(Items.EMERALD as ItemLike, 1), 64, 2, 0.05F)
                  )
               )
            )
            (trades.get(2) as java.util.List)
            .addAll(
               CollectionsKt.listOf(
                  arrayOf(
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 10), ItemStack(ModItems.STEEL_MATERIALS.action.get() as ItemLike), 12, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 8), ItemStack(ModItems.STEEL_MATERIALS.barrel.get() as ItemLike), 12, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 6), ItemStack(ModItems.STEEL_MATERIALS.trigger.get() as ItemLike), 12, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 8), ItemStack(ModItems.STEEL_MATERIALS.spring.get() as ItemLike), 12, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 16), ItemStack(ModItems.MARLIN_BLUEPRINT.get() as ItemLike), 8, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 16), ItemStack(ModItems.GLOCK_17_BLUEPRINT.get() as ItemLike), 8, 15, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 16), ItemStack(ModItems.M_1911_BLUEPRINT.get() as ItemLike), 8, 15, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 16), ItemStack(ModItems.MP_443_BLUEPRINT.get() as ItemLike), 8, 15, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 16), ItemStack(ModItems.TASER_BLUEPRINT.get() as ItemLike), 8, 15, 0.05F)
                  )
               )
            )
            (trades.get(3) as java.util.List)
            .addAll(
               CollectionsKt.listOf(
                  arrayOf(
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 3), ItemStack(ModItems.HANDGUN_AMMO_BOX.get() as ItemLike, 2), 8, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 2), ItemStack(ModItems.RIFLE_AMMO_BOX.get() as ItemLike, 1), 8, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 3), ItemStack(ModItems.SNIPER_AMMO_BOX.get() as ItemLike, 1), 8, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 3), ItemStack(ModItems.SHOTGUN_AMMO_BOX.get() as ItemLike, 1), 8, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.HANDGUN_AMMO_BOX.get() as ItemLike, 4), ItemStack(Items.EMERALD as ItemLike, 3), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.RIFLE_AMMO_BOX.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.SNIPER_AMMO_BOX.get() as ItemLike, 2), ItemStack(Items.EMERALD as ItemLike, 3), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.SHOTGUN_AMMO_BOX.get() as ItemLike, 2), ItemStack(Items.EMERALD as ItemLike, 3), 16, 5, 0.05F),
                     BasicItemListing(
                        ItemStack(Items.EMERALD as ItemLike, 16), ItemStack(ModItems.CEMENTED_CARBIDE_MATERIALS.barrel.get() as ItemLike), 12, 10, 0.05F
                     ),
                     BasicItemListing(
                        ItemStack(Items.EMERALD as ItemLike, 20), ItemStack(ModItems.CEMENTED_CARBIDE_MATERIALS.action.get() as ItemLike), 10, 10, 0.05F
                     ),
                     BasicItemListing(
                        ItemStack(Items.EMERALD as ItemLike, 16), ItemStack(ModItems.CEMENTED_CARBIDE_MATERIALS.spring.get() as ItemLike), 10, 10, 0.05F
                     ),
                     BasicItemListing(
                        ItemStack(Items.EMERALD as ItemLike, 12), ItemStack(ModItems.CEMENTED_CARBIDE_MATERIALS.trigger.get() as ItemLike), 10, 10, 0.05F
                     ),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.M_4_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.M_79_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.AK_47_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.GLOCK_18_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.SKS_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.M_870_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.K_98_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.MOSIN_NAGANT_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.RPG_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.HK_416_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.QBZ_95_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.AK_12_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.HUNTING_RIFLE_BLUEPRINT.get() as ItemLike), 10, 25, 0.05F)
                  )
               )
            )
            (trades.get(4) as java.util.List)
            .addAll(
               CollectionsKt.listOf(
                  arrayOf(
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 2), ItemStack(ModItems.GRENADE_40MM.get() as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 2), ItemStack(ModItems.HAND_GRENADE.get() as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 2), ItemStack(ModItems.RGO_GRENADE.get() as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 3), ItemStack(ModItems.MORTAR_SHELL.get() as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 4), ItemStack(ModItems.CLAYMORE_MINE.get() as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 4), ItemStack(ModItems.C4_BOMB.get() as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 4), ItemStack(ModItems.RPG_ROCKET_TBG.get() as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 4), ItemStack(ModItems.TM_62.get() as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 3), ItemStack(ModItems.SMALL_ROCKET.get() as ItemLike, 1), 16, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.GRENADE_40MM.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 1), 32, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.HAND_GRENADE.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 1), 32, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.RGO_GRENADE.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 1), 32, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.MORTAR_SHELL.get() as ItemLike, 3), ItemStack(Items.EMERALD as ItemLike, 2), 32, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.CLAYMORE_MINE.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 2), 32, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.C4_BOMB.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 2), 32, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.RPG_ROCKET_TBG.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 2), 32, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.TM_62.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 2), 32, 5, 0.05F),
                     BasicItemListing(ItemStack(ModItems.SMALL_ROCKET.get() as ItemLike, 3), ItemStack(Items.EMERALD as ItemLike, 2), 32, 5, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 64), ItemStack(ModItems.RPK_BLUEPRINT.get() as ItemLike), 10, 30, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 64), ItemStack(ModItems.VECTOR_BLUEPRINT.get() as ItemLike), 10, 30, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 64), ItemStack(ModItems.MK_14_BLUEPRINT.get() as ItemLike), 10, 30, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 64), ItemStack(ModItems.M_60_BLUEPRINT.get() as ItemLike), 10, 30, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 64), ItemStack(ModItems.SVD_BLUEPRINT.get() as ItemLike), 10, 30, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 64), ItemStack(ModItems.M_98B_BLUEPRINT.get() as ItemLike), 10, 30, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 64), ItemStack(ModItems.AWM_BLUEPRINT.get() as ItemLike), 10, 30, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 64), ItemStack(ModItems.DEVOTION_BLUEPRINT.get() as ItemLike), 10, 30, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 8), ItemStack(ModItems.LARGE_SHELL_HE.get() as ItemLike, 1), 8, 10, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 8), ItemStack(ModItems.LARGE_SHELL_AP.get() as ItemLike, 1), 8, 10, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 8), ItemStack(ModItems.LARGE_SHELL_CM.get() as ItemLike, 1), 8, 10, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 8), ItemStack(ModItems.MEDIUM_ROCKET_HE.get() as ItemLike, 1), 8, 10, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 8), ItemStack(ModItems.MEDIUM_ROCKET_AP.get() as ItemLike, 1), 8, 10, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 8), ItemStack(ModItems.MEDIUM_ROCKET_CM.get() as ItemLike, 1), 8, 10, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 12), ItemStack(ModItems.JAVELIN_MISSILE.get() as ItemLike, 1), 8, 10, 0.05F),
                     BasicItemListing(
                        ItemStack(Items.EMERALD as ItemLike, 12), ItemStack(ModItems.MEDIUM_ANTI_GROUND_MISSILE.get() as ItemLike, 1), 8, 10, 0.05F
                     ),
                     BasicItemListing(
                        ItemStack(Items.EMERALD as ItemLike, 16), ItemStack(ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike, 1), 8, 10, 0.05F
                     ),
                     BasicItemListing(
                        ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.EXTRA_LARGE_ANTI_GROUND_MISSILE.get() as ItemLike, 1), 8, 20, 0.05F
                     ),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 16), ItemStack(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike, 1), 8, 10, 0.05F),
                     BasicItemListing(ItemStack(Items.EMERALD as ItemLike, 32), ItemStack(ModItems.LARGE_AERIAL_BOMB.get() as ItemLike, 1), 8, 10, 0.05F),
                     BasicItemListing(ItemStack(ModItems.LARGE_SHELL_HE.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 4), 32, 4, 0.05F),
                     BasicItemListing(ItemStack(ModItems.LARGE_SHELL_AP.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 4), 32, 4, 0.05F),
                     BasicItemListing(ItemStack(ModItems.LARGE_SHELL_CM.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 4), 32, 4, 0.05F),
                     BasicItemListing(ItemStack(ModItems.MEDIUM_ROCKET_HE.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 4), 32, 4, 0.05F),
                     BasicItemListing(ItemStack(ModItems.MEDIUM_ROCKET_AP.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 4), 32, 4, 0.05F),
                     BasicItemListing(ItemStack(ModItems.MEDIUM_ROCKET_CM.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 4), 32, 4, 0.05F),
                     BasicItemListing(ItemStack(ModItems.JAVELIN_MISSILE.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 6), 32, 4, 0.05F),
                     BasicItemListing(
                        ItemStack(ModItems.MEDIUM_ANTI_GROUND_MISSILE.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 6), 32, 4, 0.05F
                     ),
                     BasicItemListing(ItemStack(ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 8), 32, 4, 0.05F),
                     BasicItemListing(
                        ItemStack(ModItems.EXTRA_LARGE_ANTI_GROUND_MISSILE.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 16), 32, 8, 0.05F
                     ),
                     BasicItemListing(ItemStack(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 8), 32, 4, 0.05F),
                     BasicItemListing(ItemStack(ModItems.LARGE_AERIAL_BOMB.get() as ItemLike, 1), ItemStack(Items.EMERALD as ItemLike, 16), 32, 4, 0.05F)
                  )
               )
            )
            val var8: Array<BasicItemListing> = arrayOfNulls(16)
         var var10004: ItemStack = ItemStack(Items.EMERALD as ItemLike, 22)
         var var10007: Any = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.POISONOUS_BULLET)
         var8[0] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 10, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 24)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.SUBSISTENCE)
         var8[1] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 10, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 25)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.KILL_CLIP)
         var8[2] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 10, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 26)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.GUTSHOT_STRAIGHT)
         var8[3] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 10, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 22)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.HEAD_SEEKER)
         var8[4] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 10, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 34)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.SILVER_BULLET)
         var8[5] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 15, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 30)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.FIELD_DOCTOR)
         var8[6] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 15, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 34)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.HEAL_CLIP)
         var8[7] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 15, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 30)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.KILLING_TALLY)
         var8[8] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 15, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 34)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.FOURTH_TIMES_CHARM)
         var8[9] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 15, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 48)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.MONSTER_HUNTER)
         var8[10] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 25, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 40)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.VORPAL_WEAPON)
         var8[11] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 25, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 42)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.MAGNIFICENT_HOWL)
         var8[12] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 25, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 64)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.FAIR_MEANS)
         var8[13] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 25, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 40)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.HIGH_IMPACT_RESERVES)
         var8[14] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 25, 0.05F)
         var10004 = ItemStack(Items.EMERALD as ItemLike, 48)
         var10007 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.ONE_TWO_PUNCH)
         var8[15] = BasicItemListing(var10004, ItemStack((var10007 as DeferredHolder).get() as ItemLike, 1), 4, 25, 0.05F)
         (trades.get(5) as java.util.List).addAll(CollectionsKt.listOf(var8))
      }
   }

   @SubscribeEvent
   public fun addWandererTrade(event: WandererTradesEvent) {
      val rareTrades: java.util.List = event.getRareTrades()
      rareTrades.add(
         BasicItemListing(
            ItemStack(Items.EMERALD as ItemLike, 16),
            SmallContainerBlockItem.Companion.createInstance$default(SmallContainerBlockItem.Companion, Mod.Companion.loc("containers/blueprints"), 0L, 2, null),
            10,
            0,
            0.05F
         )
      )
      rareTrades.add(
         BasicItemListing(
            ItemStack(Items.EMERALD as ItemLike, 10),
            SmallContainerBlockItem.Companion.createInstance$default(SmallContainerBlockItem.Companion, Mod.Companion.loc("containers/common"), 0L, 2, null),
            10,
            0,
            0.05F
         )
      )
   }

   @JvmStatic
   fun {
      var var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.POINT_OF_INTEREST_TYPE, "superbwarfare")
      POI_TYPES = var10000
      var10000 = DeferredRegister.create(BuiltInRegistries.VILLAGER_PROFESSION as Registry, "superbwarfare")
      VILLAGER_PROFESSIONS = var10000
      val var1: DeferredHolder = POI_TYPES.register(
         "armory",
         { 
            PoiType(
               ImmutableSet.copyOf((ModBlocks.REFORGING_TABLE.get() as Block).getStateDefinition().getPossibleStates() as java.util.Collection) as java.util.Set,
               1,
               1
            )
         }
      )
      ARMORY_POI = var1
      val var2: DeferredHolder = VILLAGER_PROFESSIONS.register("armory", { 
         VillagerProfession("armory", { it: Holder ->
            it.value() === ARMORY_POI.get()
         }, { it: Holder ->
            it.value() === ARMORY_POI.get()
         }, ImmutableSet.of(), ImmutableSet.of(), null)
      })
      ARMORY = var2
   }
}

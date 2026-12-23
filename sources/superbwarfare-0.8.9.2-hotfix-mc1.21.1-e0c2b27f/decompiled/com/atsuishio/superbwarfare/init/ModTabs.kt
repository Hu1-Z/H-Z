package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.api.event.RegisterContainersEvent
import com.atsuishio.superbwarfare.item.container.LuckyContainerBlockItem
import com.atsuishio.superbwarfare.item.container.SmallContainerBlockItem
import com.atsuishio.superbwarfare.item.material.BatteryItem
import com.atsuishio.superbwarfare.item.misc.ArmorPlateItem
import com.atsuishio.superbwarfare.item.projectile.C4BombItem
import com.atsuishio.superbwarfare.item.weapon.ElectricBatonItem
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.flag.FeatureFlagSet
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters
import net.minecraft.world.item.CreativeModeTab.Output
import net.minecraft.world.item.CreativeModeTab.TabVisibility
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.level.ItemLike
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

@EventBusSubscriber
@SourceDebugExtension(["SMAP\nModTabs.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModTabs.kt\ncom/atsuishio/superbwarfare/init/ModTabs\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,200:1\n1869#2,2:201\n1869#2,2:203\n1869#2,2:205\n1869#2,2:207\n1869#2,2:209\n1869#2,2:211\n*S KotlinDebug\n*F\n+ 1 ModTabs.kt\ncom/atsuishio/superbwarfare/init/ModTabs\n*L\n45#1:201,2\n75#1:203,2\n91#1:205,2\n119#1:207,2\n146#1:209,2\n163#1:211,2\n*E\n"])
public object ModTabs {
   @JvmField
   @NotNull
   public final val TABS: DeferredRegister<CreativeModeTab>

   @JvmStatic
   public final val GUN_TAB: DeferredHolder<CreativeModeTab, CreativeModeTab>

   @JvmStatic
   public final val PERK_TAB: DeferredHolder<CreativeModeTab, CreativeModeTab>

   @JvmStatic
   public final val AMMO_TAB: DeferredHolder<CreativeModeTab, CreativeModeTab>

   @JvmStatic
   public final val ITEM_TAB: DeferredHolder<CreativeModeTab, CreativeModeTab>

   @JvmStatic
   public final val BLOCK_TAB: DeferredHolder<CreativeModeTab, CreativeModeTab>

   @JvmStatic
   public final val VEHICLE_TAB: DeferredHolder<CreativeModeTab, CreativeModeTab>

   @SubscribeEvent
   public fun buildTabContentsVanilla(tabData: BuildCreativeModeTabContentsEvent) {
      if (tabData.getTabKey() === CreativeModeTabs.SPAWN_EGGS) {
         tabData.accept(ModItems.SENPAI_SPAWN_EGG.get() as ItemLike)
         tabData.accept(ModItems.STEEL_COIL_SPAWN_EGG.get() as ItemLike)
      }
   }

   private fun generatePotionEffectTypes(output: Output, potions: HolderLookup<Potion>, item: Item, visibility: TabVisibility, requiredFeatures: FeatureFlagSet) {
      potions.listElements().filter({ p0: Any ->
         `$tmp0`(p0)
      }).map({ p0: Any ->
         `$tmp0`(p0) as ItemStack
      }).forEach({ p0: Any ->
         `$tmp0`(p0)
      })
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "superbwarfare")
      TABS = var10000
      val var0: DeferredHolder = TABS.register("guns", { 
         CreativeModeTab.builder().title(Component.translatable("item_group.superbwarfare.guns") as Component).icon({ 
            ItemStack(ModItems.TASER.get() as ItemLike)
         }).displayItems({ param: ItemDisplayParameters, output: Output ->
            val var10000: java.util.Collection = ModItems.GUNS.getEntries()

            for (`element$iv` in var10000) {
               val registryObject: DeferredHolder = `element$iv` as DeferredHolder
               if (`element$iv` as DeferredHolder != ModItems.VEHICLE_GUN && `element$iv` as DeferredHolder != ModItems.EMPTY_GUN) {
                  val stack: ItemStack = ItemStack(registryObject.get() as ItemLike)
                  output.accept(stack)
                  val newStack: ItemStack = stack.copy()
                  val cap: IEnergyStorage = newStack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
                  if (cap != null && cap.getMaxEnergyStored() > 0) {
                     cap.receiveEnergy(Integer.MAX_VALUE, false)
                     output.accept(newStack)
                  }
               }
            }
         }).build()
      })
      GUN_TAB = var0
      val var1: DeferredHolder = TABS.register("perk", { 
         CreativeModeTab.builder().title(Component.translatable("item_group.superbwarfare.perk") as Component).icon({ 
            val var10002: DeferredHolder = ModItems.AP_BULLET
            ItemStack(var10002.get() as ItemLike)
         }).withTabsBefore(arrayOf(GUN_TAB.getKey())).displayItems({ param: ItemDisplayParameters, output: Output ->
            output.accept(ModItems.REFORGING_TABLE.get() as ItemLike)
            val var10000: java.util.Collection = ModItems.PERKS.getEntries()

            for (`element$iv` in var10000) {
               output.accept((`element$iv` as DeferredHolder).get() as ItemLike)
            }
         }).build()
      })
      PERK_TAB = var1
      val var2: DeferredHolder = TABS.register("ammo", { 
         CreativeModeTab.builder().title(Component.translatable("item_group.superbwarfare.ammo") as Component).icon({ 
            ItemStack(ModItems.SHOTGUN_AMMO_BOX.get() as ItemLike)
         }).withTabsBefore(arrayOf(PERK_TAB.getKey())).displayItems({ param: ItemDisplayParameters, output: Output ->
            val var10000: java.util.Collection = ModItems.AMMO.getEntries()

            for (`element$iv` in var10000) {
               val registryObject: DeferredHolder = `element$iv` as DeferredHolder
               if ((`element$iv` as DeferredHolder).get() != ModItems.POTION_MORTAR_SHELL.get()) {
                  output.accept(registryObject.get() as ItemLike)
                  if (registryObject.get() === ModItems.C4_BOMB.get()) {
                     output.accept(C4BombItem.Companion.makeInstance())
                  }
               }
            }

            param.holders().lookup(Registries.POTION).ifPresent({ p0: Any ->
               `$tmp0`(p0)
            })
         }).build()
      })
      AMMO_TAB = var2
      val var3: DeferredHolder = TABS.register("item", { 
         CreativeModeTab.builder().title(Component.translatable("item_group.superbwarfare.item") as Component).icon({ 
            ItemStack(ModItems.TARGET_DEPLOYER.get() as ItemLike)
         }).withTabsBefore(arrayOf(AMMO_TAB.getKey())).displayItems({ param: ItemDisplayParameters, output: Output ->
            val var10000: java.util.Collection = ModItems.ITEMS.getEntries()

            for (`element$iv` in var10000) {
               val item: Item = (`element$iv` as DeferredHolder).get() as Item
               output.accept(item as ItemLike)
               if (item === ModItems.ARMOR_PLATE.get()) {
                  output.accept(ArmorPlateItem.Companion.getInfiniteInstance())
               }

               if (item is BatteryItem) {
                  output.accept((item as BatteryItem).makeFullEnergyStack())
               }

               if (item === ModItems.ELECTRIC_BATON.get()) {
                  output.accept(ElectricBatonItem.Companion.makeFullEnergyStack())
               }
            }
         }).build()
      })
      ITEM_TAB = var3
      val var4: DeferredHolder = TABS.register("block", { 
         CreativeModeTab.builder().title(Component.translatable("item_group.superbwarfare.block") as Component).icon({ 
            ItemStack(ModItems.SANDBAG.get() as ItemLike)
         }).withTabsBefore(arrayOf(ITEM_TAB.getKey())).displayItems({ param: ItemDisplayParameters, output: Output ->
            val var10000: java.util.Collection = ModItems.BLOCKS.getEntries()

            for (`element$iv` in var10000) {
               output.accept((`element$iv` as DeferredHolder).get() as ItemLike)
            }
         }).build()
      })
      BLOCK_TAB = var4
      val var5: DeferredHolder = TABS.register("vehicle", { 
         CreativeModeTab.builder().title(Component.translatable("item_group.superbwarfare.vehicle") as Component).icon({ 
            ItemStack(ModItems.CONTAINER.get() as ItemLike)
         }).withTabsBefore(arrayOf(BLOCK_TAB.getKey())).displayItems({ param: ItemDisplayParameters, output: Output ->
            output.accept(ModItems.CROWBAR.get() as ItemLike)
            output.accept(ModItems.VEHICLE_ASSEMBLING_TABLE.get() as ItemLike)

            for (`element$iv` in RegisterContainersEvent.CONTAINERS) {
               output.accept(`element$iv` as ItemStack)
            }

            output.accept(ModItems.LUCKY_CONTAINER.get() as ItemLike)
            LuckyContainerBlockItem.LUCKY_CONTAINERS.stream().map({ p0: Any ->
               `$tmp0`(p0) as ItemStack
            }).forEach({ p0: Any ->
               `$tmp0`(p0)
            })
            output.accept(ModItems.SMALL_CONTAINER.get() as ItemLike)
            SmallContainerBlockItem.SMALL_CONTAINERS.stream().map({ p0: Any ->
               `$tmp0`(p0) as ItemStack
            }).forEach({ p0: Any ->
               `$tmp0`(p0)
            })
         }).build()
      })
      VEHICLE_TAB = var5
   }
}

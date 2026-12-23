package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.capability.energy.ItemEnergyStorage
import com.atsuishio.superbwarfare.item.EnergyStorageItem
import com.atsuishio.superbwarfare.item.blockitem.CreativeChargingStationBlockItem
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.BlockEntityType
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler
import net.neoforged.neoforge.energy.IEnergyStorage
import net.neoforged.neoforge.items.IItemHandler

@EventBusSubscriber(modid = "superbwarfare")
public object ModCapabilities {
   @SubscribeEvent
   public fun registerCapabilities(event: RegisterCapabilitiesEvent) {
      event.registerBlockEntity(EnergyStorage.BLOCK, ModBlockEntities.CHARGING_STATION.value() as BlockEntityType, { p0: Any, p1: Direction ->
         `$tmp0`(p0, p1) as IEnergyStorage
      })
      event.registerBlockEntity(ItemHandler.BLOCK, ModBlockEntities.CHARGING_STATION.value() as BlockEntityType, { p0: Any, p1: Direction ->
         `$tmp0`(p0, p1) as IItemHandler
      })
      event.registerBlockEntity(EnergyStorage.BLOCK, ModBlockEntities.CREATIVE_CHARGING_STATION.value() as BlockEntityType, { p0: Any, p1: Direction ->
         `$tmp0`(p0, p1) as IEnergyStorage
      })
      event.registerItem(EnergyStorage.ITEM, { obj: ItemStack, var1: Void ->
         val var10000: Item = obj.getItem()
         (var10000 as CreativeChargingStationBlockItem).energyStorage
      }, arrayOf(ModItems.CREATIVE_CHARGING_STATION.value()))
      event.registerBlockEntity(EnergyStorage.BLOCK, ModBlockEntities.FUMO_25.value() as BlockEntityType, { p0: Any, p1: Direction ->
         `$tmp0`(p0, p1) as IEnergyStorage
      })
      event.registerBlockEntity(ItemHandler.BLOCK, ModBlockEntities.BLUEPRINT_RESEARCH_TABLE.value() as BlockEntityType, { p0: Any, p1: Direction ->
         `$tmp0`(p0, p1) as IItemHandler
      })

      for (entity in BuiltInRegistries.ITEM) {
         if (entity is EnergyStorageItem) {
            event.registerItem(EnergyStorage.ITEM, { stack: ItemStack, var2: Void ->
               ItemEnergyStorage(stack, { s: ItemStack ->
                  (`$item` as EnergyStorageItem).getMaxEnergy(s)
               }, { s: ItemStack ->
                  (`$item` as EnergyStorageItem).getMaxReceiveEnergy(s)
               }, { s: ItemStack ->
                  (`$item` as EnergyStorageItem).getMaxExtractEnergy(s)
               }) as IEnergyStorage
            }, arrayOf(entity))
         }
      }

      for (var7 in BuiltInRegistries.ENTITY_TYPE) {
         event.registerEntity(EnergyStorage.ENTITY, var7, { p0: Any, p1: Direction ->
            `$tmp0`(p0, p1) as IEnergyStorage
         })
         event.registerEntity(ItemHandler.ENTITY, var7, { p0: Any, p1: Void ->
            `$tmp0`(p0, p1) as IItemHandler
         })
      }

      event.registerEntity(EnergyStorage.ENTITY, ModEntities.DPS_GENERATOR.get() as EntityType, { p0: Any, p1: Direction ->
         `$tmp0`(p0, p1) as IEnergyStorage
      })
      event.registerBlockEntity(ItemHandler.BLOCK, ModBlockEntities.SUPERB_ITEM_INTERFACE.get() as BlockEntityType, { p0: Any, p1: Direction ->
         `$tmp0`(p0, p1) as IItemHandler
      })
   }
}

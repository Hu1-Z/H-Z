package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.Mod
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.item.ItemProperties
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent

@EventBusSubscriber([Dist.CLIENT])
public object ModProperties {
   @SubscribeEvent
   public fun propertyOverrideRegistry(event: FMLClientSetupEvent) {
      event.enqueueWork(
         { 
            ItemProperties.register(
               ModItems.MONITOR.get() as Item, Mod.Companion.loc("monitor_linked"), { itemStack: ItemStack, var1: ClientLevel, var2: LivingEntity, var3: Int ->
                  val var10000: CompoundTag = tag
                  if (var10000 != null && var10000.getBoolean("Linked")) 1.0F else 0.0F
               }
            )
         }
      )
      event.enqueueWork(
         { 
            ItemProperties.register(
               ModItems.ARMOR_PLATE.get() as Item,
               Mod.Companion.loc("armor_plate_infinite"),
               { itemStack: ItemStack, var1: ClientLevel, var2: LivingEntity, var3: Int ->
                  val var10000: CompoundTag = tag
                  if (var10000 != null && var10000.getBoolean("Infinite")) 1.0F else 0.0F
               }
            )
         }
      )
   }
}

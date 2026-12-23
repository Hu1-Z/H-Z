package com.atsuishio.superbwarfare.api.event

import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import java.util.ArrayList
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.Event
import net.neoforged.fml.event.IModBusEvent
import net.neoforged.neoforge.registries.DeferredHolder
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.ApiStatus.AvailableSince

@AvailableSince("0.8.0")
public class RegisterContainersEvent : Event, IModBusEvent {
   public fun <T : Entity> add(type: DeferredHolder<EntityType<*>, EntityType<T>>) {
      val var10001: Any = type.get()
      this.add(var10001 as EntityType)
   }

   public fun <T : Entity> add(type: EntityType<T>) {
      CONTAINERS.add(ContainerBlockItem.Companion.createInstance(type))
   }

   public fun add(entity: Entity) {
      CONTAINERS.add(ContainerBlockItem.Companion.createInstance(entity))
   }

   public companion object {
      @JvmField
      @NotNull
      public final val CONTAINERS: ArrayList<ItemStack>
   }
}

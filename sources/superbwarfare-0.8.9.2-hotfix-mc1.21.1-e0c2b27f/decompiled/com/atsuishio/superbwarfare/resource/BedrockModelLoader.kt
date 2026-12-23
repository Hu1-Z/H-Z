package com.atsuishio.superbwarfare.resource

import com.atsuishio.superbwarfare.resource.model.ArmorModelReloadListener
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
import com.atsuishio.superbwarfare.resource.model.EntityModelReloadListener
import com.atsuishio.superbwarfare.resource.model.ItemModelReloadListener
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.atsuishio.superbwarfare.resource.model.VehicleLODModelReloadListener
import com.atsuishio.superbwarfare.resource.model.VehicleModelReloadListener
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent

@EventBusSubscriber
public object BedrockModelLoader {
   @SubscribeEvent
   public fun onAddClientResourceListener(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener(VehicleModelReloadListener.INSTANCE as PreparableReloadListener)
      event.registerReloadListener(VehicleLODModelReloadListener.INSTANCE as PreparableReloadListener)
      event.registerReloadListener(ProjectileModelReloadListener.INSTANCE as PreparableReloadListener)
      event.registerReloadListener(EntityModelReloadListener.INSTANCE as PreparableReloadListener)
      event.registerReloadListener(ArmorModelReloadListener.INSTANCE as PreparableReloadListener)
      event.registerReloadListener(BlockModelReloadListener.INSTANCE as PreparableReloadListener)
      event.registerReloadListener(ItemModelReloadListener.INSTANCE as PreparableReloadListener)
   }
}

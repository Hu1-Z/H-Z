package org.admany.taczt.platform.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AfterEntities;
import org.admany.taczt.platform.fabric.v21.client.gpu.GpuGunRenderer;

public final class TacztFabricClient implements ClientModInitializer {
   public void onInitializeClient() {
      WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)context -> GpuGunRenderer.flush());
   }
}

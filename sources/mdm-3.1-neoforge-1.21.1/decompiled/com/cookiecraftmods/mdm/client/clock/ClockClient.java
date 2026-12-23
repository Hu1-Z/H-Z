package com.cookiecraftmods.mdm.client.clock;

import com.cookiecraftmods.mdm.init.MdmModBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;

@EventBusSubscriber(modid = "mdm", value = Dist.CLIENT, bus = Bus.MOD)
public final class ClockClient {
   @SubscribeEvent
   public static void register(RegisterRenderers event) {
      event.registerBlockEntityRenderer((BlockEntityType)MdmModBlockEntities.BLACK_WALL_CLOCK.get(), WallClockRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)MdmModBlockEntities.WOODEN_WALL_CLOCK.get(), WallClockRenderer::new);
   }
}

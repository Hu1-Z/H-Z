package chovysapocalypsemod.init;

import chovysapocalypsemod.client.renderer.AnchovyRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;

@EventBusSubscriber(bus = Bus.MOD, value = Dist.CLIENT)
public class ChovysApocalypseModModEntityRenderers {
   @SubscribeEvent
   public static void registerEntityRenderers(RegisterRenderers event) {
      event.registerEntityRenderer((EntityType)ChovysApocalypseModModEntities.ANCHOVY.get(), AnchovyRenderer::new);
      event.registerEntityRenderer((EntityType)ChovysApocalypseModModEntities.EXPLOSIVEARROWPR.get(), ThrownItemRenderer::new);
   }
}

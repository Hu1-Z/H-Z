package net.mcreator.createstuffadditions.init;

import net.mcreator.createstuffadditions.client.renderer.BrassCubeRRenderer;
import net.mcreator.createstuffadditions.client.renderer.BrassDroneRenderer;
import net.mcreator.createstuffadditions.client.renderer.DrillModuleRenderer;
import net.mcreator.createstuffadditions.client.renderer.FanModuleRenderer;
import net.mcreator.createstuffadditions.client.renderer.LiftedBlockRenderer;
import net.mcreator.createstuffadditions.client.renderer.MagnetModuleRenderer;
import net.mcreator.createstuffadditions.client.renderer.VaultModuleRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;

@EventBusSubscriber(bus = Bus.MOD, value = Dist.CLIENT)
public class CreateSaModEntityRenderers {
   @SubscribeEvent
   public static void registerEntityRenderers(RegisterRenderers event) {
      event.registerEntityRenderer((EntityType)CreateSaModEntities.BRASS_DRONE.get(), BrassDroneRenderer::new);
      event.registerEntityRenderer((EntityType)CreateSaModEntities.DRILL_MODULE.get(), DrillModuleRenderer::new);
      event.registerEntityRenderer((EntityType)CreateSaModEntities.MAGNET_MODULE.get(), MagnetModuleRenderer::new);
      event.registerEntityRenderer((EntityType)CreateSaModEntities.FAN_MODULE.get(), FanModuleRenderer::new);
      event.registerEntityRenderer((EntityType)CreateSaModEntities.VAULT_MODULE.get(), VaultModuleRenderer::new);
      event.registerEntityRenderer((EntityType)CreateSaModEntities.BRASS_CUBE_R.get(), BrassCubeRRenderer::new);
      event.registerEntityRenderer((EntityType)CreateSaModEntities.FLAMETHROWER_PR.get(), ThrownItemRenderer::new);
      event.registerEntityRenderer((EntityType)CreateSaModEntities.FLAMETHROWER_PR_2.get(), ThrownItemRenderer::new);
      event.registerEntityRenderer((EntityType)CreateSaModEntities.LIFTED_BLOCK.get(), LiftedBlockRenderer::new);
   }
}

package net.mcreator.createstuffadditions.init;

import net.mcreator.createstuffadditions.client.particle.SteamCloudParticle;
import net.mcreator.createstuffadditions.client.particle.WaterCloudParticle;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(bus = Bus.MOD, value = Dist.CLIENT)
public class CreateSaModParticles {
   @SubscribeEvent
   public static void registerParticles(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)CreateSaModParticleTypes.WATER_CLOUD.get(), WaterCloudParticle::provider);
      event.registerSpriteSet((ParticleType)CreateSaModParticleTypes.STEAM_CLOUD.get(), SteamCloudParticle::provider);
   }
}

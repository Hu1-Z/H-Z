package com.tacz.guns.client.init;

import com.tacz.guns.client.particle.BulletHoleParticle;
import com.tacz.guns.init.ModParticles;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = "tacz", value = Dist.CLIENT, bus = Bus.MOD)
public class ParticleFactoryRegistry {
   @SubscribeEvent
   public static void onRegisterParticleFactory(RegisterParticleProvidersEvent event) {
      event.registerSpecial((ParticleType)ModParticles.BULLET_HOLE.get(), new BulletHoleParticle.Provider());
   }
}

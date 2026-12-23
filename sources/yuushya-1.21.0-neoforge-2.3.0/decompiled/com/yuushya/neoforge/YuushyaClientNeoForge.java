package com.yuushya.neoforge;

import com.yuushya.YuushyaClient;
import com.yuushya.entity.ChairEntityRender;
import com.yuushya.particle.YuushyaParticleFactory;
import com.yuushya.registries.YuushyaRegistries;
import com.yuushya.registries.YuushyaRegistryConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;

@Mod(value = "yuushya", dist = Dist.CLIENT)
public class YuushyaClientNeoForge {
   public YuushyaClientNeoForge(IEventBus modBus) {
      if (FMLEnvironment.dist.isClient()) {
         modBus.addListener(this::onInitializeClient);
         modBus.addListener(this::onEntityRendererRegister);
         modBus.addListener(this::onParticleFactoryRegistration);
      }
   }

   public void onInitializeClient(FMLClientSetupEvent event) {
      YuushyaClient.onInitializeClient();
   }

   public void onEntityRendererRegister(RegisterRenderers event) {
      event.registerEntityRenderer((EntityType)YuushyaRegistries.CHAIR_ENTITY.get(), ChairEntityRender::new);
   }

   public void onParticleFactoryRegistration(RegisterParticleProvidersEvent event) {
      YuushyaRegistryConfig.YuushyaRawParticleMap
         .values()
         .forEach(
            e -> Minecraft.getInstance()
               .particleEngine
               .register((ParticleType)YuushyaRegistries.PARTICLE_TYPES.get(e.name).get(), spriteSet -> YuushyaParticleFactory.create(e, spriteSet))
         );
   }
}

package frontline.combat.fcp.client.particle;

import frontline.combat.fcp.init.ModParticleTypes;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = "fcp", bus = Bus.MOD, value = Dist.CLIENT)
public class ModParticles {
   @SubscribeEvent
   public static void registerProviders(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)ModParticleTypes.MUZZLE_SMOKE.get(), FCPMuzzleParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticleTypes.MUZZLE_BLOOM.get(), FCPMuzzleParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticleTypes.MUZZLE_FLASH.get(), FCPMuzzleParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticleTypes.MUZZLE_BANG.get(), FCPMuzzleParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticleTypes.MUZZLE_SPARK.get(), FCPMuzzleParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticleTypes.DOWNWASH_DUST.get(), DownwashDustParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticleTypes.GRASS_CLIPPING.get(), GrassClippingParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticleTypes.LEAF_FLECK.get(), GrassClippingParticle.Provider::new);
   }
}

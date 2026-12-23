package com.railwayteam.railways.registry.neoforge;

import com.railwayteam.railways.registry.CRParticleTypes;
import com.simibubi.create.foundation.particle.ICustomParticleData;
import com.simibubi.create.foundation.particle.ICustomParticleDataWithSprite;
import java.util.function.Supplier;
import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CRParticleTypesParticleEntryImpl {
   private static final DeferredRegister<ParticleType<?>> REGISTER = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, "railways");

   public static void register(String id, Supplier<ParticleType<?>> supplier) {
      REGISTER.register(id, supplier);
   }

   public static void register(IEventBus modEventBus) {
      CRParticleTypes.init();
      REGISTER.register(modEventBus);
   }

   @OnlyIn(Dist.CLIENT)
   public static <T extends ParticleOptions> void registerFactory(
      ParticleType<T> object, RegisterParticleProvidersEvent event, ICustomParticleData<T> customParticleData
   ) {
      if (customParticleData instanceof ICustomParticleDataWithSprite<T> withSprite) {
         SpriteParticleRegistration<T> metaFactory = withSprite.getMetaFactory();
         event.registerSpriteSet(object, spriteSet -> metaFactory.create(spriteSet));
      } else {
         event.registerSpecial(object, customParticleData.getFactory());
      }
   }
}

package glitchcore.event.client;

import glitchcore.event.Event;
import java.util.function.BiConsumer;
import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

public class RegisterParticleSpritesEvent extends Event {
   private final BiConsumer<ParticleType<?>, SpriteParticleRegistration<?>> registerSpriteSetFunc;

   public RegisterParticleSpritesEvent(BiConsumer<ParticleType<?>, SpriteParticleRegistration<?>> registerSpriteSetFunc) {
      this.registerSpriteSetFunc = registerSpriteSetFunc;
   }

   public <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type, SpriteParticleRegistration<T> registration) {
      this.registerSpriteSetFunc.accept(type, registration);
   }
}

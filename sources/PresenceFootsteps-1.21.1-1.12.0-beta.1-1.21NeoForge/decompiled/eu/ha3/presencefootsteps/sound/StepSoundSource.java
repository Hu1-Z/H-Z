package eu.ha3.presencefootsteps.sound;

import eu.ha3.presencefootsteps.PresenceFootsteps;
import eu.ha3.presencefootsteps.sound.generator.Locomotion;
import eu.ha3.presencefootsteps.sound.generator.StepSoundGenerator;
import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;

public interface StepSoundSource {
   Optional<StepSoundGenerator> getStepGenerator(SoundEngine var1);

   boolean isStepBlocked();

   final class Container implements StepSoundSource {
      private Locomotion locomotion;
      private Optional<StepSoundGenerator> stepSoundGenerator;
      private final LivingEntity entity;

      public Container(LivingEntity entity) {
         this.entity = entity;
      }

      @Override
      public Optional<StepSoundGenerator> getStepGenerator(SoundEngine engine) {
         Locomotion loco = engine.getIsolator().locomotions().lookup(this.entity);
         if (this.stepSoundGenerator == null || loco != this.locomotion) {
            this.locomotion = loco;
            this.stepSoundGenerator = loco.supplyGenerator(this.entity, engine);
         }

         return this.stepSoundGenerator;
      }

      @Override
      public boolean isStepBlocked() {
         return PresenceFootsteps.getInstance().engine.isEnabledFor(this.entity);
      }
   }
}

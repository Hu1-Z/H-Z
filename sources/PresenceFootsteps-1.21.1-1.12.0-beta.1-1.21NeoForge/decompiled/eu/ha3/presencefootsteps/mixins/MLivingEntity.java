package eu.ha3.presencefootsteps.mixins;

import eu.ha3.presencefootsteps.sound.SoundEngine;
import eu.ha3.presencefootsteps.sound.StepSoundSource;
import eu.ha3.presencefootsteps.sound.generator.StepSoundGenerator;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
abstract class MLivingEntity extends Entity implements StepSoundSource {
   private final StepSoundSource stepSoundSource = new StepSoundSource.Container((LivingEntity)this);

   MLivingEntity() {
      super(null, null);
   }

   @Override
   public Optional<StepSoundGenerator> getStepGenerator(SoundEngine engine) {
      return this.stepSoundSource.getStepGenerator(engine);
   }

   @Override
   public boolean isStepBlocked() {
      return this.stepSoundSource.isStepBlocked();
   }
}

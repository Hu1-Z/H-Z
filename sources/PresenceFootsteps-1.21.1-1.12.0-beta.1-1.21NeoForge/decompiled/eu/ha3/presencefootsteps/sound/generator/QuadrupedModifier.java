package eu.ha3.presencefootsteps.sound.generator;

import eu.ha3.presencefootsteps.sound.State;
import java.util.Random;
import net.minecraft.world.entity.LivingEntity;

public class QuadrupedModifier extends Modifier<TerrestrialStepSoundGenerator> {
   private int hoof = 0;
   private float nextWalkDistanceMultiplier = 0.05F;
   private final Random rand = new Random();

   protected void stepped(TerrestrialStepSoundGenerator generator, LivingEntity ply, State event) {
      if (this.hoof == 0 || this.hoof == 2) {
         this.nextWalkDistanceMultiplier = this.rand.nextFloat();
      }

      this.hoof = (this.hoof + 1) % 3;
      if (event == State.WALK) {
         generator.produceStep(event);
      }
   }

   @Override
   protected float reevaluateDistance(State event, float distance) {
      if (event == State.WALK) {
         float overallMultiplier = 0.925F;
         float ndm = 0.2F;
         float pond = this.nextWalkDistanceMultiplier;
         pond *= pond;
         pond *= 0.2F;
         return this.hoof != 1 && this.hoof != 3 ? distance * (1.0F - pond) * 0.925F : distance * pond * 0.925F;
      } else if (event == State.RUN && this.hoof == 0) {
         return distance * 0.8F;
      } else {
         return event == State.RUN ? distance * 0.3F : distance;
      }
   }
}

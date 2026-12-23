package net.mehvahdjukaar.supplementaries.common.entities.goals;

import net.minecraft.world.entity.Mob;

@Deprecated(forRemoval = true)
public class ManeuverAndShootCannonGoal extends UseCannonBoatGoal {
   public ManeuverAndShootCannonGoal(Mob mob, int a, int b, int minRange, int maxDuration) {
      this(mob, minRange, maxDuration);
   }

   public ManeuverAndShootCannonGoal(Mob mob, int attackIntervalMin, int attackIntervalMax) {
      super(mob, 300, 16, attackIntervalMin, attackIntervalMax, 300);
   }
}

package frontline.combat.fcp.entity.vehicle.Emplacement;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class EmplMk19Entity extends ClampedTurretEntity {
   public EmplMk19Entity(EntityType<EmplMk19Entity> type, Level world) {
      super(type, world);
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, s, dmg) -> this.getSourceAngle(s, 0.4F) * dmg);
   }

   @Override
   protected double[] legOffset() {
      return new double[]{0.5, 0.1, -0.7};
   }

   @Override
   protected boolean needsManualReload() {
      return false;
   }
}

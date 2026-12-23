package frontline.combat.fcp.entity.vehicle.Emplacement;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class EmplTowEntity extends EmplacementEntity {
   @Override
   protected boolean usesInventoryReload() {
      return false;
   }

   public EmplTowEntity(EntityType<EmplTowEntity> type, Level world) {
      super(type, world);
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, s, dmg) -> this.getSourceAngle(s, 0.4F) * dmg);
   }
}

package frontline.combat.fcp.entity.vehicle.Emplacement;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.entity.vehicle.CamoEmplacementEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EmplDshkEntity extends CamoEmplacementEntity {
   private Vec3 lockPos;

   public EmplDshkEntity(EntityType<EmplDshkEntity> type, Level world) {
      super(type, world);
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, s, dmg) -> this.getSourceAngle(s, 0.4F) * dmg);
   }

   public boolean isPushable() {
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      this.tickEmplacementReload(0);
      if (this.lockPos == null) {
         this.lockPos = new Vec3(this.getX(), this.getY(), this.getZ());
      } else if (this.getX() != this.lockPos.x || this.getZ() != this.lockPos.z) {
         this.setPos(this.lockPos.x, this.getY(), this.lockPos.z);
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
      }
   }
}

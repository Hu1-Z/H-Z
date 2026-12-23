package noppes.npcs.ai;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;

public class EntityAIPounceTarget extends Goal {
   private EntityNPCInterface npc;
   private LivingEntity leapTarget;
   private float leapSpeed = 1.3F;

   public EntityAIPounceTarget(EntityNPCInterface leapingEntity) {
      this.npc = leapingEntity;
      this.setFlags(EnumSet.of(Flag.JUMP));
   }

   public boolean canUse() {
      if (!this.npc.onGround()) {
         return false;
      } else {
         this.leapTarget = this.npc.getTarget();
         if (this.leapTarget != null && this.npc.getSensing().hasLineOfSight(this.leapTarget)) {
            return !this.npc.isInRange(this.leapTarget, 4.0) && this.npc.isInRange(this.leapTarget, 8.0) ? this.npc.getRandom().nextInt(5) == 0 : false;
         } else {
            return false;
         }
      }
   }

   public boolean canContinueToUse() {
      return !this.npc.onGround();
   }

   public void start() {
      double varX = this.leapTarget.getX() - this.npc.getX();
      double varY = this.leapTarget.getBoundingBox().minY - this.npc.getBoundingBox().minY;
      double varZ = this.leapTarget.getZ() - this.npc.getZ();
      float varF = (float)Math.sqrt(varX * varX + varZ * varZ);
      float angle = this.getAngleForXYZ(varX, varY, varZ, varF);
      float yaw = (float)(Math.atan2(varX, varZ) * 180.0 / Math.PI);
      Vec3 mo = new Vec3(
         Mth.sin(yaw / 180.0F * (float) Math.PI) * Mth.cos(angle / 180.0F * (float) Math.PI),
         Mth.sin((angle + 1.0F) / 180.0F * (float) Math.PI),
         Mth.cos(yaw / 180.0F * (float) Math.PI) * Mth.cos(angle / 180.0F * (float) Math.PI)
      );
      mo.scale(this.leapSpeed);
      this.npc.setDeltaMovement(mo);
   }

   public float getAngleForXYZ(double varX, double varY, double varZ, double horiDist) {
      float g = 0.1F;
      float var1x = this.leapSpeed * this.leapSpeed;
      double var2 = g * horiDist;
      double var3x = g * horiDist * horiDist + 2.0 * varY * var1x;
      double var4 = var1x * var1x - g * var3x;
      if (var4 < 0.0) {
         return 90.0F;
      }

      float var6 = var1x - (float)Math.sqrt(var4);
      return (float)(Math.atan2(var6, var2) * 180.0 / Math.PI);
   }
}

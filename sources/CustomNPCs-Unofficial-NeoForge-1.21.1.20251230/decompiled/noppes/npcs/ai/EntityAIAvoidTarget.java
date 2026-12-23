package noppes.npcs.ai;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;

public class EntityAIAvoidTarget extends Goal {
   private EntityNPCInterface npc;
   private Entity closestLivingEntity;
   private float distanceFromEntity;
   private float health;
   private Path entityPathEntity;
   private PathNavigation entityPathNavigate;
   private Class targetEntityClass;

   public EntityAIAvoidTarget(EntityNPCInterface par1EntityNPC) {
      this.npc = par1EntityNPC;
      this.distanceFromEntity = this.npc.stats.aggroRange;
      this.health = this.npc.getHealth();
      this.entityPathNavigate = par1EntityNPC.getNavigation();
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      LivingEntity target = this.npc.getTarget();
      if (target == null) {
         return false;
      }

      this.targetEntityClass = target.getClass();
      if (this.targetEntityClass == Player.class) {
         this.closestLivingEntity = this.npc.level().getNearestPlayer(this.npc, this.distanceFromEntity);
         if (this.closestLivingEntity == null) {
            return false;
         }
      } else {
         List var1 = this.npc
            .level()
            .getEntitiesOfClass(this.targetEntityClass, this.npc.getBoundingBox().inflate(this.distanceFromEntity, 3.0, this.distanceFromEntity));
         if (var1.isEmpty()) {
            return false;
         }

         this.closestLivingEntity = (Entity)var1.get(0);
      }

      if (!this.npc.getSensing().hasLineOfSight(this.closestLivingEntity) && this.npc.ais.directLOS) {
         return false;
      }

      Vec3 var2 = DefaultRandomPos.getPosAway(
         this.npc, 16, 7, new Vec3(this.closestLivingEntity.getX(), this.closestLivingEntity.getY(), this.closestLivingEntity.getZ())
      );
      if (var2 != null && var2 != Vec3.ZERO) {
         if (this.closestLivingEntity.distanceToSqr(var2.x, var2.y, var2.z) < this.closestLivingEntity.distanceToSqr(this.npc)) {
            return false;
         }

         this.entityPathEntity = this.entityPathNavigate.createPath(var2.x, var2.y, var2.z, 0);
         return this.entityPathEntity != null;
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      return !this.entityPathNavigate.isDone();
   }

   public void start() {
      this.entityPathNavigate.moveTo(this.entityPathEntity, 1.0);
   }

   public void stop() {
      this.closestLivingEntity = null;
      this.npc.setTarget(null);
   }

   public void tick() {
      if (this.npc.isInRange(this.closestLivingEntity, 7.0)) {
         this.npc.getNavigation().setSpeedModifier(1.2);
      } else {
         this.npc.getNavigation().setSpeedModifier(1.0);
      }
   }
}

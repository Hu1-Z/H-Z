package noppes.npcs.ai;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import noppes.npcs.entity.EntityNPCInterface;

public class EntityAIAttackTarget extends Goal {
   private Level level;
   private EntityNPCInterface npc;
   private LivingEntity entityTarget;
   private int attackTick;
   private Path entityPathEntity;
   private int field_75445_i;
   private BlockPos startPos = BlockPos.ZERO;

   public EntityAIAttackTarget(EntityNPCInterface par1EntityLiving) {
      this.attackTick = 0;
      this.npc = par1EntityLiving;
      this.level = par1EntityLiving.level();
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      LivingEntity entitylivingbase = this.npc.getTarget();
      if (entitylivingbase != null && entitylivingbase.isAlive()) {
         int melee = this.npc.stats.ranged.getMeleeRange();
         if (this.npc.inventory.getProjectile() == null || melee > 0 && this.npc.isInRange(entitylivingbase, melee)) {
            this.entityTarget = entitylivingbase;
            this.entityPathEntity = this.npc.getNavigation().createPath(entitylivingbase, 0);
            return this.entityPathEntity != null;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      this.entityTarget = this.npc.getTarget();
      if (this.entityTarget == null) {
         this.entityTarget = this.npc.getLastHurtByMob();
      }

      if (this.entityTarget == null || !this.entityTarget.isAlive()) {
         return false;
      }

      if (!this.npc.isInRange(this.entityTarget, this.npc.stats.aggroRange)) {
         return false;
      }

      int melee = this.npc.stats.ranged.getMeleeRange();
      return melee > 0 && !this.npc.isInRange(this.entityTarget, melee) ? false : this.isWithinRestriction(this.entityTarget.blockPosition());
   }

   public boolean isWithinRestriction(BlockPos pos) {
      int range = Math.max(this.npc.stats.aggroRange * 2, 64);
      return this.startPos.distSqr(pos) < range * range;
   }

   public void start() {
      this.startPos = this.npc.blockPosition();
      this.npc.getNavigation().moveTo(this.entityPathEntity, 1.3);
      this.field_75445_i = 0;
   }

   public void stop() {
      this.entityPathEntity = null;
      this.entityTarget = null;
      this.npc.getNavigation().stop();
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      this.npc.getLookControl().setLookAt(this.entityTarget, 30.0F, 30.0F);
      if (--this.field_75445_i <= 0) {
         this.field_75445_i = 4 + this.npc.getRandom().nextInt(7);
         this.npc.getNavigation().moveTo(this.entityTarget, 1.3F);
      }

      this.attackTick = Math.max(this.attackTick - 1, 0);
      double y = this.entityTarget.getY();
      if (this.entityTarget.getBoundingBox() != null) {
         y = this.entityTarget.getBoundingBox().minY;
      }

      double distance = this.npc.distanceToSqr(this.entityTarget.getX(), y, this.entityTarget.getZ());
      double range = this.npc.stats.melee.getRange() * this.npc.stats.melee.getRange() + this.entityTarget.getBbWidth();
      double minRange = this.npc.getBbWidth() * 2.0F * this.npc.getBbWidth() * 2.0F + this.entityTarget.getBbWidth();
      if (minRange > range) {
         range = minRange;
      }

      if (distance <= range && (this.npc.canNpcSee(this.entityTarget) || distance < minRange) && this.attackTick <= 0) {
         this.attackTick = this.npc.stats.melee.getDelay();
         this.npc.swing(InteractionHand.MAIN_HAND);
         this.npc.doHurtTarget(this.entityTarget);
      }
   }
}

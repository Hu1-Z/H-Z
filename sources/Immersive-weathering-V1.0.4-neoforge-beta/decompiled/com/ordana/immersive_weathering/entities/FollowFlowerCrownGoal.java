package com.ordana.immersive_weathering.entities;

import com.ordana.immersive_weathering.reg.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class FollowFlowerCrownGoal extends TemptGoal {
   private static final TargetingConditions TEMP_TARGETING = TargetingConditions.forNonCombat().range(10.0).ignoreLineOfSight();
   private final TargetingConditions targetingConditions = TEMP_TARGETING.copy()
      .selector(e -> e.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.FLOWER_CROWN.get()));
   private int calmDown;
   private final double speedModifier;

   public FollowFlowerCrownGoal(PathfinderMob mob, double speed, boolean canScare) {
      super(mob, speed, Ingredient.of(new ItemLike[]{(ItemLike)ModItems.FLOWER_CROWN.get()}), canScare);
      this.speedModifier = speed;
   }

   public boolean canUse() {
      if (this.calmDown > 0) {
         this.calmDown--;
         return false;
      } else {
         this.player = this.mob.level().getNearestPlayer(this.targetingConditions, this.mob);
         return this.player != null;
      }
   }

   public void tick() {
      this.mob.getLookControl().setLookAt(this.player, this.mob.getMaxHeadYRot() + 20, this.mob.getMaxHeadXRot());
      if (this.mob.distanceToSqr(this.player) < 6.25) {
         this.mob.getNavigation().stop();
      } else {
         this.mob.getNavigation().moveTo(this.player.getX(), this.player.getY() + 2.0, this.player.getZ(), this.speedModifier);
      }
   }
}

package chovysapocalypsemod.entity;

import chovysapocalypsemod.init.ChovysApocalypseModModEntities;
import chovysapocalypsemod.init.ChovysApocalypseModModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.MoveControl.Operation;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.fluids.FluidType;

public class AnchovyEntity extends Monster {
   public AnchovyEntity(EntityType<AnchovyEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setNoAi(false);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.moveControl = new MoveControl(this) {
         public void tick() {
            if (AnchovyEntity.this.isInWater()) {
               AnchovyEntity.this.setDeltaMovement(AnchovyEntity.this.getDeltaMovement().add(0.0, 0.005, 0.0));
            }

            if (this.operation == Operation.MOVE_TO && !AnchovyEntity.this.getNavigation().isDone()) {
               double dx = this.wantedX - AnchovyEntity.this.getX();
               double dy = this.wantedY - AnchovyEntity.this.getY();
               double dz = this.wantedZ - AnchovyEntity.this.getZ();
               float f = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
               float f1 = (float)(this.speedModifier * AnchovyEntity.this.getAttribute(Attributes.MOVEMENT_SPEED).getValue());
               AnchovyEntity.this.setYRot(this.rotlerp(AnchovyEntity.this.getYRot(), f, 10.0F));
               AnchovyEntity.this.yBodyRot = AnchovyEntity.this.getYRot();
               AnchovyEntity.this.yHeadRot = AnchovyEntity.this.getYRot();
               if (AnchovyEntity.this.isInWater()) {
                  AnchovyEntity.this.setSpeed((float)AnchovyEntity.this.getAttribute(Attributes.MOVEMENT_SPEED).getValue());
                  float f2 = -((float)(Mth.atan2(dy, (float)Math.sqrt(dx * dx + dz * dz)) * (180.0 / Math.PI)));
                  f2 = Mth.clamp(Mth.wrapDegrees(f2), -85.0F, 85.0F);
                  AnchovyEntity.this.setXRot(this.rotlerp(AnchovyEntity.this.getXRot(), f2, 5.0F));
                  float f3 = Mth.cos(AnchovyEntity.this.getXRot() * (float) (Math.PI / 180.0));
                  AnchovyEntity.this.setZza(f3 * f1);
                  AnchovyEntity.this.setYya((float)(f1 * dy));
               } else {
                  AnchovyEntity.this.setSpeed(f1 * 0.05F);
               }
            } else {
               AnchovyEntity.this.setSpeed(0.0F);
               AnchovyEntity.this.setYya(0.0F);
               AnchovyEntity.this.setZza(0.0F);
            }
         }
      };
   }

   protected PathNavigation createNavigation(Level world) {
      return new WaterBoundPathNavigation(this, world);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector
         .addGoal(
            1,
            new MeleeAttackGoal(this, 1.2, false) {
               protected boolean canPerformAttack(LivingEntity entity) {
                  return this.isTimeToAttack()
                     && this.mob.distanceToSqr(entity) < this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth()
                     && this.mob.getSensing().hasLineOfSight(entity);
               }
            }
         );
      this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1.0));
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this, new Class[0]));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(5, new FloatGoal(this));
   }

   protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource source, boolean recentlyHitIn) {
      super.dropCustomDeathLoot(serverLevel, source, recentlyHitIn);
      this.spawnAtLocation(new ItemStack((ItemLike)ChovysApocalypseModModItems.RAWANCHOVY.get()));
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.generic.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.generic.death"));
   }

   public boolean checkSpawnObstruction(LevelReader world) {
      return world.isUnobstructed(this);
   }

   public boolean canDrownInFluidType(FluidType type) {
      double x = entity.getX();
      double y = entity.getY();
      double z = entity.getZ();
      Level world = entity.level();
      return false;
   }

   public boolean isPushedByFluid() {
      double x = entity.getX();
      double y = entity.getY();
      double z = entity.getZ();
      Level world = entity.level();
      return false;
   }

   public static void init(RegisterSpawnPlacementsEvent event) {
      event.register(
         (EntityType)ChovysApocalypseModModEntities.ANCHOVY.get(),
         SpawnPlacementTypes.IN_WATER,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (entityType, world, reason, pos, random) -> world.getBlockState(pos).is(Blocks.WATER) && world.getBlockState(pos.above()).is(Blocks.WATER),
         net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE
      );
   }

   public static Builder createAttributes() {
      Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
      builder = builder.add(Attributes.MAX_HEALTH, 3.0);
      builder = builder.add(Attributes.ARMOR, 0.0);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 0.0);
      builder = builder.add(Attributes.FOLLOW_RANGE, 16.0);
      builder = builder.add(Attributes.STEP_HEIGHT, 0.6);
      return builder.add(NeoForgeMod.SWIM_SPEED, 0.3);
   }
}

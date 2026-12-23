package net.petemc.mutantszombies.entity;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.petemc.mutantszombies.config.Config;
import net.petemc.mutantszombies.sound.ModSounds;
import org.jetbrains.annotations.NotNull;

public class ZombieBruteEntity extends Monster {
   private int attackTicksLeft;
   private int treeBreakCooldown = 40;

   public ZombieBruteEntity(EntityType<ZombieBruteEntity> type, Level world) {
      super(type, world);
      this.xpReward = 15;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
      this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{ZombieBruteEntity.class}).setAlertOthers(new Class[]{ZombieBruteEntity.class}));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, false));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, true, true));
      this.registerCustomGoals();
   }

   protected void registerCustomGoals() {
   }

   protected void dropCustomDeathLoot(@NotNull ServerLevel level, @NotNull DamageSource damageSource, boolean recentlyHit) {
      super.dropCustomDeathLoot(level, damageSource, recentlyHit);
   }

   public SoundEvent getAmbientSound() {
      return ModSounds.ROAR_SOUND.get();
   }

   public void playStepSound(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
      this.playSound(Objects.requireNonNull((SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.rooted_dirt.step"))), 0.15F, 1.0F);
   }

   @NotNull
   public SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return Objects.requireNonNull((SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.zombie.hurt")));
   }

   @NotNull
   public SoundEvent getDeathSound() {
      return Objects.requireNonNull((SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.zombie.death")));
   }

   public boolean hurt(DamageSource damageSource, float amount) {
      if (damageSource.is(DamageTypes.DROWN)) {
         return false;
      } else {
         return damageSource.is(DamageTypes.WITHER) ? false : super.hurt(damageSource, amount);
      }
   }

   public void lavaHurt() {
      if (this.hurt(this.damageSources().lava(), 4.0F)) {
         this.playSound(SoundEvents.GENERIC_BURN, 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
      }
   }

   public int getAttackAnimationTick() {
      return this.attackTicksLeft;
   }

   public void aiStep() {
      super.aiStep();
      if (this.attackTicksLeft > 0) {
         this.attackTicksLeft--;
      }
   }

   public boolean doHurtTarget(@NotNull Entity target) {
      boolean bl = super.doHurtTarget(target);
      this.attackTicksLeft = 10;
      this.level().broadcastEntityEvent(this, (byte)4);
      this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
      return bl;
   }

   public void handleEntityEvent(byte status) {
      if (status == 4) {
         this.attackTicksLeft = 10;
         this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
      } else {
         super.handleEntityEvent(status);
      }
   }

   public void tick() {
      super.tick();
      if (Config.getZombieBrutesBreakLogsAndLeavesAroundThem()) {
         if (this.treeBreakCooldown > 0) {
            this.treeBreakCooldown--;
         } else if (!this.level().isClientSide) {
            this.treeBreakCooldown = 40;
            AABB box = new AABB(this.position(), this.position());
            box = box.inflate(3.0);
            box = box.inflate(0.0, 1.0, 0.0);
            MutableBlockPos.betweenClosedStream(box)
               .filter(
                  c -> this.level().getBlockState(c).getBlock().toString().contains("leaves")
                     || this.level().getBlockState(c).getBlock().toString().contains("log")
               )
               .forEach(c -> {
                  String blockName = this.level().getBlockState(c).getBlock().toString();
                  if (!blockName.contains("securitycraft") || !blockName.contains("reinforced")) {
                     if (blockName.contains("leaves")) {
                        this.level().destroyBlock(c, false);
                     }

                     if (blockName.contains("log")) {
                        this.level().destroyBlock(c, true);
                     }
                  }
               });
         }
      }
   }

   public static boolean checkZombieBruteSpawnRules(
      EntityType<ZombieBruteEntity> zombieBruteEntityType, ServerLevelAccessor serverLevel, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      return Config.getZombieBrutesSpawnNaturally()
         && !serverLevel.getBiome(pos).is(Biomes.MUSHROOM_FIELDS)
         && serverLevel.getDifficulty() != Difficulty.PEACEFUL
         && Monster.isDarkEnoughToSpawn(serverLevel, pos, random)
         && Mob.checkMobSpawnRules(zombieBruteEntityType, serverLevel, spawnType, pos, random);
   }

   public static Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 100.0)
         .add(Attributes.FOLLOW_RANGE, 25.0)
         .add(Attributes.MOVEMENT_SPEED, 0.21)
         .add(Attributes.ATTACK_DAMAGE, 16.0)
         .add(Attributes.ARMOR, 16.0)
         .add(Attributes.ATTACK_KNOCKBACK, 1.5)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }
}

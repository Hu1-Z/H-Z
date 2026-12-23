package net.mehvahdjukaar.supplementaries.common.entities;

import net.mehvahdjukaar.supplementaries.common.entities.controllers.BoatMoveController;
import net.mehvahdjukaar.supplementaries.common.entities.controllers.BoatPathNavigation;
import net.mehvahdjukaar.supplementaries.common.entities.controllers.LookControlWithSpyglass;
import net.mehvahdjukaar.supplementaries.common.entities.data.LivingEntityTamableAttachment;
import net.mehvahdjukaar.supplementaries.common.entities.goals.AbandonShipGoal;
import net.mehvahdjukaar.supplementaries.common.entities.goals.BoardBoatGoal;
import net.mehvahdjukaar.supplementaries.common.entities.goals.IAmTheCaptainGoal;
import net.mehvahdjukaar.supplementaries.common.entities.goals.MeleeAttackGoalWhenInRange;
import net.mehvahdjukaar.supplementaries.common.entities.goals.PlundererLookAtPlayerGoal;
import net.mehvahdjukaar.supplementaries.common.entities.goals.PlundererNearestAttackableTargetGoal;
import net.mehvahdjukaar.supplementaries.common.entities.goals.UseCannonBlockGoal;
import net.mehvahdjukaar.supplementaries.common.entities.goals.UseCannonBoatGoal;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.raid.Raider.HoldGroundAttackGoal;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class PlundererEntity extends AbstractIllager implements InventoryCarrier, ISpyglassMob {
   protected static final EntityDataAccessor<Boolean> USING_SPYGLASS = SynchedEntityData.defineId(PlundererEntity.class, EntityDataSerializers.BOOLEAN);
   protected static final EntityDataAccessor<CompoundTag> DATA_SHOULDER_LEFT = SynchedEntityData.defineId(
      PlundererEntity.class, EntityDataSerializers.COMPOUND_TAG
   );
   protected static final EntityDataAccessor<CompoundTag> DATA_SHOULDER_RIGHT = SynchedEntityData.defineId(
      PlundererEntity.class, EntityDataSerializers.COMPOUND_TAG
   );
   private static final float PARROT_CHANE = 0.2F;
   private static final int INVENTORY_SIZE = 5;
   private static final int SLOT_OFFSET = 300;
   private final SimpleContainer inventory = new SimpleContainer(5);
   private final BoatMoveController boatController;
   private final MoveControl defaultController;
   private BoatPathNavigation boatNavigation;
   private PathNavigation defaultNavigation;
   private float timeEntitySatOnShoulder = 0.0F;
   private BlockPos lastKnownCannonPos = null;

   public PlundererEntity(EntityType<? extends PlundererEntity> entityType, Level level) {
      super(entityType, level);
      this.boatController = new BoatMoveController(this);
      this.defaultController = this.moveControl;
      this.lookControl = new LookControlWithSpyglass(this);
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.35F)
         .add(Attributes.MAX_HEALTH, 24.0)
         .add(Attributes.ATTACK_DAMAGE, 6.0)
         .add(Attributes.FOLLOW_RANGE, 12.0);
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return this.getTarget() instanceof Player ? false : super.removeWhenFarAway(distanceToClosestPlayer);
   }

   public void setLastKnownCannonPos(BlockPos lastKnownCannonPos) {
      this.lastKnownCannonPos = lastKnownCannonPos;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new UseCannonBoatGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{Raider.class}).setAlertOthers(new Class[0]));
      this.goalSelector.addGoal(2, new HoldGroundAttackGoal(this, this, 10.0F));
      this.goalSelector.addGoal(2, new BoardBoatGoal(this, 1.0, 200));
      this.targetSelector.addGoal(2, new PlundererNearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
      this.goalSelector.addGoal(3, new AbandonShipGoal(this));
      this.goalSelector.addGoal(3, new UseCannonBlockGoal(this, 1.0, 20));
      this.goalSelector.addGoal(4, new MeleeAttackGoalWhenInRange(this, 1.0, false));
      this.goalSelector.addGoal(6, new IAmTheCaptainGoal(this));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6) {
         public boolean canContinueToUse() {
            return super.canContinueToUse();
         }

         public boolean canUse() {
            return super.canUse();
         }
      });
      this.goalSelector.addGoal(9, new PlundererLookAtPlayerGoal(this, Player.class, 1.0F));
      this.goalSelector.addGoal(10, new PlundererLookAtPlayerGoal(this, Mob.class));
   }

   public void setNoActionTime(int idleTime) {
      super.setNoActionTime(idleTime);
   }

   protected void customServerAiStep() {
      this.updateBoatControls();
      super.customServerAiStep();
   }

   private void updateBoatControls() {
      boolean driving = this.getControlledVehicle() instanceof Boat;
      PathNavigation wantedNavigation = driving ? this.boatNavigation : this.defaultNavigation;
      if (this.navigation != wantedNavigation) {
         this.navigation.stop();
         this.navigation = wantedNavigation;
         this.moveControl = driving ? this.boatController : this.defaultController;
      }
   }

   protected PathNavigation createNavigation(Level level) {
      this.boatNavigation = new BoatPathNavigation(this, level);
      this.defaultNavigation = super.createNavigation(level);
      return this.defaultNavigation;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(USING_SPYGLASS, false);
      builder.define(DATA_SHOULDER_LEFT, new CompoundTag());
      builder.define(DATA_SHOULDER_RIGHT, new CompoundTag());
   }

   @Override
   public boolean isUsingSpyglass() {
      return (Boolean)this.entityData.get(USING_SPYGLASS);
   }

   @Override
   public void setUsingSpyglass(boolean using) {
      this.entityData.set(USING_SPYGLASS, using);
   }

   public IllagerArmPose getArmPose() {
      if (this.isUsingSpyglass()) {
         return IllagerArmPose.NEUTRAL;
      } else {
         return this.isAggressive() ? IllagerArmPose.ATTACKING : IllagerArmPose.CROSSED;
      }
   }

   public boolean checkSpawnObstruction(LevelReader level) {
      return super.checkSpawnObstruction(level);
   }

   public boolean checkSpawnRules(LevelAccessor level, MobSpawnType reason) {
      return super.checkSpawnRules(level, reason);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      RegistryAccess ra = this.registryAccess();
      this.writeInventoryToTag(compound, ra);
      if (!this.getShoulderEntityLeft().isEmpty()) {
         compound.put("ShoulderEntityLeft", this.getShoulderEntityLeft());
      }

      if (!this.getShoulderEntityRight().isEmpty()) {
         compound.put("ShoulderEntityRight", this.getShoulderEntityRight());
      }
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      RegistryAccess ra = this.registryAccess();
      this.readInventoryFromTag(compound, ra);
      this.setCanPickUpLoot(true);
      if (compound.contains("ShoulderEntityLeft", 10)) {
         this.setShoulderEntityLeft(compound.getCompound("ShoulderEntityLeft"));
      }

      if (compound.contains("ShoulderEntityRight", 10)) {
         this.setShoulderEntityRight(compound.getCompound("ShoulderEntityRight"));
      }
   }

   public float getWalkTargetValue(BlockPos pos, LevelReader level) {
      return 0.0F;
   }

   public int getMaxSpawnClusterSize() {
      return 1;
   }

   protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD));
   }

   protected void enchantSpawnedWeapon(ServerLevelAccessor level, RandomSource random, DifficultyInstance difficulty) {
      super.enchantSpawnedWeapon(level, random, difficulty);
      if (random.nextInt(300) == 0) {
         ItemStack itemStack = this.getMainHandItem();
         if (itemStack.is(Items.GOLDEN_SWORD)) {
            EnchantmentHelper.enchantItemFromProvider(
               itemStack, level.registryAccess(), VanillaEnchantmentProviders.RAID_VINDICATOR_POST_WAVE_5, difficulty, random
            );
         }
      }
   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)ModSounds.PLUNDERER_AMBIENT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)ModSounds.PLUNDERER_DEATH.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return (SoundEvent)ModSounds.PLUNDERER_HURT.get();
   }

   public SoundEvent getCelebrateSound() {
      return (SoundEvent)ModSounds.PLUNDERER_CELEBRATE.get();
   }

   public SimpleContainer getInventory() {
      return this.inventory;
   }

   public SlotAccess getSlot(int slot) {
      int i = slot - 300;
      return i >= 0 && i < this.inventory.getContainerSize() ? SlotAccess.forContainer(this.inventory, i) : super.getSlot(slot);
   }

   public void applyRaidBuffs(ServerLevel level, int wave, boolean unused) {
      Raid raid = this.getCurrentRaid();
      ItemStack sword = new ItemStack(Items.GOLDEN_SWORD);
      if (this.random.nextFloat() <= raid.getEnchantOdds()) {
         ResourceKey<EnchantmentProvider> provider = wave > raid.getNumGroups(Difficulty.NORMAL)
            ? VanillaEnchantmentProviders.RAID_VINDICATOR_POST_WAVE_5
            : VanillaEnchantmentProviders.RAID_VINDICATOR;
         EnchantmentHelper.enchantItemFromProvider(
            sword, level.registryAccess(), provider, level.getCurrentDifficultyAt(this.blockPosition()), this.getRandom()
         );
      }

      this.setItemSlot(EquipmentSlot.MAINHAND, sword);
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData
   ) {
      RandomSource randomSource = level.getRandom();
      this.populateDefaultEquipmentSlots(randomSource, difficulty);
      this.populateDefaultEquipmentEnchantments(level, randomSource, difficulty);
      spawnGroupData = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
      if (level.getRandom().nextFloat() < 0.2F) {
         Parrot parrot = (Parrot)EntityType.PARROT.create(this.level());
         if (parrot != null) {
            parrot.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
            parrot.finalizeSpawn(level, difficulty, spawnType, null);
            this.setEntityOnShoulder(parrot);
         }
      }

      return spawnGroupData;
   }

   public CompoundTag getShoulderEntityLeft() {
      return (CompoundTag)this.entityData.get(DATA_SHOULDER_LEFT);
   }

   protected void setShoulderEntityLeft(CompoundTag entityCompound) {
      this.entityData.set(DATA_SHOULDER_LEFT, entityCompound);
   }

   public CompoundTag getShoulderEntityRight() {
      return (CompoundTag)this.entityData.get(DATA_SHOULDER_RIGHT);
   }

   protected void setShoulderEntityRight(CompoundTag entityCompound) {
      this.entityData.set(DATA_SHOULDER_RIGHT, entityCompound);
   }

   public boolean setEntityOnShoulder(LivingEntity parrot) {
      CompoundTag compoundTag = new CompoundTag();
      parrot.saveAsPassenger(compoundTag);
      float leftChance = this.getMainArm() == HumanoidArm.RIGHT ? 0.8F : 0.2F;
      if (this.setEntityOnShoulder(compoundTag, this.random.nextFloat() < leftChance)) {
         parrot.discard();
         return true;
      } else {
         return false;
      }
   }

   public boolean setEntityOnShoulder(CompoundTag entityCompound, boolean leftFirst) {
      boolean success = false;
      if (leftFirst) {
         if (this.getShoulderEntityLeft().isEmpty()) {
            this.setShoulderEntityLeft(entityCompound);
            success = true;
         } else if (this.getShoulderEntityRight().isEmpty()) {
            this.setShoulderEntityRight(entityCompound);
            success = true;
         }
      } else if (this.getShoulderEntityRight().isEmpty()) {
         this.setShoulderEntityRight(entityCompound);
         success = true;
      } else if (this.getShoulderEntityLeft().isEmpty()) {
         this.setShoulderEntityLeft(entityCompound);
         success = true;
      }

      if (success) {
         this.timeEntitySatOnShoulder = (float)this.level().getGameTime();
      }

      return success;
   }

   public void aiStep() {
      super.aiStep();
      this.playShoulderEntityAmbientSound(this.getShoulderEntityLeft());
      this.playShoulderEntityAmbientSound(this.getShoulderEntityRight());
      if (!this.level().isClientSide && (this.fallDistance > 1.5F || this.isUnderWater()) || this.isSleeping() || this.isInPowderSnow) {
         this.removeEntitiesOnShoulder();
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      boolean didHurt = super.hurt(source, amount);
      if (didHurt && !this.level().isClientSide) {
         this.removeEntitiesOnShoulder();
      }

      return didHurt;
   }

   protected void removeEntitiesOnShoulder() {
      if (this.timeEntitySatOnShoulder + 20.0F < (float)this.level().getGameTime()) {
         this.respawnEntityOnShoulder(this.getShoulderEntityLeft());
         this.setShoulderEntityLeft(new CompoundTag());
         this.respawnEntityOnShoulder(this.getShoulderEntityRight());
         this.setShoulderEntityRight(new CompoundTag());
      }
   }

   private void respawnEntityOnShoulder(CompoundTag entityCompound) {
      if (!this.level().isClientSide && !entityCompound.isEmpty()) {
         EntityType.create(entityCompound, this.level()).ifPresent(entity -> {
            LivingEntityTamableAttachment tamable = (LivingEntityTamableAttachment)ModData.LIVING_TAMABLE.getOrCreate(entity);
            tamable.setOwner(this);
            entity.setPos(this.getX(), this.getY() + 0.7F, this.getZ());
            ((ServerLevel)this.level()).addWithUUID(entity);
         });
      }
   }

   private void playShoulderEntityAmbientSound(@Nullable CompoundTag entityCompound) {
      if (entityCompound != null && (!entityCompound.contains("Silent") || !entityCompound.getBoolean("Silent")) && this.level().random.nextInt(200) == 0) {
         String string = entityCompound.getString("id");
         EntityType.byString(string)
            .filter(entityType -> entityType == EntityType.PARROT)
            .ifPresent(
               entityType -> {
                  if (!Parrot.imitateNearbyMobs(this.level(), this)) {
                     this.level()
                        .playSound(
                           null,
                           this.getX(),
                           this.getY(),
                           this.getZ(),
                           Parrot.getAmbient(this.level(), this.level().random),
                           this.getSoundSource(),
                           1.0F,
                           Parrot.getPitch(this.level().random)
                        );
                  }
               }
            );
      }
   }
}

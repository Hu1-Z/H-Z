package net.mehvahdjukaar.supplementaries.common.entities;

import java.util.EnumSet;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.entities.goals.EquipAndRangeAttackGoal;
import net.mehvahdjukaar.supplementaries.common.entities.goals.ShowWaresGoal;
import net.mehvahdjukaar.supplementaries.common.entities.trades.ModVillagerTrades;
import net.mehvahdjukaar.supplementaries.common.inventories.RedMerchantMenu;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundSyncTradesPacket;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RedMerchantEntity extends AbstractVillager implements RangedAttackMob {
   @Nullable
   private BlockPos wanderTarget;
   private int despawnDelay;
   private int attackCooldown = 0;

   public RedMerchantEntity(EntityType<? extends RedMerchantEntity> type, Level world) {
      super(type, world);
   }

   public RedMerchantEntity(Level world) {
      this(ModEntities.RED_MERCHANT.get(), world);
   }

   public int getAttackCooldown() {
      return this.attackCooldown;
   }

   public void setAttackCooldown(int attackCooldown) {
      this.attackCooldown = attackCooldown;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new EquipAndRangeAttackGoal(this, 0.35, 60, 10, 20, 15.0F, new ItemStack((ItemLike)ModRegistry.BOMB_ITEM.get())));
      this.targetSelector
         .addGoal(
            1, new NearestAttackableTargetGoal(this, Mob.class, 8, true, false, mob -> mob instanceof Raider || mob instanceof Zombie || mob instanceof Zoglin)
         );
      this.goalSelector.addGoal(3, new TradeWithPlayerGoal(this));
      this.goalSelector.addGoal(3, new LookAtTradingPlayerGoal(this));
      this.goalSelector.addGoal(3, new AvoidEntityGoal(this, Zombie.class, 6.0F, 0.5, 0.5));
      this.goalSelector.addGoal(3, new AvoidEntityGoal(this, Vex.class, 8.0F, 0.5, 0.5));
      this.goalSelector.addGoal(3, new AvoidEntityGoal(this, Creeper.class, 8.0F, 0.5, 0.5));
      this.goalSelector.addGoal(3, new AvoidEntityGoal(this, Raider.class, 11.0F, 0.5, 0.5));
      this.goalSelector.addGoal(3, new AvoidEntityGoal(this, Zoglin.class, 8.0F, 0.5, 0.5));
      this.goalSelector.addGoal(4, new ShowWaresGoal(this, 400, 1600));
      this.goalSelector.addGoal(4, new RedMerchantEntity.MoveToGoal(this, 2.0, 0.35));
      this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.35));
      this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.35));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
   }

   @Nullable
   public AgeableMob getBreedOffspring(ServerLevel world, AgeableMob entity) {
      return null;
   }

   public boolean showProgressBar() {
      return false;
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      if (itemstack.getItem() != Items.VILLAGER_SPAWN_EGG && this.isAlive() && !this.isTrading() && !this.isBaby()) {
         if (hand == InteractionHand.MAIN_HAND) {
            player.awardStat(Stats.TALKED_TO_VILLAGER);
         }

         Level level = this.level();
         if (!level.isClientSide && !this.getOffers().isEmpty()) {
            this.setTradingPlayer(player);
            this.openTradingScreen(player, this.getDisplayName(), 1);
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return super.mobInteract(player, hand);
      }
   }

   public void updateTrades() {
      MerchantOffers merchantoffers = this.getOffers();
      this.addOffersFromItemListings(merchantoffers, ModVillagerTrades.getRedMerchantTrades(this.registryAccess()), 7);
   }

   public void openTradingScreen(Player player, Component name, int level) {
      if (player instanceof ServerPlayer serverPlayer) {
         PlatHelper.openCustomMenu(serverPlayer, new SimpleMenuProvider((i, p, m) -> new RedMerchantMenu(i, p, this), name), buf -> {});
         if (serverPlayer.containerMenu instanceof RedMerchantMenu) {
            MerchantOffers merchantoffers = this.getOffers();
            if (!merchantoffers.isEmpty()) {
               NetworkHelper.sendToClientPlayer(
                  serverPlayer,
                  new ClientBoundSyncTradesPacket(
                     serverPlayer.containerMenu.containerId, merchantoffers, level, this.getVillagerXp(), this.showProgressBar(), this.canRestock()
                  )
               );
            }
         }
      }
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("DespawnDelay", this.despawnDelay);
      if (this.wanderTarget != null) {
         compound.put("WanderTarget", NbtUtils.writeBlockPos(this.wanderTarget));
      }
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("DespawnDelay", 99)) {
         this.despawnDelay = compound.getInt("DespawnDelay");
      }

      NbtUtils.readBlockPos(compound, "wander_target").ifPresent(blockPos -> this.wanderTarget = blockPos);
      this.setAge(Math.max(0, this.getAge()));
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected void rewardTradeXp(MerchantOffer merchantOffer) {
      if (merchantOffer.shouldRewardExp()) {
         int i = 3 + this.random.nextInt(4);
         this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), i));
      }
   }

   protected SoundEvent getAmbientSound() {
      return this.isTrading() ? SoundEvents.WANDERING_TRADER_TRADE : SoundEvents.WANDERING_TRADER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundEvents.WANDERING_TRADER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.WANDERING_TRADER_DEATH;
   }

   protected SoundEvent getDrinkingSound(ItemStack stack) {
      Item item = stack.getItem();
      return item == Items.MILK_BUCKET ? SoundEvents.WANDERING_TRADER_DRINK_MILK : SoundEvents.WANDERING_TRADER_DRINK_POTION;
   }

   protected SoundEvent getTradeUpdatedSound(boolean isYesSound) {
      return isYesSound ? SoundEvents.WANDERING_TRADER_YES : SoundEvents.WANDERING_TRADER_NO;
   }

   public SoundEvent getNotifyTradeSound() {
      return SoundEvents.WANDERING_TRADER_YES;
   }

   public int getDespawnDelay() {
      return this.despawnDelay;
   }

   public void setDespawnDelay(int i) {
      this.despawnDelay = i;
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide) {
         if (this.attackCooldown > 0) {
            this.attackCooldown--;
         }

         this.maybeDespawn();
      }
   }

   private void maybeDespawn() {
      if (this.despawnDelay > 0 && !this.isTrading() && --this.despawnDelay == 0) {
         this.remove(RemovalReason.DISCARDED);
      }
   }

   @Nullable
   private BlockPos getWanderTarget() {
      return this.wanderTarget;
   }

   public void setWanderTarget(@Nullable BlockPos pos) {
      this.wanderTarget = pos;
   }

   public void performRangedAttack(LivingEntity target, float power) {
      Vec3 vector3d = target.getDeltaMovement();
      double d0 = target.getX() + vector3d.x - this.getX();
      double d1 = target.getEyeY() - 3.5 - this.getY();
      double d2 = target.getZ() + vector3d.z - this.getZ();
      float f = Mth.sqrt((float)(d0 * d0 + d2 * d2));
      Level level = this.level();
      BombEntity bomb = new BombEntity(level, this, BombEntity.BombType.NORMAL);
      bomb.shoot(d0, d1 + f * 0.24F, d2, 1.25F, 0.9F);
      if (!this.isSilent()) {
         level.playSound(
            null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_THROW, this.getSoundSource(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F
         );
      }

      level.addFreshEntity(bomb);
   }

   protected float getDamageAfterMagicAbsorb(DamageSource source, float amount) {
      amount = super.getDamageAfterMagicAbsorb(source, amount);
      if (source.getEntity() == this) {
         amount = 0.0F;
      }

      if (source.is(DamageTypeTags.IS_EXPLOSION)) {
         amount = (float)(amount * 0.2);
      }

      return amount;
   }

   class MoveToGoal extends Goal {
      final RedMerchantEntity trader;
      final double stopDistance;
      final double speedModifier;

      MoveToGoal(RedMerchantEntity redMerchantEntity, double v, double v1) {
         this.trader = redMerchantEntity;
         this.stopDistance = v;
         this.speedModifier = v1;
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public void stop() {
         this.trader.setWanderTarget(null);
         RedMerchantEntity.this.navigation.stop();
      }

      public boolean canUse() {
         BlockPos blockpos = this.trader.getWanderTarget();
         return blockpos != null && this.isTooFarAway(blockpos, this.stopDistance);
      }

      public void tick() {
         BlockPos blockpos = this.trader.getWanderTarget();
         if (blockpos != null && RedMerchantEntity.this.navigation.isDone()) {
            if (this.isTooFarAway(blockpos, 10.0)) {
               Vec3 vector3d = new Vec3(blockpos.getX() - this.trader.getX(), blockpos.getY() - this.trader.getY(), blockpos.getZ() - this.trader.getZ())
                  .normalize();
               Vec3 vector3d1 = vector3d.scale(10.0).add(this.trader.getX(), this.trader.getY(), this.trader.getZ());
               RedMerchantEntity.this.navigation.moveTo(vector3d1.x, vector3d1.y, vector3d1.z, this.speedModifier);
            } else {
               RedMerchantEntity.this.navigation.moveTo(blockpos.getX(), blockpos.getY(), blockpos.getZ(), this.speedModifier);
            }
         }
      }

      private boolean isTooFarAway(BlockPos pos, double v) {
         return !pos.closerToCenterThan(this.trader.position(), v);
      }
   }
}

package com.tryken.trydeas_meleez.entity;

import com.tryken.trydeas_meleez.weapon.ModWeaponsGeckolib;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class TomahawkProjectileEntity extends AbstractArrow implements ItemSupplier {
   private static final EntityDataAccessor<Byte> ID_LOYALTY = SynchedEntityData.defineId(TomahawkProjectileEntity.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Boolean> ID_FOIL = SynchedEntityData.defineId(TomahawkProjectileEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(
      TomahawkProjectileEntity.class, EntityDataSerializers.ITEM_STACK
   );
   private boolean dealtDamage;
   public int clientSideReturnTickCount;

   public TomahawkProjectileEntity(EntityType<? extends TomahawkProjectileEntity> entityType, Level level) {
      super(entityType, level);
   }

   public TomahawkProjectileEntity(Level level, LivingEntity shooter, ItemStack stack) {
      super((EntityType)ModEntities.TOMAHAWK.get(), shooter, level, stack, null);
      this.entityData.set(DATA_ITEM_STACK, stack.copy());
      int loyalty = 0;

      try {
         Reference<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOYALTY);
         loyalty = EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
      } catch (Exception var6) {
      }

      this.entityData.set(ID_LOYALTY, (byte)loyalty);
      this.entityData.set(ID_FOIL, stack.hasFoil());
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ID_LOYALTY, (byte)0);
      builder.define(ID_FOIL, false);
      builder.define(DATA_ITEM_STACK, ItemStack.EMPTY);
   }

   public void tick() {
      if (this.inGroundTime > 4) {
         this.dealtDamage = true;
      }

      Entity owner = this.getOwner();
      int loyalty = (Byte)this.entityData.get(ID_LOYALTY);
      if (loyalty > 0 && (this.dealtDamage || this.isNoPhysics()) && owner != null) {
         if (!this.isAcceptableReturnOwner()) {
            if (!this.level().isClientSide && this.pickup == Pickup.ALLOWED) {
               this.spawnAtLocation(this.getPickupItem(), 0.1F);
            }

            this.discard();
         } else {
            this.setNoPhysics(true);
            Vec3 vec3 = owner.getEyePosition().subtract(this.position());
            this.setPosRaw(this.getX(), this.getY() + vec3.y * 0.015 * loyalty, this.getZ());
            if (this.level().isClientSide) {
               this.yOld = this.getY();
            }

            double speed = 0.05 * loyalty;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(vec3.normalize().scale(speed)));
            if (this.clientSideReturnTickCount == 0) {
               this.playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
            }

            this.clientSideReturnTickCount++;
         }
      }

      super.tick();
   }

   private boolean isAcceptableReturnOwner() {
      Entity owner = this.getOwner();
      return owner != null && owner.isAlive() ? !(owner instanceof ServerPlayer serverPlayer && serverPlayer.isSpectator()) : false;
   }

   public ItemStack getItem() {
      ItemStack stack = (ItemStack)this.entityData.get(DATA_ITEM_STACK);
      return stack.isEmpty() ? new ItemStack((ItemLike)ModWeaponsGeckolib.TOMAHAWK.get()) : stack;
   }

   protected ItemStack getDefaultPickupItem() {
      return this.getItem().copy();
   }

   public boolean isFoil() {
      return (Boolean)this.entityData.get(ID_FOIL);
   }

   public boolean isInGround() {
      return this.inGround;
   }

   @Nullable
   protected EntityHitResult findHitEntity(Vec3 start, Vec3 end) {
      return this.dealtDamage ? null : super.findHitEntity(start, end);
   }

   protected void onHitEntity(EntityHitResult result) {
      Entity target = result.getEntity();
      ItemStack stack = this.getItem();
      float damage = 8.0F;
      if (stack.getItem() instanceof TieredItem tieredItem) {
         damage = 1.0F + tieredItem.getTier().getAttackDamageBonus();
      }

      Entity owner = this.getOwner();
      DamageSource damageSource = this.damageSources().trident(this, (Entity)(owner == null ? this : owner));
      this.dealtDamage = true;
      SoundEvent sound = SoundEvents.TRIDENT_HIT;
      if (target.hurt(damageSource, damage)) {
         if (target.getType() == EntityType.ENDERMAN) {
            return;
         }

         if (target instanceof LivingEntity livingTarget) {
            if (owner instanceof LivingEntity livingOwner && this.level() instanceof ServerLevel serverLevel) {
               EnchantmentHelper.doPostAttackEffects(serverLevel, livingTarget, damageSource);
            }

            this.doPostHurtEffects(livingTarget);
         }
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
      float volume = 1.0F;
      if (this.level() instanceof ServerLevel serverLevel && serverLevel.isThundering() && this.isChanneling()) {
         BlockPos blockPos = target.blockPosition();
         if (this.level().canSeeSky(blockPos)) {
            LightningBolt lightning = (LightningBolt)EntityType.LIGHTNING_BOLT.create(this.level());
            if (lightning != null) {
               lightning.moveTo(Vec3.atBottomCenterOf(blockPos));
               lightning.setCause(owner instanceof ServerPlayer serverPlayer ? serverPlayer : null);
               this.level().addFreshEntity(lightning);
               sound = (SoundEvent)SoundEvents.TRIDENT_THUNDER.value();
               volume = 5.0F;
            }
         }
      }

      this.playSound(sound, volume, 1.0F);
   }

   public boolean isChanneling() {
      try {
         Reference<Enchantment> holder = this.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.CHANNELING);
         return EnchantmentHelper.getItemEnchantmentLevel(holder, this.getItem()) > 0;
      } catch (Exception ignored) {
         return false;
      }
   }

   protected boolean tryPickup(Player player) {
      return super.tryPickup(player) || this.isNoPhysics() && this.ownedBy(player) && player.getInventory().add(this.getPickupItem());
   }

   protected SoundEvent getDefaultHitGroundSoundEvent() {
      return SoundEvents.TRIDENT_HIT_GROUND;
   }

   public void playerTouch(Player player) {
      if (this.ownedBy(player) || this.getOwner() == null) {
         super.playerTouch(player);
      }
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Tomahawk", 10)) {
         ItemStack stack = ItemStack.parse(this.registryAccess(), tag.getCompound("Tomahawk"))
            .orElse(new ItemStack((ItemLike)ModWeaponsGeckolib.TOMAHAWK.get()));
         this.entityData.set(DATA_ITEM_STACK, stack);
         int loyalty = 0;

         try {
            Reference<Enchantment> holder = this.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOYALTY);
            loyalty = EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
         } catch (Exception var5) {
         }

         this.entityData.set(ID_LOYALTY, (byte)loyalty);
         this.entityData.set(ID_FOIL, stack.hasFoil());
      }

      this.dealtDamage = tag.getBoolean("DealtDamage");
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.put("Tomahawk", this.getItem().save(this.registryAccess()));
      tag.putBoolean("DealtDamage", this.dealtDamage);
   }

   public void tickDespawn() {
      int loyalty = (Byte)this.entityData.get(ID_LOYALTY);
      if (this.pickup != Pickup.ALLOWED || loyalty <= 0) {
         super.tickDespawn();
      }
   }

   protected float getWaterInertia() {
      return 0.99F;
   }

   public boolean shouldRender(double x, double y, double z) {
      return true;
   }
}

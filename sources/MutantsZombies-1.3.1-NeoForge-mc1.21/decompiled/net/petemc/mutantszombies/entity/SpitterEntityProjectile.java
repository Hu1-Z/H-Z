package net.petemc.mutantszombies.entity;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

public class SpitterEntityProjectile extends AbstractArrow implements ItemSupplier {
   public SpitterEntityProjectile(EntityType<? extends SpitterEntityProjectile> type, Level world) {
      super(type, world);
      this.setBaseDamage(3.0);
   }

   public SpitterEntityProjectile(LivingEntity entity, Level level) {
      super(ModEntities.SPITTER_PROJECTILE.get(), entity, level, new ItemStack(Items.SLIME_BALL), null);
      this.setBaseDamage(3.0);
   }

   public SpitterEntityProjectile(
      EntityType<? extends SpitterEntityProjectile> type,
      double x,
      double y,
      double z,
      Level level,
      ItemStack pickupItemStack,
      @Nullable ItemStack firedFromWeapon
   ) {
      super(ModEntities.SPITTER_PROJECTILE.get(), x, y, z, level, pickupItemStack, null);
      this.setBaseDamage(3.0);
   }

   @NotNull
   protected SoundEvent getDefaultHitGroundSoundEvent() {
      return SoundEvents.SLIME_BLOCK_PLACE;
   }

   protected void onHitEntity(@NotNull EntityHitResult entityHitResult) {
      super.onHitEntity(entityHitResult);
      if (entityHitResult.getEntity() instanceof LivingEntity livingEntity && !livingEntity.hasEffect(MobEffects.POISON)) {
         livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
      }
   }

   protected void onHitBlock(@NotNull BlockHitResult pResult) {
      super.onHitBlock(pResult);
      this.setSoundEvent(SoundEvents.SLIME_BLOCK_PLACE);
   }

   @NotNull
   protected ItemStack getDefaultPickupItem() {
      return new ItemStack(Items.SLIME_BALL);
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   public ItemStack getItem() {
      return new ItemStack(Items.SLIME_BALL);
   }
}

package net.mehvahdjukaar.supplementaries.common.block.dispenser;

import net.mehvahdjukaar.moonlight.api.util.DispenserHelper.AdditionalDispenserBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

abstract class ProjectileBehavior extends AdditionalDispenserBehavior {
   protected ProjectileBehavior(Item item) {
      super(item);
   }

   protected InteractionResultHolder<ItemStack> customBehavior(BlockSource source, ItemStack stack) {
      Level world = source.level();
      Position dispensePosition = DispenserBlock.getDispensePosition(source);
      Direction direction = (Direction)source.state().getValue(DispenserBlock.FACING);
      BlockPos frontPos = source.pos().relative(direction);
      if (!world.getBlockState(frontPos).getCollisionShape(world, frontPos).isEmpty()) {
         return InteractionResultHolder.fail(stack);
      }

      Projectile projectileEntity = this.getProjectileEntity(source, dispensePosition, stack);
      projectileEntity.shoot(
         direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), this.getProjectileVelocity(), this.getProjectileInaccuracy()
      );
      world.addFreshEntity(projectileEntity);
      stack.shrink(1);
      return InteractionResultHolder.success(stack);
   }

   protected void playSound(BlockSource source, boolean success) {
      Vec3 center = source.center();
      source.level()
         .playSound(
            null,
            center.x() + 0.5,
            center.y() + 0.5,
            center.z() + 0.5,
            this.getSound(),
            SoundSource.NEUTRAL,
            0.5F,
            0.4F / (source.level().getRandom().nextFloat() * 0.4F + 0.8F)
         );
   }

   protected abstract SoundEvent getSound();

   protected abstract Projectile getProjectileEntity(BlockSource var1, Position var2, ItemStack var3);

   protected float getProjectileInaccuracy() {
      return 6.0F;
   }

   protected float getProjectileVelocity() {
      return 1.1F;
   }
}

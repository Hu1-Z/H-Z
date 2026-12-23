package net.luckystudio.cozyhome.entity.custom;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlock;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlockEntity;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class SeatEntity extends Entity {
   public SeatEntity(EntityType<? extends Entity> entityType, Level world) {
      super(entityType, world);
   }

   public InteractionResult interact(Player player, InteractionHand hand) {
      return InteractionResult.PASS;
   }

   protected void defineSynchedData(Builder builder) {
   }

   protected void readAdditionalSaveData(CompoundTag nbt) {
   }

   protected void addAdditionalSaveData(CompoundTag nbt) {
   }

   protected boolean canRide(Entity entity) {
      return true;
   }

   public void tick() {
      super.tick();
      Level world = this.level();
      if (!world.isClientSide) {
         Entity entity = this.getFirstPassenger();
         BlockState state = world.getBlockState(this.blockPosition());
         if (!(state.getBlock() instanceof SeatBlock)) {
            if (entity != null) {
               entity.stopRiding();
            }

            this.remove(RemovalReason.DISCARDED);
         } else if (entity == null) {
            this.remove(RemovalReason.DISCARDED);
         } else {
            if (entity instanceof LivingEntity livingEntity) {
               if (state.getBlock() instanceof BathTubBlock && world.getBlockState(this.blockPosition().below()).getBlock() == Blocks.MAGMA_BLOCK) {
                  livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
               }

               if (this.isOffsettingBlock() && this.level().getBlockEntity(this.blockPosition()) instanceof TelescopeBlockEntity telescopeBlockEntity) {
                  telescopeBlockEntity.setYaw(TelescopeBlock.getModelYawForPlayerYaw(state, livingEntity.getYRot()));
                  telescopeBlockEntity.setPitch(-livingEntity.getXRot());
                  TelescopeBlock.isFacingMoon(world, state, this.blockPosition(), livingEntity.getYRot(), -livingEntity.getXRot());
                  telescopeBlockEntity.setChanged();
               }
            }
         }
      }
   }

   protected void addPassenger(Entity passenger) {
      BlockPos pos = this.blockPosition();
      BlockState state = this.level().getBlockState(pos);
      if (state.getBlock() instanceof SeatBlock) {
         passenger.setYRot(this.getYRot());
         super.addPassenger(passenger);
      }
   }

   public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
      Vec3 dismountPos = super.getDismountLocationForPassenger(passenger);
      if (!this.level().isClientSide) {
         this.remove(RemovalReason.DISCARDED);
      }

      return dismountPos;
   }

   public void remove(RemovalReason reason) {
      Level world = this.level();
      BlockPos pos = this.blockPosition();
      BlockState state = world.getBlockState(pos);
      if (!world.isClientSide
         && state.getBlock() instanceof SeatBlock
         && !(state.getBlock() instanceof BathTubBlock)
         && state.hasProperty(BlockStateProperties.TRIGGERED)
         && (Boolean)state.getValue(BlockStateProperties.TRIGGERED)) {
         world.setBlockAndUpdate(pos, (BlockState)state.setValue(BlockStateProperties.TRIGGERED, false));
      }

      super.remove(reason);
   }

   protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
      Vec3 attachmentPoint = super.getPassengerAttachmentPoint(passenger, dimensions, scaleFactor);
      if (passenger instanceof Player) {
         float yaw = passenger.getYRot();
         if (Float.isNaN(yaw)) {
            yaw = 0.0F;
         }

         float riderYaw = yaw + 180.0F;
         double radians = Math.toRadians(riderYaw);
         double offsetX = this.isOffsettingBlock() ? -Math.sin(radians) : 0.0;
         double offsetZ = this.isOffsettingBlock() ? Math.cos(radians) : 0.0;
         double yOffset = this.getHeightOffset();
         return attachmentPoint.add(offsetX, yOffset - 1.0, offsetZ);
      } else {
         return super.getPassengerAttachmentPoint(passenger, dimensions, scaleFactor);
      }
   }

   private float getHeightOffset() {
      BlockPos pos = this.blockPosition();
      BlockState state = this.level().getBlockState(pos);
      return state.getBlock() instanceof SeatBlock seatBlock ? seatBlock.getSeatHeight(state) : 0.0F;
   }

   protected Vec3 limitPistonMovement(Vec3 movement) {
      return super.limitPistonMovement(movement);
   }

   private boolean isOffsettingBlock() {
      BlockPos pos = this.blockPosition();
      BlockState state = this.level().getBlockState(pos);
      return state.getBlock() == ModBlocks.TELESCOPE;
   }
}

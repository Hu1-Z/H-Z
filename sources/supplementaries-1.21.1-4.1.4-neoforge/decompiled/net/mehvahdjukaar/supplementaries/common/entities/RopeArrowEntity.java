package net.mehvahdjukaar.supplementaries.common.entities;

import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractRopeKnotBlock;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.InstantPulleyMover;
import net.mehvahdjukaar.supplementaries.common.utils.ItemsUtil;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FlanCompat;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class RopeArrowEntity extends AbstractArrow {
   private BlockPos prevPlacedPos = null;

   public RopeArrowEntity(EntityType<? extends AbstractArrow> entityType, Level level) {
      super(entityType, level);
   }

   public RopeArrowEntity(double x, double y, double z, Level level, ItemStack projectile, @Nullable ItemStack weapon) {
      super(ModEntities.ROPE_ARROW.get(), x, y, z, level, projectile, weapon);
   }

   public RopeArrowEntity(LivingEntity livingEntity, Level level, ItemStack projectile, @Nullable ItemStack weapon) {
      super(ModEntities.ROPE_ARROW.get(), livingEntity, level, projectile, weapon);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return PlatHelper.getEntitySpawnPacket(this, serverEntity);
   }

   public int getCharges() {
      return (Integer)this.getPickupItemStackOrigin().getOrDefault(ModComponents.CHARGES.get(), 0);
   }

   private void removeCharges(int amount) {
      int newCharges = this.getCharges() - amount;
      this.getPickupItemStackOrigin().set(ModComponents.CHARGES.get(), newCharges);
      this.level().playSound(null, this.prevPlacedPos, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 0.2F, 1.7F);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      if (this.prevPlacedPos != null) {
         compound.put("PrevPlacedPos", NbtUtils.writeBlockPos(this.prevPlacedPos));
      }
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("PrevPlacedPos")) {
         this.prevPlacedPos = (BlockPos)NbtUtils.readBlockPos(compound, "PrevPlacedPos").orElse(null);
      }
   }

   protected ItemStack getDefaultPickupItem() {
      return ModRegistry.ROPE_ARROW_ITEM.get().getDefaultInstance();
   }

   protected void onHitBlock(BlockHitResult rayTraceResult) {
      super.onHitBlock(rayTraceResult);
      Block ropeBlock = CommonConfigs.getSelectedRope();
      if (ropeBlock != null) {
         if (this.getCharges() > 0) {
            Level level = this.level();
            if (!level.isClientSide) {
               this.prevPlacedPos = null;
               Entity entity = this.getOwner();
               Player player = null;
               if (!(entity instanceof Mob) || PlatHelper.isMobGriefingOn(level, this)) {
                  BlockPos hitPos = rayTraceResult.getBlockPos();
                  if (entity instanceof Player pl) {
                     player = pl;
                     if (CompatHandler.FLAN && !FlanCompat.canPlace(pl, hitPos)) {
                        return;
                     }
                  }

                  BlockState hitState = level.getBlockState(hitPos);
                  Block hitBlock = hitState.getBlock();
                  if (ropeBlock == ModRegistry.ROPE.get()) {
                     ModBlockProperties.PostType knotType = ModBlockProperties.PostType.get(hitState);
                     if (knotType != null) {
                        BlockState knotState = AbstractRopeKnotBlock.convertToRopeKnot(knotType, hitState, level, hitPos);
                        if (knotState != null) {
                           if (((Axis)knotState.getValue(AbstractRopeKnotBlock.AXIS)).isVertical()) {
                              this.prevPlacedPos = hitPos.relative(rayTraceResult.getDirection()).above();
                           } else {
                              this.prevPlacedPos = hitPos;
                           }

                           this.removeCharges(1);
                           return;
                        }
                     }
                  }

                  if (hitBlock == ropeBlock && InstantPulleyMover.addRopeDown(hitPos, level, player, InteractionHand.MAIN_HAND, ropeBlock)) {
                     this.prevPlacedPos = hitPos;
                     this.removeCharges(1);
                     return;
                  }

                  hitPos = hitPos.relative(rayTraceResult.getDirection());
                  hitBlock = level.getBlockState(hitPos).getBlock();
                  if (hitBlock == ropeBlock && InstantPulleyMover.addRopeDown(hitPos, level, player, InteractionHand.MAIN_HAND, ropeBlock)) {
                     this.prevPlacedPos = hitPos;
                     this.removeCharges(1);
                     return;
                  }

                  ItemStack ropes = new ItemStack(ropeBlock);
                  BlockPlaceContext context = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, ropes, rayTraceResult);
                  if (context.canPlace()) {
                     BlockState state = ItemsUtil.getPlacementState(context, ropeBlock);
                     if (state != null) {
                        level.setBlock(context.getClickedPos(), state, 11);
                        this.prevPlacedPos = context.getClickedPos();
                        this.removeCharges(1);
                     }
                  }
               }
            }
         }
      }
   }

   private void continueUnwindingRope() {
      Block ropeBlock = CommonConfigs.getSelectedRope();
      if (ropeBlock != null) {
         Player player = null;
         if (this.getOwner() instanceof Player player1 && player1.mayBuild()) {
            player = player1;
         }

         BlockPos hitPos = this.prevPlacedPos;
         if (InstantPulleyMover.addRopeDown(hitPos.below(), this.level(), player, InteractionHand.MAIN_HAND, ropeBlock)) {
            this.prevPlacedPos = hitPos.below();
            this.removeCharges(1);
         } else {
            this.prevPlacedPos = null;
         }
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.getCharges() != 0 && this.prevPlacedPos != null) {
         this.continueUnwindingRope();
      }
   }
}

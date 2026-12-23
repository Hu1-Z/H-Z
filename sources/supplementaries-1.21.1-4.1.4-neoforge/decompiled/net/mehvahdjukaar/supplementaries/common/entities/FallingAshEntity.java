package net.mehvahdjukaar.supplementaries.common.entities;

import net.mehvahdjukaar.moonlight.api.entity.ImprovedFallingBlockEntity;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AshLayerBlock;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;

public class FallingAshEntity extends ImprovedFallingBlockEntity {
   public FallingAshEntity(EntityType<FallingAshEntity> type, Level level) {
      super(type, level);
   }

   public FallingAshEntity(Level level) {
      super(ModEntities.FALLING_ASH.get(), level);
   }

   public FallingAshEntity(Level level, BlockPos pos, BlockState blockState) {
      super(ModEntities.FALLING_ASH.get(), level, pos, blockState, false);
   }

   public static FallingAshEntity fall(Level level, BlockPos pos, BlockState state) {
      FallingAshEntity entity = new FallingAshEntity(level, pos, state);
      level.setBlock(pos, state.getFluidState().createLegacyBlock(), 3);
      level.addFreshEntity(entity);
      return entity;
   }

   public static boolean isFree(BlockState pState) {
      return pState.isAir() || pState.is(BlockTags.FIRE) || pState.liquid() || pState.canBeReplaced() && !(pState.getBlock() instanceof AshLayerBlock);
   }

   @Nullable
   public ItemEntity spawnAtLocation(ItemLike pItem) {
      this.dropBlockContent(this.getBlockState(), this.blockPosition());
      return null;
   }

   public void tick() {
      Level level = this.level();
      if (level.isClientSide) {
         super.tick();
      } else if (level instanceof ServerLevel sl) {
         BlockState blockState = this.getBlockState();
         if (!blockState.is(ModRegistry.ASH_BLOCK.get())) {
            this.discard();
         } else {
            Block block = blockState.getBlock();
            if (!this.isNoGravity()) {
               this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
            }

            this.move(MoverType.SELF, this.getDeltaMovement());
            BlockPos pos = this.blockPosition();
            if (level.getFluidState(pos).is(FluidTags.WATER) || level.getBlockState(pos).is(BlockTags.FIRE)) {
               this.discard();
               return;
            }

            if (this.getDeltaMovement().lengthSqr() > 1.0) {
               BlockHitResult blockhitresult = level.clip(
                  new ClipContext(
                     new Vec3(this.xo, this.yo, this.zo), this.position(), net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.SOURCE_ONLY, this
                  )
               );
               if (blockhitresult.getType() != Type.MISS && level.getFluidState(blockhitresult.getBlockPos()).is(FluidTags.WATER)) {
                  this.discard();
                  return;
               }
            }

            if (!this.onGround()) {
               if (this.time > 100 && (pos.getY() <= level.getMinBuildHeight() || pos.getY() > level.getMaxBuildHeight()) || this.time > 600) {
                  if (this.dropItem && level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                     this.spawnAtLocation(block);
                  }

                  this.discard();
               }
            } else {
               BlockState onState = level.getBlockState(pos);
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
               if (!onState.is(Blocks.MOVING_PISTON)) {
                  boolean canBeReplaced = onState.canBeReplaced(
                     new DirectionalPlaceContext(level, pos, Direction.DOWN, new ItemStack(blockState.getBlock().asItem()), Direction.UP)
                  );
                  boolean isFree = isFree(level.getBlockState(pos.below()));
                  boolean canSurvive = blockState.canSurvive(level, pos) && !isFree;
                  if (canBeReplaced && canSurvive) {
                     int remaining = 0;
                     if (onState.is(blockState.getBlock())) {
                        int layers = (Integer)blockState.getValue(AshLayerBlock.LAYERS);
                        int toLayers = (Integer)onState.getValue(AshLayerBlock.LAYERS);
                        int total = layers + toLayers;
                        int target = Mth.clamp(total, 1, 8);
                        remaining = total - target;
                        blockState = (BlockState)blockState.setValue(AshLayerBlock.LAYERS, target);
                     }

                     if (level.setBlock(pos, blockState, 3)) {
                        sl.getChunkSource().chunkMap.broadcast(this, new ClientboundBlockUpdatePacket(pos, level.getBlockState(pos)));
                        if (block instanceof Fallable fallable) {
                           fallable.onLand(level, pos, blockState, onState, this);
                        }

                        this.discard();
                        if (remaining != 0) {
                           BlockPos above = pos.above();
                           blockState = (BlockState)blockState.setValue(AshLayerBlock.LAYERS, remaining);
                           if (level.getBlockState(above).canBeReplaced() && !level.setBlock(above, blockState, 3)) {
                              sl.getChunkSource().chunkMap.broadcast(this, new ClientboundBlockUpdatePacket(above, level.getBlockState(above)));
                              this.dropBlockContent(blockState, pos);
                           }
                        }

                        return;
                     }
                  }

                  this.discard();
                  if (level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                     this.callOnBrokenAfterFall(block, pos);
                     this.dropBlockContent(blockState, pos);
                  }
               }
            }

            this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
         }
      }
   }

   private void dropBlockContent(BlockState state, BlockPos pos) {
      Block.dropResources(state, this.level(), pos, null, null, ItemStack.EMPTY);
      this.level().levelEvent(null, 2001, pos, Block.getId(state));
   }
}

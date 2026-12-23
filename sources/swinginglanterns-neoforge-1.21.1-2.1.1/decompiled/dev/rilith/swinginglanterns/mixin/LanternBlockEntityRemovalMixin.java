package dev.rilith.swinginglanterns.mixin;

import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.level.chunk.LevelChunk.EntityCreationType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockStateBase.class)
public abstract class LanternBlockEntityRemovalMixin {
   @Inject(method = "onStateReplaced(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Z)V", at = @At("TAIL"))
   private void swinginglanterns$removeOrphanedLanternBlockEntity(Level world, BlockPos pos, BlockState newState, boolean moved, CallbackInfo ci) {
      if (!world.isClientSide()) {
         BlockState oldState = (BlockState)this;
         if (oldState.hasBlockEntity()) {
            if (!oldState.is(newState.getBlock()) || !newState.hasBlockEntity()) {
               BlockEntity blockEntity = world.getChunkAt(pos).getBlockEntity(pos, EntityCreationType.CHECK);
               if (blockEntity instanceof SwingingLanternBlockEntity) {
                  if (!newState.hasBlockEntity() || !LanternChainHelper.isSupportedHangingLantern(newState) || !LanternChainHelper.mayOwnBlockEntity(newState)) {
                     world.removeBlockEntity(pos);
                  }
               }
            }
         }
      }
   }
}

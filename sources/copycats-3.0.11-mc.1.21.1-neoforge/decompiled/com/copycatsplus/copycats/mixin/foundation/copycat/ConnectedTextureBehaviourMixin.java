package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.foundation.copycat.CopycatExternalContext;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICustomCTBlocking;
import com.copycatsplus.copycats.foundation.copycat.model.FilteredBlockAndTintGetter;
import com.copycatsplus.copycats.foundation.copycat.model.ScaledBlockAndTintGetter;
import com.copycatsplus.copycats.utility.BlockFaceUtils;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ConnectedTextureBehaviour.class, remap = false)
public class ConnectedTextureBehaviourMixin {
   @Inject(
      at = @At("HEAD"),
      method = "isBeingBlocked(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z",
      cancellable = true
   )
   private void isCopycatBlockable(
      BlockState state, BlockAndTintGetter reader, BlockPos pos, BlockPos otherPos, Direction face, CallbackInfoReturnable<Boolean> cir
   ) {
      if (reader instanceof FilteredBlockAndTintGetter accessor) {
         reader = accessor.wrapped;
      }

      if (reader instanceof ScaledBlockAndTintGetter accessor) {
         reader = accessor.getWrapped();
      }

      BlockState selfState = reader.getBlockState(pos);
      BlockPos blockingPos = otherPos.relative(face);
      if (selfState.getBlock() instanceof ICustomCTBlocking customBlocking) {
         Optional<Boolean> blocked = customBlocking.isCTBlocked(reader, selfState, pos, otherPos, blockingPos, face);
         if (blocked.isPresent()) {
            cir.setReturnValue(blocked.get());
            return;
         }
      }

      BlockState blockingState = reader.getBlockState(blockingPos);
      if (blockingState.getBlock() instanceof ICustomCTBlocking customBlocker) {
         Optional<Boolean> blocking = customBlocker.blockCTTowards(reader, blockingState, blockingPos, pos, otherPos, face.getOpposite());
         blocking.ifPresent(cir::setReturnValue);
      }
   }

   @WrapOperation(
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Block;isFaceFull(Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/core/Direction;)Z"
      ),
      method = "isBeingBlocked(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z",
      remap = true
   )
   private boolean isFaceFull(
      VoxelShape shape,
      Direction face,
      Operation<Boolean> original,
      BlockState state,
      BlockAndTintGetter reader,
      BlockPos pos,
      BlockPos otherPos,
      Direction face2
   ) {
      BlockPos blockingPos = otherPos.relative(face2);
      BlockState otherState = reader.getBlockState(otherPos);
      BlockState blockingState = reader.getBlockState(blockingPos);
      return blockingState.getBlock() instanceof ICopycatBlock
         ? BlockFaceUtils.faceMatch(reader, otherState, otherPos, blockingState, blockingPos, face2)
         : (Boolean)original.call(new Object[]{shape, face});
   }

   @WrapOperation(
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/foundation/block/connected/ConnectedTextureBehaviour;getCTBlockState(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
      ),
      method = "isBeingBlocked(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"
   )
   private BlockState getAppearanceForBlockingLogic(
      ConnectedTextureBehaviour instance,
      BlockAndTintGetter reader,
      BlockState reference,
      Direction face,
      BlockPos fromPos,
      BlockPos toPos,
      Operation<BlockState> original
   ) {
      CopycatExternalContext.setForBlockingLogic(true);
      BlockState state = (BlockState)original.call(new Object[]{instance, reader, reference, face, fromPos, toPos});
      CopycatExternalContext.setForBlockingLogic(false);
      return state;
   }
}

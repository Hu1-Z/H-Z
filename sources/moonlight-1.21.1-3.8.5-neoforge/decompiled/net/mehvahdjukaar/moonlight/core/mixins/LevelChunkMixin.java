package net.mehvahdjukaar.moonlight.core.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
   @Shadow
   public abstract void removeBlockEntity(BlockPos var1);

   @ModifyExpressionValue(
      method = "setBlockState",
      at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")
   )
   private boolean moonlight$cleanupOptionalBlockEntity(
      boolean original, BlockPos pos, BlockState state, boolean isMoving, @Local(ordinal = 1) BlockState oldState
   ) {
      if (oldState.is(state.getBlock()) && oldState.hasBlockEntity() && !state.hasBlockEntity()) {
         this.removeBlockEntity(pos);
      }

      return original;
   }

   @WrapWithCondition(
      method = "promotePendingBlockEntity",
      require = 0,
      at = @At(value = "INVOKE", target = "org/slf4j/Logger.warn(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V", ordinal = 1)
   )
   private boolean moonlight$stopDumbWarning(Logger instance, String s, Object b, Object p) {
      return b instanceof BlockState state && p instanceof BlockPos pos && state.getBlock() instanceof EntityBlock block
         ? block.newBlockEntity(pos, state) != null
         : true;
   }
}

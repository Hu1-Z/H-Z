package dev.rilith.swinginglanterns.mixin;

import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.util.LanternBlockEntityCreationGuard;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public class WorldChunkBlockEntityFactoryMixin {
   @Inject(
      method = "createBlockEntity(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/entity/BlockEntity;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;getBlock()Lnet/minecraft/block/Block;"),
      cancellable = true
   )
   private void swinginglanterns$createForeignLanternBlockEntity(BlockPos pos, CallbackInfoReturnable<BlockEntity> cir) {
      BlockState state = ((LevelChunk)this).getBlockState(pos);
      if (isForeignLantern(state)) {
         if (LanternBlockEntityCreationGuard.isCreating()) {
            cir.setReturnValue(null);
         } else {
            cir.setReturnValue(new SwingingLanternBlockEntity(pos.immutable(), state));
         }
      }
   }

   @Inject(
      method = "loadBlockEntity(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/nbt/NbtCompound;)Lnet/minecraft/block/entity/BlockEntity;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;getBlock()Lnet/minecraft/block/Block;"),
      cancellable = true
   )
   private void swinginglanterns$promoteForeignLanternPlaceholder(BlockPos pos, CompoundTag nbt, CallbackInfoReturnable<BlockEntity> cir) {
      LevelChunk chunk = (LevelChunk)this;
      BlockState state = chunk.getBlockState(pos);
      if (isForeignLantern(state)) {
         if (LanternBlockEntityCreationGuard.isCreating()) {
            cir.setReturnValue(null);
         } else {
            SwingingLanternBlockEntity lantern = new SwingingLanternBlockEntity(pos.immutable(), state);
            boolean nested = LanternBlockEntityCreationGuard.enter();

            try {
               chunk.addAndRegisterBlockEntity(lantern);
            } finally {
               LanternBlockEntityCreationGuard.exit(nested);
            }

            cir.setReturnValue(lantern);
         }
      }
   }

   private static boolean isForeignLantern(BlockState state) {
      return !(state.getBlock() instanceof EntityBlock) && LanternChainHelper.isSupportedHangingLantern(state) && LanternChainHelper.mayOwnBlockEntity(state);
   }
}

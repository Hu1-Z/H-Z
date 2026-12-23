package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.util.LanternBlockEntityCreationGuard;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunk.EntityCreationType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public class WorldChunkMixin {
   @Inject(
      method = "getBlockEntity(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/chunk/WorldChunk$CreationType;)Lnet/minecraft/block/entity/BlockEntity;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void swinginglanterns$ensureLanternBlockEntity(BlockPos pos, EntityCreationType creationType, CallbackInfoReturnable<BlockEntity> cir) {
      if (cir.getReturnValue() == null) {
         if (!LanternBlockEntityCreationGuard.isCreating()) {
            LevelChunk chunk = (LevelChunk)this;
            BlockState state = chunk.getBlockState(pos);
            if (isSupportedHangingLantern(state)) {
               if (LanternChainHelper.mayOwnBlockEntity(state)) {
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
      }
   }

   private static boolean isSupportedHangingLantern(BlockState state) {
      return LanternChainHelper.isSupportedHangingLantern(state);
   }
}

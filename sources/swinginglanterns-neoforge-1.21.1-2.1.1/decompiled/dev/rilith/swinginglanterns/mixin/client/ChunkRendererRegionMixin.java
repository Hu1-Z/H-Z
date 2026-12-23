package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.util.ClientLanternChainHelper;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderChunkRegion.class)
public class ChunkRendererRegionMixin {
   @Inject(method = "getBlockState", at = @At("RETURN"), cancellable = true)
   private void swinginglanterns$hideChain(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
      BlockState state = (BlockState)cir.getReturnValue();
      if (ClientLanternChainHelper.mayChangeInTerrain(state)) {
         BlockState free = ClientLanternChainHelper.freeChainTerrainState(pos.getX(), pos.getY(), pos.getZ(), state);
         if (free != null) {
            cir.setReturnValue(free);
         } else {
            Level world = ((ChunkRendererRegionAccessor)this).swinginglanterns$getWorld();
            if (ClientLanternChainHelper.shouldHideChain(world, pos, state)) {
               cir.setReturnValue(ClientLanternChainHelper.hiddenChainTerrainState(state));
            }
         }
      }
   }
}

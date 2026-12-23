package dev.rilith.swinginglanterns.mixin.client.sodium;

import dev.rilith.swinginglanterns.client.util.ClientLanternChainHelper;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.WorldSlice", remap = false)
public class SodiumCaffeinemcWorldSliceMixin {
   @Inject(method = "method_8320", at = @At("RETURN"), cancellable = true, remap = false)
   private void swinginglanterns$hideChain(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
      BlockState state = (BlockState)cir.getReturnValue();
      if (ClientLanternChainHelper.mayChangeInTerrain(state)) {
         BlockState free = ClientLanternChainHelper.freeChainTerrainState(pos.getX(), pos.getY(), pos.getZ(), state);
         if (free != null) {
            cir.setReturnValue(free);
         } else {
            if (LanternChainHelper.isVerticalChain(state) && ClientLanternChainHelper.shouldHideChain((BlockGetter)this, pos, state)) {
               cir.setReturnValue(ClientLanternChainHelper.hiddenChainTerrainState(state));
            }
         }
      }
   }

   @Inject(
      target = @Desc(value = "getBlockState", args = {int.class, int.class, int.class}, ret = BlockState.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private void swinginglanterns$hideChain(int x, int y, int z, CallbackInfoReturnable<BlockState> cir) {
      BlockState state = (BlockState)cir.getReturnValue();
      if (ClientLanternChainHelper.mayChangeInTerrain(state)) {
         BlockState free = ClientLanternChainHelper.freeChainTerrainState(x, y, z, state);
         if (free != null) {
            cir.setReturnValue(free);
         } else {
            if (LanternChainHelper.isVerticalChain(state) && ClientLanternChainHelper.shouldHideChain((BlockGetter)this, x, y, z, state)) {
               cir.setReturnValue(ClientLanternChainHelper.hiddenChainTerrainState(state));
            }
         }
      }
   }
}

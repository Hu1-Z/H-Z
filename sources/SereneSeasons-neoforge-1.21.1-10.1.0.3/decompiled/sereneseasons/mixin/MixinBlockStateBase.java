package sereneseasons.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sereneseasons.season.SeasonalCropGrowthHandler;

@Mixin(BlockStateBase.class)
public class MixinBlockStateBase {
   @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
   public void onRandomTick(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
      if (this instanceof BlockState) {
         SeasonalCropGrowthHandler.onCropGrowth(level, pos, (BlockState)this, ci);
      }
   }
}

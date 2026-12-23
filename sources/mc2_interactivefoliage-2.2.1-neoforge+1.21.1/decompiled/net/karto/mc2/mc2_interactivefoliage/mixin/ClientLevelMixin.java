package net.karto.mc2.mc2_interactivefoliage.mixin;

import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
   @Inject(method = "setBlocksDirty", at = @At("HEAD"))
   private void mc2$foliageBlockChanged(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
      GpuFoliageRenderer.onBlockChanged(pos);
   }

   @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
   private void mc2$foliageBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags, CallbackInfo ci) {
      GpuFoliageRenderer.onBlockUpdated(pos, newState);
   }
}

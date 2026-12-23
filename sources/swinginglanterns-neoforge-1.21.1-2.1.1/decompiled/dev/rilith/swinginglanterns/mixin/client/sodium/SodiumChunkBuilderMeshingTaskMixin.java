package dev.rilith.swinginglanterns.mixin.client.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.rilith.swinginglanterns.client.util.ClientLanternChainHelper;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask", remap = false)
public class SodiumChunkBuilderMeshingTaskMixin {
   private static final ThreadLocal<MutableBlockPos> SWINGINGLANTERNS_POS = ThreadLocal.withInitial(MutableBlockPos::new);

   @WrapOperation(
      method = "execute",
      at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;getBlockState", remap = false),
      require = 1
   )
   private BlockState swinginglanterns$hideChain(@Coerce Object view, int x, int y, int z, Operation<BlockState> original) {
      BlockState state = (BlockState)original.call(new Object[]{view, x, y, z});
      if (!ClientLanternChainHelper.mayChangeInTerrain(state)) {
         return state;
      }

      BlockState free = ClientLanternChainHelper.freeChainTerrainState(x, y, z, state);
      if (free != null) {
         return free;
      }

      MutableBlockPos pos = SWINGINGLANTERNS_POS.get();
      pos.set(x, y, z);
      return ClientLanternChainHelper.shouldHideChainCached(pos, state) ? ClientLanternChainHelper.hiddenChainTerrainState(state) : state;
   }
}

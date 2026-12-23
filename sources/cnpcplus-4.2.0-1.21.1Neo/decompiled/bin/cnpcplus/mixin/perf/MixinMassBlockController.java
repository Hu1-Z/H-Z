package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.MassBlockScanState;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import noppes.npcs.controllers.MassBlockController;
import noppes.npcs.controllers.MassBlockController.IMassBlock;
import noppes.npcs.controllers.data.BlockData;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.JobFarmer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MassBlockController.class, remap = false)
public abstract class MixinMassBlockController {
   @Inject(method = "Update", at = @At("HEAD"), cancellable = true, remap = false)
   private static void cnpcplus$incrementalScan(CallbackInfo ci) {
      if (MassBlockScanState.idle() && !cnpcplus$begin()) {
         ci.cancel();
      } else {
         IMassBlock imb = MassBlockScanState.current();
         Level level = MassBlockScanState.level();
         EntityNPCInterface npc = imb == null ? null : imb.getNpc();
         if (imb != null && level != null && npc != null && !npc.isRemoved() && npc.level() == level) {
            int range = MassBlockScanState.range();
            int span = range * 2;
            int perColumn = range;
            int total = span * span * perColumn;
            int start = MassBlockScanState.cursor();
            int end = Math.min(start + MassBlockScanState.scanPerCall(), total);
            BlockPos origin = MassBlockScanState.origin();
            int halfRange = range / 2;
            boolean filtered = MassBlockScanState.filtered();

            for (int flat = start; flat < end; flat++) {
               int y = flat % perColumn;
               int column = flat / perColumn;
               int z = column % span - range;
               int x = column / span - range;
               if (y == 0 && !level.hasChunkAt(new BlockPos(x + origin.getX(), 64, z + origin.getZ()))) {
                  flat += perColumn - 1;
               } else {
                  BlockPos bp = origin.offset(x, y - halfRange, z);
                  BlockState state = level.getBlockState(bp);
                  if (!filtered || cnpcplus$wants(level, bp, state)) {
                     MassBlockScanState.collect(new BlockData(bp, state, null));
                  }
               }
            }

            MassBlockScanState.cursor(end);
            if (end >= total) {
               List<BlockData> result = MassBlockScanState.finish();
               imb.processed(result);
            }

            ci.cancel();
         } else {
            cnpcplus$finishEarly();
            ci.cancel();
         }
      }
   }

   @Unique
   private static boolean cnpcplus$begin() {
      Queue<IMassBlock> queue = MassBlockControllerQueueAccess.cnpcplus$getQueue();
      if (queue != null && !queue.isEmpty()) {
         IMassBlock imb = queue.remove();
         EntityNPCInterface npc = imb.getNpc();
         if (npc != null && !npc.isRemoved() && npc.level() != null) {
            int range = imb.getRange();
            if (range <= 0) {
               imb.processed(new ArrayList());
               return false;
            } else {
               MassBlockScanState.begin(imb, npc.level(), npc.blockPosition(), range, imb instanceof JobFarmer);
               return true;
            }
         } else {
            imb.processed(new ArrayList());
            return false;
         }
      } else {
         return false;
      }
   }

   @Unique
   private static void cnpcplus$finishEarly() {
      IMassBlock done = MassBlockScanState.current();
      MassBlockScanState.reset();
      if (done != null) {
         done.processed(new ArrayList());
      }
   }

   @Unique
   private static boolean cnpcplus$wants(Level level, BlockPos pos, BlockState state) {
      Block block = state.getBlock();
      if (block instanceof CropBlock || block instanceof StemBlock || block instanceof AttachedStemBlock) {
         return true;
      }

      if (!state.hasBlockEntity()) {
         return false;
      }

      BlockEntity tile = level.getBlockEntity(pos);
      return tile instanceof RandomizableContainerBlockEntity;
   }
}

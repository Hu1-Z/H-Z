package bin.cnpcplus.mixin.perf;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import noppes.npcs.controllers.data.BlockData;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.JobFarmer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = JobFarmer.class, remap = false)
public abstract class MixinJobFarmerProcessed {
   @Shadow
   private List<BlockPos> trackedBlocks;
   @Shadow
   private BlockPos chest;
   @Shadow
   private boolean waitingForBlocks;

   @Inject(method = "processed", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$fastProcessed(List<BlockData> list, CallbackInfo ci) {
      EntityNPCInterface npc = ((JobFarmer)this).npc;
      if (npc != null && npc.level() != null) {
         List<BlockPos> tracked = new ArrayList<>(Math.min(list.size(), 256));
         Set<BlockPos> seen = new HashSet<>(Math.min(list.size() * 2, 512));
         BlockPos chest = null;

         for (int i = 0; i < list.size(); i++) {
            BlockData data = list.get(i);
            Block block = data.state.getBlock();
            if (data.state.hasBlockEntity()) {
               BlockEntity tile = npc.level().getBlockEntity(data.pos);
               if (tile instanceof RandomizableContainerBlockEntity) {
                  if (chest == null
                     || npc.distanceToSqr(chest.getX(), chest.getY(), chest.getZ()) > npc.distanceToSqr(data.pos.getX(), data.pos.getY(), data.pos.getZ())) {
                     chest = data.pos;
                  }
                  continue;
               }
            }

            if ((block instanceof CropBlock || block instanceof StemBlock) && seen.add(data.pos)) {
               tracked.add(data.pos);
            }
         }

         this.chest = chest;
         this.trackedBlocks = tracked;
         this.waitingForBlocks = false;
         ci.cancel();
      } else {
         this.waitingForBlocks = false;
         ci.cancel();
      }
   }
}

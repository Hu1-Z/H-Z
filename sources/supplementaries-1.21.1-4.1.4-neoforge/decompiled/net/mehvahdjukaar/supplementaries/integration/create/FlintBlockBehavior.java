package net.mehvahdjukaar.supplementaries.integration.create;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlintBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FlintBlockBehavior implements MovementBehaviour {
   public void visitNewPosition(MovementContext context, BlockPos pos) {
      Level level = context.world;
      if (level != null && !level.isClientSide) {
         if (level.getBlockState(pos).isAir()) {
            for (Direction dir : Direction.values()) {
               BlockPos metalPos = pos.relative(dir);
               BlockState neighbor = level.getBlockState(metalPos);
               if (FlintBlock.canBlockCreateSpark(neighbor, level, metalPos, dir.getOpposite())) {
                  FlintBlock.ignitePosition(level, pos, true);
                  return;
               }
            }
         }
      }
   }
}

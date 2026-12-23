package com.concorddeco.block;

import com.concorddeco.block.entity.Sight;
import com.concorddeco.client.sight.SightView;
import com.concorddeco.init.DecoBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;

public abstract class TripodBlock extends DecoStructureBlock {
   private static final VoxelShape COLUMN = Shapes.box(0.0, 0.0, 0.0, 1.0, 1.5, 1.0);

   protected TripodBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   protected static InteractionResult lookThrough(Level level, BlockPos anchor) {
      if (!(level.getBlockEntity(anchor) instanceof Sight)) {
         return InteractionResult.PASS;
      }

      if (level.isClientSide) {
         SightView.open(anchor);
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.cellOf(state) == 0 ? COLUMN : Shapes.empty();
   }

   @Override
   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }

   @EventBusSubscriber(modid = "concord_deco")
   public static final class Events {
      private Events() {
      }

      @SubscribeEvent
      public static void onRightClickBlock(RightClickBlock event) {
         BlockState state = event.getLevel().getBlockState(event.getPos());
         if (state.getBlock() instanceof TripodBlock && event.getEntity().isSecondaryUseActive()) {
            event.setUseBlock(TriState.TRUE);
         }
      }
   }
}

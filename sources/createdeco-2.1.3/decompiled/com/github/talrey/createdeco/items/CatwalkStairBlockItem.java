package com.github.talrey.createdeco.items;

import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import java.util.function.Predicate;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

public class CatwalkStairBlockItem extends BlockItem {
   private final int placementHelperID = PlacementHelpers.register(new CatwalkStairBlockItem.CatwalkHelper());

   public CatwalkStairBlockItem(CatwalkStairBlock block, Properties props) {
      super(block, props);
   }

   public InteractionResult useOn(UseOnContext ctx) {
      BlockPos pos = ctx.getClickedPos();
      Direction face = ctx.getClickedFace();
      Level world = ctx.getLevel();
      Player player = ctx.getPlayer();
      BlockState state = world.getBlockState(pos);
      IPlacementHelper helper = PlacementHelpers.get(this.placementHelperID);
      BlockHitResult ray = new BlockHitResult(ctx.getClickLocation(), face, pos, true);
      return helper.matchesState(state) && player != null && !player.isShiftKeyDown()
         ? helper.getOffset(player, world, state, pos, ray).placeInWorld(world, this, player, ctx.getHand(), ray).result()
         : super.useOn(ctx);
   }

   @MethodsReturnNonnullByDefault
   public static class CatwalkHelper implements IPlacementHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return CatwalkStairBlock::isCatwalkStair;
      }

      public Predicate<BlockState> getStatePredicate() {
         return state -> CatwalkStairBlock.isCatwalkStair(state.getBlock());
      }

      public PlacementOffset getOffset(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray) {
         for (Direction dir : IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), Axis.Y)) {
            Direction facing;
            if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
               facing = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
               if (dir.getOpposite() != facing) {
                  continue;
               }
            } else {
               facing = dir.getOpposite();
            }

            BlockPos newPos = pos.relative(dir).offset(0, 1, 0);
            if (CatwalkBlock.canPlaceCatwalk(world, newPos)) {
               return PlacementOffset.success(newPos, offsetState -> {
                  if (offsetState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                     offsetState = (BlockState)offsetState.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
                  }

                  return offsetState;
               });
            }
         }

         return PlacementOffset.fail();
      }
   }
}

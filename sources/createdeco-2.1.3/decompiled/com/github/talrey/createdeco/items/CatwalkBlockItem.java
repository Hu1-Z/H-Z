package com.github.talrey.createdeco.items;

import com.github.talrey.createdeco.blocks.CatwalkBlock;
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
import net.minecraft.world.phys.BlockHitResult;

public class CatwalkBlockItem extends BlockItem {
   private final int placementHelperID = PlacementHelpers.register(new CatwalkBlockItem.CatwalkHelper());

   public CatwalkBlockItem(CatwalkBlock block, Properties props) {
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
      return helper.matchesState(state) && player != null
         ? helper.getOffset(player, world, state, pos, ray).placeInWorld(world, this, player, ctx.getHand(), ray).result()
         : super.useOn(ctx);
   }

   @MethodsReturnNonnullByDefault
   public static class CatwalkHelper implements IPlacementHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return CatwalkBlock::isCatwalk;
      }

      public Predicate<BlockState> getStatePredicate() {
         return state -> CatwalkBlock.isCatwalk(state.getBlock());
      }

      public PlacementOffset getOffset(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray) {
         Direction face = ray.getDirection();
         if (face.getAxis() != Axis.Y) {
            return PlacementOffset.success(pos.offset(face.getNormal()), offsetState -> offsetState);
         }

         for (Direction dir : IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), Axis.Y)) {
            BlockPos newPos = pos.relative(dir);
            if (CatwalkBlock.canPlaceCatwalk(world, newPos)) {
               return PlacementOffset.success(newPos, offsetState -> offsetState);
            }
         }

         return PlacementOffset.fail();
      }
   }
}

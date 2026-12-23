package com.github.talrey.createdeco.items;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.blocks.CatwalkRailingBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import java.util.function.Predicate;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.BlockHitResult;

public class RailingBlockItem extends BlockItem {
   private final int placementHelperID = PlacementHelpers.register(new RailingBlockItem.RailingHelper());

   public RailingBlockItem(CatwalkRailingBlock block, Properties props) {
      super(block, props);
   }

   public InteractionResult useOn(UseOnContext ctx) {
      BlockPos pos = ctx.getClickedPos();
      Direction face = ctx.getClickedFace();
      Level level = ctx.getLevel();
      Player player = ctx.getPlayer();
      ItemStack stack = ctx.getItemInHand();
      BlockState state = level.getBlockState(pos);
      IPlacementHelper helper = PlacementHelpers.get(this.placementHelperID);
      BlockHitResult ray = new BlockHitResult(ctx.getClickLocation(), face, pos, true);
      if (player == null) {
         return InteractionResult.PASS;
      }

      if (state.getBlock() instanceof CatwalkStairBlock catstair && this.getBlock().equals(BlockRegistry.CATWALK_RAILINGS.get(catstair.metal).get())) {
         Direction dir = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
         double xPos = ctx.getClickLocation().x - pos.getX() - 0.5;
         double zPos = ctx.getClickLocation().z - pos.getZ() - 0.5;
         boolean left = false;
         if (dir == Direction.NORTH) {
            left = xPos > 0.0;
         }

         if (dir == Direction.SOUTH) {
            left = xPos < 0.0;
         }

         if (dir == Direction.EAST) {
            left = zPos > 0.0;
         }

         if (dir == Direction.WEST) {
            left = zPos < 0.0;
         }

         if ((Boolean)state.getValue(left ? CatwalkStairBlock.RAILING_LEFT : CatwalkStairBlock.RAILING_RIGHT)) {
            return InteractionResult.PASS;
         }

         SoundType soundType = state.getSoundType();
         level.setBlock(pos, (BlockState)state.setValue(left ? CatwalkStairBlock.RAILING_LEFT : CatwalkStairBlock.RAILING_RIGHT, true), 3);
         level.playSound(player, pos, this.getPlaceSound(state), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
         level.gameEvent(GameEvent.BLOCK_PLACE, pos, Context.of(player, state));
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }

         return InteractionResult.SUCCESS;
      } else {
         PlacementOffset offset = null;
         if (helper.matchesState(state)) {
            offset = helper.getOffset(player, level, state, pos, ray);
         }

         if (offset != null && offset.isSuccessful() && !player.isShiftKeyDown()) {
            state = offset.getGhostState();
            BlockPos offsetPos = offset.getBlockPos();
            SoundType soundType = state.getSoundType();
            level.setBlock(offsetPos, (BlockState)offset.getTransform().apply(state), 3);
            level.playSound(
               player, offsetPos, this.getPlaceSound(state), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F
            );
            level.gameEvent(GameEvent.BLOCK_PLACE, offsetPos, Context.of(player, state));
            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
            }

            return InteractionResult.SUCCESS;
         } else {
            return super.useOn(ctx);
         }
      }
   }

   @MethodsReturnNonnullByDefault
   public static class RailingHelper implements IPlacementHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return CatwalkRailingBlock::isRailing;
      }

      public Predicate<BlockState> getStatePredicate() {
         return state -> true;
      }

      public PlacementOffset getOffset(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray) {
         Direction face = ray.getDirection();
         BlockState adjacent = world.getBlockState(pos.relative(face));
         if (CatwalkRailingBlock.isRailing(adjacent.getBlock())) {
            pos = pos.relative(face);
            state = adjacent;
         }

         boolean railMatchTest = player.isHolding(state.getBlock().asItem());
         if (CatwalkRailingBlock.isRailing(state.getBlock())
            && (
               !(Boolean)state.getValue(CatwalkRailingBlock.NORTH_FENCE)
                  || !(Boolean)state.getValue(CatwalkRailingBlock.SOUTH_FENCE)
                  || !(Boolean)state.getValue(CatwalkRailingBlock.EAST_FENCE)
                  || !(Boolean)state.getValue(CatwalkRailingBlock.WEST_FENCE)
            )
            && railMatchTest) {
            for (Direction offset : IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), Axis.Y)) {
               if (!(Boolean)state.getValue(CatwalkRailingBlock.fromDirection(offset))) {
                  state = (BlockState)state.setValue(CatwalkRailingBlock.fromDirection(offset), true);
                  break;
               }
            }

            BlockState finalState = state;
            return PlacementOffset.success(pos, newState -> finalState).withGhostState(finalState);
         } else {
            return PlacementOffset.fail();
         }
      }
   }
}

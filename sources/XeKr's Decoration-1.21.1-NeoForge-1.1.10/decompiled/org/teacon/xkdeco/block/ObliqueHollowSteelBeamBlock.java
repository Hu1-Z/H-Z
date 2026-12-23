package org.teacon.xkdeco.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import snownee.kiwi.customization.block.BasicBlock;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public class ObliqueHollowSteelBeamBlock extends BasicBlock {
   public ObliqueHollowSteelBeamBlock(Properties properties) {
      super(properties);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (stack.is(this.asItem())) {
         level.setBlockAndUpdate(pos, (BlockState)state.cycle(XKDStateProperties.HALF));
         return ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }
}

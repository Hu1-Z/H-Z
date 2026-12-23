package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.List;
import net.mehvahdjukaar.supplementaries.common.block.tiles.KeyLockableTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class LockBlock extends Block implements EntityBlock {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   public LockBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(POWERED, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{POWERED});
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if ((Boolean)state.getValue(POWERED)) {
         return ItemInteractionResult.FAIL;
      }

      if (level.getBlockEntity(pos) instanceof KeyLockableTile tile) {
         if (tile.handleAction(player, hand, stack, "lock_block")) {
            this.activate(state, level, pos, player);
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public void activate(BlockState state, Level worldIn, BlockPos pos, Player player) {
      if (!worldIn.isClientSide) {
         worldIn.setBlock(pos, (BlockState)state.setValue(POWERED, true), 7);
         worldIn.scheduleTick(pos, this, 20);
         worldIn.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
      }

      this.playSound(player, worldIn, pos, true);
   }

   protected void playSound(@Nullable Player player, Level level, BlockPos pos, boolean isOpened) {
      level.playSound(
         player,
         pos,
         isOpened ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE,
         SoundSource.BLOCKS,
         1.0F,
         level.random.nextFloat() * 0.1F + 0.9F
      );
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
      super.tick(state, level, pos, rand);
      if (!level.isClientSide && (Boolean)state.getValue(POWERED)) {
         level.setBlock(pos, (BlockState)state.setValue(POWERED, false), 7);
         level.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
      }
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public int getSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side) {
      return blockState.getValue(POWERED) ? 15 : 0;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new KeyLockableTile(pPos, pState);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      if (MiscUtils.showsHints(tooltipFlag)) {
         tooltipComponents.add(KeyLockableTile.KEY_LOCKABLE_TOOLTIP);
      }
   }
}

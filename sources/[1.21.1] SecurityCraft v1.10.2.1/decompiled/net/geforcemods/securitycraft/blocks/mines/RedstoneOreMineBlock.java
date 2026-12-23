package net.geforcemods.securitycraft.blocks.mines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class RedstoneOreMineBlock extends BaseFullMineBlock {
   public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

   public RedstoneOreMineBlock(Properties properties, Block disguisedBlock) {
      super(properties, disguisedBlock);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(LIT, false));
   }

   public void attack(BlockState state, Level level, BlockPos pos, Player player) {
      activate(state, level, pos);
      super.attack(state, level, pos, player);
   }

   public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
      activate(state, level, pos);
      super.stepOn(level, pos, state, entity);
   }

   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (level.isClientSide) {
         spawnParticles(level, pos);
      } else {
         activate(state, level, pos);
      }

      return stack.getItem() instanceof BlockItem && new BlockPlaceContext(player, hand, stack, hit).canPlace()
         ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
         : ItemInteractionResult.SUCCESS;
   }

   private static void activate(BlockState state, Level level, BlockPos pos) {
      spawnParticles(level, pos);
      if (!(Boolean)state.getValue(LIT)) {
         level.setBlock(pos, (BlockState)state.setValue(LIT, true), 3);
      }
   }

   public boolean isRandomlyTicking(BlockState state) {
      return (Boolean)state.getValue(LIT);
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
      if ((Boolean)state.getValue(LIT)) {
         level.setBlock(pos, (BlockState)state.setValue(LIT, false), 3);
      }
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
      if ((Boolean)state.getValue(LIT)) {
         spawnParticles(level, pos);
      }
   }

   private static void spawnParticles(Level level, BlockPos pos) {
      RandomSource random = level.random;

      for (Direction direction : Direction.values()) {
         BlockPos offsetPos = pos.relative(direction);
         if (!level.getBlockState(offsetPos).isSolidRender(level, offsetPos)) {
            Axis axis = direction.getAxis();
            double d1 = axis == Axis.X ? 0.5 + 0.5625 * direction.getStepX() : random.nextFloat();
            double d2 = axis == Axis.Y ? 0.5 + 0.5625 * direction.getStepY() : random.nextFloat();
            double d3 = axis == Axis.Z ? 0.5 + 0.5625 * direction.getStepZ() : random.nextFloat();
            level.addParticle(DustParticleOptions.REDSTONE, pos.getX() + d1, pos.getY() + d2, pos.getZ() + d3, 0.0, 0.0, 0.0);
         }
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{LIT});
   }

   @Override
   public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, BlockState queryState, BlockPos queryPos) {
      return (BlockState)this.getBlockDisguisedAs().defaultBlockState().setValue(LIT, (Boolean)state.getValue(LIT));
   }
}

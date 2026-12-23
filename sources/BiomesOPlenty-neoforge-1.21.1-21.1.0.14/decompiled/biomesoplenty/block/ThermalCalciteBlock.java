package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

public class ThermalCalciteBlock extends Block {
   public static final IntegerProperty DISTANCE = IntegerProperty.create("distance", 1, 5);

   public ThermalCalciteBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(DISTANCE, 5));
   }

   public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand) {
      super.animateTick(stateIn, worldIn, pos, rand);
      if (worldIn.getBlockState(pos.above()).getFluidState().getType() == Fluids.WATER && worldIn.getBlockState(pos.above()).getFluidState().getAmount() == 8) {
         worldIn.addAlwaysVisibleParticle(
            ParticleTypes.BUBBLE_COLUMN_UP,
            pos.getX() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 2.0,
            pos.getY() + 1.0,
            pos.getZ() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 2.0,
            0.0,
            0.0,
            0.0
         );
      }
   }

   public void tick(BlockState p_221369_, ServerLevel p_221370_, BlockPos p_221371_, RandomSource p_221372_) {
      p_221370_.setBlock(p_221371_, updateDistance(p_221369_, p_221370_, p_221371_), 3);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (stack.is(ItemTags.PICKAXES) && state.getBlock() == BOPBlocks.THERMAL_CALCITE) {
         if (!level.isClientSide) {
            int distance = (Integer)state.getValue(DISTANCE);
            level.playSound((Player)null, pos, SoundEvents.CALCITE_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlock(pos, (BlockState)BOPBlocks.THERMAL_CALCITE_VENT.defaultBlockState().setValue(DISTANCE, distance), 11);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
      }
   }

   public BlockState updateShape(BlockState p_54440_, Direction p_54441_, BlockState p_54442_, LevelAccessor p_54443_, BlockPos p_54444_, BlockPos p_54445_) {
      int i = getDistanceAt(p_54442_) + 1;
      if (i != 1 || (Integer)p_54440_.getValue(DISTANCE) != i) {
         p_54443_.scheduleTick(p_54444_, this, 1);
      }

      return p_54440_;
   }

   private static BlockState updateDistance(BlockState p_54436_, LevelAccessor p_54437_, BlockPos p_54438_) {
      int i = 5;
      MutableBlockPos blockpos$mutableblockpos = new MutableBlockPos();

      for (Direction direction : Direction.values()) {
         blockpos$mutableblockpos.setWithOffset(p_54438_, direction);
         i = Math.min(i, getDistanceAt(p_54437_.getBlockState(blockpos$mutableblockpos)) + 1);
         if (i == 1) {
            break;
         }
      }

      return (BlockState)p_54436_.setValue(DISTANCE, i);
   }

   private static int getDistanceAt(BlockState p_54464_) {
      return getOptionalDistanceAt(p_54464_).orElse(5);
   }

   public static OptionalInt getOptionalDistanceAt(BlockState p_277868_) {
      if (p_277868_.getFluidState().getType() != Fluids.WATER
         && p_277868_.getFluidState().getType() != Fluids.LAVA
         && !(p_277868_.getBlock() instanceof IceBlock)
         && !(p_277868_.getBlock() instanceof MagmaBlock)) {
         return p_277868_.hasProperty(DISTANCE) ? OptionalInt.of((Integer)p_277868_.getValue(DISTANCE)) : OptionalInt.empty();
      } else {
         return OptionalInt.of(0);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> p_54447_) {
      p_54447_.add(new Property[]{DISTANCE});
   }

   public BlockState getStateForPlacement(BlockPlaceContext p_54424_) {
      BlockState blockstate = this.defaultBlockState();
      return updateDistance(blockstate, p_54424_.getLevel(), p_54424_.getClickedPos());
   }
}

package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SpeakerBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class SpeakerBlock extends Block implements EntityBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty ANTIQUE = ModBlockProperties.ANTIQUE;
   private static final int POWERED_TICKS = 40;
   public static final int SPEAK_EVENT = 0;

   public SpeakerBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(ANTIQUE, false))
            .setValue(POWERED, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, POWERED, ANTIQUE});
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
      super.neighborChanged(state, level, pos, neighborBlock, fromPos, moving);
      if (!level.isClientSide) {
         boolean hasPower = (Boolean)state.getValue(POWERED);
         if (hasPower != level.hasNeighborSignal(pos)) {
            if (hasPower) {
               level.scheduleTick(pos, this, 40);
            } else {
               this.updatePower(state, level, pos);
            }
         }
      }
   }

   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      this.updatePower(state, level, pos);
   }

   public void updatePower(BlockState state, Level world, BlockPos pos) {
      if (!world.isClientSide()) {
         boolean pow = world.hasNeighborSignal(pos);
         if (pow != (Boolean)state.getValue(POWERED)) {
            world.setBlock(pos, (BlockState)state.setValue(POWERED, pow), 2);
            Direction facing = (Direction)state.getValue(FACING);
            if (pow && world.isEmptyBlock(pos.relative(facing)) && world.getBlockEntity(pos) instanceof SpeakerBlockTile tile) {
               tile.sendMessage();
               world.gameEvent(null, GameEvent.INSTRUMENT_PLAY, pos);
            }
         }
      }
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (level.getBlockEntity(pos) instanceof SpeakerBlockTile tile) {
         if (!(Boolean)state.getValue(ANTIQUE) && Utils.mayPerformBlockAction(player, pos, stack) && stack.is(ModRegistry.ANTIQUE_INK.get())) {
            level.playSound(null, pos, SoundEvents.INK_SAC_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(ANTIQUE, true));
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, Context.of(player, level.getBlockState(pos)));
            stack.consume(1, player);
            if (player instanceof ServerPlayer serverPlayer) {
               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
               player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide);
         } else {
            if (player instanceof ServerPlayer serverPlayer) {
               Utils.openGuiIfPossible(tile, serverPlayer, stack, hitResult.getDirection(), hitResult.getLocation());
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide);
         }
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new SpeakerBlockTile(pPos, pState);
   }

   public boolean triggerEvent(BlockState state, Level world, BlockPos pos, int eventID, int eventParam) {
      if (eventID == 0) {
         Direction facing = (Direction)state.getValue(FACING);
         world.addParticle(
            (ParticleOptions)ModParticles.SPEAKER_SOUND.get(),
            pos.getX() + 0.5 + facing.getStepX() * 0.725,
            pos.getY() + 0.5,
            pos.getZ() + 0.5 + facing.getStepZ() * 0.725,
            world.random.nextInt(24) / 24.0,
            0.0,
            0.0
         );
         return true;
      } else {
         return super.triggerEvent(state, world, pos, eventID, eventParam);
      }
   }
}

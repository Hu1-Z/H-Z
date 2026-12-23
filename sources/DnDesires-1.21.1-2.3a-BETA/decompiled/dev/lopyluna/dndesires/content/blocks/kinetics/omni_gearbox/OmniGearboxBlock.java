package dev.lopyluna.dndesires.content.blocks.kinetics.omni_gearbox;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.ticks.TickPriority;
import org.jetbrains.annotations.NotNull;

public class OmniGearboxBlock extends KineticBlock implements IBE<OmniGearboxBE> {
   public static final BooleanProperty UP_SHAFT = BooleanProperty.create("top_shaft");
   public static final BooleanProperty DOWN_SHAFT = BooleanProperty.create("bottom_shaft");
   public static final BooleanProperty NORTH_SHAFT = BooleanProperty.create("north_shaft");
   public static final BooleanProperty EAST_SHAFT = BooleanProperty.create("east_shaft");
   public static final BooleanProperty SOUTH_SHAFT = BooleanProperty.create("south_shaft");
   public static final BooleanProperty WEST_SHAFT = BooleanProperty.create("west_shaft");

   public OmniGearboxBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(UP_SHAFT, true))
                        .setValue(DOWN_SHAFT, true))
                     .setValue(NORTH_SHAFT, true))
                  .setValue(EAST_SHAFT, true))
               .setValue(SOUTH_SHAFT, true))
            .setValue(WEST_SHAFT, true)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{UP_SHAFT, DOWN_SHAFT, NORTH_SHAFT, EAST_SHAFT, SOUTH_SHAFT, WEST_SHAFT});
   }

   public InteractionResult onWrenched(BlockState pState, UseOnContext pContext) {
      Level pLevel = pContext.getLevel();
      Direction clickedFace = pContext.getClickedFace();
      BlockState pStateNew = pState;
      BlockPos pClicked = pContext.getClickedPos();
      pStateNew = clickedFace == Direction.UP ? (BlockState)pStateNew.cycle(UP_SHAFT) : pStateNew;
      pStateNew = clickedFace == Direction.DOWN ? (BlockState)pStateNew.cycle(DOWN_SHAFT) : pStateNew;
      pStateNew = clickedFace == Direction.NORTH ? (BlockState)pStateNew.cycle(NORTH_SHAFT) : pStateNew;
      pStateNew = clickedFace == Direction.EAST ? (BlockState)pStateNew.cycle(EAST_SHAFT) : pStateNew;
      pStateNew = clickedFace == Direction.SOUTH ? (BlockState)pStateNew.cycle(SOUTH_SHAFT) : pStateNew;
      pStateNew = clickedFace == Direction.WEST ? (BlockState)pStateNew.cycle(WEST_SHAFT) : pStateNew;
      this.detachKinetics(pLevel, pClicked, true);
      KineticBlockEntity.switchToBlockState(pLevel, pClicked, this.updateAfterWrenched(pStateNew, pContext));
      if (pLevel.getBlockState(pClicked) != pState) {
         AllSoundEvents.WRENCH_ROTATE.playOnServer(pLevel, pClicked, 1.0F, pLevel.random.nextFloat() + 0.5F);
      }

      return InteractionResult.SUCCESS;
   }

   public void detachKinetics(Level pLevel, BlockPos pPos, boolean reAttachNextTick) {
      BlockEntity be = pLevel.getBlockEntity(pPos);
      if (be instanceof KineticBlockEntity) {
         RotationPropagator.handleRemoved(pLevel, pPos, (KineticBlockEntity)be);
         if (reAttachNextTick) {
            pLevel.scheduleTick(pPos, this, 1, TickPriority.EXTREMELY_HIGH);
         }
      }
   }

   public void tick(@NotNull BlockState state, ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
      if (level.getBlockEntity(pos) instanceof KineticBlockEntity kbe) {
         RotationPropagator.handleAdded(level, pos, kbe);
      }
   }

   public PushReaction getPistonPushReaction(@NotNull BlockState pState) {
      return PushReaction.PUSH_ONLY;
   }

   public Axis getRotationAxis(BlockState pState) {
      return Axis.Y;
   }

   @NotNull
   protected BlockState rotate(BlockState state, Rotation rotation) {
      Boolean NORTH = (Boolean)state.getValue(NORTH_SHAFT);
      Boolean EAST = (Boolean)state.getValue(EAST_SHAFT);
      Boolean SOUTH = (Boolean)state.getValue(SOUTH_SHAFT);
      Boolean WEST = (Boolean)state.getValue(WEST_SHAFT);

      return switch (rotation) {
         case NONE -> state;
         case CLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH_SHAFT, WEST)).setValue(SOUTH_SHAFT, EAST))
               .setValue(EAST_SHAFT, NORTH))
            .setValue(WEST_SHAFT, SOUTH);
         case CLOCKWISE_180 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH_SHAFT, SOUTH)).setValue(SOUTH_SHAFT, NORTH))
               .setValue(EAST_SHAFT, WEST))
            .setValue(WEST_SHAFT, EAST);
         case COUNTERCLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH_SHAFT, EAST)).setValue(SOUTH_SHAFT, WEST))
               .setValue(EAST_SHAFT, SOUTH))
            .setValue(WEST_SHAFT, NORTH);
         default -> throw new MatchException(null, null);
      };
   }

   @NotNull
   protected BlockState mirror(@NotNull BlockState state, Mirror mirror) {
      return switch (mirror) {
         case NONE -> state;
         case LEFT_RIGHT -> (BlockState)((BlockState)state.setValue(NORTH_SHAFT, (Boolean)state.getValue(SOUTH_SHAFT)))
            .setValue(SOUTH_SHAFT, (Boolean)state.getValue(NORTH_SHAFT));
         case FRONT_BACK -> (BlockState)((BlockState)state.setValue(EAST_SHAFT, (Boolean)state.getValue(WEST_SHAFT)))
            .setValue(WEST_SHAFT, (Boolean)state.getValue(EAST_SHAFT));
         default -> throw new MatchException(null, null);
      };
   }

   public boolean hasShaftTowards(LevelReader pLevel, BlockPos pPos, BlockState pState, Direction pFace) {
      return pFace == Direction.UP && (Boolean)pState.getValue(UP_SHAFT)
         || pFace == Direction.DOWN && (Boolean)pState.getValue(DOWN_SHAFT)
         || pFace == Direction.NORTH && (Boolean)pState.getValue(NORTH_SHAFT)
         || pFace == Direction.EAST && (Boolean)pState.getValue(EAST_SHAFT)
         || pFace == Direction.SOUTH && (Boolean)pState.getValue(SOUTH_SHAFT)
         || pFace == Direction.WEST && (Boolean)pState.getValue(WEST_SHAFT);
   }

   public Class<OmniGearboxBE> getBlockEntityClass() {
      return OmniGearboxBE.class;
   }

   public BlockEntityType<? extends OmniGearboxBE> getBlockEntityType() {
      return (BlockEntityType<? extends OmniGearboxBE>)DesiresBETypes.GEARBOX.get();
   }
}

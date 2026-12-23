package com.railwayteam.railways.content.smokestack.block.variable;

import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.content.smokestack.RotationType;
import com.railwayteam.railways.content.smokestack.SmokestackStyle;
import com.railwayteam.railways.util.ShapeWrapper;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import java.util.EnumMap;
import java.util.function.Supplier;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public non-sealed class SmokeStackExtenderBlock extends Block implements ProperWaterloggedBlock, IWrenchable, VariableStack {
   public static final EnumProperty<SmokestackStyle> STYLE = VariableSmokeStackBlock.STYLE;
   protected final RotationType rotationType;
   protected final EnumMap<VariableStackPart, ShapeWrapper> shape;
   protected final Supplier<BlockStateBlockItemGroup<SmokestackStyle.Context, SmokestackStyle>> cycleGroup;
   protected final Supplier<VariableSmokeStackBlock> baseBlock;
   protected final EnumProperty<VariableStackPart> partProperty;
   protected final VariableStackPart defaultPart;
   private static final ThreadLocal<RotationType> definitionRotationType = new ThreadLocal<>();
   private static final ThreadLocal<EnumProperty<VariableStackPart>> definitionPartProperty = new ThreadLocal<>();

   private static Properties setDefinitionValues(Properties properties, RotationType rotationType, EnumProperty<VariableStackPart> partProperty) {
      definitionRotationType.set(rotationType);
      definitionPartProperty.set(partProperty);
      return properties;
   }

   public SmokeStackExtenderBlock(
      Properties properties,
      RotationType rotationType,
      EnumMap<VariableStackPart, ShapeWrapper> shape,
      Supplier<BlockStateBlockItemGroup<SmokestackStyle.Context, SmokestackStyle>> cycleGroup,
      Supplier<VariableSmokeStackBlock> baseBlock,
      EnumProperty<VariableStackPart> partProperty,
      VariableStackPart defaultPart
   ) {
      super(setDefinitionValues(properties, rotationType, partProperty));
      this.rotationType = rotationType;
      this.shape = shape;
      this.cycleGroup = cycleGroup;
      this.baseBlock = baseBlock;
      this.partProperty = partProperty;
      this.defaultPart = defaultPart;
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false)).setValue(STYLE, SmokestackStyle.STEEL))
            .setValue(partProperty, defaultPart)
      );
   }

   @Override
   public EnumProperty<VariableStackPart> partProperty() {
      return this.partProperty;
   }

   @Override
   public VariableStackPart defaultPart() {
      return this.defaultPart;
   }

   public VariableSmokeStackBlock baseBlock() {
      return this.baseBlock.get();
   }

   protected RotationType getConstructSafeRotationType() {
      return this.rotationType != null ? this.rotationType : definitionRotationType.get();
   }

   protected EnumProperty<VariableStackPart> getConstructSafePartProperty() {
      return this.partProperty != null ? this.partProperty : definitionPartProperty.get();
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{WATERLOGGED, STYLE, this.getConstructSafePartProperty()}));
      this.getConstructSafeRotationType().createBlockStateDefinition(builder);
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return this.cycleGroup.get().get((SmokestackStyle)state.getValue(STYLE)).asStack();
   }

   public FluidState getFluidState(BlockState state) {
      return this.fluidState(state);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = this.rotationType.getStateForPlacement(context, this.defaultBlockState());
      return this.withWater(state, context);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return this.rotationType.rotate(state, rotation);
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return this.rotationType.mirror(state, mirror);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.rotationType.getShape(state, this.shape.get(state.getValue(this.partProperty)));
   }

   public BlockPos findRoot(LevelAccessor pLevel, BlockPos pPos) {
      BlockPos currentPos = pPos.below();

      while (true) {
         BlockState blockState = pLevel.getBlockState(currentPos);
         if (!blockState.is(this)) {
            return currentPos;
         }

         currentPos = currentPos.below();
      }
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      BlockPos rootPos = this.findRoot(level, pos);
      BlockState rootState = level.getBlockState(rootPos);
      return rootState.getBlock() instanceof VariableSmokeStackBlock rootBlock
         ? rootBlock.useItemOn(
            stack, rootState, level, rootPos, player, hand, new BlockHitResult(hit.getLocation(), hit.getDirection(), rootPos, hit.isInside())
         )
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockState below = level.getBlockState(pos.below());
      return (below.is(this) || below.is(this.baseBlock())) && ((VariableStackPart)below.getValue(this.partProperty)).isFullHeight();
   }

   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      this.updateWater(level, state, currentPos);
      if (direction.getAxis() != Axis.Y) {
         return state;
      }

      if (direction == Direction.UP) {
         boolean connected = ((VariableStackPart)state.getValue(this.partProperty)).isSegment();
         boolean shouldConnect = level.getBlockState(currentPos.above()).is(this);
         if (!connected && shouldConnect) {
            return (BlockState)state.setValue(this.partProperty, VariableStackPart.SEGMENT);
         } else {
            return connected && !shouldConnect ? (BlockState)state.setValue(this.partProperty, VariableStackPart.DOUBLE) : state;
         }
      } else {
         if (!state.canSurvive(level, currentPos)) {
            return Blocks.AIR.defaultBlockState();
         }

         BlockState below = level.getBlockState(currentPos.below());
         return this.rotationType.cloneRotation((BlockState)state.setValue(STYLE, (SmokestackStyle)below.getValue(STYLE)), below);
      }
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      if (oldState.getBlock() != this || oldState.getValue(this.partProperty) != state.getValue(this.partProperty)) {
         VariableSmokeStackBlock.queueHeightUpdate(level, this.findRoot(level, pos));
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (newState.getBlock() != this) {
         VariableSmokeStackBlock.queueHeightUpdate(level, this.findRoot(level, pos));
      }
   }

   public BlockPos getInformationSource(Level level, BlockPos pos, BlockState state) {
      return this.findRoot(level, pos);
   }

   public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
      Level world = context.getLevel();
      BlockPos pos = context.getClickedPos();
      if (context.getClickLocation().y < context.getClickedPos().getY() + 0.5F
         || this.defaultPart.isFullHeight()
         || state.getValue(this.partProperty) == VariableStackPart.SINGLE) {
         return super.onSneakWrenched(state, context);
      }

      if (!(world instanceof ServerLevel)) {
         return InteractionResult.SUCCESS;
      }

      world.setBlock(pos, (BlockState)state.setValue(this.partProperty, VariableStackPart.SINGLE), 3);
      world.playSound(null, pos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.0F, 0.5F);
      return InteractionResult.SUCCESS;
   }

   protected UseOnContext relocateContext(UseOnContext context, BlockPos target) {
      return new UseOnContext(
         context.getPlayer(), context.getHand(), new BlockHitResult(context.getClickLocation(), context.getClickedFace(), target, context.isInside())
      );
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      Level level = context.getLevel();
      BlockPos rootPos = this.findRoot(level, context.getClickedPos());
      BlockState rootState = level.getBlockState(rootPos);
      VariableSmokeStackBlock baseBlock = this.baseBlock();
      return rootState.is(baseBlock) ? baseBlock.onWrenched(rootState, this.relocateContext(context, rootPos)) : super.onWrenched(state, context);
   }
}

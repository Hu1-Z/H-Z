package com.railwayteam.railways.content.smokestack.block.variable;

import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.content.smokestack.RotationType;
import com.railwayteam.railways.content.smokestack.SmokeEmissionParams;
import com.railwayteam.railways.content.smokestack.SmokestackStyle;
import com.railwayteam.railways.content.smokestack.block.StyledSmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.be.SmokeStackBlockEntity;
import com.railwayteam.railways.util.ShapeWrapper;
import java.util.EnumMap;
import java.util.function.Supplier;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public non-sealed class VariableSmokeStackBlock extends StyledSmokeStackBlock implements VariableStack {
   public static final EnumProperty<VariableStackPart> PART = EnumProperty.create("part", VariableStackPart.class);
   public static final EnumProperty<VariableStackPart> PART_NO_HALF = EnumProperty.create("part", VariableStackPart.class, VariableStackPart::isFullHeight);
   protected final EnumMap<VariableStackPart, ShapeWrapper> shape;
   protected final Supplier<SmokeStackExtenderBlock> extenderBlock;
   protected final EnumProperty<VariableStackPart> partProperty;
   protected final VariableStackPart defaultPart;
   private static final ThreadLocal<EnumProperty<VariableStackPart>> definitionPartProperty = new ThreadLocal<>();
   private static final ThreadLocal<VariableStackPart> definitionDefaultPart = new ThreadLocal<>();

   private static Properties setDefinitionValues(Properties properties, EnumProperty<VariableStackPart> partProperty, VariableStackPart defaultPart) {
      definitionPartProperty.set(partProperty);
      definitionDefaultPart.set(defaultPart);
      return properties;
   }

   public VariableSmokeStackBlock(
      Properties properties,
      RotationType rotationType,
      SmokeEmissionParams emissionParams,
      EnumMap<VariableStackPart, ShapeWrapper> shape,
      boolean createsStationarySmoke,
      Supplier<BlockStateBlockItemGroup<SmokestackStyle.Context, SmokestackStyle>> cycleGroup,
      Supplier<SmokeStackExtenderBlock> extenderBlock,
      EnumProperty<VariableStackPart> partProperty,
      VariableStackPart defaultPart
   ) {
      super(
         setDefinitionValues(properties, partProperty, defaultPart), rotationType, emissionParams, shape.get(defaultPart), createsStationarySmoke, cycleGroup
      );
      this.shape = shape;
      this.extenderBlock = extenderBlock;
      this.partProperty = partProperty;
      this.defaultPart = defaultPart;
   }

   @Override
   public EnumProperty<VariableStackPart> partProperty() {
      return this.partProperty;
   }

   @Override
   public VariableStackPart defaultPart() {
      return this.defaultPart;
   }

   public SmokeStackExtenderBlock extenderBlock() {
      return this.extenderBlock.get();
   }

   protected EnumProperty<VariableStackPart> getConstructSafePartProperty() {
      return this.partProperty != null ? this.partProperty : definitionPartProperty.get();
   }

   protected VariableStackPart getConstructSafeDefaultPart() {
      return this.defaultPart != null ? this.defaultPart : definitionDefaultPart.get();
   }

   @Override
   protected BlockState makeDefaultState() {
      return (BlockState)super.makeDefaultState().setValue(this.getConstructSafePartProperty(), this.getConstructSafeDefaultPart());
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{this.getConstructSafePartProperty()}));
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.rotationType.getShape(state, this.shape.get(state.getValue(this.partProperty)));
   }

   @Override
   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      state = super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
      if (direction.getAxis() != Axis.Y) {
         return state;
      }

      if (direction == Direction.UP) {
         boolean connected = ((VariableStackPart)state.getValue(this.partProperty)).isSegment();
         BlockState above = level.getBlockState(currentPos.above());
         boolean shouldConnect = above.is(this.extenderBlock());
         if (!connected && shouldConnect) {
            return (BlockState)state.setValue(this.partProperty, VariableStackPart.SEGMENT);
         }

         if (connected && !shouldConnect) {
            return (BlockState)state.setValue(this.partProperty, VariableStackPart.DOUBLE);
         }
      }

      return state.canSurvive(level, currentPos) ? state : Blocks.AIR.defaultBlockState();
   }

   public static void queueHeightUpdate(LevelAccessor level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof VariableSmokeStackBlock block && !level.getBlockTicks().hasScheduledTick(pos, block)) {
         level.scheduleTick(pos, block, 1);
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      this.withBlockEntityDo(level, pos, SmokeStackBlockEntity::updateHeight);
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      super.onPlace(state, level, pos, oldState, movedByPiston);
      if (oldState.getBlock() != this || oldState.getValue(this.partProperty) != state.getValue(this.partProperty)) {
         queueHeightUpdate(level, pos);
      }
   }

   @Override
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      ItemStack heldItem = pPlayer.getItemInHand(pHand);
      if (heldItem.is(this.getCloneItemStack(pState, pHit, pLevel, pPos, pPlayer).getItem())) {
         incrementSize(pLevel, pPos);
         return ItemInteractionResult.SUCCESS;
      } else {
         return super.useItemOn(stack, pState, pLevel, pPos, pPlayer, pHand, pHit);
      }
   }

   public static void incrementSize(LevelAccessor level, BlockPos pos) {
      if (!level.isClientSide()) {
         BlockState base = level.getBlockState(pos);
         if (base.getBlock() instanceof VariableSmokeStackBlock baseBlock) {
            SoundType soundtype = base.getSoundType();
            float volume = (soundtype.getVolume() + 1.0F) / 2.0F;
            SoundEvent growSound = (SoundEvent)SoundEvents.NOTE_BLOCK_XYLOPHONE.value();
            SoundEvent hitSound = soundtype.getHitSound();
            EnumProperty basePartProperty = baseBlock.partProperty();
            VariableStackPart basePart = (VariableStackPart)base.getValue(basePartProperty);
            if (basePart == VariableStackPart.SINGLE) {
               level.setBlock(pos, (BlockState)base.setValue(basePartProperty, VariableStackPart.DOUBLE), 3);
               float pitch = (float)Math.pow(2.0, 0.08333333333333333);
               level.playSound(null, pos, growSound, SoundSource.BLOCKS, volume / 4.0F, pitch);
               level.playSound(null, pos, hitSound, SoundSource.BLOCKS, volume, pitch);
            } else {
               SmokeStackExtenderBlock extenderBlock = baseBlock.extenderBlock();
               EnumProperty<VariableStackPart> extenderPartProperty = extenderBlock.partProperty();
               MutableBlockPos currentPos = pos.mutable().move(Direction.UP);

               for (int i = 0; i <= 6; i++) {
                  BlockState state = level.getBlockState(currentPos);
                  if (!state.is(extenderBlock)) {
                     if (!state.canBeReplaced()) {
                        return;
                     }

                     BlockState newState = (BlockState)((BlockState)extenderBlock.defaultBlockState()
                           .setValue(extenderPartProperty, extenderBlock.defaultPart()))
                        .setValue(STYLE, (SmokestackStyle)base.getValue(STYLE));
                     level.setBlock(currentPos, baseBlock.rotationType.cloneRotation(newState, base), 3);
                     float pitch = (float)Math.pow(2.0, -(i * 2 - 1) / 12.0);
                     level.playSound(null, currentPos, growSound, SoundSource.BLOCKS, volume / 4.0F, pitch);
                     level.playSound(null, currentPos, hitSound, SoundSource.BLOCKS, volume, pitch);
                     return;
                  }

                  if (state.getValue(extenderPartProperty) == VariableStackPart.SINGLE) {
                     level.setBlock(currentPos, (BlockState)state.setValue(extenderPartProperty, VariableStackPart.DOUBLE), 3);
                     float pitch = (float)Math.pow(2.0, -(i * 2) / 12.0);
                     level.playSound(null, currentPos, growSound, SoundSource.BLOCKS, volume / 4.0F, pitch);
                     level.playSound(null, currentPos, hitSound, SoundSource.BLOCKS, volume, pitch);
                     return;
                  }

                  currentPos.move(Direction.UP);
               }
            }
         }
      }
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

      world.setBlock(pos, (BlockState)state.setValue(PART, VariableStackPart.SINGLE), 3);
      world.playSound(null, pos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.0F, 0.5F);
      return InteractionResult.SUCCESS;
   }
}

package net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.TripleTallBlock;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GrandfatherClockBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<GrandfatherClockBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            GrandfatherClockBlock.GrandfatherClockType.CODEC.fieldOf("kind").forGetter(GrandfatherClockBlock::getGrandfatherClockType), propertiesCodec()
         )
         .apply(instance, GrandfatherClockBlock::new)
   );
   public static final EnumProperty<TripleTallBlock> TRIPLE_TALL_BLOCK = ModProperties.TRIPLE_TALL_BLOCK;
   public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
   public static final int MAX_ROTATION_INDEX = RotationSegment.getMaxSegmentIndex();
   protected static final int MAX_ROTATIONS = MAX_ROTATION_INDEX + 1;
   private static final VoxelShape BOTTOM_BOTTOM_PIECE = box(1.0, 0.0, 1.0, 15.0, 2.0, 15.0);
   private static final VoxelShape BOTTOM_MIDDLE_PIECE = box(2.0, 2.0, 2.0, 14.0, 30.0, 14.0);
   private static final VoxelShape BOTTOM_TOP_PIECE = box(1.0, 30.0, 1.0, 15.0, 44.0, 15.0);
   private static final VoxelShape BOTTOM_SHAPE = Shapes.or(BOTTOM_BOTTOM_PIECE, new VoxelShape[]{BOTTOM_MIDDLE_PIECE, BOTTOM_TOP_PIECE});
   private static final VoxelShape MIDDLE_BOTTOM_PIECE = box(1.0, -16.0, 1.0, 15.0, -14.0, 15.0);
   private static final VoxelShape MIDDLE_MIDDLE_PIECE = box(2.0, -14.0, 2.0, 14.0, 14.0, 14.0);
   private static final VoxelShape MIDDLE_TOP_PIECE = box(1.0, 14.0, 1.0, 15.0, 28.0, 15.0);
   private static final VoxelShape MIDDLE_SHAPE = Shapes.or(MIDDLE_BOTTOM_PIECE, new VoxelShape[]{MIDDLE_MIDDLE_PIECE, MIDDLE_TOP_PIECE});
   private static final VoxelShape TOP_BOTTOM_PIECE = box(1.0, -32.0, 1.0, 15.0, -30.0, 15.0);
   private static final VoxelShape TOP_MIDDLE_PIECE = box(2.0, -30.0, 2.0, 14.0, -2.0, 14.0);
   private static final VoxelShape TOP_TOP_PIECE = box(1.0, -2.0, 1.0, 15.0, 12.0, 15.0);
   private static final VoxelShape TOP_SHAPE = Shapes.or(TOP_BOTTOM_PIECE, new VoxelShape[]{TOP_MIDDLE_PIECE, TOP_TOP_PIECE});
   private final GrandfatherClockBlock.GrandfatherClockType type;

   protected MapCodec<? extends GrandfatherClockBlock> codec() {
      return CODEC;
   }

   public GrandfatherClockBlock(GrandfatherClockBlock.GrandfatherClockType grandfatherClockType, Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false))
                  .setValue(TRIPLE_TALL_BLOCK, TripleTallBlock.BOTTOM))
               .setValue(TRIGGERED, false))
            .setValue(ROTATION, 0)
      );
      this.type = grandfatherClockType;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{TRIPLE_TALL_BLOCK, TRIGGERED, ROTATION, WATERLOGGED});
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((TripleTallBlock)state.getValue(TRIPLE_TALL_BLOCK)) {
         case TOP -> TOP_SHAPE;
         case MIDDLE -> MIDDLE_SHAPE;
         case BOTTOM -> BOTTOM_SHAPE;
      };
   }

   protected RenderShape getRenderShape(BlockState state) {
      return this.type == GrandfatherClockBlock.Type.QUARTZ ? RenderShape.MODEL : RenderShape.INVISIBLE;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new GrandfatherClockBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
      return state.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.TOP
         ? createTickerHelper(type, ModBlockEntityTypes.GRANDFATHER_CLOCK_BLOCK_ENTITY, GrandfatherClockBlockEntity::tick)
         : null;
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      TripleTallBlock currentPart = (TripleTallBlock)state.getValue(TRIPLE_TALL_BLOCK);
      if (direction.getAxis() != Axis.Y) {
         return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
      }

      switch (currentPart) {
         case TOP:
            if (direction == Direction.DOWN) {
               BlockState belowState = world.getBlockState(pos.below());
               return belowState.is(this) && belowState.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.MIDDLE
                  ? super.updateShape(state, direction, neighborState, world, pos, neighborPos)
                  : Blocks.AIR.defaultBlockState();
            }
            break;
         case MIDDLE:
            if (direction == Direction.UP) {
               BlockState aboveState = world.getBlockState(pos.above());
               return aboveState.is(this) && aboveState.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.TOP
                  ? super.updateShape(state, direction, neighborState, world, pos, neighborPos)
                  : Blocks.AIR.defaultBlockState();
            }

            if (direction == Direction.DOWN) {
               BlockState belowState = world.getBlockState(pos.below());
               return belowState.is(this) && belowState.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.BOTTOM
                  ? super.updateShape(state, direction, neighborState, world, pos, neighborPos)
                  : Blocks.AIR.defaultBlockState();
            }
            break;
         case BOTTOM:
            if (direction == Direction.UP) {
               BlockState aboveState = world.getBlockState(pos.above());
               if (!aboveState.is(this) || aboveState.getValue(TRIPLE_TALL_BLOCK) != TripleTallBlock.MIDDLE) {
                  world.destroyBlock(pos, true);
                  return Blocks.AIR.defaultBlockState();
               }
            }
      }

      return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockPos blockPos = ctx.getClickedPos();
      Level world = ctx.getLevel();
      FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
      boolean water = fluidState.getType() == Fluids.WATER;
      int rotation = RotationSegment.convertToSegment(ctx.getRotation());
      if (this.type == GrandfatherClockBlock.Type.QUARTZ) {
         rotation = ((rotation + 2) / 4 * 4 & 15) + 8 & 15;
      }

      return blockPos.getY() < world.getMaxBuildHeight() - 2
            && world.getBlockState(blockPos.above()).canBeReplaced(ctx)
            && world.getBlockState(blockPos.above(2)).canBeReplaced(ctx)
         ? (BlockState)((BlockState)((BlockState)super.getStateForPlacement(ctx).setValue(WATERLOGGED, water)).setValue(ROTATION, rotation))
            .setValue(TRIPLE_TALL_BLOCK, TripleTallBlock.BOTTOM)
         : null;
   }

   public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
      world.setBlock(
         pos.above(),
         withWaterloggedState(
            world,
            pos.above(),
            (BlockState)((BlockState)this.defaultBlockState().setValue(TRIPLE_TALL_BLOCK, TripleTallBlock.MIDDLE))
               .setValue(ROTATION, (Integer)state.getValue(ROTATION))
         ),
         3
      );
      world.setBlock(
         pos.above(2),
         withWaterloggedState(
            world,
            pos.above(2),
            (BlockState)((BlockState)this.defaultBlockState().setValue(TRIPLE_TALL_BLOCK, TripleTallBlock.TOP))
               .setValue(ROTATION, (Integer)state.getValue(ROTATION))
         ),
         3
      );
   }

   public static BlockState withWaterloggedState(LevelReader world, BlockPos pos, BlockState state) {
      return state.hasProperty(BlockStateProperties.WATERLOGGED) ? (BlockState)state.setValue(BlockStateProperties.WATERLOGGED, world.isWaterAt(pos)) : state;
   }

   public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
      if (this.type == GrandfatherClockBlock.Type.QUARTZ) {
         if (!world.isClientSide) {
            BlockPos bottomPos = getBottomPos(pos, (TripleTallBlock)state.getValue(TRIPLE_TALL_BLOCK));
            BlockState bottomState = world.getBlockState(bottomPos);
            if (!player.isCreative() && bottomState.is(this) && bottomState.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.BOTTOM) {
               dropResources(bottomState, world, bottomPos, world.getBlockEntity(bottomPos), player, player.getMainHandItem());
            }

            this.removeQuartzClockSections(world, bottomPos, pos);
         }

         return super.playerWillDestroy(world, pos, state, player);
      } else {
         if (!world.isClientSide) {
            if (player.isCreative()) {
               onBreakInCreative(world, pos, state, player);
            } else {
               dropResources(state, world, pos, null, player, player.getMainHandItem());
            }
         }

         return super.playerWillDestroy(world, pos, state, player);
      }
   }

   private static BlockPos getBottomPos(BlockPos pos, TripleTallBlock part) {
      return switch (part) {
         case TOP -> pos.below(2);
         case MIDDLE -> pos.below();
         case BOTTOM -> pos;
      };
   }

   private void removeQuartzClockSections(Level world, BlockPos bottomPos, BlockPos brokenPos) {
      int flags = 50;

      for (int offset = 0; offset < 3; offset++) {
         BlockPos sectionPos = bottomPos.above(offset);
         if (!sectionPos.equals(brokenPos)) {
            BlockState sectionState = world.getBlockState(sectionPos);
            if (sectionState.is(this)) {
               BlockState replacement = sectionState.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
               world.setBlock(sectionPos, replacement, flags);
            }
         }
      }
   }

   protected static void onBreakInCreative(Level world, BlockPos pos, BlockState state, Player player) {
      TripleTallBlock tripleTallBlock = (TripleTallBlock)state.getValue(TRIPLE_TALL_BLOCK);
      BlockPos blockPosBelow = pos.below();
      BlockState blockStateBelow = world.getBlockState(blockPosBelow);
      BlockPos blockPosFarBelow = pos.below(2);
      BlockState blockStateFarBelow = world.getBlockState(blockPosFarBelow);
      if (tripleTallBlock == TripleTallBlock.TOP) {
         if (blockStateBelow.is(state.getBlock()) && blockStateBelow.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.BOTTOM) {
            BlockState blockState2 = blockStateBelow.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
            world.setBlock(blockPosBelow, blockState2, 35);
            world.levelEvent(player, 2001, blockPosBelow, Block.getId(blockStateBelow));
         }

         if (blockStateFarBelow.is(state.getBlock()) && blockStateFarBelow.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.BOTTOM) {
            BlockState blockState3 = blockStateFarBelow.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
            world.setBlock(blockPosFarBelow, blockState3, 35);
            world.levelEvent(player, 2001, blockPosFarBelow, Block.getId(blockStateFarBelow));
         }
      } else if (tripleTallBlock == TripleTallBlock.MIDDLE
         && blockStateBelow.is(state.getBlock())
         && blockStateBelow.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.BOTTOM) {
         BlockState blockState2 = blockStateBelow.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
         world.setBlock(blockPosBelow, blockState2, 35);
         world.levelEvent(player, 2001, blockPosBelow, Block.getId(blockStateBelow));
      }
   }

   public void playerDestroy(Level world, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
      super.playerDestroy(world, player, pos, Blocks.AIR.defaultBlockState(), blockEntity, tool);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      if (!world.isClientSide && player instanceof ServerPlayer) {
         long time = world.getDayTime() % 24000L;
         String formattedTime = this.formatInGameTime(time);
         String symbol = (time < 0L || time >= 12300L) && time <= 23850L ? "§9☽§f " : "§6☀§f ";
         player.displayClientMessage(Component.literal(symbol + formattedTime), true);
      }

      return InteractionResult.SUCCESS;
   }

   private String formatInGameTime(long time) {
      int hours = (int)(time / 1000L + 6L) % 24;
      int minutes = (int)(time % 1000L * 60L / 1000L);
      String period = hours >= 12 ? "PM" : "AM";
      hours %= 12;
      if (hours == 0) {
         hours = 12;
      }

      return String.format("%02d:%02d %s", hours, minutes, period);
   }

   public GrandfatherClockBlock.GrandfatherClockType getGrandfatherClockType() {
      return this.type;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.tells_time")));
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(ROTATION, rotation.rotate((Integer)state.getValue(ROTATION), MAX_ROTATIONS));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return (BlockState)state.setValue(ROTATION, mirror.mirror((Integer)state.getValue(ROTATION), MAX_ROTATIONS));
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public interface GrandfatherClockType extends StringRepresentable {
      Map<String, GrandfatherClockBlock.GrandfatherClockType> TYPES = new Object2ObjectArrayMap();
      Codec<GrandfatherClockBlock.GrandfatherClockType> CODEC = Codec.stringResolver(StringRepresentable::getSerializedName, TYPES::get);
   }

   public enum Type implements GrandfatherClockBlock.GrandfatherClockType {
      OAK("oak"),
      SPRUCE("spruce"),
      BIRCH("birch"),
      JUNGLE("jungle"),
      ACACIA("acacia"),
      DARK_OAK("dark_oak"),
      MANGROVE("mangrove"),
      CHERRY("cherry"),
      BAMBOO("bamboo"),
      CRIMSON("crimson"),
      WARPED("warped"),
      QUARTZ("quartz"),
      PRINCESS("princess"),
      IRON("iron"),
      GLASS("iron"),
      UNDEAD("undead"),
      OMINOUS("ominous");

      private final String id;

      Type(final String id) {
         this.id = id;
         TYPES.put(id, this);
      }

      public String getSerializedName() {
         return this.id;
      }
   }
}

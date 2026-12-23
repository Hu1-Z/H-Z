package net.luckystudio.cozyhome.block.custom.clocks.wall_clock;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class WallClockBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<WallClockBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(WallClockBlock.ClockType.CODEC.fieldOf("kind").forGetter(WallClockBlock::getClockType), propertiesCodec())
         .apply(instance, WallClockBlock::new)
   );
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape NORTH_SHAPE = box(2.0, 2.0, 15.0, 14.0, 14.0, 16.0);
   private static final VoxelShape EAST_SHAPE = box(0.0, 2.0, 2.0, 1.0, 14.0, 14.0);
   private static final VoxelShape SOUTH_SHAPE = box(2.0, 2.0, 0.0, 14.0, 14.0, 1.0);
   private static final VoxelShape WEST_SHAPE = box(15.0, 2.0, 2.0, 16.0, 14.0, 14.0);
   private final WallClockBlock.ClockType type;

   protected MapCodec<? extends WallClockBlock> codec() {
      return CODEC;
   }

   public WallClockBlock(WallClockBlock.ClockType grandfatherClockType, Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, Boolean.FALSE));
      this.type = grandfatherClockType;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, WATERLOGGED});
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((Direction)state.getValue(FACING)) {
         case NORTH -> NORTH_SHAPE;
         case SOUTH -> SOUTH_SHAPE;
         case EAST -> EAST_SHAPE;
         case WEST -> WEST_SHAPE;
         default -> null;
      };
   }

   protected RenderShape getRenderShape(BlockState state) {
      return this.type == WallClockBlock.Type.QUARTZ ? RenderShape.MODEL : RenderShape.INVISIBLE;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new WallClockBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(type, ModBlockEntityTypes.WALL_CLOCK_BLOCK_ENTITY, WallClockBlockEntity::tick);
   }

   protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      return world.getBlockState(pos.relative(((Direction)state.getValue(FACING)).getOpposite())).isSolid();
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockState blockState = this.defaultBlockState();
      FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
      LevelReader worldView = ctx.getLevel();
      BlockPos blockPos = ctx.getClickedPos();
      Direction[] directions = ctx.getNearestLookingDirections();

      for (Direction direction : directions) {
         if (direction.getAxis().isHorizontal()) {
            Direction direction2 = direction.getOpposite();
            blockState = (BlockState)blockState.setValue(FACING, direction2);
            if (blockState.canSurvive(worldView, blockPos)) {
               return (BlockState)blockState.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
            }
         }
      }

      return null;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if (direction.getOpposite() == state.getValue(FACING) && !state.canSurvive(world, pos)) {
         return Blocks.AIR.defaultBlockState();
      }

      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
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

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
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

   public WallClockBlock.ClockType getClockType() {
      return this.type;
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.tells_time")));
   }

   public interface ClockType extends StringRepresentable {
      Map<String, WallClockBlock.ClockType> TYPES = new Object2ObjectArrayMap();
      Codec<WallClockBlock.ClockType> CODEC = Codec.stringResolver(StringRepresentable::getSerializedName, TYPES::get);
   }

   public enum Type implements WallClockBlock.ClockType {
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

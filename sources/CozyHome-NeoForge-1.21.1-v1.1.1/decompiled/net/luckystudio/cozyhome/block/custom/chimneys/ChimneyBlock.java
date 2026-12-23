package net.luckystudio.cozyhome.block.custom.chimneys;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.VerticalWithExtraConnectionBlock;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ChimneyBlock extends BaseEntityBlock {
   public static final MapCodec<ChimneyBlock> CODEC = simpleCodec(ChimneyBlock::new);
   public static final EnumProperty<VerticalWithExtraConnectionBlock> STACKABLE_BLOCK = ModProperties.VERTICAL_WITH_EXTRA_CONNECTION;
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   public static final VoxelShape SINGLE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   public static final VoxelShape TOP = Shapes.or(Block.box(0.0, 4.0, 0.0, 16.0, 16.0, 16.0), Block.box(2.0, 0.0, 2.0, 14.0, 4.0, 14.0));
   public static final VoxelShape MIDDLE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);
   public static final VoxelShape EXTRA = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   public static final VoxelShape BOTTOM = Shapes.or(Block.box(2.0, 4.0, 2.0, 14.0, 16.0, 14.0), Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0));

   public MapCodec<? extends ChimneyBlock> codec() {
      return CODEC;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new ChimneyBlockEntity(pos, state);
   }

   public ChimneyBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(STACKABLE_BLOCK, VerticalWithExtraConnectionBlock.HEAD))
            .setValue(LIT, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{STACKABLE_BLOCK, LIT});
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((VerticalWithExtraConnectionBlock)state.getValue(STACKABLE_BLOCK)) {
         case SINGLE -> SINGLE;
         case HEAD -> TOP;
         case MIDDLE -> MIDDLE;
         case EXTENDED -> EXTRA;
         case TAIL -> BOTTOM;
      };
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
      super.onPlace(state, world, pos, oldState, notify);
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockPos pos = ctx.getClickedPos();
      Level world = ctx.getLevel();
      boolean lit = false;
      if (world.getBlockState(pos.below()).is(this)) {
         lit = (Boolean)world.getBlockState(pos.below()).getValue(LIT);
      } else if (world.getBlockState(pos.above()).is(this)) {
         lit = (Boolean)world.getBlockState(pos.above()).getValue(LIT);
      }

      return (BlockState)((BlockState)this.defaultBlockState().setValue(STACKABLE_BLOCK, VerticalWithExtraConnectionBlock.SINGLE)).setValue(LIT, lit);
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      BlockPos relativeHeadBlockPos = pos.above();
      BlockPos relativeTailBlockPos = pos.below();
      BlockState relativeHeadBlock = world.getBlockState(relativeHeadBlockPos);
      BlockState relativeTailBlock = world.getBlockState(relativeTailBlockPos);
      int horizontalSides = 0;

      for (Direction dir : Plane.HORIZONTAL) {
         BlockState sideState = world.getBlockState(pos.relative(dir));
         if (sideState.getBlock() != Blocks.AIR) {
            horizontalSides++;
         }
      }

      VerticalWithExtraConnectionBlock LinearConnectionBlockType = this.getLinearConnectionBlockType(
         state, relativeHeadBlock, relativeTailBlock, horizontalSides
      );
      return (BlockState)state.setValue(STACKABLE_BLOCK, LinearConnectionBlockType);
   }

   private VerticalWithExtraConnectionBlock getLinearConnectionBlockType(
      BlockState state, BlockState relativeHeadBlock, BlockState relativeBlockTail, int sides
   ) {
      boolean isHeadBlockConnected = relativeHeadBlock.is(state.getBlock());
      boolean isTailBlockConnected = relativeBlockTail.is(state.getBlock());
      if (sides >= 3 && isTailBlockConnected) {
         return VerticalWithExtraConnectionBlock.EXTENDED;
      } else if (isHeadBlockConnected && isTailBlockConnected) {
         return VerticalWithExtraConnectionBlock.MIDDLE;
      } else if (isHeadBlockConnected) {
         return VerticalWithExtraConnectionBlock.TAIL;
      } else {
         return isTailBlockConnected ? VerticalWithExtraConnectionBlock.HEAD : VerticalWithExtraConnectionBlock.SINGLE;
      }
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return stack.isEmpty() ? this.toggleSmoke(world, pos, state, player) : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      if (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty() && player.getItemInHand(InteractionHand.OFF_HAND).isEmpty()) {
         this.toggleSmoke(world, pos, state, player);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   private ItemInteractionResult toggleSmoke(Level world, BlockPos pos, BlockState state, Player player) {
      if (!world.isClientSide) {
         boolean lit = !(Boolean)state.getValue(LIT);

         for (BlockPos chimneyPos : this.getConnectedChimneyPositions(world, pos, state.getBlock())) {
            BlockState chimneyState = world.getBlockState(chimneyPos);
            world.setBlock(chimneyPos, (BlockState)chimneyState.setValue(LIT, lit), 3);
         }

         world.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, lit ? 0.85F : 0.55F);
      }

      return ItemInteractionResult.SUCCESS;
   }

   private List<BlockPos> getConnectedChimneyPositions(LevelAccessor world, BlockPos pos, Block block) {
      List<BlockPos> positions = new ArrayList<>();

      for (int i = 0; i <= 17; i++) {
         BlockPos chimneyPos = pos.above(i);
         if (!world.getBlockState(chimneyPos).is(block)) {
            break;
         }

         positions.add(chimneyPos);
      }

      for (int i = 1; i <= 17; i++) {
         BlockPos chimneyPos = pos.below(i);
         if (!world.getBlockState(chimneyPos).is(block)) {
            break;
         }

         positions.add(chimneyPos);
      }

      return positions;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_empty_hand").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.toggle_smoke")));
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
      boolean shouldSmoke = (Boolean)state.getValue(LIT)
         && (
            state.getValue(STACKABLE_BLOCK) == VerticalWithExtraConnectionBlock.HEAD
               || state.getValue(STACKABLE_BLOCK) == VerticalWithExtraConnectionBlock.SINGLE
         );
      return world.isClientSide && shouldSmoke ? createTickerHelper(type, ModBlockEntityTypes.CHIMNEY_BLOCK_ENTITY, ChimneyBlockEntity::clientTick) : null;
   }
}

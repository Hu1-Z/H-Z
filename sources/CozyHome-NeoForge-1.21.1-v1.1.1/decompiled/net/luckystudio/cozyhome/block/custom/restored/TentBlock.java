package net.luckystudio.cozyhome.block.custom.restored;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class TentBlock extends SimpleHorizontalBlock implements EntityBlock, SimpleWaterloggedBlock {
   public static final MapCodec<TentBlock> CODEC = simpleCodec(TentBlock::new);
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty COLOR_REFRESH = BooleanProperty.create("color_refresh");

   public TentBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(FACING, Direction.NORTH))
                  .setValue(OPEN, false))
               .setValue(WATERLOGGED, false))
            .setValue(COLOR_REFRESH, false)
      );
   }

   @Override
   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{OPEN, WATERLOGGED, COLOR_REFRESH});
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      FluidState fluid = ctx.getLevel().getFluidState(ctx.getClickedPos());
      return (BlockState)((BlockState)super.getStateForPlacement(ctx).setValue(OPEN, false)).setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
   }

   public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      if (world.getBlockEntity(pos) instanceof TentBlockEntity tent) {
         int color = DyedItemColor.getOrDefault(stack, -393218);
         tent.setComponents(DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(color, false)).build());
         tent.syncColorUpdate();
      }

      super.setPlacedBy(world, pos, state, placer, stack);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (world.getBlockEntity(pos) instanceof TentBlockEntity tent && stack.getItem() instanceof DyeItem dye) {
         int oldColor = ModColorHandler.getBlockColor(tent, -393218);
         int newColor = ARGB32.opaque(dye.getDyeColor().getTextureDiffuseColor());
         if (oldColor == newColor) {
            player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
            return ItemInteractionResult.SUCCESS;
         }

         if (!world.isClientSide) {
            tent.setComponents(DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(newColor, false)).build());
            stack.consume(1, player);
            tent.syncColorUpdate();
         }

         return ItemInteractionResult.SUCCESS;
      } else {
         return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      if (!world.isClientSide) {
         world.setBlock(pos, (BlockState)state.cycle(OPEN), 3);
      }

      return InteractionResult.sidedSuccess(world.isClientSide);
   }

   protected void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      if (world.getBlockEntity(pos) instanceof TentBlockEntity) {
         world.setBlock(pos, (BlockState)state.cycle(COLOR_REFRESH), 3);
         world.getChunkSource().blockChanged(pos);
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(Component.translatable("tooltip.cozyhome.dyeable").withStyle(ChatFormatting.GRAY));
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TentBlockEntity(pos, state);
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }
}

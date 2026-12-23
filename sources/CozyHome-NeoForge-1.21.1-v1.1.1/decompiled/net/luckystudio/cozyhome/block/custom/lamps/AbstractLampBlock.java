package net.luckystudio.cozyhome.block.custom.lamps;

import java.util.List;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.VerticalLinearConnectionBlock;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.luckystudio.cozyhome.item.custom.PaintBrushItem;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.luckystudio.cozyhome.util.ModSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.InteractionHand;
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
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractLampBlock extends BaseEntityBlock implements ConnectingBlock {
   public static final EnumProperty<VerticalLinearConnectionBlock> CONNECTION = ModProperties.VERTICAL_CONNECTION;
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

   public AbstractLampBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(CONNECTION, VerticalLinearConnectionBlock.SINGLE))
               .setValue(FACING, Direction.NORTH))
            .setValue(LIT, Boolean.FALSE)
      );
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new LampBlockEntity(pos, state);
   }

   protected int getDefaultDyeColor() {
      return -17170434;
   }

   public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
      if (world.getBlockEntity(pos) instanceof LampBlockEntity lampBlockEntity) {
         int color = DyedItemColor.getOrDefault(itemStack, this.getDefaultDyeColor());
         DataComponentMap components = DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(color, false)).build();
         lampBlockEntity.setComponents(components);
         lampBlockEntity.setChanged();
         world.sendBlockUpdated(pos, state, state, 0);
      }

      super.setPlacedBy(world, pos, state, placer, itemStack);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{CONNECTION, FACING, LIT});
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      if (world.getBlockState(pos.below()).getBlock() == this) {
         return world.getBlockState(pos.below(2)).getBlock() == this
            ? world.getBlockState(pos.below(2)).getValue(CONNECTION) != VerticalLinearConnectionBlock.MIDDLE
            : true;
      } else {
         return Block.canSupportCenter(world, pos.below(), Direction.UP);
      }
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      if (this.canSurvive(ctx.getLevel().getBlockState(ctx.getClickedPos()), ctx.getLevel(), ctx.getClickedPos())
         && ctx.getLevel().getBlockState(ctx.getClickedPos().below()).getBlock() == this) {
         Direction direction = (Direction)ctx.getLevel().getBlockState(ctx.getClickedPos().below()).getValue(FACING);
         return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(CONNECTION, VerticalLinearConnectionBlock.HEAD))
               .setValue(FACING, direction))
            .setValue(LIT, (Boolean)ctx.getLevel().getBlockState(ctx.getClickedPos().below()).getValue(LIT));
      } else {
         return (BlockState)super.getStateForPlacement(ctx).setValue(FACING, ctx.getHorizontalDirection().getOpposite());
      }
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (world.getBlockEntity(pos) instanceof LampBlockEntity lampBlockEntity) {
         VerticalLinearConnectionBlock connection = (VerticalLinearConnectionBlock)state.getValue(CONNECTION);
         if (stack.getItem() instanceof PaintBrushItem) {
            DyedItemColor brushColorComponent = (DyedItemColor)stack.get(DataComponents.DYED_COLOR);
            if (brushColorComponent != null) {
               int brushColor = ARGB32.opaque(brushColorComponent.rgb());
               int blockColor = ModColorHandler.getBlockColor(lampBlockEntity, -17170434);
               if (blockColor == brushColor) {
                  player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
                  return ItemInteractionResult.SUCCESS;
               }

               DataComponentMap components = DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(brushColor, false)).build();
               lampBlockEntity.setComponents(components);
               lampBlockEntity.setChanged();
               world.sendBlockUpdated(pos, state, state, 0);
               return ItemInteractionResult.SUCCESS;
            }
         } else if (stack.getItem() instanceof DyeItem dyeItem) {
            int itemColor = dyeItem.getDyeColor().getTextureDiffuseColor();
            int blockColor = ModColorHandler.getBlockColor(lampBlockEntity, -17170434);
            int newColor = ARGB32.average(blockColor, itemColor);
            if (blockColor == newColor) {
               player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
               return ItemInteractionResult.SUCCESS;
            }

            DataComponentMap components = DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(newColor, false)).build();
            lampBlockEntity.setComponents(components);
            stack.consume(1, player);
            lampBlockEntity.setChanged();
            world.sendBlockUpdated(pos, state, state, 0);
         } else {
            if (stack.getItem() == this.asItem() && hit.getDirection() == Direction.UP) {
               return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            state = (BlockState)state.cycle(LIT);
            float f = state.getValue(LIT) ? 1.0F : 0.8F;
            if (connection == VerticalLinearConnectionBlock.HEAD) {
               world.setBlock(pos.below(), state, 3);
               if (world.getBlockState(pos.below(2)).getBlock() == this) {
                  world.setBlock(pos.below(2), state, 3);
               }
            } else if (connection == VerticalLinearConnectionBlock.MIDDLE) {
               world.setBlock(pos.above(), state, 3);
               world.setBlock(pos.below(), state, 3);
            } else if (connection == VerticalLinearConnectionBlock.TAIL) {
               world.setBlock(pos.above(), state, 3);
               if (world.getBlockState(pos.above(2)).getBlock() == this) {
                  world.setBlock(pos.above(2), state, 3);
               }
            }

            world.setBlock(pos, state, 3);
            world.playSound(player, pos, ModSoundEvents.LAMP_TOGGLE, SoundSource.BLOCKS, 0.3F, f);
         }

         return ItemInteractionResult.SUCCESS;
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      return this.canSurvive(state, world, pos)
         ? (BlockState)state.setValue(CONNECTION, VerticalLinearConnectionBlock.setVerticalConnection(state, world, pos))
         : Blocks.AIR.defaultBlockState();
   }

   @Override
   public boolean isMatchingBlock(BlockState targetState) {
      return targetState.getBlock() == this;
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(Component.translatable("tooltip.cozyhome.dyeable").withStyle(ChatFormatting.GRAY).append(""));
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.toggle_light")));
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_dye").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.sets_block_color")));
   }
}

package net.luckystudio.cozyhome.block.custom.seatable.chairs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.luckystudio.cozyhome.block.custom.AbstractSeatBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.interfaces.TuckableBlock;
import net.luckystudio.cozyhome.item.ModItems;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChairBlock extends AbstractSeatBlock implements TuckableBlock, SimpleWaterloggedBlock {
   public static final MapCodec<ChairBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ChairBlock.ChairType.CODEC.fieldOf("kind").forGetter(ChairBlock::getChairType), propertiesCodec())
         .apply(instance, ChairBlock::new)
   );
   public static final BooleanProperty TUCKED = ModProperties.TUCKED;
   public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
   private static final VoxelShape BASE_SHAPE = box(2.0, 0.0, 2.0, 14.0, 10.0, 14.0);
   public static final VoxelShape TUCKED_SOUTH = Shapes.or(Block.box(2.0, 0.0, -8.0, 14.0, 10.0, 4.0), Block.box(2.0, 10.0, 2.0, 14.0, 24.0, 4.0));
   public static final VoxelShape TUCKED_WEST = Shapes.or(Block.box(12.0, 0.0, 2.0, 24.0, 10.0, 14.0), Block.box(12.0, 10.0, 2.0, 14.0, 24.0, 14.0));
   public static final VoxelShape TUCKED_NORTH = Shapes.or(Block.box(2.0, 0.0, 12.0, 14.0, 10.0, 24.0), Block.box(2.0, 10.0, 12.0, 14.0, 24.0, 14.0));
   public static final VoxelShape TUCKED_EAST = Shapes.or(Block.box(-8.0, 0.0, 2.0, 4.0, 10.0, 14.0), Block.box(2.0, 10.0, 2.0, 4.0, 24.0, 14.0));
   private final ChairBlock.ChairType type;

   public ChairBlock(ChairBlock.ChairType chairType, Properties settings) {
      super(settings);
      ((BlockState)this.defaultBlockState().setValue(TUCKED, false)).setValue(ROTATION, 0);
      this.type = chairType;
   }

   @Override
   protected MapCodec<? extends AbstractSeatBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{TUCKED, ROTATION});
   }

   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      switch ((Integer)state.getValue(ROTATION)) {
         case 0:
            if ((Boolean)state.getValue(TUCKED)) {
               return TUCKED_SOUTH;
            }
         case 4:
            if ((Boolean)state.getValue(TUCKED)) {
               return TUCKED_WEST;
            }
         case 8:
            if ((Boolean)state.getValue(TUCKED)) {
               return TUCKED_NORTH;
            }
         case 12:
            if ((Boolean)state.getValue(TUCKED)) {
               return TUCKED_EAST;
            }
         case null:
         default:
            return BASE_SHAPE;
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      boolean isSneaking = Objects.requireNonNull(ctx.getPlayer()).isShiftKeyDown();
      int rotationOffset = isSneaking ? 180 : 0;
      return (BlockState)((BlockState)Objects.requireNonNull(super.getStateForPlacement(ctx)).setValue(TUCKED, false))
         .setValue(ROTATION, RotationSegment.convertToSegment(ctx.getRotation() + rotationOffset));
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
   }

   @Override
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (world.isClientSide) {
         return ItemInteractionResult.SUCCESS;
      }

      if (world.getBlockEntity(pos) instanceof ChairBlockEntity chairBlockEntity) {
         ItemStack storedItem = chairBlockEntity.getTheItem();
         if (stack.getItem() instanceof CushionItem && !stack.isEmpty() && storedItem.isEmpty()) {
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            ItemStack itemStack2 = stack.consumeAndReturn(1, player);
            if (chairBlockEntity.isEmpty()) {
               chairBlockEntity.setTheItem(itemStack2);
            }

            if (chairBlockEntity.getTheItem() == ModItems.HAY_CUSHION.getDefaultInstance()) {
               world.playSound(player, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
               world.playSound(player, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            chairBlockEntity.setChanged();
            world.sendBlockUpdated(pos, state, state, 3);
            world.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return ItemInteractionResult.SUCCESS;
         }

         if (chairBlockEntity.isEmpty() || stack.getItem() != Items.SHEARS) {
            if (!player.isShiftKeyDown() && !(Boolean)state.getValue(TUCKED)) {
               return super.useItemOn(stack, state, world, pos, player, hand, hit);
            }

            TuckableBlock.toggleTuck(state, world, pos, player);
            return ItemInteractionResult.SUCCESS;
         }

         ItemStack storedStack = chairBlockEntity.getTheItem();
         ItemStack itemToGive = storedStack.copy();
         if (player.getInventory().add(itemToGive)) {
            storedStack.shrink(1);
            if (storedStack.isEmpty()) {
               chairBlockEntity.setTheItem(ItemStack.EMPTY);
            }

            world.playSound(player, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
            chairBlockEntity.setChanged();
            world.sendBlockUpdated(pos, state, state, 3);
            world.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return ItemInteractionResult.SUCCESS;
         }
      }

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      if (world.isClientSide) {
         return InteractionResult.SUCCESS;
      }

      if (!player.isShiftKeyDown() && !(Boolean)state.getValue(TUCKED)) {
         return super.useWithoutItem(state, world, pos, player, hit);
      }

      TuckableBlock.toggleTuck(state, world, pos, player);
      return InteractionResult.SUCCESS;
   }

   public ChairBlock.ChairType getChairType() {
      return this.type;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand_while_sneaking").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.can_tuck_into_certain_blocks")));
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_cushion").withStyle(ChatFormatting.GRAY));
   }

   protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
      Containers.dropContentsOnDestroy(state, newState, world, pos);
      super.onRemove(state, world, pos, newState, moved);
   }

   @Override
   public float getSeatHeight(BlockState state) {
      return 0.65F;
   }

   @Override
   public float getSeatRotation(BlockState state, Level world, BlockPos pos) {
      return ModProperties.setSeatRotationFromRotation(state);
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(ROTATION, rotation.rotate((Integer)state.getValue(ROTATION), MAX_ROTATIONS));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return (BlockState)state.setValue(ROTATION, mirror.mirror((Integer)state.getValue(ROTATION), MAX_ROTATIONS));
   }

   public interface ChairType extends StringRepresentable {
      Map<String, ChairBlock.ChairType> TYPES = new Object2ObjectArrayMap();
      Codec<ChairBlock.ChairType> CODEC = Codec.stringResolver(StringRepresentable::getSerializedName, TYPES::get);
   }

   public enum Type implements ChairBlock.ChairType {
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

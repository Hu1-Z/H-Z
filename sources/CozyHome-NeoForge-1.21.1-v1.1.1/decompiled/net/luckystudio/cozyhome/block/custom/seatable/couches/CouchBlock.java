package net.luckystudio.cozyhome.block.custom.seatable.couches;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Objects;
import net.luckystudio.cozyhome.block.custom.AbstractSeatBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.HorizontalLinearConnectionBlock;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.luckystudio.cozyhome.item.ModItems;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CouchBlock extends AbstractSeatBlock implements ConnectingBlock {
   public static final MapCodec<CouchBlock> CODEC = simpleCodec(CouchBlock::new);
   public static final EnumProperty<HorizontalLinearConnectionBlock> CONNECTION = ModProperties.HORIZONTAL_CONNECTION;
   public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   private static final VoxelShape BASE_SHAPE = box(0.0, 2.0, 0.0, 16.0, 8.0, 16.0);

   public CouchBlock(Properties settings) {
      super(settings);
      ((BlockState)((BlockState)this.defaultBlockState().setValue(CONNECTION, HorizontalLinearConnectionBlock.SINGLE)).setValue(SHAPE, StairsShape.STRAIGHT))
         .setValue(FACING, Direction.NORTH);
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new CouchBlockEntity(pos, state);
   }

   public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
      if (world.getBlockEntity(pos) instanceof CouchBlockEntity couchBlockEntity) {
         int color = DyedItemColor.getOrDefault(itemStack, -17170434);
         DataComponentMap components = DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(color, false)).build();
         couchBlockEntity.setComponents(components);
         couchBlockEntity.setChanged();
         world.sendBlockUpdated(pos, state, state, 0);
      }

      super.setPlacedBy(world, pos, state, placer, itemStack);
   }

   @Override
   protected MapCodec<? extends AbstractSeatBlock> codec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return BASE_SHAPE;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING, CONNECTION, SHAPE});
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)Objects.requireNonNull(super.getStateForPlacement(ctx)).setValue(FACING, ctx.getHorizontalDirection());
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      return (BlockState)((BlockState)super.updateShape(state, direction, neighborState, world, pos, neighborPos)
            .setValue(CONNECTION, HorizontalLinearConnectionBlock.setHorizontalConnection(state, world, pos)))
         .setValue(SHAPE, ModProperties.setStairShapeNoFlip(state, world, pos));
   }

   @Override
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (world.getBlockEntity(pos) instanceof CouchBlockEntity couchBlockEntity) {
         ItemStack storedItem = couchBlockEntity.getTheItem();
         if (stack.getItem() instanceof DyeItem dyeItem) {
            int itemColor = dyeItem.getDyeColor().getTextureDiffuseColor();
            int blockColor = ModColorHandler.getBlockColor(couchBlockEntity, -17170434);
            int newColor = ARGB32.average(blockColor, itemColor);
            if (blockColor == newColor) {
               player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
               return ItemInteractionResult.SUCCESS;
            }

            DataComponentMap components = DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(newColor, false)).build();
            couchBlockEntity.setComponents(components);
            stack.consume(1, player);
            couchBlockEntity.setChanged();
            world.sendBlockUpdated(pos, state, state, 0);
            return ItemInteractionResult.SUCCESS;
         }

         if (stack.getItem() instanceof CushionItem && !stack.isEmpty() && storedItem.isEmpty()) {
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            ItemStack itemStack2 = stack.consumeAndReturn(1, player);
            if (couchBlockEntity.isEmpty()) {
               couchBlockEntity.setTheItem(itemStack2);
            }

            if (couchBlockEntity.getTheItem() == ModItems.HAY_CUSHION.getDefaultInstance()) {
               world.playSound(player, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
               world.playSound(player, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            couchBlockEntity.setChanged();
            world.sendBlockUpdated(pos, state, state, 3);
            world.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return ItemInteractionResult.SUCCESS;
         }

         if (couchBlockEntity.isEmpty() || stack.getItem() != Items.SHEARS) {
            return super.useItemOn(stack, state, world, pos, player, hand, hit);
         }

         ItemStack storedStack = couchBlockEntity.getTheItem();
         ItemStack itemToGive = storedStack.copy();
         if (player.getInventory().add(itemToGive)) {
            storedStack.shrink(1);
            if (storedStack.isEmpty()) {
               couchBlockEntity.setTheItem(ItemStack.EMPTY);
            }

            world.playSound(player, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
            couchBlockEntity.setChanged();
            world.sendBlockUpdated(pos, state, state, 3);
            world.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return ItemInteractionResult.SUCCESS;
         }
      }

      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
   }

   protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
      Containers.dropContentsOnDestroy(state, newState, world, pos);
      super.onRemove(state, world, pos, newState, moved);
   }

   public void fallOn(Level world, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
      super.fallOn(world, state, pos, entity, fallDistance * 0.5F);
   }

   public void updateEntityAfterFallOn(BlockGetter world, Entity entity) {
      if (entity.isSuppressingBounce()) {
         super.updateEntityAfterFallOn(world, entity);
      } else {
         this.bounceEntity(entity);
      }
   }

   private void bounceEntity(Entity entity) {
      Vec3 vec3d = entity.getDeltaMovement();
      if (vec3d.y < 0.0) {
         double d = entity instanceof LivingEntity ? 1.0 : 0.8;
         entity.setDeltaMovement(vec3d.x, -vec3d.y * 0.66F * d, vec3d.z);
      }
   }

   @Override
   public float getSeatRotation(BlockState state, Level world, BlockPos pos) {
      return ModProperties.setSeatRotationFromShape(state) + 180.0F;
   }

   @Override
   public float getSeatHeight(BlockState state) {
      return 0.4F;
   }

   @Override
   public boolean isMatchingBlock(BlockState targetState) {
      return targetState.getBlock() instanceof CouchBlock;
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(Component.translatable("tooltip.cozyhome.dyeable").withStyle(ChatFormatting.GRAY));
   }
}

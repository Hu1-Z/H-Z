package com.tacz.guns.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tacz.guns.block.entity.GunPegboardBlockEntity;
import com.tacz.guns.config.util.GunPegboardItemConfigRead;
import com.tacz.guns.item.GunPegboardItem;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GunPegboardBlock extends BaseEntityBlock {
   public static final MapCodec<GunPegboardBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.BOOL.fieldOf("glowing").forGetter(block -> block.glowing), propertiesCodec()).apply(instance, GunPegboardBlock::new)
   );
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty DYED = BooleanProperty.create("dyed");
   public static final EnumProperty<PegboardShape> SHAPE = EnumProperty.create("shape", PegboardShape.class);
   private static final VoxelShape NORTH_SHAPE = Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
   private static final VoxelShape SOUTH_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
   private static final VoxelShape WEST_SHAPE = Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape EAST_SHAPE = Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);
   private final boolean glowing;

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   public GunPegboardBlock() {
      this(false);
   }

   public GunPegboardBlock(boolean glowing) {
      this(glowing, Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(5.0F, 6.0F).noOcclusion().lightLevel(state -> glowing ? 10 : 0));
   }

   public GunPegboardBlock(boolean glowing, Properties properties) {
      super(properties.lightLevel(state -> glowing ? 10 : 0));
      this.glowing = glowing;
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(DYED, false))
            .setValue(SHAPE, PegboardShape.STRAIGHT)
      );
   }

   public boolean isGlowing() {
      return this.glowing;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, DYED, SHAPE});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new GunPegboardBlockEntity(pos, state);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction clickedFace = context.getClickedFace();
      BlockPos target = context.getClickedPos().relative(clickedFace.getOpposite());
      BlockState targetState = context.getLevel().getBlockState(target);
      BlockState state;
      if (!context.replacingClickedOnBlock() && targetState.getBlock() instanceof GunPegboardBlock) {
         Direction targetFacing = (Direction)targetState.getValue(FACING);
         if (GunPegboardSlotHelper.hasCorner(targetState) && clickedFace == ((PegboardShape)targetState.getValue(SHAPE)).getCornerFacing(targetFacing)) {
            targetFacing = clickedFace;
         }

         Direction playerFacing = context.getHorizontalDirection();
         Direction placedFacing = playerFacing.getAxis() == targetFacing.getAxis() ? targetFacing : playerFacing.getOpposite();
         state = (BlockState)this.defaultBlockState().setValue(FACING, placedFacing);
      } else if (clickedFace.getAxis() == Axis.Y) {
         state = (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
      } else {
         state = (BlockState)this.defaultBlockState().setValue(FACING, clickedFace);
      }

      return (BlockState)state.setValue(SHAPE, this.getConnectedShape(state, context.getLevel(), context.getClickedPos()));
   }

   private PegboardShape getConnectedShape(BlockState state, BlockGetter level, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      BlockState front = level.getBlockState(pos.relative(facing));
      if (front.getBlock() instanceof GunPegboardBlock) {
         Direction otherFacing = (Direction)front.getValue(FACING);
         if (otherFacing == facing.getCounterClockWise() && !hasStraightConnection(level, pos.relative(facing.getClockWise()), facing)) {
            return PegboardShape.CORNER_LEFT;
         }

         if (otherFacing == facing.getClockWise() && !hasStraightConnection(level, pos.relative(facing.getCounterClockWise()), facing)) {
            return PegboardShape.CORNER_RIGHT;
         }
      }

      return PegboardShape.STRAIGHT;
   }

   private static boolean hasStraightConnection(BlockGetter level, BlockPos pos, Direction facing) {
      BlockState neighbor = level.getBlockState(pos);
      return neighbor.getBlock() instanceof GunPegboardBlock && neighbor.getValue(FACING) == facing;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      return (BlockState)state.setValue(SHAPE, this.getConnectedShape(state, level, pos));
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      if (mirror == Mirror.NONE) {
         return state;
      }

      PegboardShape shape = switch ((PegboardShape)state.getValue(SHAPE)) {
         case CORNER_LEFT -> PegboardShape.CORNER_RIGHT;
         case CORNER_RIGHT -> PegboardShape.CORNER_LEFT;
         case STRAIGHT -> PegboardShape.STRAIGHT;
      };
      return (BlockState)((BlockState)state.setValue(FACING, mirror.mirror((Direction)state.getValue(FACING)))).setValue(SHAPE, shape);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      InteractionResult result = this.interact(state, level, pos, player, hand, hit);

      return switch (result) {
         case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
         case CONSUME -> ItemInteractionResult.CONSUME;
         case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
         case FAIL -> ItemInteractionResult.FAIL;
         default -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      };
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return this.interact(state, level, pos, player, InteractionHand.MAIN_HAND, hit);
   }

   private InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (player.getItemInHand(hand).is(Items.DEBUG_STICK)) {
         return InteractionResult.PASS;
      }

      if (player.getItemInHand(hand).getItem() instanceof GunPegboardItem) {
         return InteractionResult.PASS;
      }

      if (player.isShiftKeyDown()) {
         return InteractionResult.PASS;
      }

      int slot = GunPegboardSlotHelper.getSlot(state, pos, hit.getLocation());
      if (slot < 0) {
         return InteractionResult.PASS;
      }

      if (level.getBlockEntity(pos) instanceof GunPegboardBlockEntity pegboard) {
         if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
         }

         ItemStack held = player.getItemInHand(hand);
         ItemStack stored = pegboard.getItem(slot);
         if (stored.isEmpty()) {
            if (!held.isEmpty() && GunPegboardItemConfigRead.canPlace(held) && pegboard.setItem(slot, held)) {
               if (!player.getAbilities().instabuild) {
                  held.shrink(1);
               }

               level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
               return InteractionResult.CONSUME;
            } else {
               return InteractionResult.PASS;
            }
         } else if (pegboard.rotateItem(slot)) {
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.CONSUME;
         } else {
            return InteractionResult.PASS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      VoxelShape plate = getPlateShape((Direction)state.getValue(FACING));
      return state.getValue(SHAPE) == PegboardShape.STRAIGHT
         ? plate
         : Shapes.or(plate, getPlateShape(((PegboardShape)state.getValue(SHAPE)).getCornerFacing((Direction)state.getValue(FACING))));
   }

   private static VoxelShape getPlateShape(Direction facing) {
      return switch (facing) {
         case SOUTH -> SOUTH_SHAPE;
         case WEST -> WEST_SHAPE;
         case EAST -> EAST_SHAPE;
         case NORTH -> NORTH_SHAPE;
         default -> Shapes.block();
      };
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getShape(state, level, pos, context);
   }

   public void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!oldState.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof GunPegboardBlockEntity pegboard) {
         pegboard.dropAllItems();
      }

      super.onRemove(oldState, level, pos, newState, movedByPiston);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      List<ItemStack> drops = super.getDrops(state, builder);
      if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof GunPegboardBlockEntity pegboard) {
         for (ItemStack drop : drops) {
            if (drop.is(this.asItem()) && pegboard.getColor() >= 0 && !pegboard.hasInheritedColor()) {
               GunPegboardItem.setColor(drop, pegboard.getColor());
            }
         }
      }

      return drops;
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      ItemStack stack = new ItemStack(this.asItem());
      if (level.getBlockEntity(pos) instanceof GunPegboardBlockEntity pegboard && pegboard.getColor() >= 0) {
         GunPegboardItem.setColor(stack, pegboard.getColor());
      }

      return stack;
   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.DESTROY;
   }
}

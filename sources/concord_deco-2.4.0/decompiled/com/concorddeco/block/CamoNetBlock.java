package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CamoNetBlock extends DecoStructureBlock {
   public static final int PATTERNS = 3;
   public static final IntegerProperty PATTERN = IntegerProperty.create("pattern", 1, 3);
   public static final Map<Direction, BooleanProperty> FACES = PipeBlock.PROPERTY_BY_DIRECTION;
   private static final Map<Direction, VoxelShape> SHAPES = Map.of(
      Direction.NORTH,
      Block.box(0.0, 0.0, 0.125, 16.0, 16.0, 0.625),
      Direction.SOUTH,
      Block.box(0.0, 0.0, 15.375, 16.0, 16.0, 15.875),
      Direction.WEST,
      Block.box(0.125, 0.0, 0.0, 0.625, 16.0, 16.0),
      Direction.EAST,
      Block.box(15.375, 0.0, 0.0, 15.875, 16.0, 16.0),
      Direction.DOWN,
      Block.box(0.0, 0.125, 0.0, 16.0, 0.625, 16.0),
      Direction.UP,
      Block.box(0.0, 15.375, 0.0, 16.0, 15.875, 16.0)
   );

   public CamoNetBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   public static String modelPath(DecoBlock definition, int pattern) {
      return "block/" + definition.path() + (pattern == 1 ? "" : "_" + pattern);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{PATTERN});
      FACES.values().forEach(xva$0 -> builder.add(new Property[]{xva$0}));
   }

   @Override
   public BlockState stateFor(Direction facing, int cell) {
      BlockState state = (BlockState)super.stateFor(Direction.NORTH, cell).setValue(PATTERN, 1);

      for (BooleanProperty face : FACES.values()) {
         state = (BlockState)state.setValue(face, false);
      }

      return (BlockState)state.setValue((Property)FACES.get(facing.getAxis().isHorizontal() ? facing.getOpposite() : facing), true);
   }

   public static int count(BlockState state) {
      int count = 0;

      for (BooleanProperty face : FACES.values()) {
         if ((Boolean)state.getValue(face)) {
            count++;
         }
      }

      return count;
   }

   @Nullable
   private Direction faceFor(BlockState existing, BlockPlaceContext context) {
      boolean has = existing.is(this);
      if (!context.replacingClickedOnBlock() || !has) {
         Direction against = context.getClickedFace().getOpposite();
         if (!has || !(Boolean)existing.getValue((Property)FACES.get(against))) {
            return against;
         }
      }

      for (Direction look : context.getNearestLookingDirections()) {
         if (!has || !(Boolean)existing.getValue((Property)FACES.get(look))) {
            return look;
         }
      }

      return null;
   }

   @Override
   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return context.getItemInHand().is(this.asItem()) && count(state) < FACES.size() && this.faceFor(state, context) != null;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
      Direction face = this.faceFor(existing, context);
      if (face == null) {
         return null;
      }

      BlockState base = existing.is(this) ? existing : (BlockState)this.stateFor(Direction.NORTH, 0).setValue((Property)FACES.get(Direction.SOUTH), false);
      return (BlockState)base.setValue((Property)FACES.get(face), true);
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!player.getItemInHand(hand).isEmpty()) {
         return InteractionResult.PASS;
      }

      if (!level.isClientSide) {
         level.setBlock(anchor, (BlockState)state.setValue(PATTERN, (Integer)state.getValue(PATTERN) % 3 + 1), 3);
         level.playSound(null, anchor, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 1.1F);
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
      List<ItemStack> drops = super.getDrops(state, params);

      for (ItemStack drop : drops) {
         if (drop.is(this.asItem())) {
            drop.setCount(count(state));
         }
      }

      return drops;
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      VoxelShape shape = Shapes.empty();

      for (Entry<Direction, BooleanProperty> face : FACES.entrySet()) {
         if ((Boolean)state.getValue((Property)face.getValue())) {
            shape = Shapes.or(shape, SHAPES.get(face.getKey()));
         }
      }

      return shape.isEmpty() ? SHAPES.get(Direction.SOUTH) : shape;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   @Override
   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return true;
   }
}

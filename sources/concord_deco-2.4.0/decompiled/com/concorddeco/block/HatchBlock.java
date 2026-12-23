package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import com.concorddeco.platform.Interactions;
import com.concorddeco.shape.DecoShape;
import com.google.common.collect.UnmodifiableIterator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HatchBlock extends Block implements SimpleWaterloggedBlock {
   public static final EnumProperty<HatchBlock.Mount> MOUNT = EnumProperty.create("mount", HatchBlock.Mount.class);
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

   public HatchBlock(Properties properties, DecoBlock definition) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(MOUNT, HatchBlock.Mount.FLOOR))
                     .setValue(FACING, Direction.NORTH))
                  .setValue(OPEN, false))
               .setValue(POWERED, false))
            .setValue(WATERLOGGED, false)
      );
      Map<String, List<AABB>> models = new HashMap<>();
      UnmodifiableIterator var4 = this.stateDefinition.getPossibleStates().iterator();

      while (var4.hasNext()) {
         BlockState state = (BlockState)var4.next();
         double raise = state.getValue(MOUNT) == HatchBlock.Mount.ROOF ? 0.875 : 0.0;
         List<AABB> boxes = models.computeIfAbsent(this.modelFor(definition, (BlockState)state.setValue(MOUNT, HatchBlock.Mount.FLOOR)), HatchBlock::boxes);
         VoxelShape shape = Shapes.empty();

         for (AABB box : boxes) {
            shape = Shapes.joinUnoptimized(shape, Shapes.create(turn(box, xRotation(state), yRotation(state)).move(0.0, raise, 0.0)), BooleanOp.OR);
         }

         this.shapes.put(state, shape.optimize());
      }
   }

   public static String modelPath(DecoBlock definition, HatchBlock.Mount mount, boolean open) {
      return "block/" + definition.path() + (mount == HatchBlock.Mount.ROOF ? "_roof" : "") + (open ? "_open" : "");
   }

   public String modelFor(DecoBlock definition, BlockState state) {
      return modelPath(definition, (HatchBlock.Mount)state.getValue(MOUNT), (Boolean)state.getValue(OPEN));
   }

   public List<String> models(DecoBlock definition) {
      return this.stateDefinition.getPossibleStates().stream().map(state -> this.modelFor(definition, state)).distinct().sorted().toList();
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{MOUNT, FACING, OPEN, POWERED, WATERLOGGED});
   }

   public static int xRotation(BlockState state) {
      return switch ((HatchBlock.Mount)state.getValue(MOUNT)) {
         case FLOOR, ROOF -> 0;
         case CEILING -> 180;
         case WALL -> 90;
      };
   }

   public static int yRotation(BlockState state) {
      int y = ((int)((Direction)state.getValue(FACING)).toYRot() + 180) % 360;
      return state.getValue(MOUNT) == HatchBlock.Mount.CEILING ? (y + 180) % 360 : y;
   }

   protected static Direction turned(BlockState state, Direction inModel) {
      Vec3 tip = turn(
         new Vec3(0.5 + inModel.getStepX() * 0.5, 0.5 + inModel.getStepY() * 0.5, 0.5 + inModel.getStepZ() * 0.5), xRotation(state), yRotation(state)
      );
      return Direction.getNearest(tip.x - 0.5, tip.y - 0.5, tip.z - 0.5);
   }

   private static List<AABB> boxes(String model) {
      return new ArrayList<>(DecoShape.ofBlockModel(model).shape(Direction.NORTH, 0).toAabbs());
   }

   private static AABB turn(AABB box, int x, int y) {
      Vec3 a = turn(new Vec3(box.minX, box.minY, box.minZ), x, y);
      Vec3 b = turn(new Vec3(box.maxX, box.maxY, box.maxZ), x, y);
      return new AABB(a, b);
   }

   private static Vec3 turn(Vec3 point, int x, int y) {
      double px = point.x - 0.5;
      double py = point.y - 0.5;
      double pz = point.z - 0.5;

      for (int i = 0; i < x / 90; i++) {
         double ny = pz;
         pz = -py;
         py = ny;
      }

      for (int i = 0; i < y / 90; i++) {
         double nx = -pz;
         pz = px;
         px = nx;
      }

      return new Vec3(px + 0.5, py + 0.5, pz + 0.5);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      Direction clicked = context.getClickedFace();
      Direction towardPlayer = context.getHorizontalDirection().getOpposite();
      BlockState state = (BlockState)this.defaultBlockState().setValue(FACING, towardPlayer);
      if (clicked == Direction.UP) {
         state = (BlockState)state.setValue(MOUNT, HatchBlock.Mount.FLOOR);
      } else if (clicked == Direction.DOWN) {
         state = (BlockState)state.setValue(MOUNT, HatchBlock.Mount.CEILING);
      } else if (context.isSecondaryUseActive()) {
         state = (BlockState)((BlockState)state.setValue(MOUNT, HatchBlock.Mount.WALL)).setValue(FACING, clicked);
      } else {
         boolean upper = context.getClickLocation().y - pos.getY() > 0.5;
         state = (BlockState)state.setValue(MOUNT, upper ? HatchBlock.Mount.ROOF : HatchBlock.Mount.FLOOR);
      }

      boolean powered = level.hasNeighborSignal(pos);
      return (BlockState)((BlockState)((BlockState)state.setValue(OPEN, powered)).setValue(POWERED, powered))
         .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return Interactions.item(this.use(state, level, pos, player, hand, hit));
   }

   public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      BlockState toggled = (BlockState)state.cycle(OPEN);
      level.setBlock(pos, toggled, 2);
      this.playSound(player, level, pos, (Boolean)toggled.getValue(OPEN));
      if ((Boolean)toggled.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos neighbourPos, boolean moving) {
      if (!level.isClientSide) {
         boolean powered = level.hasNeighborSignal(pos);
         if (powered != (Boolean)state.getValue(POWERED)) {
            if ((Boolean)state.getValue(OPEN) != powered) {
               this.playSound(null, level, pos, powered);
            }

            level.setBlock(pos, (BlockState)((BlockState)state.setValue(OPEN, powered)).setValue(POWERED, powered), 2);
            if ((Boolean)state.getValue(WATERLOGGED)) {
               level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }
         }
      }
   }

   protected void playSound(@Nullable Player player, Level level, BlockPos pos, boolean open) {
      level.playSound(
         player,
         pos,
         open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE,
         SoundSource.BLOCKS,
         1.0F,
         level.getRandom().nextFloat() * 0.1F + 0.9F
      );
      level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
   }

   public boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
      return (Boolean)state.getValue(OPEN) && state.getValue(MOUNT) != HatchBlock.Mount.WALL && level.getBlockState(pos.below()).is(Blocks.LADDER);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.shapes.get(state);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return switch (type) {
         case LAND, AIR -> state.getValue(OPEN);
         case WATER -> state.getValue(WATERLOGGED);
         default -> throw new MatchException(null, null);
      };
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return !(Boolean)state.getValue(WATERLOGGED);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public enum Mount implements StringRepresentable {
      FLOOR,
      ROOF,
      CEILING,
      WALL;

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}

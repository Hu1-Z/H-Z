package com.concorddeco.block;

import com.concorddeco.block.entity.BoxBlockEntity;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.platform.Interactions;
import com.concorddeco.shape.DecoShape;
import com.google.common.collect.UnmodifiableIterator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

public class DecoStructureBlock extends Block implements EntityBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final String CELL = "cell";
   public static final String COUNT = "count";
   public static final int TURN_STEPS = 4;
   public static final int OFFSET_STEPS = 5;
   public static final IntegerProperty TURN = IntegerProperty.create("turn", 0, 3);
   public static final IntegerProperty OFFSET_X = IntegerProperty.create("offset_x", 0, 4);
   public static final IntegerProperty OFFSET_Z = IntegerProperty.create("offset_z", 0, 4);
   private static final ThreadLocal<DecoBlock> PENDING = new ThreadLocal<>();
   protected final DecoBlock definition;
   protected final DecoShape shape;
   @Nullable
   private final IntegerProperty cell;
   @Nullable
   private final IntegerProperty count;
   @Nullable
   private final DecoShape[] turned;
   private final double stackHeight;
   @Nullable
   private final Map<BlockState, VoxelShape> stateShapes;
   public static final double BARRIER_HEIGHT = 3.5;
   private static final VoxelShape BARRIER = Shapes.box(0.0, 0.0, 0.0, 1.0, 3.5, 1.0);

   public DecoStructureBlock(Properties properties, DecoBlock definition) {
      super(prepare(properties, definition));
      PENDING.remove();
      this.definition = definition;
      this.shape = definition.shape();
      this.cell = (IntegerProperty)this.stateDefinition.getProperty("cell");
      this.count = (IntegerProperty)this.stateDefinition.getProperty("count");
      this.stackHeight = this.shape.extent(Direction.NORTH).maxY;
      if (definition.isScattered() && this.shape.cellCount() > 1) {
         throw new IllegalStateException(
            definition.name() + ": only a block that fits in one cell can be scattered, but its model takes " + this.shape.cellCount()
         );
      }

      if (definition.isScattered()) {
         this.turned = new DecoShape[4];
         this.turned[0] = this.shape;

         for (int i = 1; i < 4; i++) {
            this.turned[i] = definition.shape(i * 90.0F / 4.0F);
         }
      } else {
         this.turned = null;
      }

      this.registerDefaultState(this.stateFor(Direction.NORTH, 0));
      if (!definition.isScattered() && !definition.isStackable()) {
         this.stateShapes = null;
      } else {
         this.stateShapes = new HashMap<>();
         UnmodifiableIterator var5 = this.stateDefinition.getPossibleStates().iterator();

         while (var5.hasNext()) {
            BlockState state = (BlockState)var5.next();
            this.stateShapes.put(state, this.buildStateShape(state));
         }
      }
   }

   private static Properties prepare(Properties properties, DecoBlock definition) {
      PENDING.set(definition);
      return properties;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
      DecoBlock pending = PENDING.get();
      if (pending != null) {
         DecoShape shape = pending.shape();
         if (shape.cellCount() > 1) {
            builder.add(new Property[]{IntegerProperty.create("cell", 0, shape.cellCount() - 1)});
         }

         if (pending.isScattered()) {
            builder.add(new Property[]{TURN, OFFSET_X, OFFSET_Z});
         }

         if (pending.isStackable()) {
            builder.add(new Property[]{IntegerProperty.create("count", 1, stackLimit(pending.name(), shape))});
         }
      }
   }

   private static int stackLimit(String name, DecoShape shape) {
      double height = shape.extent(Direction.NORTH).maxY;
      if (!(height <= 0.0) && !(height > 1.0)) {
         return Math.max(2, (int)Math.floor(1.0 / height + 1.0E-4));
      } else {
         throw new IllegalStateException(
            name + ": a stackable block must be at most one block tall, but its model is " + Math.round(height * 16.0 * 100.0) / 100.0 + " px"
         );
      }
   }

   public DecoShape decoShape() {
      return this.shape;
   }

   @Nullable
   public IntegerProperty cellProperty() {
      return this.cell;
   }

   public int cellOf(BlockState state) {
      return this.cell == null ? 0 : (Integer)state.getValue(this.cell);
   }

   public BlockState stateFor(Direction facing, int cell) {
      BlockState state = (BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, facing);
      if (this.turned != null) {
         state = (BlockState)((BlockState)state.setValue(OFFSET_X, 2)).setValue(OFFSET_Z, 2);
      }

      return this.cell == null ? state : (BlockState)state.setValue(this.cell, cell);
   }

   @Nullable
   public IntegerProperty countProperty() {
      return this.count;
   }

   public int countOf(BlockState state) {
      return this.count == null ? 1 : (Integer)state.getValue(this.count);
   }

   public float turnOf(BlockState state) {
      return this.turned == null ? 0.0F : ((Integer)state.getValue(TURN)).intValue() * 90.0F / 4.0F;
   }

   public Vec3 offsetOf(BlockState state) {
      if (this.turned == null) {
         return Vec3.ZERO;
      }

      AABB extent = this.turned[state.getValue(TURN)].extent((Direction)state.getValue(FACING));
      return new Vec3(
         spot((Integer)state.getValue(OFFSET_X), -extent.minX, 1.0 - extent.maxX),
         0.0,
         spot((Integer)state.getValue(OFFSET_Z), -extent.minZ, 1.0 - extent.maxZ)
      );
   }

   private static double spot(int step, double lowest, double highest) {
      return highest <= lowest ? (lowest + highest) / 2.0 : Mth.lerp(step / 4.0, lowest, highest);
   }

   public List<Matrix4f> modelCopies(BlockState state) {
      if (this.stateShapes == null) {
         return List.of();
      }

      Vec3 offset = this.offsetOf(state);
      float turn = (float)Math.toRadians(-this.turnOf(state));
      List<Matrix4f> copies = new ArrayList<>();

      for (int layer = 0; layer < this.countOf(state); layer++) {
         copies.add(
            new Matrix4f()
               .translate((float)offset.x, (float)(layer * this.stackHeight), (float)offset.z)
               .translate(0.5F, 0.0F, 0.5F)
               .rotateY(turn)
               .translate(-0.5F, 0.0F, -0.5F)
         );
      }

      return copies;
   }

   public boolean transformsModel() {
      return this.stateShapes != null;
   }

   private VoxelShape buildStateShape(BlockState state) {
      DecoShape base = this.turned == null ? this.shape : this.turned[state.getValue(TURN)];
      VoxelShape one = base.shape((Direction)state.getValue(FACING), this.cellOf(state));
      VoxelShape all = Shapes.empty();

      for (int layer = 0; layer < this.countOf(state); layer++) {
         all = Shapes.joinUnoptimized(all, one.move(0.0, layer * this.stackHeight, 0.0), BooleanOp.OR);
      }

      Vec3 offset = this.offsetOf(state);
      all = all.move(offset.x, 0.0, offset.z);
      return this.turned == null ? all.optimize() : Shapes.join(all, Shapes.block(), BooleanOp.AND);
   }

   private boolean canGrow(BlockState state) {
      return this.count != null && (Integer)state.getValue(this.count) < this.count.getPossibleValues().size();
   }

   private boolean hasRoomToGrow(BlockPlaceContext context, BlockState grown, BlockPos pos) {
      Level level = context.getLevel();
      Direction facing = (Direction)grown.getValue(FACING);
      BlockPos anchor = this.anchorOf(grown, pos);
      CollisionContext collision = context.getPlayer() == null ? CollisionContext.empty() : CollisionContext.of(context.getPlayer());
      double top = this.countOf(grown) * this.stackHeight;

      for (int i = 0; i < this.shape.cellCount(); i++) {
         BlockPos cellPos = this.cellPos(anchor, facing, i);
         BlockState cellState = this.withCount(this.stateFor(facing, i), this.countOf(grown));
         if (!level.isUnobstructed(cellState, cellPos, collision)) {
            return false;
         }

         for (int above = 1; above < Math.ceil(top - 1.0E-4); above++) {
            BlockPos up = cellPos.above(above);
            if (level.isOutsideBuildHeight(up) || !level.getBlockState(up).canBeReplaced(context)) {
               return false;
            }
         }
      }

      return true;
   }

   private BlockState withCount(BlockState state, int count) {
      return this.count == null ? state : (BlockState)state.setValue(this.count, count);
   }

   private boolean isAddingToStack(BlockState state, ItemStack held, Direction face, Vec3 hit, BlockPos pos) {
      if (this.canGrow(state) && held.is(this.asItem()) && face == Direction.UP) {
         double top = this.stateShapes.get(state).max(Axis.Y);
         return hit.y - pos.getY() >= top - 0.03125;
      } else {
         return false;
      }
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return this.canGrow(state) && context.getItemInHand().is(this.asItem())
         ? !context.replacingClickedOnBlock()
            || this.isAddingToStack(state, context.getItemInHand(), context.getClickedFace(), context.getClickLocation(), context.getClickedPos())
         : super.canBeReplaced(state, context);
   }

   private BlockState scatter(BlockState state, BlockPlaceContext context) {
      BlockPos pos = context.getClickedPos();
      Vec3 hit = context.getClickLocation().subtract(Vec3.atLowerCornerOf(pos));
      RandomSource random = RandomSource.create(Mth.getSeed(pos) ^ Mth.getSeed(Mth.floor(hit.x * 64.0), Mth.floor(hit.y * 64.0), Mth.floor(hit.z * 64.0)) * 31L);
      return (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(FACING, Direction.from2DDataValue(random.nextInt(4))))
               .setValue(TURN, random.nextInt(4)))
            .setValue(OFFSET_X, random.nextInt(5)))
         .setValue(OFFSET_Z, random.nextInt(5));
   }

   public BlockPos anchorOf(BlockState state, BlockPos pos) {
      return pos.subtract(this.shape.offset((Direction)state.getValue(FACING), this.cellOf(state)));
   }

   public BlockPos cellPos(BlockPos anchor, Direction facing, int cell) {
      return anchor.offset(this.shape.offset(facing, cell));
   }

   private boolean isCell(BlockGetter level, BlockPos pos, Direction facing, int cell) {
      BlockState state = level.getBlockState(pos);
      return state.is(this) && state.getValue(FACING) == facing && this.cellOf(state) == cell;
   }

   protected boolean isIntact(BlockGetter level, BlockPos pos, BlockState state) {
      Direction facing = (Direction)state.getValue(FACING);
      BlockPos anchor = this.anchorOf(state, pos);

      for (int i = 0; i < this.shape.cellCount(); i++) {
         if (!this.isCell(level, this.cellPos(anchor, facing, i), facing, i)) {
            return false;
         }
      }

      return true;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
      if (existing.is(this) && this.canGrow(existing)) {
         BlockState grown = (BlockState)existing.setValue(this.count, (Integer)existing.getValue(this.count) + 1);
         return this.hasRoomToGrow(context, grown, context.getClickedPos()) ? grown : null;
      }

      Direction facing = context.getHorizontalDirection().getOpposite();
      Level level = context.getLevel();
      BlockPos anchor = context.getClickedPos();
      CollisionContext collision = context.getPlayer() == null ? CollisionContext.empty() : CollisionContext.of(context.getPlayer());

      for (int i = 1; i < this.shape.cellCount(); i++) {
         BlockPos pos = this.cellPos(anchor, facing, i);
         if (level.isOutsideBuildHeight(pos)
            || !level.getBlockState(pos).canBeReplaced(context)
            || !level.isUnobstructed(this.stateFor(facing, i), pos, collision)) {
            return null;
         }
      }

      if (!this.hasHeadroom(context, anchor, facing)) {
         return null;
      }

      BlockState placed = this.stateFor(facing, 0);
      return this.turned != null && context.isSecondaryUseActive() ? this.scatter(placed, context) : placed;
   }

   private boolean hasHeadroom(BlockPlaceContext context, BlockPos anchor, Direction facing) {
      int headroom = this.definition.headroom();
      Level level = context.getLevel();

      for (int i = 0; i < this.shape.cellCount(); i++) {
         BlockPos bottom = this.cellPos(anchor, facing, i);
         if (bottom.getY() == anchor.getY()) {
            for (int up = 1; up < headroom; up++) {
               BlockPos pos = bottom.above(up);
               if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).canBeReplaced(context)) {
                  if (!level.isClientSide && context.getPlayer() != null) {
                     context.getPlayer().displayClientMessage(Component.translatable("message.concord_deco.no_headroom", new Object[]{headroom}), true);
                  }

                  return false;
               }
            }
         }
      }

      return true;
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      if (!level.isClientSide && this.shape.cellCount() != 1) {
         Direction facing = (Direction)state.getValue(FACING);
         BlockPos anchor = this.anchorOf(state, pos);
         int count = this.countOf(state);

         for (int i = 0; i < this.shape.cellCount(); i++) {
            BlockPos cellPos = this.cellPos(anchor, facing, i);
            if (!cellPos.equals(pos)) {
               level.setBlock(cellPos, this.otherCell(state, this.withCount(this.stateFor(facing, i), count)), 18);
            }
         }

         for (int i = 0; i < this.shape.cellCount(); i++) {
            BlockPos cellPos = this.cellPos(anchor, facing, i);
            if (!cellPos.equals(pos)) {
               level.blockUpdated(cellPos, this);
               level.getBlockState(cellPos).updateNeighbourShapes(level, cellPos, 3);
            }
         }
      }
   }

   protected BlockState otherCell(BlockState placed, BlockState cell) {
      return cell;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
      return this.shape.cellCount() > 1 && !this.isIntact(level, pos, state)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide && player.isCreative() && this.cellOf(state) != 0) {
         BlockPos anchor = this.anchorOf(state, pos);
         if (this.isCell(level, anchor, (Direction)state.getValue(FACING), 0)) {
            BlockState anchorState = level.getBlockState(anchor);
            level.setBlock(anchor, Blocks.AIR.defaultBlockState(), 35);
            level.levelEvent(player, 2001, anchor, Block.getId(anchorState));
         }
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         int self = this.cellOf(state);
         if (self == 0 && level.getBlockEntity(pos) instanceof Container container) {
            Containers.dropContents(level, pos, container);
            level.updateNeighbourForOutputSignal(pos, this);
         }

         this.removeOtherCells(level, pos, state, self);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   private void removeOtherCells(Level level, BlockPos pos, BlockState state, int self) {
      Direction facing = (Direction)state.getValue(FACING);
      BlockPos anchor = this.anchorOf(state, pos);

      for (int i = 0; i < this.shape.cellCount(); i++) {
         BlockPos other = this.cellPos(anchor, facing, i);
         if (i != self && this.isCell(level, other, facing, i)) {
            if (i == 0) {
               level.destroyBlock(other, true);
            } else {
               level.setBlock(other, Blocks.AIR.defaultBlockState(), 3);
            }
         }
      }
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.BLOCK;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return Interactions.item(this.use(state, level, pos, player, hand, hit));
   }

   public final InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      BlockPos anchor = this.anchorOf(state, pos);
      BlockState anchorState = level.getBlockState(anchor);
      return anchorState.is(this) && !this.isAddingToStack(state, player.getItemInHand(hand), hit.getDirection(), hit.getLocation(), pos)
         ? this.useAnchor(anchorState, level, anchor, player, hand, hit)
         : InteractionResult.PASS;
   }

   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!this.definition.isContainer()) {
         return InteractionResult.PASS;
      }

      if (!level.isClientSide && level.getBlockEntity(anchor) instanceof MenuProvider menu) {
         if (!level.hasNeighborSignal(anchor)) {
            level.playSound(null, anchor, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F, 0.9F);
         }

         if (menu instanceof BoxBlockEntity box && player instanceof ServerPlayer serverPlayer) {
            box.openFor(serverPlayer);
         } else {
            player.openMenu(menu);
         }
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      if (this.cellOf(state) != 0) {
         return null;
      } else if (this.definition.isAnimated()) {
         return this.definition.newAnimatedEntity(pos, state);
      } else {
         return this.definition.isContainer() ? new BoxBlockEntity(pos, state) : null;
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.stateShapes != null ? this.stateShapes.get(state) : this.shape.shape((Direction)state.getValue(FACING), this.cellOf(state));
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.definition.isBarrier() ? BARRIER : this.getShape(state, level, pos, context);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return !this.definition.isBarrier() && super.isPathfindable(state, type);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return this.getShape(state, level, pos, CollisionContext.empty());
   }

   public RenderShape getRenderShape(BlockState state) {
      if (!this.definition.isAnimated()) {
         return RenderShape.MODEL;
      } else {
         return this.cellOf(state) == 0 ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
      }
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return Shapes.empty();
   }

   public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
      return 1.0F;
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return true;
   }
}

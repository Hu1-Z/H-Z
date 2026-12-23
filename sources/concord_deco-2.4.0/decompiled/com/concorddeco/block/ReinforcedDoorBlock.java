package com.concorddeco.block;

import com.concorddeco.block.entity.ReinforcedDoorBlockEntity;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModItems;
import com.concorddeco.shape.DecoShape;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public class ReinforcedDoorBlock extends DecoStructureBlock {
   public static final BooleanProperty OPEN = BooleanProperty.create("open");
   public static final BooleanProperty VALVE_FRONT = BooleanProperty.create("valve_front");
   public static final BooleanProperty VALVE_BACK = BooleanProperty.create("valve_back");
   public static final String TRIM = "trim";
   public static final int MOVE_TICKS = 60;
   private final DecoShape[] closedShapes = new DecoShape[4];
   private final DecoShape[] openShapes = new DecoShape[4];
   private final DecoShape openCollision;
   private final DecoShape openLeaf;
   private final DecoShape[] valveShapes = new DecoShape[ReinforcedDoorBlock.Side.values().length];

   public ReinforcedDoorBlock(Properties properties, DecoBlock definition, ReinforcedDoorBlock.Leaf leaf) {
      super(properties, definition);
      String model = "block/" + definition.path();
      Map<String, Vector3f> open = Map.of(leaf.bone(), new Vector3f(0.0F, leaf.openAngle(), 0.0F));
      Map<String, Vector3f> square = Map.of(leaf.bone(), new Vector3f(0.0F, Math.copySign(90.0F, leaf.openAngle()), 0.0F));

      for (int valves = 0; valves < 4; valves++) {
         Set<String> missing = new HashSet<>();

         for (ReinforcedDoorBlock.Side side : ReinforcedDoorBlock.Side.values()) {
            if ((valves & side.bit()) == 0) {
               missing.add(side.bone());
            }
         }

         this.closedShapes[valves] = DecoShape.ofGeoModel(model, Set.of(), missing).withCellsOf(this.shape);
         this.openShapes[valves] = DecoShape.ofGeoModel(model, Set.of(), missing, open).withCellsOf(this.shape);
      }

      this.openLeaf = leaf.openCollision().isEmpty()
         ? DecoShape.ofGeoModel(model, Set.of(leaf.bone()), Set.of(leaf.wheel()), square)
         : DecoShape.ofBoxes(leaf.openCollision());
      this.openCollision = DecoShape.ofGeoModel(model, Set.of(), Set.of(leaf.bone(), "trim"))
         .with(this.openLeaf.boxes(Direction.NORTH).stream().map(box -> scale(box, 16.0)).toList())
         .withCellsOf(this.shape);

      for (ReinforcedDoorBlock.Side side : ReinforcedDoorBlock.Side.values()) {
         this.valveShapes[side.ordinal()] = DecoShape.ofGeoModel(model, Set.of(side.bone()), Set.of());
      }
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{OPEN, VALVE_FRONT, VALVE_BACK});
   }

   @Override
   public BlockState stateFor(Direction facing, int cell) {
      return (BlockState)((BlockState)((BlockState)super.stateFor(facing, cell).setValue(OPEN, false)).setValue(VALVE_FRONT, false))
         .setValue(VALVE_BACK, false);
   }

   private static AABB scale(AABB box, double factor) {
      return new AABB(box.minX * factor, box.minY * factor, box.minZ * factor, box.maxX * factor, box.maxY * factor, box.maxZ * factor);
   }

   private static int valves(BlockState state) {
      int valves = 0;

      for (ReinforcedDoorBlock.Side side : ReinforcedDoorBlock.Side.values()) {
         if ((Boolean)state.getValue(side.valve())) {
            valves |= side.bit();
         }
      }

      return valves;
   }

   public ReinforcedDoorBlock.Side sideOf(BlockState state, BlockPos anchor, Vec3 point) {
      Direction facing = (Direction)state.getValue(FACING);
      Vec3 middle = this.shape.bounds(facing).getCenter().add(Vec3.atLowerCornerOf(anchor));
      Vec3 toward = Vec3.atLowerCornerOf(facing.getNormal());
      return point.subtract(middle).dot(toward) >= 0.0 ? ReinforcedDoorBlock.Side.FRONT : ReinforcedDoorBlock.Side.BACK;
   }

   public AABB valveBox(BlockState state, BlockPos anchor, ReinforcedDoorBlock.Side side) {
      return this.valveShapes[side.ordinal()].extent((Direction)state.getValue(FACING)).move(anchor);
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      ReinforcedDoorBlock.Side side = this.sideOf(state, anchor, player.getEyePosition());
      ItemStack held = player.getItemInHand(hand);
      boolean hasValve = (Boolean)state.getValue(side.valve());
      if (held.is(ModItems.DOOR_VALVE.get()) && !hasValve) {
         return this.putValve(state, level, anchor, player, held, side);
      }

      if (hasValve && held.isEmpty() && player.isSecondaryUseActive()) {
         return this.takeValve(state, level, anchor, player, side);
      }

      if (!hasValve) {
         if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.concord_deco.door.no_valve"), true);
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         if (!level.isClientSide && level.getBlockEntity(anchor) instanceof ReinforcedDoorBlockEntity door && door.canMove(level.getGameTime())) {
            door.moved(level.getGameTime());
            this.setOpen(level, anchor, state, !(Boolean)state.getValue(OPEN));
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      }
   }

   public InteractionResult putValve(BlockState state, Level level, BlockPos anchor, Player player, ItemStack valve, ReinforcedDoorBlock.Side side) {
      if (!level.isClientSide) {
         this.updateCells(level, anchor, state, cell -> (BlockState)cell.setValue(side.valve(), true));
         level.playSound(null, anchor, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
         if (!player.getAbilities().instabuild) {
            valve.shrink(1);
         }
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   private InteractionResult takeValve(BlockState state, Level level, BlockPos anchor, Player player, ReinforcedDoorBlock.Side side) {
      if (!level.isClientSide) {
         this.updateCells(level, anchor, state, cell -> (BlockState)cell.setValue(side.valve(), false));
         level.playSound(null, anchor, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F);
         ItemStack valve = new ItemStack((ItemLike)ModItems.DOOR_VALVE.get());
         if (!player.getInventory().add(valve)) {
            player.drop(valve, false);
         }
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   public void setOpen(Level level, BlockPos anchor, BlockState state, boolean open) {
      this.updateCells(level, anchor, state, cell -> (BlockState)cell.setValue(OPEN, open));
      level.playSound(null, anchor, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.6F);
   }

   private void updateCells(Level level, BlockPos anchor, BlockState state, UnaryOperator<BlockState> change) {
      Direction facing = (Direction)state.getValue(FACING);

      for (int i = 0; i < this.shape.cellCount(); i++) {
         BlockPos pos = this.cellPos(anchor, facing, i);
         BlockState cell = level.getBlockState(pos);
         if (cell.is(this) && this.cellOf(cell) == i) {
            level.setBlock(pos, change.apply(cell), 3);
         }
      }
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
      List<ItemStack> drops = new ArrayList<>(super.getDrops(state, params));
      if (this.cellOf(state) == 0) {
         for (ReinforcedDoorBlock.Side side : ReinforcedDoorBlock.Side.values()) {
            if ((Boolean)state.getValue(side.valve())) {
               drops.add(new ItemStack((ItemLike)ModItems.DOOR_VALVE.get()));
            }
         }
      }

      return drops;
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      DecoShape[] shapes = state.getValue(OPEN) ? this.openShapes : this.closedShapes;
      return shapes[valves(state)].shape((Direction)state.getValue(FACING), this.cellOf(state));
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return state.getValue(OPEN) ? this.openCollision.shape((Direction)state.getValue(FACING), this.cellOf(state)) : this.getShape(state, level, pos, context);
   }

   public List<AABB> openLeafBoxes(BlockState state, BlockPos anchor) {
      return this.openLeaf.boxes((Direction)state.getValue(FACING)).stream().map(box -> box.move(anchor)).toList();
   }

   public record Leaf(String bone, String wheel, float openAngle, List<AABB> openCollision) {
      public Leaf(String bone, String wheel, float openAngle) {
         this(bone, wheel, openAngle, List.of());
      }
   }

   public enum Side {
      FRONT(ReinforcedDoorBlock.VALVE_FRONT, "valve_front"),
      BACK(ReinforcedDoorBlock.VALVE_BACK, "valve_back");

      private final BooleanProperty valve;
      private final String bone;

      Side(BooleanProperty valve, String bone) {
         this.valve = valve;
         this.bone = bone;
      }

      public BooleanProperty valve() {
         return this.valve;
      }

      public String bone() {
         return this.bone;
      }

      public String key() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      int bit() {
         return 1 << this.ordinal();
      }
   }
}

package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.Optional;
import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.block.IAnalogRotatable;
import net.mehvahdjukaar.moonlight.api.block.IRotatable;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PulleyBlockTile;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class PulleyBlock extends RotatedPillarBlock implements EntityBlock, IRotatable, IAnalogRotatable {
   public static final EnumProperty<ModBlockProperties.Winding> WINDING = ModBlockProperties.WINDING;
   public static final BooleanProperty FLIPPED = ModBlockProperties.FLIPPED;

   public PulleyBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(AXIS, Axis.Y)).setValue(WINDING, ModBlockProperties.Winding.NONE))
            .setValue(FLIPPED, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{WINDING, FLIPPED});
   }

   public boolean windPulley(BlockState state, BlockPos pos, LevelAccessor world, Rotation rot, @Nullable Direction dir) {
      Axis axis = (Axis)state.getValue(AXIS);
      if (axis == Axis.Y) {
         return false;
      }

      if (dir == null) {
         dir = axis == Axis.Z ? Direction.NORTH : Direction.WEST;
      }

      return this.rotateOverAxis(state, world, pos, rot, dir, null).isPresent();
   }

   public Optional<BlockState> getRotatedState(BlockState state, LevelAccessor world, BlockPos pos, Rotation rotation, Direction axis, Vec3 hit) {
      Axis myAxis = (Axis)state.getValue(RotatedPillarBlock.AXIS);
      Axis targetAxis = axis.getAxis();
      if (myAxis == targetAxis) {
         return Optional.of((BlockState)state.cycle(FLIPPED));
      } else if (myAxis == Axis.X) {
         return Optional.of((BlockState)state.setValue(AXIS, targetAxis == Axis.Y ? Axis.Z : Axis.Y));
      } else if (myAxis == Axis.Z) {
         return Optional.of((BlockState)state.setValue(AXIS, targetAxis == Axis.Y ? Axis.X : Axis.Y));
      } else {
         return myAxis == Axis.Y ? Optional.of((BlockState)state.setValue(AXIS, targetAxis == Axis.Z ? Axis.X : Axis.Z)) : Optional.of(state);
      }
   }

   public void onRotated(BlockState newState, BlockState oldState, LevelAccessor world, BlockPos pos, Rotation originalRot, Direction axis, @Nullable Vec3 hit) {
      if (axis.getAxis().isHorizontal() && axis.getAxis() == oldState.getValue(AXIS)) {
         Rotation rot = originalRot;
         if (world.getBlockEntity(pos) instanceof PulleyBlockTile pulley) {
            if (axis.getAxisDirection() == AxisDirection.NEGATIVE) {
               rot = rot.getRotated(Rotation.CLOCKWISE_180);
            }

            pulley.windByRotation(rot);
         }

         BlockPos connectedPos = pos.relative(axis);
         BlockState connected = world.getBlockState(connectedPos);
         if (connected.is(this) && newState.getValue(AXIS) == connected.getValue(AXIS)) {
            this.windPulley(connected, connectedPos, world, originalRot, axis);
         }
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (!(level.getBlockEntity(pos) instanceof PulleyBlockTile tile)) {
         return InteractionResult.PASS;
      } else {
         if (player instanceof ServerPlayer sp && (!player.isShiftKeyDown() || !this.windPulley(state, pos, level, Rotation.COUNTERCLOCKWISE_90, null))) {
            PlatHelper.openCustomMenu(sp, tile);
            PiglinAi.angerNearbyPiglins(player, true);
         }

         return InteractionResult.sidedSuccess(level.isClientSide());
      }
   }

   public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof MenuProvider mp ? mp : null;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new PulleyBlockTile(pPos, pState);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      Containers.dropContentsOnDestroy(state, newState, level, pos);
      super.onRemove(state, level, pos, newState, isMoving);
   }

   protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
      super.triggerEvent(state, level, pos, id, param);
      BlockEntity tile = level.getBlockEntity(pos);
      return tile != null && tile.triggerEvent(id, param);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level world, BlockPos pos) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(world.getBlockEntity(pos));
   }

   public boolean canRotateAnalog(BlockState state, Level level, BlockPos pos, Direction fromDir) {
      return CommonConfigs.Redstone.PULLEY_CONTINUOUS.get() && fromDir.getAxis().isHorizontal() && state.getValue(AXIS) == fromDir.getAxis();
   }

   public void rotateAnalog(BlockState state, Level level, BlockPos pos, Direction fromDir, boolean ccw, float speed) {
      if (this.canRotateAnalog(state, level, pos, fromDir)) {
         boolean extending = ccw;
         this.forEachDaisyChained(state, level, pos, fromDir, tile -> tile.windByAnalogRotation(extending, speed));
      }
   }

   public void windByCrank(BlockState state, Level level, BlockPos pos, Direction fromDir, boolean extending) {
      this.forEachDaisyChained(state, level, pos, fromDir, tile -> tile.windByCrank(extending));
   }

   private void forEachDaisyChained(BlockState state, Level level, BlockPos pos, Direction fromDir, Consumer<PulleyBlockTile> action) {
      MutableBlockPos cursor = pos.mutable();
      BlockState current = state;

      while (current.is(this) && current.getValue(AXIS) == fromDir.getAxis()) {
         if (level.getBlockEntity(cursor) instanceof PulleyBlockTile tile) {
            action.accept(tile);
         }

         cursor.move(fromDir);
         current = level.getBlockState(cursor);
      }
   }

   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (level.getBlockEntity(pos) instanceof PulleyBlockTile tile) {
         tile.keepWindingWhileCranked();
      }
   }
}

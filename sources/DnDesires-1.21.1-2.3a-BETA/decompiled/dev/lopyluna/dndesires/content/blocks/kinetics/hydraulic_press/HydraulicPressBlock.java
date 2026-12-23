package dev.lopyluna.dndesires.content.blocks.kinetics.hydraulic_press;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.SpeedLevel;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.foundation.block.IBE;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
public class HydraulicPressBlock extends HorizontalKineticBlock implements IBE<HydraulicPressBE> {
   public HydraulicPressBlock(Properties properties) {
      super(properties);
   }

   @NotNull
   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return context instanceof EntityCollisionContext collisionContext && collisionContext.getEntity() instanceof Player
         ? AllShapes.CASING_14PX.get(Direction.DOWN)
         : AllShapes.MECHANICAL_PROCESSOR_SHAPE;
   }

   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      return !BasinBlock.isBasin(worldIn, pos.below());
   }

   public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
      return face.getAxis() == ((Direction)state.getValue(HORIZONTAL_FACING)).getAxis();
   }

   public Axis getRotationAxis(BlockState state) {
      return ((Direction)state.getValue(HORIZONTAL_FACING)).getAxis();
   }

   public SpeedLevel getMinimumRequiredSpeedLevel() {
      return SpeedLevel.MEDIUM;
   }

   public Class<HydraulicPressBE> getBlockEntityClass() {
      return HydraulicPressBE.class;
   }

   public BlockEntityType<? extends HydraulicPressBE> getBlockEntityType() {
      return (BlockEntityType<? extends HydraulicPressBE>)DesiresBETypes.HYDRAULIC_PRESS.get();
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }
}

package dev.lopyluna.dndesires.content.blocks.kinetics.cog_crank;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerBlock;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import com.simibubi.create.infrastructure.config.AllConfigs;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import dev.lopyluna.dndesires.register.DesiresShapes;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
public class CogCrankBlock extends RotatedPillarKineticBlock implements IBE<CogCrankBE>, ICogWheel, ProperWaterloggedBlock {
   boolean isLarge;

   protected CogCrankBlock(boolean large, Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(AXIS, Axis.Y)).setValue(WATERLOGGED, false));
      this.isLarge = large;
   }

   public static CogCrankBlock small(Properties properties) {
      return new CogCrankBlock(false, properties);
   }

   public static CogCrankBlock large(Properties properties) {
      return new CogCrankBlock(true, properties);
   }

   @NotNull
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      VoxelShaper small = DesiresShapes.shape(DesiresShapes.cuboid(2.0, 6.0, 2.0, 14.0, 10.0, 14.0)).forAxis();
      VoxelShaper large = DesiresShapes.shape(DesiresShapes.cuboid(0.0, 6.0, 0.0, 16.0, 10.0, 16.0)).forAxis();
      return (this.isLarge ? large : small).get((Axis)state.getValue(AXIS));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{AXIS, WATERLOGGED});
   }

   public int getRotationSpeed() {
      return this.isLarge ? 16 : 32;
   }

   @NotNull
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.ENTITYBLOCK_ANIMATED;
   }

   @NotNull
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (!(stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ICogWheel cog && cog.isDedicatedCogWheel()) && !player.isSpectator()) {
         this.withBlockEntityDo(level, pos, be -> be.turn(player.isShiftKeyDown()));
         if (!stack.is((Item)AllItems.EXTENDO_GRIP.get())) {
            player.causeFoodExhaustion(this.getRotationSpeed() * AllConfigs.server().kinetics.crankHungerMultiplier.getF());
         }

         if (player.getFoodData().getFoodLevel() == 0) {
            AllAdvancements.HAND_CRANK.awardTo(player);
         }

         return ItemInteractionResult.SUCCESS;
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return CogWheelBlock.isValidCogwheelPosition(ICogWheel.isLargeCog(state), level, pos, (Axis)state.getValue(AXIS));
   }

   @NotNull
   public BlockState updateShape(
      BlockState pState, Direction pDirection, BlockState pNeighborState, LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pNeighborPos
   ) {
      this.updateWater(pLevel, pState, pCurrentPos);
      return pState;
   }

   protected Axis getAxisForPlacement(BlockPlaceContext context) {
      Direction face = context.getClickedFace();
      Axis faceAxis = face.getAxis();
      Player player = context.getPlayer();
      if (player != null && player.isShiftKeyDown()) {
         return faceAxis;
      } else {
         Level level = context.getLevel();
         BlockState stateBelow = level.getBlockState(context.getClickedPos().below());
         if (AllBlocks.ROTATION_SPEED_CONTROLLER.has(stateBelow) && this.isLargeCog()) {
            return stateBelow.getValue(SpeedControllerBlock.HORIZONTAL_AXIS) == Axis.X ? Axis.Z : Axis.X;
         } else {
            BlockPos placedOnPos = context.getClickedPos().relative(face.getOpposite());
            BlockState placedAgainst = level.getBlockState(placedOnPos);
            if (placedAgainst.getBlock() instanceof IRotate rot && ICogWheel.isSmallCog(placedAgainst)) {
               return rot.getRotationAxis(placedAgainst);
            } else {
               Axis preferredAxis = getPreferredAxis(context);
               return preferredAxis != null ? preferredAxis : faceAxis;
            }
         }
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState defaultBlockState = this.withWater(this.defaultBlockState(), context);
      return (BlockState)defaultBlockState.setValue(AXIS, this.getAxisForPlacement(context));
   }

   @NotNull
   public FluidState getFluidState(BlockState pState) {
      return this.fluidState(pState);
   }

   public Axis getRotationAxis(BlockState state) {
      return (Axis)state.getValue(AXIS);
   }

   public Class<CogCrankBE> getBlockEntityClass() {
      return CogCrankBE.class;
   }

   public BlockEntityType<? extends CogCrankBE> getBlockEntityType() {
      return (BlockEntityType<? extends CogCrankBE>)DesiresBETypes.COG_CRANK.get();
   }

   public boolean isLargeCog() {
      return this.isLarge;
   }

   public boolean isSmallCog() {
      return !this.isLarge;
   }

   public float getParticleTargetRadius() {
      return this.isLargeCog() ? 1.125F : 0.65F;
   }

   public float getParticleInitialRadius() {
      return this.isLargeCog() ? 1.0F : 0.75F;
   }

   public boolean isDedicatedCogWheel() {
      return true;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }
}

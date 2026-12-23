package dev.lopyluna.dndesires.content.blocks.kinetics.industrial_fan;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.content.logistics.chute.AbstractChuteBlock;
import com.simibubi.create.foundation.block.IBE;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.levelWrappers.WrappedLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

@ParametersAreNonnullByDefault
public class IndustrialFanBlock extends DirectionalKineticBlock implements IBE<IndustrialFanBE>, ICogWheel {
   public IndustrialFanBlock(Properties properties) {
      super(properties);
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, level, pos, oldState, isMoving);
      this.blockUpdate(level, pos);
   }

   public void updateIndirectNeighbourShapes(BlockState stateIn, LevelAccessor worldIn, BlockPos pos, int flags, int count) {
      super.updateIndirectNeighbourShapes(stateIn, worldIn, pos, flags, count);
      this.blockUpdate(worldIn, pos);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
      this.blockUpdate(level, pos);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      Direction face = context.getClickedFace();
      BlockState placedOn = level.getBlockState(pos.relative(face.getOpposite()));
      BlockState placedOnOpposite = level.getBlockState(pos.relative(face));
      if (AbstractChuteBlock.isChute(placedOn)) {
         return (BlockState)this.defaultBlockState().setValue(FACING, face.getOpposite());
      }

      if (AbstractChuteBlock.isChute(placedOnOpposite)) {
         return (BlockState)this.defaultBlockState().setValue(FACING, face);
      }

      Direction preferredFacing = this.getPreferredFacing(context);
      if (preferredFacing == null) {
         preferredFacing = context.getNearestLookingDirection();
      }

      return (BlockState)this.defaultBlockState()
         .setValue(FACING, context.getPlayer() != null && context.getPlayer().isShiftKeyDown() ? preferredFacing : preferredFacing.getOpposite());
   }

   protected void blockUpdate(LevelAccessor level, BlockPos pos) {
      if (!(level instanceof WrappedLevel)) {
         this.notifyFanBlockEntity(level, pos);
         if (!level.isClientSide()) {
            this.withBlockEntityDo(level, pos, IndustrialFanBE::queueGeneratorUpdate);
         }
      }
   }

   protected void notifyFanBlockEntity(LevelAccessor world, BlockPos pos) {
      this.withBlockEntityDo(world, pos, IndustrialFanBE::blockInFrontChanged);
   }

   public BlockState updateAfterWrenched(BlockState newState, UseOnContext context) {
      this.blockUpdate(context.getLevel(), context.getClickedPos());
      return newState;
   }

   public Axis getRotationAxis(BlockState state) {
      return ((Direction)state.getValue(FACING)).getAxis();
   }

   public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
      return false;
   }

   public boolean showCapacityWithAnnotation() {
      return true;
   }

   public Class<IndustrialFanBE> getBlockEntityClass() {
      return IndustrialFanBE.class;
   }

   public BlockEntityType<? extends IndustrialFanBE> getBlockEntityType() {
      return (BlockEntityType<? extends IndustrialFanBE>)DesiresBETypes.INDUSTRIAL_FAN.get();
   }
}

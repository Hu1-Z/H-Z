package dev.lopyluna.dndesires.content.blocks.logistics.fluid_gauge;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import javax.annotation.Nullable;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class FluidGaugeBE extends SmartBlockEntity implements IHaveGoggleInformation {
   public LerpedFloat target = LerpedFloat.linear();
   public IFluidHandler targetInv = null;

   public FluidGaugeBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.setLazyTickRate(1);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
   }

   public void tick() {
      super.tick();
      if (this.level != null) {
         this.target.tickChaser();
      }
   }

   public void lazyTick() {
      if (this.level == null) {
         this.targetInv = null;
         this.target.chase(0.0, 0.125, Chaser.EXP);
      } else if (this.getBoiler(this.level.getBlockEntity(this.worldPosition.relative((Direction)this.getBlockState().getValue(FluidGaugeBlock.FACING))))
         == null) {
         if (this.targetInv != null) {
            int capacity = this.targetInv.getTankCapacity(0);
            FluidStack fluid = this.targetInv.getFluidInTank(0);
            int amount = fluid.getAmount();
            float targetAmount = (float)amount / capacity;
            this.target.chase(targetAmount, 0.125, Chaser.EXP);
         } else {
            this.target.chase(0.0, 0.125, Chaser.EXP);
         }

         BlockPos pos = this.getBlockPos();
         BlockState state = this.getBlockState();
         Direction facing = (Direction)state.getValue(FluidGaugeBlock.FACING);
         BlockPos blockPos = pos.relative(facing);
         BlockEntity be = this.level.getBlockEntity(blockPos);
         if (be == null) {
            this.targetInv = null;
         } else {
            this.targetInv = (IFluidHandler)this.level.getCapability(FluidHandler.BLOCK, blockPos, facing);
         }
      }
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      if (this.level != null
         && this.getBoiler(this.level.getBlockEntity(this.worldPosition.relative((Direction)this.getBlockState().getValue(FluidGaugeBlock.FACING)))) instanceof FluidTankBlockEntity be
         )
       {
         return be.addToGoggleTooltip(tooltip, isPlayerSneaking);
      }

      boolean result = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
      if (this.targetInv == null) {
         return result;
      }

      this.containedFluidTooltip(tooltip, isPlayerSneaking, this.targetInv);
      return result;
   }

   @Nullable
   public FluidTankBlockEntity getBoiler(BlockEntity be) {
      return !(
            be instanceof FluidTankBlockEntity b
               && b.getControllerBE() instanceof FluidTankBlockEntity tank
               && tank.boiler != null
               && (tank.boiler.attachedEngines > 0 || tank.boiler.attachedWhistles > 0)
         )
         ? null
         : tank;
   }
}

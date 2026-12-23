package com.railwayteam.railways.content.fuel.psi;

import com.railwayteam.railways.mixin_interfaces.IContraptionFuel;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

public class PortableFuelInterfaceBlockEntity extends PortableStorageInterfaceBlockEntity {
   private final PortableFuelInterfaceBlockEntity.InterfaceFluidHandler fluidHandler = new PortableFuelInterfaceBlockEntity.InterfaceFluidHandler(
      new FluidTank(0)
   );

   public PortableFuelInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public void startTransferringTo(Contraption contraption, float distance) {
      MountedFluidStorageWrapper fuels = ((IContraptionFuel)contraption).railways$getFluidFuels();
      this.fluidHandler.setWrapped((IFluidHandler)(fuels != null ? fuels : new FluidTank(0)));
      this.fluidHandler.keepAlive();
      super.startTransferringTo(contraption, distance);
   }

   protected void invalidateCapability() {
      this.fluidHandler.setWrapped(new FluidTank(0));
   }

   protected void stopTransferring() {
      this.fluidHandler.setWrapped(new FluidTank(0));
      super.stopTransferring();
   }

   public IFluidHandler getFluidHandler(@Nullable Direction side) {
      return this.fluidHandler;
   }

   public class InterfaceFluidHandler implements IFluidHandler {
      private IFluidHandler wrapped;

      public InterfaceFluidHandler(IFluidHandler wrapped) {
         this.wrapped = wrapped;
      }

      public void setWrapped(IFluidHandler wrapped) {
         this.wrapped = wrapped;
      }

      public int getTanks() {
         return this.wrapped.getTanks();
      }

      public FluidStack getFluidInTank(int tank) {
         return this.wrapped.getFluidInTank(tank);
      }

      public int getTankCapacity(int tank) {
         return this.wrapped.getTankCapacity(tank);
      }

      public boolean isFluidValid(int tank, FluidStack stack) {
         return this.wrapped.isFluidValid(tank, stack);
      }

      public int fill(FluidStack resource, FluidAction action) {
         if (!this.isConnected()) {
            return 0;
         }

         int fill = this.wrapped.fill(resource, action);
         if (fill > 0 && action.execute()) {
            this.keepAlive();
         }

         return fill;
      }

      public FluidStack drain(FluidStack resource, FluidAction action) {
         if (!PortableFuelInterfaceBlockEntity.this.canTransfer()) {
            return FluidStack.EMPTY;
         }

         FluidStack drain = this.wrapped.drain(resource, action);
         if (!drain.isEmpty() && action.execute()) {
            this.keepAlive();
         }

         return drain;
      }

      public FluidStack drain(int maxDrain, FluidAction action) {
         if (!PortableFuelInterfaceBlockEntity.this.canTransfer()) {
            return FluidStack.EMPTY;
         }

         FluidStack drain = this.wrapped.drain(maxDrain, action);
         if (!drain.isEmpty() && action.execute()) {
            this.keepAlive();
         }

         return drain;
      }

      public void keepAlive() {
         PortableFuelInterfaceBlockEntity.this.onContentTransferred();
      }

      boolean isConnected() {
         int timeUnit = PortableFuelInterfaceBlockEntity.this.getTransferTimeout();
         return PortableFuelInterfaceBlockEntity.this.transferTimer >= 4 && PortableFuelInterfaceBlockEntity.this.transferTimer <= timeUnit + 4;
      }
   }
}

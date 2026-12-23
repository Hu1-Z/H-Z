package net.mehvahdjukaar.supplementaries.reg.platform;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

public class FluidHandlerItemCap implements IFluidHandlerItem {
   protected final int tankVolume;
   protected final Item empty;
   protected final Item full;
   protected final Fluid fillContent;
   protected ItemStack container;

   public FluidHandlerItemCap(ItemStack container, int volume, Item empty, Item full, Fluid fillContent) {
      this.container = container;
      this.tankVolume = volume;
      this.empty = empty;
      this.full = full;
      this.fillContent = fillContent;
   }

   public ItemStack getContainer() {
      return this.container;
   }

   public boolean canFillFluidType(FluidStack fluid) {
      return fluid.is(this.fillContent);
   }

   private FluidStack getFluidInternal() {
      Item item = this.container.getItem();
      return item == this.full ? new FluidStack(this.fillContent, this.tankVolume) : FluidStack.EMPTY;
   }

   private void setFluidInternal(FluidStack fluidStack) {
      if (fluidStack.isEmpty()) {
         this.container = new ItemStack(this.empty);
      } else {
         this.container = new ItemStack(this.full);
      }
   }

   public int getTanks() {
      return 1;
   }

   public FluidStack getFluidInTank(int tank) {
      return this.getFluidInternal();
   }

   public int getTankCapacity(int tank) {
      return this.tankVolume;
   }

   public boolean isFluidValid(int tank, FluidStack stack) {
      return true;
   }

   public int fill(FluidStack resource, FluidAction action) {
      if (this.container.getCount() == 1 && resource.getAmount() >= this.tankVolume && this.getFluidInternal().isEmpty() && this.canFillFluidType(resource)) {
         if (action.execute()) {
            this.setFluidInternal(resource);
         }

         return this.tankVolume;
      } else {
         return 0;
      }
   }

   public FluidStack drain(FluidStack resource, FluidAction action) {
      if (this.container.getCount() == 1 && resource.getAmount() >= this.tankVolume) {
         FluidStack fluidStack = this.getFluidInternal();
         if (!fluidStack.isEmpty() && FluidStack.isSameFluidSameComponents(fluidStack, resource)) {
            if (action.execute()) {
               this.setFluidInternal(FluidStack.EMPTY);
            }

            return fluidStack;
         } else {
            return FluidStack.EMPTY;
         }
      } else {
         return FluidStack.EMPTY;
      }
   }

   public FluidStack drain(int maxDrain, FluidAction action) {
      if (this.container.getCount() == 1 && maxDrain >= this.tankVolume) {
         FluidStack fluidStack = this.getFluidInternal();
         if (!fluidStack.isEmpty()) {
            if (action.execute()) {
               this.setFluidInternal(FluidStack.EMPTY);
            }

            return fluidStack;
         } else {
            return FluidStack.EMPTY;
         }
      } else {
         return FluidStack.EMPTY;
      }
   }
}

package net.mcreator.createstuffadditions.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

public class CustomFluidHandlerItemStack implements IFluidHandlerItem {
   private final ItemStack container;
   private final int[] capacities;
   private final TagKey<Fluid>[] fluidTags;
   private static final String TAG_FLUID = "Fluid";
   private static final String TAG_AMOUNT = "Amount";

   public CustomFluidHandlerItemStack(ItemStack container, int capacity, TagKey<Fluid> fluidTag) {
      this(container, new int[]{capacity}, new TagKey[]{fluidTag});
   }

   public CustomFluidHandlerItemStack(ItemStack container, int[] capacities, TagKey<Fluid>[] fluidTags) {
      this.container = container;
      this.capacities = capacities;
      this.fluidTags = fluidTags;
      if (capacities.length != fluidTags.length) {
         throw new IllegalArgumentException("capacities and fluidTags length mismatch");
      }
   }

   public static int fillTank(ItemStack stack, FluidStack fluid, boolean simulate) {
      if (stack != null && fluid != null && !fluid.isEmpty()) {
         IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
         return handler == null ? 0 : handler.fill(fluid, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE);
      } else {
         return 0;
      }
   }

   public static FluidStack drainTank(ItemStack stack, FluidStack fluid, boolean simulate) {
      if (stack != null && fluid != null && !fluid.isEmpty()) {
         IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
         return handler == null ? FluidStack.EMPTY : handler.drain(fluid, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE);
      } else {
         return FluidStack.EMPTY;
      }
   }

   private String fluidKey(int tank) {
      return "Fluid" + tank;
   }

   private String amountKey(int tank) {
      return "Amount" + tank;
   }

   private FluidStack getStoredFluid(int tank) {
      CompoundTag tag = ((CustomData)this.container.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
      String fluidKey = this.fluidKey(tank);
      String amountKey = this.amountKey(tank);
      if (!tag.contains(fluidKey)) {
         return FluidStack.EMPTY;
      }

      ResourceLocation id = ResourceLocation.parse(tag.getString(fluidKey));
      Fluid fluid = (Fluid)BuiltInRegistries.FLUID.get(id);
      return fluid == null ? FluidStack.EMPTY : new FluidStack(fluid, tag.getInt(amountKey));
   }

   private void setStoredFluid(int tank, FluidStack stack) {
      CompoundTag tag = ((CustomData)this.container.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
      String fluidKey = this.fluidKey(tank);
      String amountKey = this.amountKey(tank);
      if (stack.isEmpty()) {
         tag.remove(fluidKey);
         tag.remove(amountKey);
      } else {
         tag.putString(fluidKey, BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString());
         tag.putInt(amountKey, stack.getAmount());
      }

      this.container.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }

   public ItemStack getContainer() {
      return this.container;
   }

   public int getTanks() {
      return this.capacities.length;
   }

   public FluidStack getFluidInTank(int tank) {
      return tank >= 0 && tank < this.getTanks() ? this.getStoredFluid(tank) : FluidStack.EMPTY;
   }

   public int getTankCapacity(int tank) {
      return tank >= 0 && tank < this.getTanks() ? this.capacities[tank] : 0;
   }

   public boolean isFluidValid(int tank, FluidStack stack) {
      return tank >= 0 && tank < this.getTanks() ? !stack.isEmpty() && stack.getFluid().is(this.fluidTags[tank]) : false;
   }

   public int fill(FluidStack resource, FluidAction action) {
      if (resource.isEmpty()) {
         return 0;
      }

      for (int tank = 0; tank < this.getTanks(); tank++) {
         if (this.isFluidValid(tank, resource)) {
            FluidStack current = this.getStoredFluid(tank);
            if (current.isEmpty() || current.isFluidEqual(resource)) {
               int capacity = this.getTankCapacity(tank);
               int space = capacity - current.getAmount();
               if (space > 0) {
                  int fillAmount = Math.min(space, resource.getAmount());
                  if (action.execute()) {
                     if (current.isEmpty()) {
                        this.setStoredFluid(tank, new FluidStack(resource.getFluid(), fillAmount));
                     } else {
                        this.setStoredFluid(tank, new FluidStack(current.getFluid(), current.getAmount() + fillAmount));
                     }
                  }

                  return fillAmount;
               }
            }
         }
      }

      return 0;
   }

   public FluidStack drain(FluidStack resource, FluidAction action) {
      if (resource.isEmpty()) {
         return FluidStack.EMPTY;
      }

      for (int tank = 0; tank < this.getTanks(); tank++) {
         FluidStack current = this.getStoredFluid(tank);
         if (!current.isEmpty() && current.isFluidEqual(resource)) {
            int drained = Math.min(resource.getAmount(), current.getAmount());
            FluidStack result = new FluidStack(current.getFluid(), drained);
            if (action.execute()) {
               int remaining = current.getAmount() - drained;
               this.setStoredFluid(tank, remaining <= 0 ? FluidStack.EMPTY : new FluidStack(current.getFluid(), remaining));
            }

            return result;
         }
      }

      return FluidStack.EMPTY;
   }

   public FluidStack drain(int maxDrain, FluidAction action) {
      if (maxDrain <= 0) {
         return FluidStack.EMPTY;
      }

      for (int tank = 0; tank < this.getTanks(); tank++) {
         FluidStack current = this.getStoredFluid(tank);
         if (!current.isEmpty()) {
            int drained = Math.min(maxDrain, current.getAmount());
            FluidStack result = new FluidStack(current.getFluid(), drained);
            if (action.execute()) {
               int remaining = current.getAmount() - drained;
               this.setStoredFluid(tank, remaining <= 0 ? FluidStack.EMPTY : new FluidStack(current.getFluid(), remaining));
            }

            return result;
         }
      }

      return FluidStack.EMPTY;
   }
}

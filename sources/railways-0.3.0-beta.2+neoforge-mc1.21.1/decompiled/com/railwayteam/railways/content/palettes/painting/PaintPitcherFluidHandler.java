package com.railwayteam.railways.content.palettes.painting;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.registry.CRFluids;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PaintPitcherFluidHandler implements IFluidHandlerItem {
   private ItemStack container;

   public PaintPitcherFluidHandler(ItemStack container) {
      this.container = container;
   }

   @NotNull
   public ItemStack getContainer() {
      return this.container;
   }

   public int getTanks() {
      return 1;
   }

   @NotNull
   public FluidStack getFluidInTank(int tank) {
      return this.container.getItem() instanceof PaintPitcherItem item
         ? this.makeFluidStack(new PitcherColor(item.getColor()), (int)item.getFluidAmount(this.container))
         : FluidStack.EMPTY;
   }

   public int getTankCapacity(int tank) {
      return 4000;
   }

   @Nullable
   private PitcherColor getColor() {
      return this.container.getItem() instanceof PaintPitcherItem item ? new PitcherColor(item.getColor()) : null;
   }

   private int getLevels() {
      return this.container.getItem() instanceof PaintPitcherItem item ? item.getLevels(this.container) : 0;
   }

   @Nullable
   private static PitcherColor getFluidStackColor(@NotNull FluidStack stack) {
      if (!CRFluids.PAINT.is(stack.getFluid())) {
         return null;
      }

      PalettesColor fluidColor = readColor(stack);
      return fluidColor == null ? null : new PitcherColor(fluidColor);
   }

   @Nullable
   private static PalettesColor readColor(FluidStack stack) {
      CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      CompoundTag tag = data != null ? data.copyTag() : null;
      return PaintFluid.getColor(tag).orElse(null);
   }

   @Nullable
   private PitcherColor getColorIfValid(@NotNull FluidStack stack) {
      PitcherColor color = this.getColor();
      PitcherColor fluidColor = getFluidStackColor(stack);
      if (fluidColor == null) {
         return null;
      } else if (color != null && !color.equals(fluidColor)) {
         return null;
      } else {
         return color == null ? fluidColor : color;
      }
   }

   private ItemStack makeFilledStack(PitcherColor color, int levels) {
      return ((PaintPitcherItem)color.getItemEntry().get()).copyAsFilledStack(this.container, levels);
   }

   public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
      return this.getColorIfValid(stack) != null;
   }

   public int fill(FluidStack stack, FluidAction action) {
      PitcherColor color = this.getColorIfValid(stack);
      if (color == null) {
         return 0;
      }

      int currentLevels = this.getLevels();
      int levelCapacity = 32 - currentLevels;
      if (levelCapacity <= 0) {
         return 0;
      }

      int filledLevels = (int)Math.min(stack.getAmount() / 125L, levelCapacity);
      if (filledLevels <= 0) {
         return 0;
      }

      if (action.execute()) {
         this.container = this.makeFilledStack(color, currentLevels + filledLevels);
      }

      return (int)(filledLevels * 125L);
   }

   @NotNull
   public FluidStack drain(FluidStack stack, FluidAction action) {
      PitcherColor color = this.getColorIfValid(stack);
      if (color == null) {
         return FluidStack.EMPTY;
      }

      int drained = this.drainInternal(color, stack.getAmount(), action);
      if (drained <= 0) {
         return FluidStack.EMPTY;
      }

      FluidStack drainedStack = stack.copy();
      drainedStack.setAmount(drained);
      return drainedStack;
   }

   @NotNull
   public FluidStack drain(int maxDrain, FluidAction action) {
      PitcherColor color = this.getColor();
      if (color == null) {
         return FluidStack.EMPTY;
      }

      int drained = this.drainInternal(color, maxDrain, action);
      return drained <= 0 ? FluidStack.EMPTY : this.makeFluidStack(color, drained);
   }

   private int drainInternal(PitcherColor color, int maxDrain, FluidAction action) {
      int currentLevels = this.getLevels();
      int drainedLevels = (int)Math.min(maxDrain / 125L, currentLevels);
      if (drainedLevels <= 0) {
         return 0;
      }

      if (action.execute()) {
         this.container = this.makeFilledStack(color, currentLevels - drainedLevels);
      }

      return (int)(drainedLevels * 125L);
   }

   private FluidStack makeFluidStack(PitcherColor color, int amount) {
      if (color.isSandyWater()) {
         return new FluidStack(Fluids.WATER, amount);
      }

      FluidStack fluidStack = new FluidStack(CRFluids.paintSource(), amount);
      if (color.color() != null) {
         CompoundTag tag = new CompoundTag();
         PaintFluid.setColor(tag, color.color());
         fluidStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      }

      return fluidStack;
   }
}

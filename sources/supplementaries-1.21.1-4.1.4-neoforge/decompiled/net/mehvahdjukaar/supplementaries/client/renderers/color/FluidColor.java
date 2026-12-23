package net.mehvahdjukaar.supplementaries.client.renderers.color;

import net.mehvahdjukaar.moonlight.api.block.ISoftFluidTankProvider;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.mehvahdjukaar.supplementaries.common.items.components.SoftFluidTankView;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record FluidColor(boolean flowing) implements BlockColor, ItemColor {
   public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tint) {
      if (level != null && pos != null && level.getBlockEntity(pos) instanceof ISoftFluidTankProvider bh && tint == 1) {
         SoftFluidTank tank = bh.getSoftFluidTank();
         return this.flowing ? tank.getCachedFlowingColor(level, pos) : tank.getCachedStillColor(level, pos);
      } else {
         return -1;
      }
   }

   public int getColor(ItemStack itemStack, int i) {
      SoftFluidTankView tank = (SoftFluidTankView)itemStack.get(ModComponents.SOFT_FLUID_CONTENT.get());
      Level level = Minecraft.getInstance().level;
      if (tank != null && level != null) {
         return this.flowing ? tank.getFlowingColor(level) : tank.getStillColor(level);
      } else {
         return 0;
      }
   }
}

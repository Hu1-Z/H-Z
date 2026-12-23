package com.railwayteam.railways.content.fuel.tank;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class FuelTankRenderer extends SafeBlockEntityRenderer<FuelTankBlockEntity> {
   public FuelTankRenderer(Context context) {
   }

   protected void renderSafe(FuelTankBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      if (be.isController()) {
         if (be.window) {
            LerpedFloat fluidLevel = be.getFluidLevel();
            if (fluidLevel != null) {
               float capHeight = 0.25F;
               float tankHullWidth = 0.0703125F;
               float minPuddleHeight = 0.0625F;
               float totalHeight = be.height - 2.0F * capHeight - minPuddleHeight;
               float level = fluidLevel.getValue(partialTicks);
               if (!(level < 1.0F / (512.0F * totalHeight))) {
                  float clampedLevel = Mth.clamp(level * totalHeight, 0.0F, totalHeight);
                  FluidTank tank = be.tankInventory;
                  FluidStack fluidStack = tank.getFluid();
                  if (!fluidStack.isEmpty()) {
                     float xMin = tankHullWidth;
                     float xMax = be.width - tankHullWidth;
                     float yMin = totalHeight - clampedLevel + capHeight + minPuddleHeight / 2.0F;
                     float yMax = totalHeight + capHeight + minPuddleHeight / 2.0F;
                     float zMin = tankHullWidth;
                     float zMax = be.width - tankHullWidth;
                     ms.pushPose();
                     ms.translate(0.0F, clampedLevel - totalHeight, 0.0F);
                     CatnipServices.FLUID_RENDERER
                        .renderFluidBox(fluidStack.getFluid().defaultFluidState(), xMin, yMin, zMin, xMax, yMax, zMax, buffer, ms, light, false, true);
                     ms.popPose();
                  }
               }
            }
         }
      }
   }

   public boolean shouldRenderOffScreen(FuelTankBlockEntity be) {
      return be.isController();
   }
}

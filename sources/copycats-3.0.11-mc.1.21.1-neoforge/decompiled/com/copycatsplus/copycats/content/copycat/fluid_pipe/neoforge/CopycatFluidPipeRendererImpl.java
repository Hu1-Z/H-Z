package com.copycatsplus.copycats.content.copycat.fluid_pipe.neoforge;

import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatFluidPipeBlockEntity;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatFluidPipeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.PipeConnection.Flow;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.data.Iterate;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.FluidStack;

public abstract class CopycatFluidPipeRendererImpl extends SafeBlockEntityRenderer<CopycatFluidPipeBlockEntity> {
   public CopycatFluidPipeRendererImpl(Context context) {
   }

   public static void renderSafe(
      CopycatFluidPipeRenderer renderer, CopycatFluidPipeBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay
   ) {
      if (!ItemBlockRenderTypes.getRenderLayers(be.getMaterial()).contains(RenderType.solid())) {
         FluidTransportBehaviour pipe = (FluidTransportBehaviour)be.getBehaviour(FluidTransportBehaviour.TYPE);
         if (pipe != null) {
            boolean centerOccupied = false;

            for (Direction side : Iterate.directions) {
               Flow flow = pipe.getFlow(side);
               if (flow != null) {
                  FluidStack fluidStack = flow.fluid;
                  if (!fluidStack.isEmpty()) {
                     LerpedFloat progress = flow.progress;
                     if (progress != null) {
                        float value = progress.getValue(partialTicks);
                        boolean inbound = flow.inbound;
                        if (value == 1.0F) {
                           if (inbound) {
                              Flow opposite = pipe.getFlow(side.getOpposite());
                              if (opposite == null) {
                                 value -= 1.0E-6F;
                              }
                           } else {
                              FluidTransportBehaviour adjacent = (FluidTransportBehaviour)BlockEntityBehaviour.get(
                                 be.getLevel(), be.getBlockPos().relative(side), FluidTransportBehaviour.TYPE
                              );
                              if (adjacent == null) {
                                 value -= 1.0E-6F;
                              } else {
                                 Flow other = adjacent.getFlow(side.getOpposite());
                                 if (other == null || !other.inbound && !other.complete) {
                                    value -= 1.0E-6F;
                                 }
                              }
                           }
                        }

                        ExpandedFluidRenderer.renderFluidStream(
                           fluidStack, side, 0.1875F, value, inbound && !centerOccupied ? 0.1875F : -0.1875F, inbound, buffer, ms, light
                        );
                        if (inbound) {
                           centerOccupied = true;
                        }
                     }
                  }
               }
            }
         }
      }
   }
}

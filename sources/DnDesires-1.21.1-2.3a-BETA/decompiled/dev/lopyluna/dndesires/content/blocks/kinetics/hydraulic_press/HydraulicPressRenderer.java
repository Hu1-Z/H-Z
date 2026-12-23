package dev.lopyluna.dndesires.content.blocks.kinetics.hydraulic_press;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.lopyluna.dndesires.content.utils.AABBF;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

@ParametersAreNonnullByDefault
public class HydraulicPressRenderer extends KineticBlockEntityRenderer<HydraulicPressBE> {
   public HydraulicPressRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(HydraulicPressBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
      this.renderFluid(be, partialTicks, ms, buffer, light);
      if (!VisualizationManager.supportsVisualization(be.getLevel())) {
         BlockState blockState = be.getBlockState();
         PressingBehaviour pressingBehaviour = be.pressingBehaviour;
         ms.pushPose();
         float renderedHeadOffset = pressingBehaviour.getRenderedHeadOffset(partialTicks) * pressingBehaviour.mode.headOffset;
         SuperByteBuffer headRender = CachedBuffers.partialFacing(
            DesiresPartialModels.HYDRAULIC_HEAD, blockState, (Direction)blockState.getValue(BlockStateProperties.HORIZONTAL_FACING)
         );
         ((SuperByteBuffer)headRender.translate(0.0F, -renderedHeadOffset, 0.0F)).light(light).renderInto(ms, buffer.getBuffer(RenderType.solid()));
         ms.popPose();
      }
   }

   protected void renderFluid(HydraulicPressBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light) {
      SmartFluidTankBehaviour tank = be.tank;
      TankSegment primaryTank = tank.getPrimaryTank();
      FluidStack fluidStack = primaryTank.getRenderedFluid();
      float level = primaryTank.getFluidLevel().getValue(partialTicks);
      if (!fluidStack.isEmpty() && level != 0.0F && !(level < 0.00390625F)) {
         float clampedLevel = Mth.clamp(level * 0.625F, 0.0F, 0.625F);
         boolean top = fluidStack.getFluid().getFluidType().isLighterThanAir();
         double yMin = 0.8125 - clampedLevel;
         double yMax = yMin + clampedLevel;
         if (top) {
            yMin += 0.625 - clampedLevel;
            yMax += 0.625 - clampedLevel;
         }

         ms.pushPose();
         ms.translate(0.0F, clampedLevel - 0.625F, 0.0F);
         AABBF bb = new AABBF(new AABB(0.09375, yMin, 0.09375, 0.90625, yMax, 0.90625));
         NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluidStack, bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ, buffer, ms, light, false, true);
         ms.popPose();
      }
   }

   public boolean shouldRenderOffScreen(HydraulicPressBE be) {
      return true;
   }

   protected BlockState getRenderedBlockState(HydraulicPressBE be) {
      return shaft(getRotationAxisOf(be));
   }
}

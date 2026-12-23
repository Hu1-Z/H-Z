package dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine.flywheel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class PoweredFlywheelRenderer extends KineticBlockEntityRenderer<PoweredFlywheelBE> {
   public PoweredFlywheelRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(PoweredFlywheelBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
      BlockState state = be.getBlockState();
      float speed = be.visualSpeed.getValue(partialTicks) * 3.0F / 10.0F;
      float angle = be.angle + speed * partialTicks;
      VertexConsumer vb = buffer.getBuffer(RenderType.solid());
      this.renderFlywheel(be, ms, light, state, angle, vb);
   }

   private void renderFlywheel(PoweredFlywheelBE be, PoseStack ms, int light, BlockState state, float angle, VertexConsumer vb) {
      if (state.hasProperty(PoweredFlywheelBlock.FACING)) {
         SuperByteBuffer wheel = CachedBuffers.partialFacing(
            DesiresPartialModels.FLYWHEEL, state, ((Direction)state.getValue(PoweredFlywheelBlock.FACING)).getClockWise()
         );
         kineticRotationTransform(wheel, be, getRotationAxisOf(be), AngleHelper.rad(angle), light);
         wheel.renderInto(ms, vb);
      }
   }

   protected SuperByteBuffer getRotatedModel(PoweredFlywheelBE be, BlockState state) {
      return state.hasProperty(PoweredFlywheelBlock.FACING)
         ? CachedBuffers.partialFacing(DesiresPartialModels.FLYWHEEL, state, ((Direction)state.getValue(PoweredFlywheelBlock.FACING)).getOpposite())
         : super.getRotatedModel(be, state);
   }

   protected BlockState getRenderedBlockState(PoweredFlywheelBE be) {
      return shaft(getRotationAxisOf(be));
   }
}

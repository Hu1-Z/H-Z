package dev.lopyluna.dndesires.content.blocks.kinetics.spud_sentry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.world.level.block.state.BlockState;

public class SpudSentryRenderer extends KineticBlockEntityRenderer<SpudSentryBE> {
   public SpudSentryRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(SpudSentryBE be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(be, pt, ms, buffer, light, overlay);
      BlockState state = be.getBlockState();
      float xRot = be.lerpX.getValue(pt);
      float yRot = be.lerpY.getValue(pt);
      VertexConsumer builder = buffer.getBuffer(RenderType.cutout());
      PoseStack msLocal = new PoseStack();
      PoseTransformStack msr = TransformStack.of(msLocal);
      msr.pushPose();
      msr.center();
      SuperByteBuffer base = CachedBuffers.partial(DesiresPartialModels.SPUD_BASE, state).light(light);
      msr.rotateYDegrees(-yRot + 180.0F);
      msr.scale(1.01F);
      msr.uncenter();
      ((SuperByteBuffer)base.transform(msLocal)).renderInto(ms, builder);
      msr.popPose();
      msr.pushPose();
      float px = 0.5F;
      float py = 1.375F;
      float pz = 0.625F;
      SuperByteBuffer cannon = CachedBuffers.partial(DesiresPartialModels.SPUD_CANNON, state).light(light);
      msr.center();
      msr.rotateYDegrees(-yRot + 180.0F);
      msr.uncenter();
      msr.translate(px, py, pz);
      msr.rotateXDegrees(-xRot);
      msr.translate(-px, -py, -pz);
      ((SuperByteBuffer)cannon.transform(msLocal)).renderInto(ms, builder);
      msr.popPose();
   }

   protected SuperByteBuffer getRotatedModel(SpudSentryBE be, BlockState state) {
      return CachedBuffers.partial(DesiresPartialModels.SPUD_GEAR, state);
   }
}

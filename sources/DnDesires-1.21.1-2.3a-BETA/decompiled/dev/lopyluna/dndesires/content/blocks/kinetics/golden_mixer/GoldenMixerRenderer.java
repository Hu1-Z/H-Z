package dev.lopyluna.dndesires.content.blocks.kinetics.golden_mixer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class GoldenMixerRenderer extends KineticBlockEntityRenderer<GoldenMixerBE> {
   public GoldenMixerRenderer(Context context) {
      super(context);
   }

   public boolean shouldRenderOffScreen(@NotNull GoldenMixerBE be) {
      return true;
   }

   protected void renderSafe(GoldenMixerBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      if (!VisualizationManager.supportsVisualization(be.getLevel())) {
         BlockState blockState = be.getBlockState();
         VertexConsumer vb = buffer.getBuffer(RenderType.cutoutMipped());
         SuperByteBuffer superBuffer = CachedBuffers.partial(AllPartialModels.SHAFTLESS_LARGE_COGWHEEL, blockState);
         standardKineticRotationTransform(superBuffer, be, light).renderInto(ms, vb);
         float renderedHeadOffset = be.getRenderedHeadOffset(partialTicks);
         float speed = be.getRenderedHeadRotationSpeed();
         float time = AnimationTickHolder.getRenderTime(be.getLevel());
         float angle = time * speed * 6.0F / 10.0F % 360.0F / 180.0F * (float) Math.PI;
         SuperByteBuffer poleRender = CachedBuffers.partial(DesiresPartialModels.GOLDEN_MIXER_POLE, blockState);
         ((SuperByteBuffer)poleRender.translate(0.0F, -renderedHeadOffset, 0.0F)).light(light).renderInto(ms, vb);
         SuperByteBuffer headRender = CachedBuffers.partial(DesiresPartialModels.GOLDEN_MIXER_HEAD, blockState);
         ((SuperByteBuffer)((SuperByteBuffer)headRender.rotateCentered(angle, Direction.UP)).translate(0.0F, -renderedHeadOffset, 0.0F))
            .light(light)
            .renderInto(ms, vb);
      }
   }
}

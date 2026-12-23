package dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public class StirlingEngineRenderer extends SafeBlockEntityRenderer<StirlingEngineBE> {
   public StirlingEngineRenderer(Context context) {
   }

   protected void renderSafe(StirlingEngineBE be, float partialTicks, PoseStack ms, MultiBufferSource bufferSource, int light, int overlay) {
      if (!VisualizationManager.supportsVisualization(be.getLevel())) {
         Float angle = be.getTargetAngle();
         if (angle != null) {
            BlockState state = be.getBlockState();
            VertexConsumer vb = bufferSource.getBuffer(RenderType.solid());
            Direction facing = StirlingEngineBlock.getFacing(state);
            float angle2 = AngleHelper.rad(AngleHelper.horizontalAngle(facing));
            ((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(DesiresPartialModels.FRAME, state).rotateCentered(angle2, Direction.UP))
                  .translate(0.0F, 0.0F, -1.0F))
               .light(light)
               .renderInto(ms, vb);
            Axis facingAxis = facing.getAxis();
            boolean roll90 = !facingAxis.isHorizontal();
            float sine = Mth.sin(angle);
            float sine2 = Mth.sin(angle - (float) (Math.PI / 2));
            float piston = (1.0F - sine) / 4.0F * 24.0F / 16.0F;
            ((SuperByteBuffer)this.transformed(DesiresPartialModels.ENGINE_PISTON, state, facing, roll90).translate(0.0F, piston, 0.0F))
               .light(light)
               .renderInto(ms, vb);
            ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)this.transformed(
                                       DesiresPartialModels.ENGINE_LINKAGE, state, facing, roll90
                                    )
                                    .center())
                                 .translate(0.0F, 1.0F, 0.0F))
                              .uncenter())
                           .translate(0.0F, piston, 0.0F))
                        .translate(0.0F, 0.25F, 0.5F))
                     .rotateXDegrees(sine2 * 23.0F))
                  .translate(0.0F, -0.25F, -0.5F))
               .light(light)
               .renderInto(ms, vb);
         }
      }
   }

   private SuperByteBuffer transformed(PartialModel model, BlockState blockState, Direction facing, boolean roll90) {
      return (SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(model, blockState).center())
                  .rotateYDegrees(AngleHelper.horizontalAngle(facing)))
               .rotateXDegrees(AngleHelper.verticalAngle(facing) + 90.0F))
            .rotateYDegrees(roll90 ? -90.0F : 0.0F))
         .uncenter();
   }

   public int getViewDistance() {
      return 128;
   }
}

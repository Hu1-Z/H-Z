package dev.lopyluna.dndesires.content.blocks.kinetics.multimeter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class MultiMeterRenderer extends ShaftRenderer<MultiMeterBE> {
   public MultiMeterRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(MultiMeterBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
      Level level = be.getLevel();
      BlockPos pos = be.getBlockPos();
      BlockState state = be.getBlockState();
      PartialModel model = DesiresPartialModels.MULTIMETER_HEAD;
      SuperByteBuffer headBuffer = CachedBuffers.partial(model, state);
      SuperByteBuffer dialBuffer = CachedBuffers.partial(AllPartialModels.GAUGE_DIAL, state);
      float dialPivot = 0.359375F;
      float progress = Mth.lerp(partialTicks, be.prevDialState, be.dialState);

      for (Direction facing : Iterate.directions) {
         if (!(state.getBlock() instanceof MultiMeterBlock block && block.shouldntRenderHeadOnFace(level, pos, state, facing))) {
            VertexConsumer vb = buffer.getBuffer(RenderType.solid());
            ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)this.rotateBufferTowards(dialBuffer, facing).translate(0.0F, dialPivot, dialPivot))
                     .rotate((float)((Math.PI / 2) * -progress), Direction.EAST))
                  .translate(0.0F, -dialPivot, -dialPivot))
               .light(light)
               .renderInto(ms, vb);
            this.rotateBufferTowards(headBuffer, facing).light(light).renderInto(ms, vb);
         }
      }
   }

   protected SuperByteBuffer rotateBufferTowards(SuperByteBuffer buffer, Direction target) {
      return (SuperByteBuffer)buffer.rotateCentered((float)((-target.toYRot() - 90.0F) / 180.0F * Math.PI), Direction.UP);
   }
}

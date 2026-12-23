package com.railwayteam.railways.content.coupling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.bogey.StandardBogeyBlockEntity;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class VirtualCouplerRendering {
   private VirtualCouplerRendering() {
   }

   public static void renderCoupler(
      Direction direction,
      double couplingDistance,
      boolean front,
      float partialTicks,
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      int overlay,
      StandardBogeyBlockEntity te
   ) {
      VertexConsumer vb = buffer.getBuffer(RenderType.solid());
      BlockState air = Blocks.AIR.defaultBlockState();
      if (te.getBlockState().getBlock() instanceof AbstractBogeyBlock<?> bogeyBlock) {
         Vec3 anchor = bogeyBlock.getConnectorAnchorOffset(false).multiply(front ? -1.0 : 1.0, 1.0, front ? -1.0 : 1.0);
         Vec3 anchor2 = anchor.add(Vec3.atLowerCornerOf(direction.getNormal()).scale(couplingDistance));
         double diffX = anchor2.x - anchor.x;
         double diffY = anchor2.y - anchor.y;
         double diffZ = anchor2.z - anchor.z;
         float yRot = AngleHelper.deg(Mth.atan2(diffZ, diffX)) + 90.0F;
         float xRot = AngleHelper.deg(Math.atan2(diffY, Math.sqrt(diffX * diffX + diffZ * diffZ)));
         ms.pushPose();
         ms.pushPose();
         ms.translate(anchor.x, anchor.y, anchor.z);
         ((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(AllPartialModels.TRAIN_COUPLING_HEAD, air).rotateY(-yRot)).rotateX(xRot))
            .light(light)
            .renderInto(ms, vb);
         float margin = 0.1875F;
         int couplingSegments = (int)Math.round(couplingDistance * 4.0);
         double stretch = 1.0;

         for (int j = 0; j < couplingSegments; j++) {
            ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(
                                 AllPartialModels.TRAIN_COUPLING_CABLE, air
                              )
                              .rotateY(-yRot + 180.0F))
                           .rotateX(-xRot))
                        .translate(0.0F, 0.0F, margin + 0.125F))
                     .scale(1.0F, 1.0F, (float)stretch))
                  .translate(0.0F, 0.0F, j / 4.0F))
               .light(light)
               .renderInto(ms, vb);
         }

         ms.popPose();
         ms.pushPose();
         ms.translate(anchor2.x, anchor2.y, anchor2.z);
         ((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(AllPartialModels.TRAIN_COUPLING_HEAD, air).rotateY(-yRot + 180.0F)).rotateX(-xRot))
            .light(light)
            .renderInto(ms, vb);
         ms.popPose();
         ms.popPose();
      }
   }
}

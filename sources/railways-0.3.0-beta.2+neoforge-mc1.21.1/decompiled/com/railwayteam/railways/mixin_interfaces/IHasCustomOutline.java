package com.railwayteam.railways.mixin_interfaces;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public interface IHasCustomOutline {
   @OnlyIn(Dist.CLIENT)
   void customOutline(PoseStack var1, VertexConsumer var2, BlockState var3);

   @OnlyIn(Dist.CLIENT)
   void matrixRotation(PoseStack var1, BlockState var2);

   @OnlyIn(Dist.CLIENT)
   default void drawLine(VertexConsumer vb, PoseStack ms, double x1, double y1, double z1, double x2, double y2, double z2) {
      Pose transform = ms.last();
      float xDiff = (float)(x2 - x1);
      float yDiff = (float)(y2 - y1);
      float zDiff = (float)(z2 - z1);
      float length = Mth.sqrt(xDiff * xDiff + yDiff * yDiff + zDiff * zDiff);
      xDiff /= length;
      yDiff /= length;
      zDiff /= length;
      vb.addVertex(transform.pose(), (float)(x1 / 16.0), (float)(y1 / 16.0), (float)(z1 / 16.0))
         .setColor(0.0F, 0.0F, 0.0F, 0.4F)
         .setNormal(transform, xDiff, yDiff, zDiff);
      vb.addVertex(transform.pose(), (float)(x2 / 16.0), (float)(y2 / 16.0), (float)(z2 / 16.0))
         .setColor(0.0F, 0.0F, 0.0F, 0.4F)
         .setNormal(transform, xDiff, yDiff, zDiff);
   }

   @OnlyIn(Dist.CLIENT)
   default void drawLineWithAxisOffset(
      VertexConsumer vb, PoseStack ms, double x1, double y1, double z1, double x2, double y2, double z2, double offset, Axis axis
   ) {
      switch (axis) {
         case X:
            this.drawLine(vb, ms, x1 + offset, y1, z1, x2 + offset, y2, z2);
            break;
         case Y:
            this.drawLine(vb, ms, x1, y1 + offset, z1, x2, y2 + offset, z2);
            break;
         case Z:
            this.drawLine(vb, ms, x1, y1, z1 + offset, x2, y2, z2 + offset);
      }
   }
}

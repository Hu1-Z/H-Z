package com.raiiiden.packengine.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.world.phys.Vec3;

final class DebugLines {
   private DebugLines() {
   }

   static void line(VertexConsumer lines, Pose pose, Vec3 a, Vec3 b, float r, float g, float bl) {
      Vec3 n = b.subtract(a).normalize();
      lines.addVertex(pose, (float)a.x, (float)a.y, (float)a.z).setColor(r, g, bl, 1.0F).setNormal(pose, (float)n.x, (float)n.y, (float)n.z);
      lines.addVertex(pose, (float)b.x, (float)b.y, (float)b.z).setColor(r, g, bl, 1.0F).setNormal(pose, (float)n.x, (float)n.y, (float)n.z);
   }
}

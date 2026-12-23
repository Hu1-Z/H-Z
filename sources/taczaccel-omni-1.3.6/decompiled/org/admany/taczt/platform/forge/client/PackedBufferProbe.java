package org.admany.taczt.platform.forge.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.BufferBuilder.RenderedBuffer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.tacz.guns.client.model.bedrock.BedrockCubeBox;
import java.nio.ByteBuffer;
import org.admany.taczt.platform.forge.TacztForge;
import org.joml.Quaternionf;

final class PackedBufferProbe {
   static void verify() {
      BufferBuilder original = new BufferBuilder(4096);
      BufferBuilder packed = new BufferBuilder(4096);
      if (!(packed instanceof PackedGunVertexSink)) {
         throw new IllegalStateException("Packed sink mixin missing");
      }

      PoseStack pose = new PoseStack();
      pose.m_85837_(-3.17, 1.3, 12.9);
      pose.m_252781_(new Quaternionf().rotationXYZ(0.3F, 1.7F, 2.9F));
      pose.m_85841_(-0.7F, 1.3F, 0.4F);
      BedrockCubeBox cube = new BedrockCubeBox(3.0F, 7.0F, -8.0F, -6.0F, -4.0F, 16.0F, 12.0F, 8.0F, 0.2F, true, 64.0F, 64.0F);
      original.m_166779_(Mode.QUADS, DefaultVertexFormat.f_85812_);
      packed.m_166779_(Mode.QUADS, DefaultVertexFormat.f_85812_);
      BedrockCubeCompiler.use(BedrockCubeCompiler.Mode.VANILLA);

      for (int i = 0; i < 5; i++) {
         cube.compile(pose.m_85850_(), original, 15728880, 655360, 0.2F, 0.3F, 0.4F, 0.5F);
      }

      BedrockCubeCompiler.use(BedrockCubeCompiler.Mode.SCALAR);
      BedrockCubeCompiler.usePacked(true);
      long before = BedrockCubeCompiler.packedCubes();

      for (int i = 0; i < 5; i++) {
         cube.compile(pose.m_85850_(), packed, 15728880, 655360, 0.2F, 0.3F, 0.4F, 0.5F);
      }

      if (BedrockCubeCompiler.packedCubes() - before != 5L) {
         throw new IllegalStateException("Packed path inactive");
      }

      RenderedBuffer expected = original.m_231175_();
      RenderedBuffer actual = packed.m_231175_();
      if (!expected.m_231198_().equals(actual.m_231198_())) {
         throw new IllegalStateException("Packed draw state differs");
      }

      ByteBuffer a = expected.m_231196_();
      ByteBuffer b = actual.m_231196_();

      for (int offset = 0; offset < a.remaining(); offset += 36) {
         for (int position = 0; position < 12; position += 4) {
            if (Math.abs(a.getFloat(offset + position) - b.getFloat(offset + position)) > 1.0E-5) {
               throw new IllegalStateException("Packed position differs");
            }
         }

         for (int attribute = 12; attribute < 35; attribute++) {
            if (a.get(offset + attribute) != b.get(offset + attribute)) {
               throw new IllegalStateException("Packed attribute differs at " + attribute);
            }
         }
      }

      expected.m_231200_();
      actual.m_231200_();
      BedrockCubeCompiler.usePacked(false);
      TacztForge.logBenchmark("PACKED_PARITY passed cubes=5 vertices=120 attributes=exact positionsTolerance=0.00001 drawState=exact");
   }
}

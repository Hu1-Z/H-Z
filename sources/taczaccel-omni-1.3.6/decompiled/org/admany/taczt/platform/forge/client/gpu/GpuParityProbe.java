package org.admany.taczt.platform.forge.client.gpu;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.BufferBuilder.RenderedBuffer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.tacz.guns.client.model.bedrock.BedrockCube;
import com.tacz.guns.client.model.bedrock.BedrockCubeBox;
import com.tacz.guns.client.model.bedrock.BedrockCubePerFace;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.resource.pojo.model.FaceUVsItem;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Random;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.admany.taczt.platform.forge.TacztForge;
import org.admany.taczt.platform.forge.client.BedrockCubeCompiler;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

public final class GpuParityProbe {
   private GpuParityProbe() {
   }

   public static void verifyDirect() {
      int framebuffer = GL11.glGetInteger(36006);
      int[] viewport = new int[4];
      GL11.glGetIntegerv(2978, viewport);
      float[] color = (float[])RenderSystem.getShaderColor().clone();
      float[] clearColor = new float[4];
      GL11.glGetFloatv(3106, clearColor);
      int oldProgram = GL11.glGetInteger(35725);
      TextureTarget target = new TextureTarget(64, 64, true, false);
      ByteBuffer expected = MemoryUtil.memAlloc(16384);
      ByteBuffer actual = MemoryUtil.memAlloc(16384);

      try (GunGpuBackend gpu = new GunGpuBackend(false)) {
         BedrockPart root = new BedrockPart("direct-parity");
         root.cubes.add(new BedrockCubeBox(0.0F, 0.0F, -8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F, 0.0F, false, 64.0F, 64.0F));

         try (GunGpuBackend.Mesh mesh = gpu.upload(new GunMesh(List.of(root)))) {
            gpu.palette.begin();
            int offset = gpu.palette.reserve(160);
            Matrix4f view = new Matrix4f();
            Matrix4f projection = new Matrix4f().ortho(-1.0F, 1.0F, -1.0F, 1.0F, -10.0F, 10.0F);
            RenderType type = RenderType.m_110452_(new ResourceLocation("minecraft", "textures/block/stone.png"));
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            Random random = new Random(723194L);
            int totalCovered = 0;
            int totalDifference = 0;

            for (int sample = 0; sample < 16; sample++) {
               PoseStack pose = new PoseStack();
               pose.m_252781_(new Quaternionf().rotationXYZ(random.nextFloat(), random.nextFloat(), random.nextFloat()));
               pose.m_85841_(sample % 2 == 0 ? -0.8F : 0.8F, 0.6F + random.nextFloat() * 0.3F, 0.5F + random.nextFloat() * 0.4F);
               BonePalette.write(
                  gpu.palette.memory(),
                  offset,
                  pose.m_85850_(),
                  15728880,
                  655360,
                  0.2F + random.nextFloat() * 0.8F,
                  0.2F + random.nextFloat() * 0.8F,
                  0.2F + random.nextFloat() * 0.8F,
                  1.0F
               );
               target.m_83947_(true);
               GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               GL11.glClear(16640);
               gpu.draw(mesh, offset, 1, type, view, projection);
               GL11.glReadPixels(0, 0, 64, 64, 6408, 5121, expected);
               GL11.glClear(16640);
               if (!gpu.drawDirect(mesh, offset, type, view, projection)) {
                  throw new IllegalStateException("Direct shader was not eligible");
               }

               GL11.glReadPixels(0, 0, 64, 64, 6408, 5121, actual);
               int covered = 0;
               int maxDifference = 0;

               for (int i = 0; i < expected.capacity(); i++) {
                  maxDifference = Math.max(maxDifference, Math.abs(Byte.toUnsignedInt(expected.get(i)) - Byte.toUnsignedInt(actual.get(i))));
                  if (i % 4 == 3 && expected.get(i) != 0) {
                     covered++;
                  }
               }

               if (covered == 0 || maxDifference > 1 || GL11.glGetError() != 0) {
                  throw new IllegalStateException("Direct pixel parity failed covered=" + covered + " maxDifference=" + maxDifference);
               }

               totalCovered += covered;
               totalDifference = Math.max(totalDifference, maxDifference);
            }

            gpu.palette.end();
            TacztForge.logBenchmark("DIRECT_PARITY passed samples=16 pixels=" + totalCovered + " maxChannelDifference=" + totalDifference);
         }
      } catch (Exception failure) {
         throw new IllegalStateException("Direct parity failed", failure);
      } finally {
         MemoryUtil.memFree(expected);
         MemoryUtil.memFree(actual);
         target.m_83930_();
         GL30.glBindFramebuffer(36160, framebuffer);
         GL11.glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
         RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
         GL11.glClearColor(clearColor[0], clearColor[1], clearColor[2], clearColor[3]);
         GlStateManager._glUseProgram(oldProgram);
      }
   }

   public static void verify() {
      try (GunGpuBackend gpu = new GunGpuBackend(Boolean.parseBoolean(System.getProperty("taczt.render.persistent", "true")))) {
         BedrockPart root = new BedrockPart("parity");
         root.cubes.add(new BedrockCubeBox(3.0F, 7.0F, -8.0F, -6.0F, -4.0F, 16.0F, 12.0F, 8.0F, 0.2F, true, 64.0F, 64.0F));
         root.cubes.add(new BedrockCubePerFace(-8.0F, -6.0F, -4.0F, 16.0F, 12.0F, 8.0F, 0.2F, 64.0F, 64.0F, FaceUVsItem.singleSouthFace()));

         try (
            GunGpuBackend.Mesh mesh = gpu.upload(new GunMesh(List.of(root)));
            IrisDirectParity directProbe = gpu.iris != null && IrisDirectSource.enabled() ? new IrisDirectParity() : null;
         ) {
            Random random = new Random(490823L);

            for (int sample = 0; sample < 48; sample++) {
               int light = sample % 2 == 0 ? 15728880 : -1;
               int overlay = sample % 2 == 0 ? 655360 : -2147418113;
               gpu.palette.begin();
               int offset = gpu.palette.reserve(480);
               BufferBuilder expected = new BufferBuilder(4096);
               expected.m_166779_(Mode.QUADS, DefaultVertexFormat.f_85812_);

               for (int instance = 0; instance < 3; instance++) {
                  PoseStack pose = new PoseStack();
                  pose.m_252880_(random.nextFloat() * 20.0F - 10.0F, random.nextFloat() * 20.0F - 10.0F, random.nextFloat() * 20.0F - 10.0F);
                  pose.m_252781_(new Quaternionf().rotationXYZ(random.nextFloat() * 6.0F, random.nextFloat() * 6.0F, random.nextFloat() * 6.0F));
                  pose.m_85841_(instance == 0 ? -0.7F : 1.3F, 0.4F + random.nextFloat(), 0.4F + random.nextFloat());
                  BonePalette.write(gpu.palette.memory(), offset + instance * 160, pose.m_85850_(), light, overlay, 0.2F, 0.3F, 0.4F, 0.5F);
                  BedrockCubeCompiler.use(BedrockCubeCompiler.Mode.VANILLA);
                  ObjectListIterator b = root.cubes.iterator();

                  while (b.hasNext()) {
                     BedrockCube cube = (BedrockCube)b.next();
                     cube.compile(pose.m_85850_(), expected, light, overlay, 0.2F, 0.3F, 0.4F, 0.5F);
                  }
               }

               gpu.draw(mesh, offset, 3, RenderType.m_110452_(new ResourceLocation("minecraft", "textures/block/stone.png")), new Matrix4f(), new Matrix4f());
               RenderedBuffer rendered = expected.m_231175_();
               ByteBuffer a = rendered.m_231196_();
               ByteBuffer b = gpu.readback(mesh.data.vertexCount * 3);

               try {
                  if (a.remaining() != b.remaining()) {
                     throw new IllegalStateException("GPU vertex count differs");
                  }

                  int stride = gpu.iris == null ? 36 : 56;

                  for (int vertex = 0; vertex < a.remaining(); vertex += stride) {
                     for (int p = 0; p < 12; p += 4) {
                        if (Math.abs(a.getFloat(vertex + p) - b.getFloat(vertex + p)) > 1.0E-5) {
                           throw new IllegalStateException(
                              "GPU position differs sample="
                                 + sample
                                 + " vertex="
                                 + vertex
                                 + " p="
                                 + p
                                 + " expected="
                                 + a.getFloat(vertex + p)
                                 + " actual="
                                 + b.getFloat(vertex + p)
                           );
                        }
                     }

                     for (int p = 12; p < 35; p++) {
                        if (a.get(vertex + p) != b.get(vertex + p)) {
                           throw new IllegalStateException(
                              "GPU attribute differs sample="
                                 + sample
                                 + " vertex="
                                 + vertex
                                 + " p="
                                 + p
                                 + " expected="
                                 + a.get(vertex + p)
                                 + " actual="
                                 + b.get(vertex + p)
                           );
                        }
                     }

                     if (gpu.iris != null) {
                        for (int p = 36; p < 42; p++) {
                           if (a.get(vertex + p) != b.get(vertex + p)) {
                              throw new IllegalStateException("Iris id differs sample=" + sample + " p=" + p);
                           }
                        }

                        for (int p = 42; p < 50; p += 4) {
                           if (Math.abs(a.getFloat(vertex + p) - b.getFloat(vertex + p)) > 1.0E-6) {
                              throw new IllegalStateException("Iris midpoint differs sample=" + sample + " p=" + p);
                           }
                        }

                        for (int p = 50; p < 54; p++) {
                           if (Math.abs(a.get(vertex + p) - b.get(vertex + p)) > 1) {
                              throw new IllegalStateException(
                                 "Iris tangent differs sample="
                                    + sample
                                    + " vertex="
                                    + vertex
                                    + " p="
                                    + p
                                    + " expected="
                                    + a.get(vertex + p)
                                    + " actual="
                                    + b.get(vertex + p)
                              );
                           }
                        }
                     }
                  }

                  if (directProbe != null) {
                     directProbe.verify(mesh, gpu.palette, offset, 3, a, gpu.iris);
                  }

                  int error = GL11.glGetError();
                  if (error != 0) {
                     throw new IllegalStateException("GPU GL error " + error);
                  }
               } finally {
                  rendered.m_231200_();
                  MemoryUtil.memFree(b);
                  gpu.palette.end();
               }
            }
         }

         TacztForge.logBenchmark(
            "GPU_PARITY passed samples=48 instances=3 positionsTolerance=0.00001 baseAttributes=exact iris="
               + (gpu.iris != null)
               + " tangentByteTolerance=1 persistent="
               + gpu.palette.persistent
         );
         if (gpu.iris != null && IrisDirectSource.enabled()) {
            TacztForge.logBenchmark("IRIS_DIRECT_PARITY passed samples=48 instances=3 sourceAttributes=packEquivalent");
         }
      } catch (Exception failure) {
         throw new IllegalStateException("GPU parity failed", failure);
      } finally {
         VertexBuffer.m_85931_();
         BufferUploader.m_231208_();
         BedrockCubeCompiler.use(BedrockCubeCompiler.Mode.SCALAR);
         BedrockCubeCompiler.usePacked(true);
      }
   }
}

package org.admany.taczt.platform.fabric.v21.client.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL40;
import org.lwjgl.system.MemoryUtil;

final class IrisDirectParity implements AutoCloseable {
   private final int program;
   private final int feedback = GL40.glGenTransformFeedbacks();
   private final int output = GL15.glGenBuffers();
   private static final int FLOATS = 28;

   IrisDirectParity() {
      String source = "#version 410 core\nin vec3 iris_Position;\nin vec4 iris_Color;\nin vec3 iris_Normal;\nin vec2 iris_UV0;\nin ivec2 iris_UV1;\nin ivec2 iris_UV2;\nin ivec3 iris_Entity;\nin vec4 mc_midTexCoord;\nin vec4 at_tangent;\nout vec4 test0;\nout vec4 test1;\nout vec4 test2;\nout vec4 test3;\nout vec4 test4;\nout vec4 test5;\nout vec4 test6;\nvoid main() {\n    test0 = vec4(iris_Position, 1);\n    test1 = iris_Color;\n    test2 = vec4(iris_UV0, iris_UV1);\n    test3 = vec4(iris_UV2, iris_Normal.xy);\n    test4 = vec4(iris_Normal.z, iris_Entity);\n    test5 = vec4(mc_midTexCoord.xy, at_tangent.xy);\n    test6 = vec4(at_tangent.zw, 0, 0);\n    gl_Position = vec4(0, 0, 0, 1);\n}\n";
      int shader = GL20.glCreateShader(35633);
      int linked = GL20.glCreateProgram();

      try {
         GL20.glShaderSource(shader, IrisDirectSource.transform(source));
         GL20.glCompileShader(shader);
         if (GL20.glGetShaderi(shader, 35713) == 0) {
            throw new IllegalStateException(GL20.glGetShaderInfoLog(shader));
         }

         GL20.glAttachShader(linked, shader);
         GL30.glTransformFeedbackVaryings(linked, new String[]{"test0", "test1", "test2", "test3", "test4", "test5", "test6"}, 35980);
         GL20.glLinkProgram(linked);
         if (GL20.glGetProgrami(linked, 35714) == 0) {
            throw new IllegalStateException(GL20.glGetProgramInfoLog(linked));
         }

         this.program = linked;
      } catch (RuntimeException failure) {
         GL20.glDeleteProgram(linked);
         GL40.glDeleteTransformFeedbacks(this.feedback);
         GL15.glDeleteBuffers(this.output);
         throw failure;
      } finally {
         GL20.glDeleteShader(shader);
      }
   }

   void verify(GunGpuBackend.Mesh mesh, PaletteRing palette, int offset, int instances, ByteBuffer expected, IrisGpuBridge iris) {
      int oldProgram = GL11.glGetInteger(35725);
      int vao = GL11.glGetInteger(34229);
      int oldFeedback = GL11.glGetInteger(36389);
      int target = GL11.glGetInteger(35983);
      int active = GL11.glGetInteger(34016);
      boolean discard = GL11.glIsEnabled(35977);
      GL13.glActiveTexture(33995);
      int sourceTexture = GL11.glGetInteger(35884);
      GL13.glActiveTexture(33996);
      int paletteTexture = GL11.glGetInteger(35884);
      ByteBuffer result = MemoryUtil.memAlloc(mesh.data.vertexCount * 28 * 4);

      try {
         GL13.glActiveTexture(33995);
         GL11.glBindTexture(35882, mesh.irisTexture);
         GL13.glActiveTexture(33996);
         GL11.glBindTexture(35882, palette.texture);
         GlStateManager._glUseProgram(this.program);
         GL20.glUniform1i(GL20.glGetUniformLocation(this.program, "taczt_Source"), 11);
         GL20.glUniform1i(GL20.glGetUniformLocation(this.program, "taczt_Palette"), 12);
         GL20.glUniform1i(GL20.glGetUniformLocation(this.program, "taczt_DirectEnabled"), 1);
         GL20.glUniform3i(GL20.glGetUniformLocation(this.program, "taczt_Ids"), (short)iris.entity(), (short)iris.blockEntity(), (short)iris.item());
         GL30.glBindVertexArray(mesh.irisVao);
         GL40.glBindTransformFeedback(36386, this.feedback);
         GL15.glBindBuffer(35982, this.output);
         GL15.glBufferData(35982, result.capacity(), 35041);
         GL30.glBindBufferBase(35982, 0, this.output);
         GL11.glEnable(35977);

         for (int instance = 0; instance < instances; instance++) {
            GL20.glUniform1i(GL20.glGetUniformLocation(this.program, "taczt_PaletteBase"), offset / 16 + instance * mesh.data.paletteBones * 10);
            GL30.glBeginTransformFeedback(0);

            try {
               GL11.glDrawArrays(0, 0, mesh.data.vertexCount);
            } finally {
               GL30.glEndTransformFeedback();
            }

            GL15.glGetBufferSubData(35982, 0L, result);

            for (int vertex = 0; vertex < mesh.data.vertexCount; vertex++) {
               int e = (instance * mesh.data.vertexCount + vertex) * 56;
               float[] values = new float[]{
                  expected.getFloat(e),
                  expected.getFloat(e + 4),
                  expected.getFloat(e + 8),
                  1.0F,
                  (expected.get(e + 12) & 0xFF) / 255.0F,
                  (expected.get(e + 13) & 0xFF) / 255.0F,
                  (expected.get(e + 14) & 0xFF) / 255.0F,
                  (expected.get(e + 15) & 0xFF) / 255.0F,
                  expected.getFloat(e + 16),
                  expected.getFloat(e + 20),
                  expected.getShort(e + 24),
                  expected.getShort(e + 26),
                  expected.getShort(e + 28),
                  expected.getShort(e + 30),
                  expected.get(e + 32) / 127.0F,
                  expected.get(e + 33) / 127.0F,
                  expected.get(e + 34) / 127.0F,
                  expected.getShort(e + 36),
                  expected.getShort(e + 38),
                  expected.getShort(e + 40),
                  expected.getFloat(e + 42),
                  expected.getFloat(e + 46),
                  expected.get(e + 50) / 127.0F,
                  expected.get(e + 51) / 127.0F,
                  expected.get(e + 52) / 127.0F,
                  expected.get(e + 53) / 127.0F,
                  0.0F,
                  0.0F
               };

               for (int p = 0; p < 28; p++) {
                  float actual = result.getFloat((vertex * 28 + p) * 4);
                  float tolerance = p < 3 ? 1.0E-5F : (p >= 22 && p <= 25 ? 0.007952756F : 1.0E-6F);
                  if (!Float.isFinite(actual) || Math.abs(actual - values[p]) > tolerance) {
                     throw new IllegalStateException(
                        "Iris direct input differs vertex=" + vertex + " field=" + p + " expected=" + values[p] + " actual=" + actual
                     );
                  }
               }
            }
         }
      } finally {
         MemoryUtil.memFree(result);
         if (!discard) {
            GL11.glDisable(35977);
         }

         GL40.glBindTransformFeedback(36386, oldFeedback);
         GL15.glBindBuffer(35982, target);
         GL30.glBindVertexArray(vao);
         GlStateManager._glUseProgram(oldProgram);
         GL13.glActiveTexture(33995);
         GL11.glBindTexture(35882, sourceTexture);
         GL13.glActiveTexture(33996);
         GL11.glBindTexture(35882, paletteTexture);
         GL13.glActiveTexture(active);
      }
   }

   @Override
   public void close() {
      GL20.glDeleteProgram(this.program);
      GL40.glDeleteTransformFeedbacks(this.feedback);
      GL15.glDeleteBuffers(this.output);
   }
}

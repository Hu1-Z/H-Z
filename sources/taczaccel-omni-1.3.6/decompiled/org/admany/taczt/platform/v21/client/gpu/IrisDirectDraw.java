package org.admany.taczt.platform.v21.client.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.ShaderInstance;
import org.admany.taczt.platform.v21.TacztForge;
import org.admany.taczt.platform.v21.client.RenderPassProfiler;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

final class IrisDirectDraw {
   private final Map<ShaderInstance, IrisDirectDraw.Locations> locations = new WeakHashMap<>();
   private final Set<String> reportedFallbacks = new HashSet<>();

   boolean draw(
      GunGpuBackend.Mesh mesh,
      PaletteRing palette,
      int offset,
      ShaderInstance shader,
      Matrix4f view,
      Matrix4f projection,
      int entity,
      int blockEntity,
      int item,
      GpuStageTimers timers
   ) {
      if (shader != null && shader.getClass().getName().equals("net.irisshaders.iris.pipeline.programs.ExtendedShader")) {
         IrisDirectDraw.Locations uniforms = this.locations.computeIfAbsent(shader, value -> new IrisDirectDraw.Locations(value.getId()));
         if (uniforms.enabled >= 0 && uniforms.source >= 0 && uniforms.palette >= 0 && uniforms.base >= 0 && uniforms.ids >= 0 && mesh.irisVao != 0) {
            for (int i = 0; i < 12; i++) {
               shader.setSampler("Sampler" + i, RenderSystem.getShaderTexture(i));
            }

            if (shader.MODEL_VIEW_MATRIX != null) {
               shader.MODEL_VIEW_MATRIX.set(view);
            }

            if (shader.PROJECTION_MATRIX != null) {
               shader.PROJECTION_MATRIX.set(projection);
            }

            if (shader.COLOR_MODULATOR != null) {
               shader.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
            }

            if (shader.FOG_START != null) {
               shader.FOG_START.set(RenderSystem.getShaderFogStart());
            }

            if (shader.FOG_END != null) {
               shader.FOG_END.set(RenderSystem.getShaderFogEnd());
            }

            if (shader.FOG_COLOR != null) {
               shader.FOG_COLOR.set(RenderSystem.getShaderFogColor());
            }

            if (shader.FOG_SHAPE != null) {
               shader.FOG_SHAPE.set(RenderSystem.getShaderFogShape().getIndex());
            }

            RenderSystem.setupShaderLights(shader);
            int active = GL11.glGetInteger(34016);
            int vao = GL11.glGetInteger(34229);
            int oldSource = 0;
            int oldPalette = 0;
            boolean applied = false;
            boolean bound = false;

            try {
               shader.apply();
               applied = true;
               if (uniforms.units == null) {
                  uniforms.units = IrisTextureUnits.forProgram(shader.getId());
               }

               if (uniforms.units == null) {
                  return false;
               }

               GL13.glActiveTexture(33984 + uniforms.units.source());
               oldSource = GL11.glGetInteger(35884);
               GL11.glBindTexture(35882, mesh.irisTexture);
               GL13.glActiveTexture(33984 + uniforms.units.palette());
               oldPalette = GL11.glGetInteger(35884);
               GL11.glBindTexture(35882, palette.texture);
               bound = true;
               palette.upload(offset, mesh.data.paletteBones * 160);
               GL20.glUniform1i(uniforms.source, uniforms.units.source());
               GL20.glUniform1i(uniforms.palette, uniforms.units.palette());
               GL20.glUniform1i(uniforms.base, offset / 16);
               GL20.glUniform3i(uniforms.ids, (short)entity, (short)blockEntity, (short)item);
               GL20.glUniform1i(uniforms.enabled, 1);
               GL30.glBindVertexArray(mesh.irisVao);
               int query = timers == null ? -1 : timers.begin(GpuStageTimers.Stage.DRAW);
               int pass = RenderPassProfiler.ENABLED ? RenderPassProfiler.begin("tacz/" + GpuGunRenderer.drawLabel() + "/direct/" + shader.getName()) : -1;

               try {
                  GL11.glDrawElements(4, mesh.data.vertexCount / 4 * 6, 5125, 0L);
               } finally {
                  if (timers != null) {
                     timers.end(query);
                  }

                  RenderPassProfiler.end(pass);
               }

               return true;
            } finally {
               if (applied) {
                  GL20.glUniform1i(uniforms.enabled, 0);
               }

               if (bound) {
                  GL13.glActiveTexture(33984 + uniforms.units.source());
                  GL11.glBindTexture(35882, oldSource);
                  GL13.glActiveTexture(33984 + uniforms.units.palette());
                  GL11.glBindTexture(35882, oldPalette);
               }

               GL13.glActiveTexture(active);
               GL30.glBindVertexArray(vao);
               if (applied) {
                  shader.clear();
               }

               BufferUploader.invalidate();
            }
         } else {
            return this.fallback(
               "shader="
                  + shader.getName()
                  + " enabled="
                  + uniforms.enabled
                  + " source="
                  + uniforms.source
                  + " palette="
                  + uniforms.palette
                  + " base="
                  + uniforms.base
                  + " ids="
                  + uniforms.ids
                  + " vao="
                  + mesh.irisVao
            );
         }
      } else {
         return this.fallback("class=" + (shader == null ? "null" : shader.getClass().getName()));
      }
   }

   private boolean fallback(String reason) {
      if (Boolean.getBoolean("taczt.iris.diagnostics") && this.reportedFallbacks.size() < 12 && this.reportedFallbacks.add(reason)) {
         TacztForge.logBenchmark("IRIS_DIRECT_FALLBACK " + reason);
      }

      return false;
   }

   private static final class Locations {
      final int enabled;
      final int source;
      final int palette;
      final int base;
      final int ids;
      IrisTextureUnits.Pair units;

      Locations(int program) {
         this.enabled = GL20.glGetUniformLocation(program, "taczt_DirectEnabled");
         this.source = GL20.glGetUniformLocation(program, "taczt_Source");
         this.palette = GL20.glGetUniformLocation(program, "taczt_Palette");
         this.base = GL20.glGetUniformLocation(program, "taczt_PaletteBase");
         this.ids = GL20.glGetUniformLocation(program, "taczt_Ids");
      }
   }
}

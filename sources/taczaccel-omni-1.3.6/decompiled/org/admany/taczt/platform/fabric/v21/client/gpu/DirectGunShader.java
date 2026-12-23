package org.admany.taczt.platform.fabric.v21.client.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5944;
import org.joml.Matrix4f;

final class DirectGunShader implements AutoCloseable {
   private final class_5944 shader = new class_5944(
      location -> class_310.method_1551()
         .method_1478()
         .method_14486(
            location.method_12832().startsWith("shaders/core/gun_direct_fabric_v21.")
               ? class_2960.method_60655("taczaccelerated", location.method_12832())
               : location
         ),
      "gun_direct_fabric_v21",
      class_290.field_1580
   );

   DirectGunShader() throws IOException {
   }

   void apply(int offset, Matrix4f view, Matrix4f projection) {
      for (int i = 0; i < 3; i++) {
         this.shader.method_34583("Sampler" + i, RenderSystem.getShaderTexture(i));
      }

      this.shader.field_29470.method_1250(view);
      this.shader.field_29471.method_1250(projection);
      this.shader.field_29474.method_1253(RenderSystem.getShaderColor());
      this.shader.field_29477.method_1251(RenderSystem.getShaderFogStart());
      this.shader.field_29478.method_1251(RenderSystem.getShaderFogEnd());
      this.shader.field_29479.method_1253(RenderSystem.getShaderFogColor());
      this.shader.field_36373.method_35649(RenderSystem.getShaderFogShape().method_40036());
      this.shader.method_35785("PaletteBase").method_35649(offset / 16);
      RenderSystem.setupShaderLights(this.shader);
      this.shader.method_34586();
   }

   void clear() {
      this.shader.method_34585();
   }

   @Override
   public void close() {
      this.shader.close();
   }
}

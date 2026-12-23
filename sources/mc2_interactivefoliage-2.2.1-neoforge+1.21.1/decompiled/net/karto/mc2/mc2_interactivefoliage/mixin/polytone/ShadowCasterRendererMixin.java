package net.karto.mc2.mc2_interactivefoliage.mixin.polytone;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.mehvahdjukaar.polytone.content.shaders.shadow.ShadowCasterRenderer", remap = false)
public abstract class ShadowCasterRendererMixin {
   private static MethodHandle mc2$shadowMatrix;
   private static boolean mc2$failed;

   @Inject(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/polytone/content/shaders/shadow/ShadowMapSettings;renderEntities()Z", ordinal = 0)
   )
   private static void mc2$drawFoliageShadow(
      Minecraft minecraft,
      ClientLevel level,
      Camera camera,
      float partialTick,
      @Coerce Object map,
      @Coerce Object settings,
      Matrix4f cameraViewProjection,
      CallbackInfo ci
   ) {
      if (!mc2$failed) {
         try {
            if (mc2$shadowMatrix == null) {
               Lookup lookup = MethodHandles.publicLookup();
               Class<?> type = map.getClass();
               mc2$shadowMatrix = lookup.findVirtual(type, "shadowMatrix", MethodType.methodType(Matrix4f.class));
            }

            Matrix4f shadowMatrix = (Matrix4f)mc2$shadowMatrix.invoke((Object)map);
            GpuFoliageRenderer.drawPolytoneShadow(shadowMatrix);
         } catch (Throwable e) {
            mc2$failed = true;
            ModTemplate.LOGGER.warn("Polytone's shadow map could not be read; the GPU foliage casts no shadow into it", e);
         }
      }
   }
}

package org.admany.taczt.platform.v21.client.gpu;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class IrisDepthSync {
   private static final IrisDepthSync.Access ACCESS = new IrisDepthSync.Access();
   public static long synchronizations;

   private IrisDepthSync() {
   }

   public static void beforeCopy(Object targets, RenderTarget main) {
      try {
         int version = (Integer)ACCESS.version.invoke(main);
         if (version != ACCESS.cachedVersion.getInt(targets) || main.getDepthTextureId() != ACCESS.depthTexture.getInt(targets)) {
            int texture = GL11.glGetInteger(32873);
            int read = GL11.glGetInteger(36010);
            int draw = GL11.glGetInteger(36006);

            try {
               RenderSystem.bindTexture(main.getDepthTextureId());
               int internalFormat = GL11.glGetTexLevelParameteri(3553, 0, 4099);
               Object format = ACCESS.format.invoke(null, internalFormat);
               ACCESS.resize.invoke(targets, version, main.getDepthTextureId(), main.width, main.height, format, ACCESS.directives.get(targets));
               synchronizations++;
            } finally {
               RenderSystem.bindTexture(texture);
               GL30.glBindFramebuffer(36008, read);
               GL30.glBindFramebuffer(36009, draw);
            }
         }
      } catch (ReflectiveOperationException failure) {
         throw new IllegalStateException("Could not synchronize Iris scope depth targets", failure);
      }
   }

   private static final class Access {
      final Method version;
      final Method format;
      final Method resize;
      final Field cachedVersion;
      final Field depthTexture;
      final Field directives;

      Access() {
         try {
            ClassLoader loader = IrisDepthSync.class.getClassLoader();
            Class<?> targets = Class.forName("net.irisshaders.iris.targets.RenderTargets", false, loader);
            Class<?> depthFormat = Class.forName("net.irisshaders.iris.gl.texture.DepthBufferFormat", false, loader);
            Class<?> pack = Class.forName("net.irisshaders.iris.shaderpack.properties.PackDirectives", false, loader);
            this.version = Class.forName("net.irisshaders.iris.targets.Blaze3dRenderTargetExt", false, loader).getMethod("iris$getDepthBufferVersion");
            this.format = depthFormat.getMethod("fromGlEnumOrDefault", int.class);
            this.resize = targets.getMethod("resizeIfNeeded", int.class, int.class, int.class, int.class, depthFormat, pack);
            this.cachedVersion = field(targets, "cachedDepthBufferVersion");
            this.depthTexture = field(targets, "currentDepthTexture");
            this.directives = field(targets, "packDirectives");
         } catch (ReflectiveOperationException failure) {
            throw new ExceptionInInitializerError(failure);
         }
      }

      private static Field field(Class<?> type, String name) throws ReflectiveOperationException {
         Field field = type.getDeclaredField(name);
         field.setAccessible(true);
         return field;
      }
   }
}

package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.lang.reflect.Field;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;

final class IrisVertexExtension {
   private static final String IMMEDIATE_STATE = "net.irisshaders.iris.vertices.ImmediateState";
   private static final ThreadLocal<Boolean> SKIP_EXTENSION;
   private static final Field RENDERING_LEVEL;
   private static Boolean renderingLevelBefore;

   private IrisVertexExtension() {
   }

   static boolean begin() {
      if (SKIP_EXTENSION == null) {
         return false;
      }

      boolean previous = Boolean.TRUE.equals(SKIP_EXTENSION.get());
      SKIP_EXTENSION.set(Boolean.TRUE);
      return previous;
   }

   static boolean allow() {
      if (SKIP_EXTENSION == null) {
         return false;
      }

      boolean previous = Boolean.TRUE.equals(SKIP_EXTENSION.get());
      SKIP_EXTENSION.set(Boolean.FALSE);
      if (RENDERING_LEVEL != null && renderingLevelBefore == null) {
         try {
            renderingLevelBefore = RENDERING_LEVEL.getBoolean(null);
            RENDERING_LEVEL.setBoolean(null, true);
         } catch (IllegalAccessException e) {
            renderingLevelBefore = null;
         }
      }

      return previous;
   }

   static void end(boolean previous) {
      if (SKIP_EXTENSION != null) {
         SKIP_EXTENSION.set(previous);
      }

      if (renderingLevelBefore != null) {
         try {
            RENDERING_LEVEL.setBoolean(null, renderingLevelBefore);
         } catch (IllegalAccessException var2) {
         }

         renderingLevelBefore = null;
      }
   }

   static {
      ThreadLocal<Boolean> skipExtension = null;
      Field renderingLevel = null;
      boolean hasWayOut = true;
      if (hasWayOut && ModTemplate.xplat().isModLoaded("iris")) {
         try {
            Field field = Class.forName("net.irisshaders.iris.vertices.ImmediateState").getField("skipExtension");
            ThreadLocal<Boolean> found = (ThreadLocal<Boolean>)field.get(null);
            skipExtension = found;
         } catch (ReflectiveOperationException | ClassCastException e) {
            ModTemplate.LOGGER
               .warn(
                  "Iris is installed but its vertex format extension could not be turned off for the foliage renderer; drawing foliage on the GPU may fail while a shader pack is loaded",
                  e
               );
            skipExtension = null;
         }

         try {
            Field field = Class.forName("net.irisshaders.iris.vertices.ImmediateState").getField("isRenderingLevel");
            if (field.getType() == boolean.class) {
               renderingLevel = field;
            }
         } catch (ReflectiveOperationException var5) {
         }
      }

      SKIP_EXTENSION = skipExtension;
      RENDERING_LEVEL = renderingLevel;
   }
}

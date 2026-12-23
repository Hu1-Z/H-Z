package org.admany.taczt.platform.fabric.v21.mixin.client;

import net.minecraft.class_1041;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_1041.class)
public abstract class GpuWindowContextMixin {
   @Redirect(
      method = "<init>",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J", remap = false),
      require = 0
   )
   private long taczt$gpuContext(int width, int height, CharSequence title, long monitor, long shared) {
      if (!"OFF".equalsIgnoreCase(System.getProperty("taczt.render.gpu", "AUTO"))
         && Boolean.parseBoolean(System.getProperty("taczt.optimizations.enabled", "true"))
         && Boolean.parseBoolean(System.getProperty("taczt.render.upgradeContext", "true"))) {
         GLFWErrorCallback previous = GLFW.glfwSetErrorCallback(null);

         try {
            for (int minor : new int[]{6, 3, 1, 0}) {
               GLFW.glfwWindowHint(139266, 4);
               GLFW.glfwWindowHint(139267, minor);
               long window = GLFW.glfwCreateWindow(width, height, title, monitor, shared);
               if (window != 0L) {
                  return window;
               }

               GLFW.glfwGetError((PointerBuffer)null);
            }
         } finally {
            GLFW.glfwSetErrorCallback(previous);
         }

         GLFW.glfwWindowHint(139266, 3);
         GLFW.glfwWindowHint(139267, 2);
         return GLFW.glfwCreateWindow(width, height, title, monitor, shared);
      } else {
         return GLFW.glfwCreateWindow(width, height, title, monitor, shared);
      }
   }
}

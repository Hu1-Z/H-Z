package com.moulberry.axiom.utils;

import net.minecraft.class_1041;
import org.lwjgl.glfw.GLFW;

public class WindowSizeTracker {
   private static int lastFramebufferWidth;
   private static int lastFramebufferHeight;
   private static int realFramebufferWidth;
   private static int realFramebufferHeight;

   public static int getWidth(class_1041 window) {
      if (lastFramebufferWidth != window.field_5181) {
         recalculate(window);
      }

      return realFramebufferWidth;
   }

   public static int getHeight(class_1041 window) {
      if (lastFramebufferHeight != window.field_5196) {
         recalculate(window);
      }

      return realFramebufferHeight;
   }

   public static void dirty() {
      lastFramebufferWidth = 0;
      lastFramebufferHeight = 0;
   }

   private static void recalculate(class_1041 window) {
      int[] width = new int[1];
      int[] height = new int[1];
      GLFW.glfwGetFramebufferSize(window.method_4490(), width, height);
      realFramebufferWidth = Math.max(1, width[0]);
      realFramebufferHeight = Math.max(1, height[0]);
      lastFramebufferWidth = window.field_5181;
      lastFramebufferHeight = window.field_5196;
   }

   public static void getFramebufferSizeRaw(long handle, int[] width, int[] height) {
      GLFW.glfwGetFramebufferSize(handle, width, height);
   }

   public static void getWindowSizeRaw(long handle, int[] width, int[] height) {
      GLFW.glfwGetWindowSize(handle, width, height);
   }
}

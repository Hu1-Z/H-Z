package org.admany.quantified.core.common.opencl.core;

import java.util.Locale;

public final class OpenCLLinuxLoaderCompatibility {
   private static final String LWJGL_OPENCL_LIBRARY_NAME = "org.lwjgl.opencl.libname";
   private static final String LINUX_ICD_LOADER_SONAME = "libOpenCL.so.1";

   private OpenCLLinuxLoaderCompatibility() {
   }

   public static void configureBeforeLwjglOpenCl() {
      if (isLinux() && !hasExplicitLwjglOpenClLibrary()) {
         System.setProperty("org.lwjgl.opencl.libname", "libOpenCL.so.1");
      }
   }

   private static boolean isLinux() {
      return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("linux");
   }

   private static boolean hasExplicitLwjglOpenClLibrary() {
      String configured = System.getProperty("org.lwjgl.opencl.libname");
      return configured != null && !configured.isBlank();
   }
}

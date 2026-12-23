package org.lwjgl.util.nfd;

import org.lwjgl.system.Configuration;
import org.lwjgl.system.Library;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Platform;
import org.lwjgl.system.MemoryUtil.MemoryAllocator;

final class LibNFD {
   private LibNFD() {
   }

   static void initialize() {
   }

   private static native void setupMalloc(long var0, long var2, long var4, long var6, long var8, long var10);

   static {
      String libName = Platform.mapLibraryNameBundled(
         Platform.get() == Platform.LINUX && Configuration.NFD_LINUX_PORTAL.get(false) ? "lwjgl_nfd_portal" : "lwjgl_nfd"
      );
      Library.loadSystem(System::load, System::loadLibrary, LibNFD.class, "org.lwjgl.nfd", libName);
      MemoryAllocator allocator = MemoryUtil.getAllocator((Boolean)Configuration.DEBUG_MEMORY_ALLOCATOR_INTERNAL.get(true));
      setupMalloc(
         allocator.getMalloc(), allocator.getCalloc(), allocator.getRealloc(), allocator.getFree(), allocator.getAlignedAlloc(), allocator.getAlignedFree()
      );
   }
}

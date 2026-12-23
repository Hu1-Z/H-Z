package com.moulberry.axiom.core_rendering;

import net.minecraft.class_291.class_8555;

public record AxiomBufferUsage(int usageFlags) {
   private static final int USAGE_MAP_READ = 1;
   private static final int USAGE_MAP_WRITE = 2;
   private static final int USAGE_HINT_CLIENT_STORAGE = 4;
   public static AxiomBufferUsage STREAM_READ = new AxiomBufferUsage(5);
   public static AxiomBufferUsage STATIC_READ = new AxiomBufferUsage(1);
   public static AxiomBufferUsage STREAM_WRITE = new AxiomBufferUsage(6);
   public static AxiomBufferUsage STATIC_WRITE = new AxiomBufferUsage(2);

   public class_8555 bufferUsage() {
      boolean dynamic = (this.usageFlags & 4) != 0;
      return dynamic ? class_8555.field_44794 : class_8555.field_44793;
   }
}

package org.admany.taczt.platform.forge.client.gpu;

import com.mojang.blaze3d.vertex.VertexFormat;

final class IrisVertexFormats {
   private IrisVertexFormats() {
   }

   static int elementOffset(VertexFormat format, int index) {
      return format.getOffset(index);
   }

   static VertexFormat feedbackFormat(VertexFormat format) {
      if (format.m_86020_() != 56) {
         throw new IllegalArgumentException("Unsupported Oculus stride");
      } else {
         return format;
      }
   }
}

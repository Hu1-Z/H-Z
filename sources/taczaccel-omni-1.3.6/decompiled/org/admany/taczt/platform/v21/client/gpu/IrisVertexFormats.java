package org.admany.taczt.platform.v21.client.gpu;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.Builder;

final class IrisVertexFormats {
   private IrisVertexFormats() {
   }

   static int elementOffset(VertexFormat format, int index) {
      return format.getOffset((VertexFormatElement)format.getElements().get(index));
   }

   static VertexFormat feedbackFormat(VertexFormat format) {
      if (format.getVertexSize() == 56) {
         return format;
      }

      Builder builder = VertexFormat.builder();
      int cursor = 0;

      for (int i = 0; i < format.getElements().size(); i++) {
         VertexFormatElement element = (VertexFormatElement)format.getElements().get(i);
         int offset = format.getOffset(element);
         builder.padding(offset - cursor);
         builder.add((String)format.getElementAttributeNames().get(i), element);
         cursor = offset + element.byteSize();
      }

      builder.padding(56 - cursor);
      return builder.build();
   }
}

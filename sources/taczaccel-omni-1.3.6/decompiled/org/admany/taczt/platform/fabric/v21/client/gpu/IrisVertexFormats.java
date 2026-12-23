package org.admany.taczt.platform.fabric.v21.client.gpu;

import net.minecraft.class_293;
import net.minecraft.class_296;
import net.minecraft.class_293.class_9803;

final class IrisVertexFormats {
   private IrisVertexFormats() {
   }

   static int elementOffset(class_293 format, int index) {
      return format.method_60835((class_296)format.method_1357().get(index));
   }

   static class_293 feedbackFormat(class_293 format) {
      if (format.method_1362() == 56) {
         return format;
      }

      class_9803 builder = class_293.method_60833();
      int cursor = 0;

      for (int i = 0; i < format.method_1357().size(); i++) {
         class_296 element = (class_296)format.method_1357().get(i);
         int offset = format.method_60835(element);
         builder.method_60841(offset - cursor);
         builder.method_60842((String)format.method_34445().get(i), element);
         cursor = offset + element.method_60847();
      }

      builder.method_60841(56 - cursor);
      return builder.method_60840();
   }
}

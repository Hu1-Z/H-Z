package com.moulberry.axiom.utils;

import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_338;

public class Utf8ChatOutputStream extends OutputStream {
   private final ByteArrayList byteList = new ByteArrayList();
   private final class_338 chat;
   private final class_124 formatting;

   public Utf8ChatOutputStream(class_124 formatting) {
      this.formatting = formatting;
      this.chat = class_310.method_1551().field_1705.method_1743();
   }

   @Override
   public void write(int i) throws IOException {
      if (i == 10) {
         int size = this.byteList.size();
         byte[] bytes = new byte[size];
         this.byteList.getElements(0, bytes, 0, size);
         String content = new String(bytes, StandardCharsets.UTF_8);
         this.chat.method_1812(class_2561.method_43470(content).method_27692(this.formatting));
         this.byteList.clear();
      } else {
         byte value = (byte)i;
         if (value < 0 || value >= 32) {
            this.byteList.add((byte)i);
         }
      }
   }
}

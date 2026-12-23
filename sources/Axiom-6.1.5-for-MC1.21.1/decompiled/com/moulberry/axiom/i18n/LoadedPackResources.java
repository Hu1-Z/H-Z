package com.moulberry.axiom.i18n;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3262;
import net.minecraft.class_3264;
import net.minecraft.class_3270;
import net.minecraft.class_5352;
import net.minecraft.class_7367;
import net.minecraft.class_9224;
import net.minecraft.class_3262.class_7664;
import org.jetbrains.annotations.Nullable;

public class LoadedPackResources implements class_3262 {
   private final String id;
   private final class_2561 title;
   private final Map<String, byte[]> data;

   public LoadedPackResources(String id, class_2561 title, Map<String, byte[]> data) {
      this.id = id;
      this.title = title;
      this.data = data;
   }

   public class_9224 method_56926() {
      return new class_9224(this.id, this.title, class_5352.field_25348, Optional.empty());
   }

   @Nullable
   public class_7367<InputStream> method_14410(String... strings) {
      return null;
   }

   @Nullable
   public class_7367<InputStream> method_14405(class_3264 packType, class_2960 resourceLocation) {
      if (!resourceLocation.method_12836().equals("axiom")) {
         return null;
      }

      byte[] bytes = this.data.get(resourceLocation.method_12832());
      return bytes != null ? () -> new ByteArrayInputStream(bytes) : null;
   }

   public void method_14408(class_3264 packType, String namespace, String path, class_7664 resourceOutput) {
      if (namespace.equals("axiom")) {
         for (Entry<String, byte[]> entry : this.data.entrySet()) {
            if (entry.getKey().startsWith(path)) {
               resourceOutput.accept(class_2960.method_60655("axiom", entry.getKey()), (class_7367)() -> new ByteArrayInputStream(entry.getValue()));
            }
         }
      }
   }

   public Set<String> method_14406(class_3264 packType) {
      return Set.of("axiom");
   }

   @Nullable
   public <T> T method_14407(class_3270<T> metadataSectionSerializer) throws IOException {
      return null;
   }

   public String method_14409() {
      return this.id;
   }

   public void close() {
   }
}

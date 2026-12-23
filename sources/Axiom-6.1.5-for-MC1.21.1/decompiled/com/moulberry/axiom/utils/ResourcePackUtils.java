package com.moulberry.axiom.utils;

import java.util.List;
import java.util.Optional;
import net.minecraft.class_2561;
import net.minecraft.class_3262;
import net.minecraft.class_3281;
import net.minecraft.class_3288;
import net.minecraft.class_5352;
import net.minecraft.class_7699;
import net.minecraft.class_9224;
import net.minecraft.class_9225;
import net.minecraft.class_3288.class_3289;
import net.minecraft.class_3288.class_7679;
import net.minecraft.class_3288.class_7680;

public class ResourcePackUtils {
   public static class_3288 createBuiltIn(String id, class_2561 title, class_3262 resources) {
      class_9224 packLocationInfo = new class_9224(id, title, class_5352.field_25348, Optional.empty());
      class_7679 metadata = new class_7679(title, class_3281.field_14224, class_7699.method_45397(), List.of());
      class_9225 packSelectionConfig = new class_9225(true, class_3289.field_14281, true);
      return new class_3288(packLocationInfo, new class_7680() {
         public class_3262 method_52424(class_9224 packLocationInfo) {
            return resources;
         }

         public class_3262 method_52425(class_9224 packLocationInfo, class_7679 metadatax) {
            return resources;
         }
      }, metadata, packSelectionConfig);
   }
}

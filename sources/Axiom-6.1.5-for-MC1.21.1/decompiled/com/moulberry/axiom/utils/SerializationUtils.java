package com.moulberry.axiom.utils;

import com.google.gson.Gson;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_5455;
import net.minecraft.class_2561.class_2562;

public class SerializationUtils {
   private static final Gson GSON = new Gson();

   public static String componentToJson(class_2561 component, class_5455 registryAccess) {
      return class_2562.method_10867(component, registryAccess);
   }

   public static class_2561 jsonToComponent(String json, class_5455 registryAccess) {
      return class_2562.method_10877(json, registryAccess);
   }

   public static void loadBlockEntity(class_2586 blockEntity, class_2487 compoundTag, class_5455 registryAccess) {
      blockEntity.method_58690(compoundTag, registryAccess);
   }
}

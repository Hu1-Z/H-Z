package com.moulberry.axiom.utils;

import com.moulberry.axiom.VersionUtilsNbt;
import java.util.UUID;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_4844;

public class NbtHelper {
   public static class_2499 getList(class_2487 tag, String key, int type) {
      return tag.method_10554(key, type);
   }

   public static void putUUID(class_2487 tag, String key, UUID uuid) {
      tag.method_10539(key, class_4844.method_26275(uuid));
   }

   public static UUID getUUID(class_2487 tag, String key) {
      return class_4844.method_26276(VersionUtilsNbt.helperCompoundTagGetIntArray(tag, key).orElse(new int[]{0, 0, 0, 0}));
   }
}

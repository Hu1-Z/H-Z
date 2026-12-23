package com.raiiiden.packengine.client.anim;

public final class RenderHolder {
   public static final int NONE = Integer.MIN_VALUE;
   private static int current = Integer.MIN_VALUE;

   private RenderHolder() {
   }

   public static int current() {
      return current;
   }

   public static void set(int entityId) {
      current = entityId;
   }

   public static void clear() {
      current = Integer.MIN_VALUE;
   }
}

package dev.rilith.swinginglanterns.client.ui.core;

import java.util.List;

public final class UiItem {
   public static final UiItem LANTERN = of("minecraft:lantern");
   public static final UiItem FEATHER = of("minecraft:feather");
   public static final UiItem WATER_BUCKET = of("minecraft:water_bucket");
   public static final UiItem SLIME_BALL = of("minecraft:slime_ball");
   public static final UiItem REDSTONE = of("minecraft:redstone");
   public static final UiItem BELL = of("minecraft:bell");
   public static final UiItem CHAIN = of("minecraft:chain", "minecraft:iron_chain");
   public static final UiItem OAK_HANGING_SIGN = of("minecraft:oak_hanging_sign");
   private final List<String> ids;
   private Object adapterHandle;

   private UiItem(List<String> ids) {
      if (ids.isEmpty()) {
         throw new IllegalArgumentException("an item needs at least one id");
      }

      this.ids = ids;
   }

   public static UiItem of(String... ids) {
      return new UiItem(List.of(ids));
   }

   public static UiItem of(List<String> ids) {
      return new UiItem(List.copyOf(ids));
   }

   public List<String> ids() {
      return this.ids;
   }

   public String primaryId() {
      return this.ids.get(0);
   }

   public Object adapterHandle() {
      return this.adapterHandle;
   }

   public void setAdapterHandle(Object handle) {
      this.adapterHandle = handle;
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof UiItem item && item.ids.equals(this.ids);
   }

   @Override
   public int hashCode() {
      return this.ids.hashCode();
   }

   @Override
   public String toString() {
      return this.ids.size() == 1 ? this.ids.get(0) : this.ids.toString();
   }
}

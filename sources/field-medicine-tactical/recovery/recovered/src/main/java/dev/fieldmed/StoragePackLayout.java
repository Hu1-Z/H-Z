package dev.fieldmed;

public final class StoragePackLayout {
   public static final int COUNT = 9;
   public static final int CELL_Y = 141;
   public static final int BUTTON_Y = 127;
   public static final int BUTTON_H = 13;
   public static final int TOGGLE = 200;
   public static final int PREVIOUS = 201;
   public static final int NEXT = 202;

   private StoragePackLayout() {
   }

   public static int pages(int capacity) {
      return Math.max(1, (Math.max(0, capacity) + 9 - 1) / 9);
   }

   public static int index(int page, int cell) {
      return page * 9 + cell;
   }

   public static int x(int cell) {
      return 8 + 18 * cell;
   }

   public static boolean button(int id) {
      return id == 200 || id == 201 || id == 202;
   }
}

package tailorworks.betterbloodoverlay_1_20_1;

public enum Limb {
   HEAD(0),
   TORSO(1),
   RIGHT_ARM(2),
   LEFT_ARM(3),
   RIGHT_LEG(4),
   LEFT_LEG(5);

   public final int index;
   public static final int COUNT = 6;
   public static final int[][][] FACE_UVS = new int[][][]{
      {{8, 8, 8, 8}, {24, 8, 8, 8}, {0, 8, 8, 8}, {16, 8, 8, 8}},
      {{20, 20, 8, 12}, {32, 20, 8, 12}, {16, 20, 4, 12}, {28, 20, 4, 12}},
      {{44, 20, 4, 12}, {52, 20, 4, 12}, {40, 20, 4, 12}, {48, 20, 4, 12}},
      {{36, 52, 4, 12}, {44, 52, 4, 12}, {32, 52, 4, 12}, {40, 52, 4, 12}},
      {{4, 20, 4, 12}, {12, 20, 4, 12}, {0, 20, 4, 12}, {8, 20, 4, 12}},
      {{20, 52, 4, 12}, {28, 52, 4, 12}, {16, 52, 4, 12}, {24, 52, 4, 12}}
   };

   Limb(int index) {
      this.index = index;
   }

   public static Limb fromIndex(int index) {
      for (Limb l : values()) {
         if (l.index == index) {
            return l;
         }
      }

      return TORSO;
   }
}

package com.raiiiden.packengine.runtime;

public enum SoundGroup {
   USE,
   EQUIP,
   UNEQUIP,
   ACTION;

   private static final SoundGroup[] VALUES = values();
   public static final int HELD_MASK = mask(USE, EQUIP, ACTION);
   public static final int ALL_MASK = mask(VALUES);

   public static SoundGroup byId(int id) {
      return id >= 0 && id < VALUES.length ? VALUES[id] : USE;
   }

   public static int mask(SoundGroup... groups) {
      int mask = 0;

      for (SoundGroup group : groups) {
         mask |= 1 << group.ordinal();
      }

      return mask;
   }

   public boolean inMask(int mask) {
      return (mask & 1 << this.ordinal()) != 0;
   }
}

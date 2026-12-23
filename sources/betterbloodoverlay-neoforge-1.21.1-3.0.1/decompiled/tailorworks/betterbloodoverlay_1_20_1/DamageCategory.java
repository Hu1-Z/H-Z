package tailorworks.betterbloodoverlay_1_20_1;

public enum DamageCategory {
   BLOOD,
   BURN,
   BRUISE,
   BULLET;

   public byte toByte() {
      return (byte)this.ordinal();
   }

   public static DamageCategory fromByte(byte b) {
      int i = b & 255;
      return i < values().length ? values()[i] : BLOOD;
   }
}

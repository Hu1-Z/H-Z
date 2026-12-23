package tailorworks.betterbloodoverlay_1_20_1;

public enum WoundShape {
   SLASH,
   CHOP,
   PUNCTURE;

   public byte toByte() {
      return (byte)this.ordinal();
   }

   public static WoundShape fromByte(byte b) {
      int i = b & 255;
      return i < values().length ? values()[i] : SLASH;
   }
}

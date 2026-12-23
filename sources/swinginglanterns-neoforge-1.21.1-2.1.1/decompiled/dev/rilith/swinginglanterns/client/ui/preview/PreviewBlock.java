package dev.rilith.swinginglanterns.client.ui.preview;

public enum PreviewBlock {
   BEAM((byte)0),
   CHAIN_LINK((byte)0),
   LANTERN((byte)0),
   BELL_FRAME((byte)0),
   BELL_BODY((byte)1),
   SIGN_BOARD((byte)0),
   SIGN_BER((byte)1),
   SIGN_TEXT((byte)1),
   CUSTOM((byte)0);

   private static final PreviewBlock[] VALUES = values();
   private final byte kind;

   PreviewBlock(byte kind) {
      this.kind = kind;
   }

   public byte kind() {
      return this.kind;
   }

   public boolean blockEntity() {
      return this.kind == 1;
   }

   public static PreviewBlock byOrdinal(int ordinal) {
      return VALUES[ordinal];
   }
}

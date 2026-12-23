package dev.rilith.swinginglanterns.client.ui.preview;

public final class PreviewFrame {
   public static final int MAX_PARTS = 20;
   public static final byte KIND_BLOCK_MODEL = 0;
   public static final byte KIND_BLOCK_ENTITY = 1;
   public static final int FULL_BRIGHT = 15728880;
   public static final int NIGHT_LIGHT = 112;
   public static final int NO_TINT = -1;
   private final PreviewFrame.Health health;
   private int count;
   private final byte[] kind = new byte[20];
   private final byte[] block = new byte[20];
   private final float[] poses = new float[320];
   private final int[] light = new int[20];
   private final int[] tint = new int[20];
   private final Object[] customState = new Object[20];
   private final float[] camera = new float[16];
   private int viewportX0;
   private int viewportY0;
   private int viewportX1;
   private int viewportY1;
   private float scale;
   private float originX;
   private float originY;
   private String signText = "";
   private boolean signTextApart;
   private int serial;

   public PreviewFrame(PreviewFrame.Health health) {
      this.health = health != null ? health : new PreviewFrame.Health();
      PreviewMath.identity(this.camera, 0);
   }

   public int count() {
      return this.count;
   }

   public byte kind(int part) {
      return this.kind[part];
   }

   public PreviewBlock block(int part) {
      return PreviewBlock.byOrdinal(this.block[part]);
   }

   public float[] poses() {
      return this.poses;
   }

   public float pose(int part, int element) {
      return this.poses[part * 16 + element];
   }

   public void pose(int part, float[] out) {
      System.arraycopy(this.poses, part * 16, out, 0, 16);
   }

   public int light(int part) {
      return this.light[part];
   }

   public int tint(int part) {
      return this.tint[part];
   }

   public float tintRed(int part) {
      return (this.tint[part] >>> 16 & 0xFF) / 255.0F;
   }

   public float tintGreen(int part) {
      return (this.tint[part] >>> 8 & 0xFF) / 255.0F;
   }

   public float tintBlue(int part) {
      return (this.tint[part] & 0xFF) / 255.0F;
   }

   public Object customState(int part) {
      return this.customState[part];
   }

   public float[] camera() {
      return this.camera;
   }

   public int viewportX0() {
      return this.viewportX0;
   }

   public int viewportY0() {
      return this.viewportY0;
   }

   public int viewportX1() {
      return this.viewportX1;
   }

   public int viewportY1() {
      return this.viewportY1;
   }

   public float scale() {
      return this.scale;
   }

   public float originX() {
      return this.originX;
   }

   public float originY() {
      return this.originY;
   }

   public String signText() {
      return this.signText;
   }

   public boolean signTextApart() {
      return this.signTextApart;
   }

   public int serial() {
      return this.serial;
   }

   public PreviewFrame.Health health() {
      return this.health;
   }

   void begin(int x0, int y0, int x1, int y1, float scale, float originX, float originY, float[] view, String signText) {
      this.count = 0;
      this.viewportX0 = x0;
      this.viewportY0 = y0;
      this.viewportX1 = x1;
      this.viewportY1 = y1;
      this.scale = scale;
      this.originX = originX;
      this.originY = originY;
      System.arraycopy(view, 0, this.camera, 0, 16);
      this.signText = signText != null ? signText : "";
      this.signTextApart = false;
      this.serial++;
   }

   void setSignTextApart(boolean apart) {
      this.signTextApart = apart;
   }

   int add(PreviewBlock part, int light, int tint, Object customState) {
      if (this.count >= 20) {
         return -1;
      }

      int i = this.count++;
      this.kind[i] = part.kind();
      this.block[i] = (byte)part.ordinal();
      this.light[i] = light;
      this.tint[i] = tint;
      this.customState[i] = customState;
      return i * 16;
   }

   void releaseStates() {
      for (int i = 0; i < 20; i++) {
         this.customState[i] = null;
      }

      this.count = 0;
   }

   public static final class Health {
      private int failedBlocks;
      private boolean backendFailed;

      public boolean failed(PreviewBlock part) {
         return (this.failedBlocks & 1 << part.ordinal()) != 0;
      }

      public boolean leftOut(PreviewBlock part) {
         return this.failed(part) || part == PreviewBlock.SIGN_TEXT && this.failed(PreviewBlock.SIGN_BER);
      }

      public boolean markFailed(PreviewBlock part) {
         int bit = 1 << part.ordinal();
         if ((this.failedBlocks & bit) != 0) {
            return false;
         }

         this.failedBlocks |= bit;
         return true;
      }

      public String markAllFailed(PreviewBlock... parts) {
         StringBuilder newly = null;

         for (PreviewBlock part : parts) {
            if (part != null && this.markFailed(part)) {
               newly = newly == null ? new StringBuilder() : newly.append(", ");
               newly.append(part.name());
            }
         }

         return newly == null ? "" : newly.toString();
      }

      public boolean markBackendFailed() {
         if (this.backendFailed) {
            return false;
         }

         this.backendFailed = true;
         return true;
      }

      public boolean backendFailed() {
         return this.backendFailed;
      }

      public void reset() {
         this.failedBlocks = 0;
         this.backendFailed = false;
      }
   }
}

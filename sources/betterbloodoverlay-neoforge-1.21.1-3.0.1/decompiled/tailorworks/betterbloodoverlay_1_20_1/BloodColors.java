package tailorworks.betterbloodoverlay_1_20_1;

final class BloodColors {
   private BloodColors() {
   }

   static int abgr(int a, int r, int g, int b) {
      return (a & 0xFF) << 24 | (b & 0xFF) << 16 | (g & 0xFF) << 8 | r & 0xFF;
   }
}

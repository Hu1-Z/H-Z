package dev.fieldmed;

import java.util.Locale;
import net.minecraft.network.chat.Component;

public enum BodyPart {
   HEAD(12),
   CHEST(16),
   LEFT_ARM(12),
   RIGHT_ARM(12),
   LEFT_LEG(12),
   RIGHT_LEG(12),
   GROIN(24),
   LEFT_TOE(20),
   RIGHT_TOE(20);

   public static final BodyPart[] ALL = values();
   public static final BodyPart[] LEGS = new BodyPart[]{LEFT_LEG, RIGHT_LEG};
   public static final BodyPart[] ARMS = new BodyPart[]{LEFT_ARM, RIGHT_ARM};
   public final int max;

   private BodyPart(int var3) {
      this.max = var3;
   }

   int mask() {
      return 1 << this.ordinal();
   }

   public boolean extra() {
      return this.ordinal() >= GROIN.ordinal();
   }

   boolean toe() {
      return this == LEFT_TOE || this == RIGHT_TOE;
   }

   boolean core() {
      return this == HEAD || this == CHEST;
   }

   public Component label() {
      return Component.translatable("fieldmed.body." + this.name().toLowerCase(Locale.ROOT));
   }

   public static BodyPart byId(int var0) {
      return var0 >= 0 && var0 < ALL.length ? ALL[var0] : null;
   }

   public static enum Grade {
      GREEN(-9253995),
      YELLOW(-2050219),
      RED(-1873565),
      GREY(-7761249);

      private static final BodyPart.Grade[] ALL = values();
      public final int color;

      private Grade(int var3) {
         this.color = var3;
      }

      public boolean severe() {
         return this == RED || this == GREY;
      }

      public Component label() {
         return Component.translatable("fieldmed.grade." + this.name().toLowerCase(Locale.ROOT));
      }

      public static BodyPart.Grade byId(int var0) {
         return var0 >= 0 && var0 < ALL.length ? ALL[var0] : GREEN;
      }
   }
}

package frontline.combat.fcp;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public class FCPConfig {
   public static final ModConfigSpec SPEC;
   private static final BooleanValue MULTICREW;
   private static final IntValue STUGNA_LINK_RANGE;
   private static final ConfigValue<Object> NOTICE;

   public static int stugnaLinkRange() {
      return SPEC.isLoaded() ? (Integer)STUGNA_LINK_RANGE.get() : 16;
   }

   public static boolean multicrewEnabled() {
      return SPEC.isLoaded() && (Boolean)MULTICREW.get();
   }

   public static boolean noticeEnabled() {
      return !SPEC.isLoaded() || !String.valueOf(NOTICE.get()).trim().equalsIgnoreCase("false");
   }

   public static void setMulticrew(boolean value) {
      if (SPEC.isLoaded()) {
         MULTICREW.set(value);
         SPEC.save();
      }
   }

   static {
      Builder builder = new Builder();
      NOTICE = builder.define("n", "", o -> o instanceof String || o instanceof Boolean);
      builder.push("vehicles");
      MULTICREW = builder.comment(
            new String[]{
               "Use multicrew vehicle configurations (separate driver/gunner seats)",
               "instead of the single-crew defaults where one person runs everything.",
               "Applies on world load or /reload."
            }
         )
         .define("multicrew_vehicles", false);
      builder.pop();
      builder.push("stugna");
      STUGNA_LINK_RANGE = builder.comment(
            new String[]{
               "How far (in blocks) a Stugna-P control panel searches for a launcher to link to.", "The nearest free launcher within this range is used."
            }
         )
         .defineInRange("link_range", 16, 1, 64);
      builder.pop();
      SPEC = builder.build();
   }
}

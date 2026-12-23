package com.concorddeco.client;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;

public final class ClientConfig {
   public static final ModConfigSpec SPEC;
   public static final BooleanValue SHADERS;
   public static final DoubleValue EYEPIECE_SIZE;
   public static final DoubleValue BLUR;
   public static final BooleanValue IMPACT_CRACKS;
   public static final BooleanValue IMPACT_SMOKE;

   private ClientConfig() {
   }

   static {
      Builder builder = new Builder();
      builder.push("graphics");
      SHADERS = builder.comment(
            new String[]{
               "Whether the mod draws with its own shaders: the blurred view through the binoculars and",
               "the bussol. Off, the eyepieces are drawn from a ready made mask at almost no cost, for shader",
               "packs or weak graphics cards."
            }
         )
         .define("shaders", true);
      builder.pop();
      builder.push("binoculars");
      EYEPIECE_SIZE = builder.comment(
            new String[]{
               "Size of the eyepieces on screen. Larger shows more of the world and less of the black;", "from about 1.9 the black leaves the screen entirely."
            }
         )
         .defineInRange("eyepieceSize", 1.25, 0.6, 3.0);
      BLUR = builder.comment("How strongly the view goes out of focus toward the rims of the eyepieces. 0 turns it off.").defineInRange("blur", 1.0, 0.0, 3.0);
      builder.pop();
      builder.push("impacts");
      IMPACT_CRACKS = builder.comment("Whether a bullet of Superb Warfare leaves a crack on reinforced concrete where it hits.").define("cracks", true);
      IMPACT_SMOKE = builder.comment(
            new String[]{"Whether a puff of smoke and dust flies off reinforced concrete where a bullet of Superb", "Warfare hits it."}
         )
         .define("smoke", true);
      builder.pop();
      SPEC = builder.build();
   }
}

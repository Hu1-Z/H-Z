package dev.lopyluna.dndesires.content.configs;

import dev.lopyluna.dndesires.content.configs.server.DKinetics;
import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigGroup;
import net.createmod.catnip.config.ConfigBase.ConfigInt;
import org.jetbrains.annotations.NotNull;

public class DServer extends ConfigBase {
   public final ConfigGroup server = this.group(0, "server", new String[]{"Configs for the World"});
   public final ConfigInt chanceForOreStone = this.i(25, 1, 100, "chanceForOreStone", new String[]{DServer.Comments.chanceForOreStone});
   public final ConfigInt chanceForArtificialOreStone = this.i(
      5, 0, 100, "chanceForArtificialOreStone", new String[]{DServer.Comments.chanceForArtificialOreStone}
   );
   public final DKinetics kinetics = (DKinetics)this.nested(
      0, DKinetics::new, new String[]{"Parameters and abilities of Create: Desires 2 Dream's kinetic mechanisms"}
   );

   @NotNull
   public String getName() {
      return "server";
   }

   private static class Comments {
      static String chanceForOreStone = "Chance for and Ore Stone to spawn when on top of Bedrock while Milkshake Stone Generating";
      static String chanceForArtificialOreStone = "Chance for and Ore Stone to spawn when on top of Artificial Bedrock while Milkshake Stone Generating";
   }
}

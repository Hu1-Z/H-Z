package dev.lopyluna.dndesires.content.configs;

import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigFloat;
import net.createmod.catnip.config.ConfigBase.ConfigGroup;
import org.jetbrains.annotations.NotNull;

public class DClient extends ConfigBase {
   public final ConfigGroup client = this.group(0, "client", new String[]{"Configs for the Client"});
   public final ConfigGroup fluidFogSettings = this.group(1, "fluidFogSettings", new String[]{DClient.Comments.fluidFogSettings});
   public final ConfigFloat sapTransparencyMultiplier = this.f(1.0F, 0.125F, 256.0F, "sap", new String[]{DClient.Comments.sapTransparencyMultiplier});
   public final ConfigFloat chocolateTransparencyMultiplier = this.f(
      1.0F, 0.125F, 256.0F, "chocolateTransparencyMultiplier", new String[]{DClient.Comments.chocolateTransparencyMultiplier}
   );
   public final ConfigFloat vanillaTransparencyMultiplier = this.f(
      1.0F, 0.125F, 256.0F, "vanillaTransparencyMultiplier", new String[]{DClient.Comments.vanillaTransparencyMultiplier}
   );
   public final ConfigFloat glowberryTransparencyMultiplier = this.f(
      1.0F, 0.125F, 256.0F, "glowberryTransparencyMultiplier", new String[]{DClient.Comments.glowberryTransparencyMultiplier}
   );
   public final ConfigFloat strawberryTransparencyMultiplier = this.f(
      1.0F, 0.125F, 256.0F, "strawberryTransparencyMultiplier", new String[]{DClient.Comments.strawberryTransparencyMultiplier}
   );
   public final ConfigFloat pumpkinTransparencyMultiplier = this.f(
      1.0F, 0.125F, 256.0F, "pumpkinTransparencyMultiplier", new String[]{DClient.Comments.pumpkinTransparencyMultiplier}
   );

   @NotNull
   public String getName() {
      return "client";
   }

   private static class Comments {
      static String equipments = "Configure Equipment settings";
      static String invertDeforesterSawFunction = "Invert Deforester Saw activation function";
      static String invertExcavationDrillFunction = "Invert Excavation Drill activation function";
      static String disableBlocksVoidZapperMessage = "Disables the blocks will be voided warning for the Block Zapper";
      static String propagatorDebug = "Debug Rotation Propagator";
      static String fluidFogSettings = "Configure your vision range when submerged in Create Dream n' Desire's custom fluids";
      static String sapTransparencyMultiplier = "The vision range through Sap will be multiplied by this factor";
      static String chocolateTransparencyMultiplier = "The vision range through Chocolate Milkshake will be multiplied by this factor";
      static String vanillaTransparencyMultiplier = "The vision range through Vanilla Milkshake will be multiplied by this factor";
      static String glowberryTransparencyMultiplier = "The vision range through Glowberry Milkshake will be multiplied by this factor";
      static String strawberryTransparencyMultiplier = "The vision range through Strawberry Milkshake will be multiplied by this factor";
      static String pumpkinTransparencyMultiplier = "The vision range through Pumpkin Milkshake will be multiplied by this factor";
      static String ponder = "Ponder settings";
   }
}

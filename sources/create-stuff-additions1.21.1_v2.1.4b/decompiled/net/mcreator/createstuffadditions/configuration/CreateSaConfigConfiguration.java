package net.mcreator.createstuffadditions.configuration;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class CreateSaConfigConfiguration {
   public static final Builder BUILDER = new Builder();
   public static final ModConfigSpec SPEC = BUILDER.build();
   public static final ConfigValue<Double> BRASSJETPACKMAXHEIGHT = BUILDER.define("brassJetpackMaxHeight", 28.0);
   public static final ConfigValue<Double> ANDESITEJETPACKMAXHEIGHT = BUILDER.define("andesiteJetpackMaxHeight", 18.0);
   public static final ConfigValue<Double> COPPERJETPACKMAXHEIGHT = BUILDER.define("copperJetpackMaxHeight", 18.0);
   public static final ConfigValue<Double> NETHERITEJETPACKMAXHEIGHT = BUILDER.define("netheriteJetpackMaxHeight", 28.0);
   public static final ConfigValue<Boolean> ENABLEABOVECLOUDENCHANT = BUILDER.define("enableAboveCloudEnchant", false);
   public static final ConfigValue<Double> BRASSJETPACKSPEED = BUILDER.define("brassJetpackSpeed", 0.06);
   public static final ConfigValue<Double> ANDESITEJETPACKSPEED = BUILDER.define("andesiteJetpackSpeed", 0.08);
   public static final ConfigValue<Double> COPPERJETPACKSPEED = BUILDER.define("copperJetpackSpeed", 0.02);
   public static final ConfigValue<Double> NETHERITEJETPACKSPEED = BUILDER.define("netheriteJetpackSpeed", 0.08);
   public static final ConfigValue<Double> GRAPPLINWHISKSPEED = BUILDER.define("grapplinWhiskSpeed", 0.2);
   public static final ConfigValue<Double> GADGETCAPACITY = BUILDER.define("gadgetCapacity", 1600.0);
   public static final ConfigValue<Double> SMALLTANKCAPACITY = BUILDER.define("smallTankCapacity", 800.0);
   public static final ConfigValue<Double> MEDIUMTANKCAPACITY = BUILDER.define("mediumTankCapacity", 1600.0);
   public static final ConfigValue<Double> LARGETANKCAPACITY = BUILDER.define("largeTankCapacity", 3200.0);
   public static final ConfigValue<Boolean> ENABLEDIGGINGENCHANT = BUILDER.define("enableDiggingEnchant", true);
   public static final ConfigValue<Boolean> ENABLEIMPACTENCHANT = BUILDER.define("enableImpactEnchant", true);
   public static final ConfigValue<Boolean> ENABLEGRAVITYGUNENCHANT = BUILDER.define("enableGravityGunEnchant", true);
   public static final ConfigValue<Boolean> ENABLEHELLFIREENCHANT = BUILDER.define("enableHellfireEnchant", true);
   public static final ConfigValue<Boolean> ENABLECHUNKEATERENCHANT = BUILDER.define("enableChunkEaterEnchant", true);
   public static final ConfigValue<Boolean> ENABLEDRILLDRONEMODULE = BUILDER.define("enableDrillDroneModule", true);
   public static final ConfigValue<Boolean> ENABLEFANDRONEMODULE = BUILDER.define("enableFanDroneModule", true);
   public static final ConfigValue<Boolean> ENABLEMAGNETDRONEMODULE = BUILDER.define("enableMagnetDroneModule", true);
   public static final ConfigValue<Boolean> ENABLEVAULTDRONEMODULE = BUILDER.define("enableVaultDroneModule", true);
   public static final ConfigValue<Boolean> MAGNETMODULEBLOCKLIMITATION = BUILDER.define("MagnetModuleBlockLimitation", false);

   static {
      BUILDER.push("Jetpack Height Restriction");
      BUILDER.pop();
      BUILDER.push("Jetpack/Grapplin Speed");
      BUILDER.pop();
      BUILDER.push("Fuel/Water Capacity");
      BUILDER.pop();
      BUILDER.push("Enchantments");
      BUILDER.pop();
      BUILDER.push("Drone Module");
      BUILDER.pop();
   }
}

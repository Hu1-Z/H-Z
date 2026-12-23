package com.mrh0.createaddition.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import java.nio.file.Path;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

@EventBusSubscriber(modid = "createaddition", bus = Bus.MOD)
public class CommonConfig {
   public static final String CATAGORY_GENERAL = "general";
   public static final String CATAGORY_ELECTRIC_MOTOR = "electric_motor";
   public static final String CATAGORY_ELECTRIC_PUMP = "electric_pump";
   public static final String CATAGORY_ALTERNATOR = "alternator";
   public static final String CATAGORY_ROLLING_MILL = "rolling_mill";
   public static final String CATAGORY_WIRES = "wires";
   public static final String CATAGORY_ACCUMULATOR = "accumulator";
   public static final String CATAGORY_PEI = "portable_energy_interface";
   public static final String CATAGORY_TESLA_COIL = "tesla_coil";
   public static final String CATEGORY_LIQUID_BLAZE_BURNER = "liquid_blaze_burner";
   public static final String CATAGORY_MISC = "misc";
   public static final String CATAGORY_COMPATIBILITY = "compatibility";
   private static final Builder COMMON_BUILDER = new Builder();
   public static ModConfigSpec COMMON_CONFIG = COMMON_BUILDER.build();
   public static IntValue ELECTRIC_MOTOR_RPM_RANGE = COMMON_BUILDER.comment("Electric Motor min/max RPM.")
      .defineInRange("motor_rpm_range", 256, 1, Integer.MAX_VALUE);
   public static IntValue ELECTRIC_MOTOR_MAX_INPUT = COMMON_BUILDER.comment("Electric Motor max input in FE (Energy transfer not consumption).")
      .defineInRange("motor_max_input", 5000, 0, Integer.MAX_VALUE);
   public static IntValue ELECTRIC_MOTOR_MINIMUM_CONSUMPTION = COMMON_BUILDER.comment("Electric Motor minimum required energy consumption in FE/t.")
      .defineInRange("motor_min_consumption", 8, 0, Integer.MAX_VALUE);
   public static IntValue ELECTRIC_MOTOR_CAPACITY = COMMON_BUILDER.comment("Electric Motor internal capacity in FE.")
      .defineInRange("motor_capacity", 5000, 0, Integer.MAX_VALUE);
   public static IntValue ELECTRIC_PUMP_RPM_RANGE = COMMON_BUILDER.comment("Electric Pump min/max pump strength (equivalent to the Mechanical Pumps RPM).")
      .defineInRange("pump_rpm_range", 256, 1, Integer.MAX_VALUE);
   public static IntValue ELECTRIC_PUMP_FE_RPM = COMMON_BUILDER.comment("Electric Pump energy consumption in FE/t at max pump strength (256).")
      .defineInRange("pump_fe_at_max_rpm", 120, 1, Integer.MAX_VALUE);
   public static IntValue ELECTRIC_PUMP_MAX_INPUT = COMMON_BUILDER.comment("Electric Pump max input in FE (Energy transfer not consumption).")
      .defineInRange("pump_max_input", 5000, 0, Integer.MAX_VALUE);
   public static IntValue ELECTRIC_PUMP_CAPACITY = COMMON_BUILDER.comment("Electric Pump internal capacity in FE.")
      .defineInRange("pump_capacity", 5000, 0, Integer.MAX_VALUE);
   public static IntValue FE_RPM = COMMON_BUILDER.comment(
         "Forge Energy conversion rate (in FE/t at 256 RPM, value is the FE/t generated and consumed is at 256rpm)."
      )
      .defineInRange("fe_at_max_rpm", 480, 0, Integer.MAX_VALUE);
   public static IntValue MAX_STRESS = COMMON_BUILDER.comment("Max stress for the Alternator and Electric Motor (in SU at 256 RPM).")
      .defineInRange("max_stress", 16384, 0, Integer.MAX_VALUE);
   public static BooleanValue AUDIO_ENABLED = COMMON_BUILDER.comment("If audio should be enabled or not.").define("audio_enabled", true);
   public static BooleanValue AMULET_EFFECT_ENABLED = COMMON_BUILDER.comment("If the effects of the amulets should be enabled or not.")
      .define("amulet_effect_enabled", true);
   public static IntValue ELECTRUM_AMULET_CHARGE_RATE = COMMON_BUILDER.comment(
         "Passive charge rate of the Electrum Amulet in average FE/t when held in main or offhand."
      )
      .defineInRange("electrum_amulet_charge_rate", 2, 0, Integer.MAX_VALUE);
   public static IntValue CAPACITOR_CAPACITY = COMMON_BUILDER.comment("Maximum energy the Capacitor item can store in FE.")
      .defineInRange("capacitor_capacity", 5000, 1, Integer.MAX_VALUE);
   public static IntValue CAPACITOR_CHARGE_RATE = COMMON_BUILDER.comment("Max FE per transfer operation for the Capacitor item.")
      .defineInRange("capacitor_charge_rate", 500, 1, Integer.MAX_VALUE);
   public static IntValue ALTERNATOR_MAX_OUTPUT = COMMON_BUILDER.comment("Alternator max input in FE (Energy transfer, not generation).")
      .defineInRange("generator_max_output", 5000, 0, Integer.MAX_VALUE);
   public static IntValue ALTERNATOR_CAPACITY = COMMON_BUILDER.comment("Alternator internal capacity in FE.")
      .defineInRange("generator_capacity", 5000, 0, Integer.MAX_VALUE);
   public static DoubleValue ALTERNATOR_EFFICIENCY = COMMON_BUILDER.comment("Alternator efficiency relative to base conversion rate.")
      .defineInRange("generator_efficiency", 0.75, 0.01, 1.0);
   public static IntValue ROLLING_MILL_PROCESSING_DURATION = COMMON_BUILDER.comment("Rolling Mill duration in ticks.")
      .defineInRange("rolling_mill_processing_duration", 120, 0, Integer.MAX_VALUE);
   public static IntValue ROLLING_MILL_STRESS = COMMON_BUILDER.comment("Rolling Mill base stress impact.").defineInRange("rolling_mill_stress", 8, 0, 1024);
   public static IntValue CONNECTOR_NETWORK_INTERNAL_BUFFER = COMMON_BUILDER.comment("The maximum stored amount in the connector network internal buffer.")
      .defineInRange("connector_network_internal_buffer", 80000, 80000, Integer.MAX_VALUE);
   public static IntValue SMALL_CONNECTOR_MAX_INPUT = COMMON_BUILDER.comment("Small Connector max input in FE/t (Energy transfer).")
      .defineInRange("small_connector_max_input", 1000, 0, Integer.MAX_VALUE);
   public static IntValue SMALL_CONNECTOR_MAX_OUTPUT = COMMON_BUILDER.comment("Small Connector max output in FE/t (Energy transfer).")
      .defineInRange("small_connector_max_output", 1000, 0, Integer.MAX_VALUE);
   public static IntValue SMALL_CONNECTOR_MAX_LENGTH = COMMON_BUILDER.comment("Small Connector max wire length in blocks.")
      .defineInRange("small_connector_wire_length", 16, 0, 256);
   public static IntValue SMALL_LIGHT_CONNECTOR_CONSUMPTION = COMMON_BUILDER.comment("Small Connector With Light energy consumption in FE/t.")
      .defineInRange("small_light_connector_consumption", 1, 0, Integer.MAX_VALUE);
   public static IntValue LARGE_CONNECTOR_MAX_INPUT = COMMON_BUILDER.comment("Large Connector max input in FE/t (Energy transfer).")
      .defineInRange("large_connector_max_input", 5000, 0, Integer.MAX_VALUE);
   public static IntValue LARGE_CONNECTOR_MAX_OUTPUT = COMMON_BUILDER.comment("Large Connector max output in FE/t (Energy transfer).")
      .defineInRange("large_connector_max_output", 5000, 0, Integer.MAX_VALUE);
   public static IntValue LARGE_CONNECTOR_MAX_LENGTH = COMMON_BUILDER.comment("Large Connector max wire length in blocks.")
      .defineInRange("large_connector_wire_length", 32, 0, 256);
   public static BooleanValue CONNECTOR_IGNORE_FACE_CHECK = COMMON_BUILDER.comment("Ignore checking if block face can support connector.")
      .define("connector_ignore_face_check", true);
   public static BooleanValue CONNECTOR_ALLOW_PASSIVE_IO = COMMON_BUILDER.comment(
         "Allows blocks attached to a connector to freely pass energy to and from the connector network."
      )
      .define("connector_allow_passive_io", true);
   public static IntValue ACCUMULATOR_MAX_INPUT = COMMON_BUILDER.comment("Accumulator max input in FE/t (Energy transfer).")
      .defineInRange("accumulator_max_input", 5000, 0, Integer.MAX_VALUE);
   public static IntValue ACCUMULATOR_MAX_OUTPUT = COMMON_BUILDER.comment("Accumulator max output in FE/t (Energy transfer).")
      .defineInRange("accumulator_max_output", 5000, 0, Integer.MAX_VALUE);
   public static IntValue ACCUMULATOR_CAPACITY = COMMON_BUILDER.comment("Accumulator internal capacity per block in FE.")
      .defineInRange("accumulator_capacity", 2000000, 0, Integer.MAX_VALUE);
   public static IntValue ACCUMULATOR_MAX_HEIGHT = COMMON_BUILDER.comment("Accumulator max multiblock height.")
      .defineInRange("accumulator_max_height", 5, 1, 8);
   public static IntValue ACCUMULATOR_MAX_WIDTH = COMMON_BUILDER.comment("Accumulator max multiblock width.").defineInRange("accumulator_max_width", 3, 1, 8);
   public static IntValue PEI_MAX_INPUT = COMMON_BUILDER.comment("PEI max input in FE/t (Energy transfer).")
      .defineInRange("pei_max_input", 5000, 0, Integer.MAX_VALUE);
   public static IntValue PEI_MAX_OUTPUT = COMMON_BUILDER.comment("PEI max output in FE/t (Energy transfer).")
      .defineInRange("pei_max_output", 5000, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_MAX_INPUT = COMMON_BUILDER.comment("Tesla Coil max input in FE/t (Energy transfer).")
      .defineInRange("tesla_coil_max_input", 10000, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_CHARGE_RATE = COMMON_BUILDER.comment("Tesla Coil charge rate in FE/t.")
      .defineInRange("tesla_coil_charge_rate", 5000, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_RECIPE_CHARGE_RATE = COMMON_BUILDER.comment("Tesla Coil charge rate in FE/t for recipes.")
      .defineInRange("tesla_coil_recipe_charge_rate", 2000, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_CAPACITY = COMMON_BUILDER.comment("Tesla Coil internal capacity in FE.")
      .defineInRange("tesla_coil_capacity", 40000, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_HURT_ENERGY_REQUIRED = COMMON_BUILDER.comment("Energy consumed when Tesla Coil is fired (in FE).")
      .defineInRange("tesla_coil_hurt_energy_required", 1000, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_HURT_DMG_MOB = COMMON_BUILDER.comment("Damaged dealt to mobs when Tesla Coil is fired (in half hearts).")
      .defineInRange("tesla_coil_hurt_mob", 3, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_HURT_DMG_PLAYER = COMMON_BUILDER.comment("Damaged dealt to players when Tesla Coil is fired (in half hearts).")
      .defineInRange("tesla_coil_hurt_player", 2, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_HURT_RANGE = COMMON_BUILDER.comment("Hurt range (in blocks/meters).")
      .defineInRange("tesla_coil_hurt_range", 3, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_HURT_EFFECT_TIME_MOB = COMMON_BUILDER.comment("The duration of the Shocked effect for mobs (in ticks).")
      .defineInRange("tesla_coil_effect_time_mob", 20, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_HURT_EFFECT_TIME_PLAYER = COMMON_BUILDER.comment("The duration of the Shocked effect for players (in ticks).")
      .defineInRange("tesla_coil_effect_time_player", 20, 0, Integer.MAX_VALUE);
   public static IntValue TESLA_COIL_HURT_FIRE_COOLDOWN = COMMON_BUILDER.comment("Tesla Coil fire interval (in ticks).")
      .defineInRange("tesla_coil_fire_cooldown", 20, 0, Integer.MAX_VALUE);
   public static IntValue LIQUID_BLAZE_BURNER_MAX_LIQUID_CAPACITY = COMMON_BUILDER.comment(
         "Liquid Blaze Burner internal liquid storage capacity (in mB). A value less than 1000 prevents players from refilling with a bucket."
      )
      .defineInRange("liquid_blaze_burner_max_liquid_capacity", 1000, 100, Integer.MAX_VALUE);
   public static IntValue LIQUID_BLAZE_BURNER_MAX_HEAT_CAPACITY = COMMON_BUILDER.comment("Liquid Blaze Burner internal heat capacity (in ticks).")
      .defineInRange("liquid_blaze_burner_max_heat_capacity", 10000, 0, Integer.MAX_VALUE);
   public static IntValue DIAMOND_GRIT_SANDPAPER_USES = COMMON_BUILDER.comment("Diamond Grit Sandpaper durability (number of uses).")
      .defineInRange("diamond_grit_sandpaper_uses", 1024, 3, Integer.MAX_VALUE);
   public static DoubleValue BARBED_WIRE_DAMAGE = COMMON_BUILDER.comment("Barbed Wire Damage.").defineInRange("barbed_wire_damage", 2.0, 0.0, Float.MAX_VALUE);
   public static IntValue DOCKING_CONNECTOR_CAPACITY = COMMON_BUILDER.comment("Energy capacity of the Docking Connector (Aeronautics/Simulated).")
      .defineInRange("docking_connector_capacity", 80000, 1, Integer.MAX_VALUE);

   public static void loadConfig(ModConfigSpec spec, Path path) {
      CommentedFileConfig configData = (CommentedFileConfig)CommentedFileConfig.builder(path).sync().autosave().writingMode(WritingMode.REPLACE).build();
      configData.load();
      spec.correct(configData);
   }

   @SubscribeEvent
   public static void onLoad(Loading event) {
      loadConfig(COMMON_CONFIG, FMLPaths.CONFIGDIR.get().resolve("createaddition-common.toml"));
   }

   static {
      COMMON_BUILDER.comment("Make sure config changes are duplicated on both Clients and the Server when running a dedicated Server,")
         .comment(" as the config isnt synced between Clients and Server.");
      COMMON_BUILDER.comment("General Settings").push("general");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Electric Motor").push("electric_motor");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Electric Pump").push("electric_pump");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Alternator").push("alternator");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Rolling Mill").push("rolling_mill");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Wires").push("wires");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Accumulator").push("accumulator");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Portable Energy Interface").push("portable_energy_interface");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Tesla Coil").push("tesla_coil");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Liquid Blaze Burner").push("liquid_blaze_burner");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Misc").push("misc");
      COMMON_BUILDER.pop();
      COMMON_BUILDER.comment("Compatibility").push("compatibility");
      COMMON_BUILDER.pop();
   }
}

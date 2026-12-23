package frontline.combat.fcp.entity.vehicle.engine;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.EntityType;

public final class EngineControl {
   public static final byte OFF = 0;
   public static final byte STARTING = 1;
   public static final byte RUNNING = 2;
   public static final Map<String, Integer> START_TICKS = startTicks();
   private static final int HOLD_TIMEOUT = 3;
   public static final int HELICOPTER_HOLD_TICKS = 20;
   public static final Set<String> SQUAD_SOUND_VEHICLES = ConcurrentHashMap.newKeySet();
   private static final Map<VehicleEntity, Integer> STARTED_AT = new WeakHashMap<>();
   private static final Map<VehicleEntity, Integer> LAST_HOLD = new WeakHashMap<>();
   public static final float HELICOPTER_IDLE_POWER = 0.05F;
   private static final int HELICOPTER_SPIN_DOWN_TICKS = 430;
   private static final Map<VehicleEntity, Float> SPIN_DOWN = new WeakHashMap<>();

   private static Map<String, Integer> startTicks() {
      Map<String, Integer> m = new HashMap<>();
      put(m, 49, "fcp:btr80", "fcp:btr80_cope", "fcp:btr82", "fcp:btr82_cope", "fcp:btr82at", "fcp:btr3e", "fcp:btr4mv1", "fcp:btr4e1", "fcp:btr4e");
      put(m, 61, "fcp:aavp", "fcp:m109");
      put(m, 51, "fcp:bmp1", "fcp:bmp1u", "fcp:bmp1am", "fcp:bmp1p");
      put(m, 55, "fcp:bmp2", "fcp:bmp2d", "fcp:bmp2m", "fcp:bmp2_noatgm", "fcp:bmp2md");
      put(m, 23, "fcp:puma", "fcp:puma_atgm", "fcp:marder1a3");
      put(m, 43, "fcp:m2a2", "fcp:m2a2_busk", "fcp:m2a3", "fcp:m2a3_busk", "fcp:m6a2");
      put(m, 104, "fcp:khrizantema", "fcp:bmp3", "fcp:bmp3_cage", "fcp:bmp3m", "fcp:brm3k", "fcp:2s31");
      put(m, 72, "fcp:brdm2", "fcp:brdm2_kornet");
      put(m, 42, "fcp:m113", "fcp:m113a2", "fcp:skif");
      put(m, 31, "fcp:lav25", "fcp:lav25_mg");
      put(m, 41, "fcp:stryker_mgs", "fcp:stryker_m2", "fcp:stryker_dragoon", "fcp:stryker_mk19", "fcp:stryker_tow", "fcp:stryker_mortar");
      put(
         m,
         49,
         "fcp:t72a",
         "fcp:t72av",
         "fcp:t72b",
         "fcp:t72b_1985",
         "fcp:t72b_1989",
         "fcp:t72b2",
         "fcp:t72b3",
         "fcp:t72b3_2016",
         "fcp:t72b3m",
         "fcp:t72m2_moderna",
         "fcp:msta"
      );
      put(m, 261, "fcp:m1a1", "fcp:m1a1_aim", "fcp:m1a1_ukr", "fcp:m1a2", "fcp:m1a2_tusk1", "fcp:m1a2_tusk2");
      put(m, 33, "fcp:t14_armata", "fcp:t90a", "fcp:t90m", "fcp:t90m_2022", "fcp:t90m_2024", "fcp:t90ms");
      put(m, 38, "fcp:type10");
      put(m, 80, "fcp:leopard2a4", "fcp:leopard2a4_ukr", "fcp:leopard2a6", "fcp:leopard2a7v");
      put(
         m,
         47,
         "fcp:land_cruiser_80",
         "fcp:type73",
         "fcp:type73_m2",
         "fcp:toyota_hilux",
         "fcp:toyota_hilux_rocket_pod",
         "fcp:toyota_hilux_bmp",
         "fcp:toyota_hilux_spg9",
         "fcp:toyota_hilux_kornet",
         "fcp:toyota_hilux_mortar",
         "fcp:toyota_hilux_zu23"
      );
      put(m, 25, "fcp:dpv_m240", "fcp:dpv_minigun");
      put(m, 29, "fcp:uaz", "fcp:uaz_dshka", "fcp:uaz_spg9", "fcp:uaz_452", "fcp:uaz_3303");
      put(m, 47, "fcp:ural", "fcp:ural_fuel", "fcp:ural_kung", "fcp:ural_grad", "fcp:john_deere", "fcp:combine");
      put(m, 48, "fcp:gaz66", "fcp:zis5");
      put(m, 80, "fcp:kamaz", "fcp:kamaz_kung", "fcp:kamaz_long", "fcp:typhoon_vdv", "fcp:typhoon_vdv_unarmed", "fcp:pantsir");
      put(m, 28, "fcp:gaz_tigr", "fcp:gaz_tigr_rws", "fcp:gaz_tigr_mg", "fcp:gaz_tigr_gl", "fcp:gaz_tigr_dual");
      put(
         m,
         39,
         "fcp:komatsu_lav",
         "fcp:komatsu_lav_shield",
         "fcp:komatsu_lav_unarmed",
         "fcp:matv",
         "fcp:matv_tow",
         "fcp:matv_crow",
         "fcp:matv_9in1",
         "fcp:matv_mk19",
         "fcp:dingo",
         "fcp:dingo_mg3",
         "fcp:dingo_m2",
         "fcp:dingo_gmg",
         "fcp:novator",
         "fcp:novator_unarmed",
         "fcp:novator_stugna",
         "fcp:kozak5",
         "fcp:kozak2m1",
         "fcp:kozak_ambulance"
      );
      put(
         m,
         53,
         "fcp:m939",
         "fcp:fmtv",
         "fcp:fmtv_4x4",
         "fcp:himars",
         "fcp:rg_33",
         "fcp:caiman",
         "fcp:caiman_unarmed",
         "fcp:caiman_police",
         "fcp:caiman_uparmored",
         "fcp:caiman_uparmored_unarmed"
      );
      put(m, 53, "fcp:man_hx58", "fcp:man_hx58_mg3", "fcp:man_hx60");
      put(m, 30, "fcp:landrover_110", "fcp:bmw_e34", "fcp:vw_t4");
      put(
         m,
         70,
         "fcp:suburban",
         "fcp:hmmwv_ambulance",
         "fcp:hmmwv_armored_m2",
         "fcp:hmmwv_armored_mk19",
         "fcp:hmmwv_armored_unarmed",
         "fcp:hmmwv_asrad",
         "fcp:hmmwv_avenger",
         "fcp:hmmwv_cargo",
         "fcp:hmmwv_shelter",
         "fcp:hmmwv_soft_top",
         "fcp:hmmwv_soft_top_no_doors",
         "fcp:toyota_hmv",
         "fcp:hmmwv_unarmored_m2",
         "fcp:hmmwv_unarmored_m2_shield",
         "fcp:hmmwv_unarmored_m2_turret",
         "fcp:hmmwv_unarmored_tow",
         "fcp:hmmwv_unarmored_tow_turret",
         "fcp:hmmwv_unarmored_unarmed"
      );
      put(m, 400, "fcp:littlebird", "fcp:littlebird_armed", "fcp:littlebird_heavy", "fcp:bigbird", "fcp:oh1");
      put(m, 400, "fcp:uh60", "fcp:uh60_minigun", "fcp:mh60l");
      put(m, 400, "fcp:huey", "fcp:huey_m60_door_guns", "fcp:huey_m60_gunship", "fcp:huey_m134_door_guns", "fcp:huey_m134_gunship");
      put(m, 400, "fcp:venom", "fcp:venom_gunship", "fcp:venom_door_guns", "fcp:viper");
      put(
         m,
         400,
         "fcp:mi8",
         "fcp:mi17",
         "fcp:mi8_door_guns",
         "fcp:mi17_door_guns",
         "fcp:mi8_mtv",
         "fcp:mi8_amtsh",
         "fcp:ka52",
         "fcp:ch53a",
         "fcp:ch53e",
         "fcp:mh53"
      );
      put(m, 462, "fcp:ch47");
      put(m, 50, "fcp:generic_suv");
      return Map.copyOf(m);
   }

   private static void put(Map<String, Integer> m, int ticks, String... ids) {
      for (String id : ids) {
         m.put(id, ticks);
      }
   }

   private EngineControl() {
   }

   public static String id(VehicleEntity vehicle) {
      return EntityType.getKey(vehicle.getType()).toString();
   }

   public static boolean appliesTo(VehicleEntity vehicle) {
      if (vehicle instanceof EngineControlled && START_TICKS.containsKey(id(vehicle))) {
         EngineType type = vehicle.computed().getEngineType();
         return type == EngineType.WHEEL || type == EngineType.TRACK || type == EngineType.HELICOPTER;
      } else {
         return false;
      }
   }

   public static boolean isHelicopter(VehicleEntity vehicle) {
      return vehicle.computed().getEngineType() == EngineType.HELICOPTER;
   }

   public static int holdTicks(VehicleEntity vehicle) {
      return isHelicopter(vehicle) ? Math.min(20, startTicks(vehicle)) : startTicks(vehicle);
   }

   public static boolean outOfFuel(VehicleEntity vehicle) {
      return vehicle.hasEnergyStorage() && vehicle.getEnergy() <= 0;
   }

   public static int startTicks(VehicleEntity vehicle) {
      return START_TICKS.getOrDefault(id(vehicle), 40);
   }

   public static byte state(VehicleEntity vehicle) {
      return vehicle instanceof EngineControlled c ? c.fcp$getEngineState() : 2;
   }

   public static boolean blocksInput(VehicleEntity vehicle) {
      return appliesTo(vehicle) && state(vehicle) != 2;
   }

   public static boolean usesSquadSound(VehicleEntity vehicle) {
      return !SQUAD_SOUND_VEHICLES.isEmpty() && SQUAD_SOUND_VEHICLES.contains(id(vehicle));
   }

   public static void holdStart(VehicleEntity vehicle) {
      if (appliesTo(vehicle) && !vehicle.isWreck()) {
         EngineControlled c = (EngineControlled)vehicle;
         byte state = c.fcp$getEngineState();
         if (state == 0) {
            if (outOfFuel(vehicle)) {
               return;
            }

            c.fcp$setEngineState((byte)1);
            STARTED_AT.put(vehicle, vehicle.tickCount);
         }

         if (state != 2) {
            LAST_HOLD.put(vehicle, vehicle.tickCount);
         }
      }
   }

   public static void stop(VehicleEntity vehicle) {
      if (appliesTo(vehicle)) {
         setOff(vehicle);
      }
   }

   private static void rotorPower(VehicleEntity vehicle, byte state) {
      float power = vehicle.getPower();
      if (state == 1) {
         Integer started = STARTED_AT.get(vehicle);
         float progress = started == null ? 0.0F : Math.min(1.0F, (float)(vehicle.tickCount - started) / startTicks(vehicle));
         vehicle.setPower(0.05F * progress);
      } else if (state == 2) {
         if (vehicle.onGround() && power < 0.05F) {
            vehicle.setPower(0.05F);
         }
      } else if (power != 0.0F) {
         float step = SPIN_DOWN.computeIfAbsent(vehicle, v -> Math.abs(power) / 430.0F);
         vehicle.setPower(power > 0.0F ? Math.max(0.0F, power - step) : Math.min(0.0F, power + step));
         return;
      }

      SPIN_DOWN.remove(vehicle);
   }

   private static void setOff(VehicleEntity vehicle) {
      ((EngineControlled)vehicle).fcp$setEngineState((byte)0);
      STARTED_AT.remove(vehicle);
      LAST_HOLD.remove(vehicle);
   }

   public static void tick(VehicleEntity vehicle) {
      if (vehicle instanceof EngineControlled c && appliesTo(vehicle)) {
         byte state = c.fcp$getEngineState();
         if (isHelicopter(vehicle)) {
            boolean running = state == 2;
            if (vehicle.getEngineStart() != running) {
               vehicle.setEngineStart(running);
            }

            if (vehicle.getEngineStartOver() != running) {
               vehicle.setEngineStartOver(running);
            }
         }

         if (!vehicle.level().isClientSide()) {
            if (isHelicopter(vehicle)) {
               rotorPower(vehicle, state);
            }

            if (state != 0) {
               if (!vehicle.isWreck() && (state != 2 || !outOfFuel(vehicle))) {
                  if (state == 1) {
                     Integer started = STARTED_AT.get(vehicle);
                     Integer held = LAST_HOLD.get(vehicle);
                     boolean released = held == null || vehicle.tickCount - held > 3;
                     boolean committed = started != null && vehicle.tickCount - started >= holdTicks(vehicle);
                     if (started != null && (!released || committed)) {
                        if (vehicle.tickCount - started >= startTicks(vehicle)) {
                           c.fcp$setEngineState((byte)2);
                           STARTED_AT.remove(vehicle);
                           LAST_HOLD.remove(vehicle);
                        }
                     } else {
                        setOff(vehicle);
                     }
                  }
               } else {
                  setOff(vehicle);
               }
            }
         }
      }
   }
}

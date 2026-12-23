package com.railwayteam.railways.registry;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.mixin.client.AccessorPartialModel;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.lang.Lang;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.NotNull;

public class CRBlockPartials {
   public static final Map<DyeColor, PartialModel> TOOLBOX_BODIES = new EnumMap<>(DyeColor.class);
   public static final Map<DyeColor, PartialModel> CONDUCTOR_WHISTLE_FLAGS = new EnumMap<>(DyeColor.class);
   public static final Map<String, PartialModel> CUSTOM_CONDUCTOR_CAPS = new HashMap<>();
   public static final Map<String, PartialModel> CUSTOM_CONDUCTOR_ONLY_CAPS = new HashMap<>();
   public static final Map<String, ResourceLocation> CUSTOM_CONDUCTOR_SKINS = new HashMap<>();
   public static final Set<String> NO_TILT_CAPS = new HashSet<>();
   public static final Map<String, ResourceLocation> CUSTOM_CONDUCTOR_SKINS_FOR_NAME = new HashMap<>();
   public static final PartialModel SEMAPHORE_ARM_RED = block("semaphore/red_arm");
   public static final PartialModel SEMAPHORE_ARM_YELLOW = block("semaphore/yellow_arm");
   public static final PartialModel SEMAPHORE_ARM_RED_FLIPPED = block("semaphore/red_arm_flipped");
   public static final PartialModel SEMAPHORE_ARM_YELLOW_FLIPPED = block("semaphore/yellow_arm_flipped");
   public static final PartialModel SEMAPHORE_ARM_RED_UPSIDE_DOWN = block("semaphore/red_arm_down");
   public static final PartialModel SEMAPHORE_ARM_YELLOW_UPSIDE_DOWN = block("semaphore/yellow_arm_down");
   public static final PartialModel SEMAPHORE_ARM_RED_FLIPPED_UPSIDE_DOWN = block("semaphore/red_arm_flipped_down");
   public static final PartialModel SEMAPHORE_ARM_YELLOW_FLIPPED_UPSIDE_DOWN = block("semaphore/yellow_arm_flipped_down");
   public static final PartialModel SEMAPHORE_LAMP_RED = block("semaphore/red_lamp");
   public static final PartialModel SEMAPHORE_LAMP_YELLOW = block("semaphore/yellow_lamp");
   public static final PartialModel SEMAPHORE_LAMP_WHITE = block("semaphore/white_lamp");
   public static final EnumMap<TrackShape, CRBlockPartials.TrackCasingSpec> TRACK_CASINGS = new EnumMap<>(TrackShape.class);
   public static final PartialModel TRACK_CASING_FLAT = block("track_casing/flat");
   public static final PartialModel TRACK_CASING_FLAT_THICK = block("track_casing/flat_thick");
   private static final PartialModel xo = block("track_casing/xo");
   private static final PartialModel zo = block("track_casing/zo");
   private static final PartialModel pd = block("track_casing/pd");
   private static final PartialModel nd = block("track_casing/nd");
   private static final PartialModel cr_o = block("track_casing/cr_o");
   private static final PartialModel an = block("track_casing/an");
   private static final PartialModel as = block("track_casing/as");
   private static final PartialModel ae = block("track_casing/ae");
   private static final PartialModel aw = block("track_casing/aw");
   private static final PartialModel xo_wide = block("track_casing/xo_wide");
   private static final PartialModel zo_wide = block("track_casing/zo_wide");
   private static final PartialModel pd_wide = block("track_casing/pd_wide");
   private static final PartialModel nd_wide = block("track_casing/nd_wide");
   private static final PartialModel cr_o_wide = block("track_casing/cr_o_wide");
   private static final PartialModel an_wide = block("track_casing/an_wide");
   private static final PartialModel as_wide = block("track_casing/as_wide");
   private static final PartialModel ae_wide = block("track_casing/ae_wide");
   private static final PartialModel aw_wide = block("track_casing/aw_wide");
   private static final PartialModel xo_narrow = block("track_casing/xo_narrow");
   private static final PartialModel zo_narrow = block("track_casing/zo_narrow");
   private static final PartialModel pd_narrow = block("track_casing/pd_narrow");
   private static final PartialModel nd_narrow = block("track_casing/nd_narrow");
   private static final PartialModel cr_o_narrow = block("track_casing/cr_o_narrow");
   private static final PartialModel an_narrow = block("track_casing/an_narrow");
   private static final PartialModel as_narrow = block("track_casing/as_narrow");
   private static final PartialModel ae_narrow = block("track_casing/ae_narrow");
   private static final PartialModel aw_narrow = block("track_casing/aw_narrow");
   public static final PartialModel COUPLER_COUPLE = block("track_overlay/coupler_couple");
   public static final PartialModel COUPLER_DECOUPLE = block("track_overlay/coupler_decouple");
   public static final PartialModel COUPLER_BOTH = block("track_overlay/coupler_both");
   public static final PartialModel COUPLER_NONE = block("track_overlay/coupler_none");
   public static final PartialModel ANDESITE_SWITCH_FLAG = block("track_switch_andesite/flag");
   public static final PartialModel ANDESITE_SWITCH_HANDLE = block("track_switch_andesite/handle");
   public static final PartialModel BRASS_SWITCH_FLAG = block("track_switch_brass/flag");
   public static final PartialModel SWITCH_NONE = block("track_overlay/switch_none");
   public static final PartialModel SWITCH_RIGHT_STRAIGHT = block("track_overlay/switch_right_straight");
   public static final PartialModel SWITCH_RIGHT_TURN = block("track_overlay/switch_right_turn");
   public static final PartialModel SWITCH_LEFT_STRAIGHT = block("track_overlay/switch_left_straight");
   public static final PartialModel SWITCH_LEFT_TURN = block("track_overlay/switch_left_turn");
   public static final PartialModel SWITCH_3WAY_STRAIGHT = block("track_overlay/switch_3way_straight");
   public static final PartialModel SWITCH_3WAY_LEFT = block("track_overlay/switch_3way_left");
   public static final PartialModel SWITCH_3WAY_RIGHT = block("track_overlay/switch_3way_right");
   public static final PartialModel SWITCH_2WAY_LEFT = block("track_overlay/switch_2way_left");
   public static final PartialModel SWITCH_2WAY_RIGHT = block("track_overlay/switch_2way_right");
   public static final PartialModel MONORAIL_SEGMENT_TOP = block("monorail/monorail/segment_top");
   public static final PartialModel MONORAIL_SEGMENT_BOTTOM = block("monorail/monorail/segment_bottom");
   public static final PartialModel MONORAIL_SEGMENT_MIDDLE = block("monorail/monorail/segment_middle");
   public static final PartialModel MONORAIL_TRACK_ASSEMBLING_OVERLAY = block("monorail/monorail/assembling_overlay");
   public static final PartialModel MONOBOGEY_FRAME = block("bogey/monorail/frame");
   public static final PartialModel MONOBOGEY_WHEEL = block("bogey/monorail/wheel");
   public static final PartialModel LONG_SHAFTED_WHEELS = block("bogey/wheels/long_shaft_wheels");
   public static final PartialModel SINGLEAXLE_FRAME = block("bogey/singleaxle/frame");
   public static final PartialModel LEAFSPRING_FRAME = block("bogey/leafspring/frame");
   public static final PartialModel COILSPRING_FRAME = block("bogey/coilspring/frame");
   public static final PartialModel FREIGHT_FRAME = block("bogey/freight/frame");
   public static final PartialModel ARCHBAR_FRAME = block("bogey/archbar/frame");
   public static final PartialModel PASSENGER_FRAME = block("bogey/passenger/frame");
   public static final PartialModel MODERN_FRAME = block("bogey/modern/frame");
   public static final PartialModel BLOMBERG_FRAME = block("bogey/blomberg/frame");
   public static final PartialModel Y25_FRAME = block("bogey/y25/frame");
   public static final PartialModel HEAVYWEIGHT_FRAME = block("bogey/heavyweight/frame");
   public static final PartialModel RADIAL_FRAME = block("bogey/radial/frame");
   public static final PartialModel CR_WIDE_BOGEY_WHEELS = block("bogey/wide/wheels");
   public static final PartialModel WIDE_DEFAULT_FRAME = block("bogey/wide/default/frame");
   public static final PartialModel WIDE_SCOTCH_FRAME = block("bogey/wide/scotch_yoke/frame");
   public static final PartialModel WIDE_SCOTCH_BELT = block("bogey/wide/scotch_yoke/belt");
   public static final PartialModel WIDE_SCOTCH_PINS = block("bogey/wide/scotch_yoke/pins");
   public static final PartialModel WIDE_SCOTCH_PISTONS = block("bogey/wide/scotch_yoke/pistons");
   public static final PartialModel WIDE_SCOTCH_WHEELS = block("bogey/wide/scotch_yoke/wheels");
   public static final PartialModel WIDE_COMICALLY_LARGE_FRAME = block("bogey/wide/comically_large/frame");
   public static final PartialModel WIDE_COMICALLY_LARGE_PINS = block("bogey/wide/comically_large/pins");
   public static final PartialModel WIDE_COMICALLY_LARGE_PISTONS = block("bogey/wide/comically_large/pistons");
   public static final PartialModel WIDE_COMICALLY_LARGE_WHEELS = block("bogey/wide/comically_large/wheels");
   public static final PartialModel NARROW_WHEELS = block("bogey/narrow/wheels");
   public static final PartialModel NARROW_FRAME = block("bogey/narrow/default_small/frame");
   public static final PartialModel NARROW_SCOTCH_WHEELS = block("bogey/narrow/scotch_wheels");
   public static final PartialModel NARROW_SCOTCH_WHEEL_PINS = block("bogey/narrow/scotch_wheel_pins");
   public static final PartialModel NARROW_SCOTCH_FRAME = block("bogey/narrow/default_scotch/frame");
   public static final PartialModel NARROW_SCOTCH_PISTONS = block("bogey/narrow/default_scotch/pistons");
   public static final PartialModel NARROW_DOUBLE_SCOTCH_FRAME = block("bogey/narrow/double_scotch/frame");
   public static final PartialModel NARROW_DOUBLE_SCOTCH_PISTONS = block("bogey/narrow/double_scotch/pistons");
   public static final PartialModel HANDCAR_WHEELS = block("bogey/handcar/wheels");
   public static final PartialModel HANDCAR_COUPLING = block("bogey/handcar/coupling");
   public static final PartialModel HANDCAR_FRAME = block("bogey/handcar/frame");
   public static final PartialModel HANDCAR_HANDLE = block("bogey/handcar/handle");
   public static final PartialModel HANDCAR_HANDLE_FIRST_PERSON = block("bogey/handcar/handle_first_person");
   public static final PartialModel HANDCAR_LARGE_COG = block("bogey/handcar/large_cog");
   public static final PartialModel HANDCAR_SMALL_COG = block("bogey/handcar/small_cog");
   public static final PartialModel PORTABLE_FUEL_INTERFACE_MIDDLE = block("portable_fuel_interface/block_middle");
   public static final PartialModel PORTABLE_FUEL_INTERFACE_MIDDLE_POWERED = block("portable_fuel_interface/block_middle_powered");
   public static final PartialModel PORTABLE_FUEL_INTERFACE_TOP = block("portable_fuel_interface/block_top");
   public static final PartialModel MEDIUM_SHARED_WHEELS = block("bogey/medium/shared/wheels");
   public static final PartialModel MEDIUM_STANDARD_FRAME = block("bogey/medium/standard/frame");
   public static final PartialModel MEDIUM_SINGLE_WHEEL_FRAME = block("bogey/medium/single_wheel/frame");
   public static final PartialModel MEDIUM_TRIPLE_WHEEL_FRAME = block("bogey/medium/triple_wheel/frame");
   public static final PartialModel MEDIUM_QUADRUPLE_WHEEL_FRAME = block("bogey/medium/quadruple_wheel/frame");
   public static final PartialModel MEDIUM_QUINTUPLE_WHEEL_FRAME = block("bogey/medium/quintuple_wheel/frame");
   public static final PartialModel MEDIUM_2_0_2_TRAILING_FRAME = block("bogey/medium/2_0_2_trailing/frame");
   public static final PartialModel MEDIUM_4_0_4_TRAILING_FRAME = block("bogey/medium/4_0_4_trailing/frame");
   public static final PartialModel MEDIUM_6_0_6_TRAILING_FRAME = block("bogey/medium/6_0_6_trailing/frame");
   public static final PartialModel MEDIUM_6_0_6_TENDER_FRAME = block("bogey/medium/6_0_6_tender/frame");
   public static final PartialModel MEDIUM_8_0_8_TENDER_FRAME = block("bogey/medium/8_0_8_tender/frame");
   public static final PartialModel MEDIUM_10_0_10_TENDER_FRAME = block("bogey/medium/10_0_10_tender/frame");
   public static final PartialModel LC_STYLE_SEMI_BLIND_WHEELS = block("bogey/large/wheels/semi_blind_wheels");
   public static final PartialModel LC_STYLE_FULL_BLIND_WHEELS = block("bogey/large/wheels/full_blind_wheels");
   public static final PartialModel LARGE_CREATE_STYLED_0_4_0_FRAME = block("bogey/large/create_styled_0_4_0/frame/frame");
   public static final PartialModel LARGE_CREATE_STYLED_0_4_0_PISTON = block("bogey/large/create_styled_0_4_0/piston/piston");
   public static final PartialModel LARGE_CREATE_STYLED_0_6_0_FRAME = block("bogey/large/create_styled_0_6_0/frame/frame");
   public static final PartialModel LARGE_CREATE_STYLED_0_6_0_PISTON = block("bogey/large/create_styled_0_6_0/piston/piston");
   public static final PartialModel LARGE_CREATE_STYLED_0_8_0_FRAME = block("bogey/large/create_styled_0_8_0/frame/frame");
   public static final PartialModel LARGE_CREATE_STYLED_0_8_0_PISTON = block("bogey/large/create_styled_0_8_0/piston/piston");
   public static final PartialModel LARGE_CREATE_STYLED_0_10_0_FRAME = block("bogey/large/create_styled_0_10_0/frame/frame");
   public static final PartialModel LARGE_CREATE_STYLED_0_10_0_PISTON = block("bogey/large/create_styled_0_10_0/piston/piston");
   public static final PartialModel LARGE_CREATE_STYLED_0_12_0_FRAME = block("bogey/large/create_styled_0_12_0/frame/frame");
   public static final PartialModel LARGE_CREATE_STYLED_0_12_0_PISTON = block("bogey/large/create_styled_0_12_0/piston/piston");
   public static final PartialModel DIESEL_STACK_FAN = block("smokestack/block_diesel_fan");
   public static final PartialModel CONDUCTOR_ANTENNA = block("conductor_antenna");
   public static final PartialModel PAINT_STRIPPER_BLOB = item("palettes/paint_blob/sand");
   public static final CRPalettes.PalettesColorList<Couple<Couple<PartialModel>>> FOLDING_DOORS = new CRPalettes.PalettesColorList<>(
      colorx -> Couple.createWithContext(windowed -> Couple.createWithContext(left -> {
         String side = left ? "left" : "right";
         String windowStr = windowed ? "_windowed" : "";
         return block("palettes/" + colorx.getSerializedName() + "/folding_door/fold_" + side + windowStr);
      }))
   );
   public static final CRPalettes.PalettesColorList<PartialModel> FLYWHEELS = new CRPalettes.PalettesColorList<>(
      colorx -> block("palettes/flywheel/" + colorx.getSerializedName() + "/block")
   );
   public static final CRPalettes.PalettesColorList<PartialModel> PAINT_BLOBS = new CRPalettes.PalettesColorList<>(
      colorx -> item("palettes/paint_blob/" + colorx.getSerializedName())
   );
   public static final EnumMap<PalettesColor, PartialModel> UNUSED_PAINT_BLOBS = new EnumMap<>(PalettesColor.class);

   public static void registerCustomCap(String itemName, String modelLoc) {
      CUSTOM_CONDUCTOR_CAPS.put(itemName, PartialModel.of(Railways.asResource("item/dev_caps/" + modelLoc)));
   }

   public static void registerCustomCap(String itemName, String modelLoc, boolean preventTilting) {
      CUSTOM_CONDUCTOR_CAPS.put(itemName, PartialModel.of(Railways.asResource("item/dev_caps/" + modelLoc)));
      if (preventTilting) {
         NO_TILT_CAPS.add(itemName);
      }
   }

   public static void registerCustomConductorOnlyCap(String itemName, String modelLoc) {
      CUSTOM_CONDUCTOR_ONLY_CAPS.put(itemName, PartialModel.of(Railways.asResource("item/dev_caps/" + modelLoc)));
   }

   public static void registerCustomConductorOnlyCap(String itemName, String modelLoc, boolean preventTilting) {
      CUSTOM_CONDUCTOR_ONLY_CAPS.put(itemName, PartialModel.of(Railways.asResource("item/dev_caps/" + modelLoc)));
      if (preventTilting) {
         NO_TILT_CAPS.add(itemName);
      }
   }

   public static boolean shouldPreventTiltingCap(String name) {
      return NO_TILT_CAPS.contains(name);
   }

   public static String normalizeCustomCapName(String name) {
      String normalized = name.strip();
      if (normalized.regionMatches(true, 0, "[sus]", 0, 5)) {
         normalized = normalized.substring(5).strip();
      }

      return normalized;
   }

   @Nullable
   public static PartialModel getCustomConductorCapForName(String name) {
      String normalized = normalizeCustomCapName(name);

      for (Entry<String, PartialModel> entry : CUSTOM_CONDUCTOR_CAPS.entrySet()) {
         if (normalizeCustomCapName(entry.getKey()).equalsIgnoreCase(normalized)) {
            return entry.getValue();
         }
      }

      return null;
   }

   @Nullable
   public static ResourceLocation getCustomConductorSkinForName(String name) {
      String normalized = normalizeCustomCapName(name);

      for (Entry<String, ResourceLocation> entry : CUSTOM_CONDUCTOR_SKINS.entrySet()) {
         if (normalizeCustomCapName(entry.getKey()).equalsIgnoreCase(normalized)) {
            return entry.getValue();
         }
      }

      return null;
   }

   @Nullable
   public static ResourceLocation getCustomConductorNameSkin(String name) {
      String normalized = normalizeCustomCapName(name);

      for (Entry<String, ResourceLocation> entry : CUSTOM_CONDUCTOR_SKINS_FOR_NAME.entrySet()) {
         if (normalizeCustomCapName(entry.getKey()).equalsIgnoreCase(normalized)) {
            return entry.getValue();
         }
      }

      return null;
   }

   public static void registerCustomSkin(String itemName, String textureLoc) {
      CUSTOM_CONDUCTOR_SKINS.put(itemName, Railways.asResource("textures/entity/custom_conductors/" + textureLoc));
   }

   public static void registerCustomConductorNameBasedSkin(String conductorName, String textureLoc) {
      CUSTOM_CONDUCTOR_SKINS_FOR_NAME.put(conductorName, Railways.asResource("textures/entity/custom_conductors/" + textureLoc));
   }

   public static void registerCasingSpecs() {
      TRACK_CASINGS.clear();
      CRBlockPartials.TrackCasingSpec spec_5x5 = new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3);

      for (int xOff = -2; xOff <= 2; xOff++) {
         for (int zOff = -2; zOff <= 2; zOff++) {
            if (xOff != 0 || zOff != 0) {
               spec_5x5.addTransform(xOff, zOff);
            }
         }
      }

      CRBlockPartials.TrackCasingSpec spec_3x3_cross = new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
         .addTransform(-1.0, 0.0)
         .addTransform(1.0, 0.0)
         .addTransform(0.0, -1.0)
         .addTransform(0.0, 1.0);
      CRBlockPartials.TrackCasingSpec spec_3x3 = new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
         .addTransform(1.0, 1.0)
         .addTransform(0.0, 1.0)
         .addTransform(-1.0, 1.0)
         .addTransform(1.0, 0.0)
         .addTransform(-1.0, 0.0)
         .addTransform(1.0, -1.0)
         .addTransform(0.0, -1.0)
         .addTransform(-1.0, -1.0)
         .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, spec_5x5);
      spec_3x3.withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, spec_3x3.copy().withAltSpec(spec_3x3_cross));
      CRBlockPartials.TrackCasingSpec flat_x = new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
         .addTransform(0.0, 1.0)
         .addTransform(0.0, -1.0)
         .withTrackType(
            CRTrackMaterials.CRTrackType.WIDE_GAUGE,
            new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
               .addTransform(0.0, -2.0)
               .addTransform(0.0, -1.0)
               .addTransform(0.0, 1.0)
               .addTransform(0.0, 2.0)
         );
      CRBlockPartials.TrackCasingSpec flat_z = new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
         .addTransform(1.0, 0.0)
         .addTransform(-1.0, 0.0)
         .withTrackType(
            CRTrackMaterials.CRTrackType.WIDE_GAUGE,
            new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
               .addTransform(-2.0, 0.0)
               .addTransform(-1.0, 0.0)
               .addTransform(1.0, 0.0)
               .addTransform(2.0, 0.0)
         );
      TRACK_CASINGS.put(
         TrackShape.XO,
         new CRBlockPartials.TrackCasingSpec(xo, 8)
            .withAltSpec(flat_x)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(xo_wide, 8))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(xo_narrow, 8))
      );
      TRACK_CASINGS.put(
         TrackShape.ZO,
         new CRBlockPartials.TrackCasingSpec(zo, 8)
            .withAltSpec(flat_z)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(zo_wide, 8))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(zo_narrow, 8))
      );
      TRACK_CASINGS.put(
         TrackShape.PD,
         new CRBlockPartials.TrackCasingSpec(pd, 8)
            .withAltSpec(
               new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
                  .addTransform(1.0, 0.0)
                  .addTransform(1.0, -1.0)
                  .addTransform(0.0, 1.0)
                  .addTransform(-1.0, 1.0)
            )
            .withTrackType(
               CRTrackMaterials.CRTrackType.WIDE_GAUGE,
               new CRBlockPartials.TrackCasingSpec(pd_wide, 8)
                  .withAltSpec(
                     new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
                        .addTransform(1.0, 0.0)
                        .addTransform(1.0, -1.0)
                        .addTransform(2.0, -1.0)
                        .addTransform(0.0, 1.0)
                        .addTransform(-1.0, 1.0)
                        .addTransform(-1.0, 2.0)
                  )
            )
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(pd_narrow, 8))
      );
      TRACK_CASINGS.put(
         TrackShape.ND,
         new CRBlockPartials.TrackCasingSpec(nd, 8)
            .withAltSpec(
               new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
                  .addTransform(-1.0, 0.0)
                  .addTransform(-1.0, -1.0)
                  .addTransform(0.0, 1.0)
                  .addTransform(1.0, 1.0)
            )
            .withTrackType(
               CRTrackMaterials.CRTrackType.WIDE_GAUGE,
               new CRBlockPartials.TrackCasingSpec(nd_wide, 8)
                  .withAltSpec(
                     new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
                        .addTransform(-1.0, 0.0)
                        .addTransform(-1.0, -1.0)
                        .addTransform(-2.0, -1.0)
                        .addTransform(0.0, 1.0)
                        .addTransform(1.0, 1.0)
                        .addTransform(1.0, 2.0)
                  )
            )
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(nd_narrow, 8))
      );
      TRACK_CASINGS.put(
         TrackShape.TE,
         new CRBlockPartials.TrackCasingSpec(xo, 8)
            .withAltSpec(flat_x)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(xo_wide, 8))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(xo_narrow, 8))
      );
      TRACK_CASINGS.put(
         TrackShape.TW,
         new CRBlockPartials.TrackCasingSpec(xo, 8)
            .withAltSpec(flat_x)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(xo_wide, 8))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(xo_narrow, 8))
      );
      TRACK_CASINGS.put(
         TrackShape.TN,
         new CRBlockPartials.TrackCasingSpec(zo, 8)
            .withAltSpec(flat_z)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(zo_wide, 8))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(zo_narrow, 8))
      );
      TRACK_CASINGS.put(
         TrackShape.TS,
         new CRBlockPartials.TrackCasingSpec(zo, 8)
            .withAltSpec(flat_z)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(zo_wide, 8))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(zo_narrow, 8))
      );
      TRACK_CASINGS.put(
         TrackShape.CR_O,
         new CRBlockPartials.TrackCasingSpec(cr_o, 8)
            .withAltSpec(spec_3x3)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(cr_o_wide, 8))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(cr_o_narrow, 8))
      );
      TRACK_CASINGS.put(
         TrackShape.CR_D,
         new CRBlockPartials.TrackCasingSpec(TRACK_CASING_FLAT, 3)
            .addTransform(1.0, 2.0)
            .addTransform(0.0, 2.0)
            .addTransform(-1.0, 2.0)
            .addTransform(2.0, 1.0)
            .addTransform(1.0, 1.0)
            .addTransform(0.0, 1.0)
            .addTransform(-1.0, 1.0)
            .addTransform(-2.0, 1.0)
            .addTransform(2.0, 0.0)
            .addTransform(1.0, 0.0)
            .addTransform(-1.0, 0.0)
            .addTransform(-2.0, 0.0)
            .addTransform(1.0, -1.0)
            .addTransform(0.0, -1.0)
            .addTransform(-1.0, -1.0)
            .addTransform(0.0, -2.0)
            .withAltSpec(spec_3x3)
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, spec_3x3_cross)
      );
      TRACK_CASINGS.put(TrackShape.CR_PDX, spec_3x3);
      TRACK_CASINGS.put(TrackShape.CR_PDZ, spec_3x3);
      TRACK_CASINGS.put(TrackShape.CR_NDX, spec_3x3);
      TRACK_CASINGS.put(TrackShape.CR_NDZ, spec_3x3);
      TRACK_CASINGS.put(
         TrackShape.AN,
         new CRBlockPartials.TrackCasingSpec(an, 5)
            .overlayShift(0.0, 0.1875)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(an_wide, 5))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(an_narrow, 5))
      );
      TRACK_CASINGS.put(
         TrackShape.AS,
         new CRBlockPartials.TrackCasingSpec(as, 5)
            .overlayShift(0.0, -0.1875)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(as_wide, 5))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(as_narrow, 5))
      );
      TRACK_CASINGS.put(
         TrackShape.AE,
         new CRBlockPartials.TrackCasingSpec(ae, 5)
            .overlayShift(-0.1875, 0.0)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(ae_wide, 5))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(ae_narrow, 5))
      );
      TRACK_CASINGS.put(
         TrackShape.AW,
         new CRBlockPartials.TrackCasingSpec(aw, 5)
            .overlayShift(0.1875, 0.0)
            .withTrackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE, new CRBlockPartials.TrackCasingSpec(aw_wide, 5))
            .withTrackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE, new CRBlockPartials.TrackCasingSpec(aw_narrow, 5))
      );
   }

   private static PartialModel createBlock(String path) {
      return PartialModel.of(Create.asResource("block/" + path));
   }

   private static PartialModel block(String path) {
      return PartialModel.of(Railways.asResource("block/" + path));
   }

   private static PartialModel item(String path) {
      return PartialModel.of(Railways.asResource("item/" + path));
   }

   public static void init() {
   }

   public static void registerAdditionalModels(Consumer<ResourceLocation> registrar) {
      AccessorPartialModel.railways$getALL().keySet().stream().filter(rl -> "railways".equals(rl.getNamespace())).forEach(registrar);
   }

   static {
      registerCasingSpecs();

      for (DyeColor color : DyeColor.values()) {
         TOOLBOX_BODIES.put(color, createBlock(Lang.asId(color.name()) + "_toolbox"));
         CONDUCTOR_WHISTLE_FLAGS.put(color, block("conductor_whistle/flag_" + Lang.asId(color.name())));
      }
   }

   public record ModelTransform(double x, double y, double z, float rx, float ry, float rz) {
      public static final CRBlockPartials.ModelTransform ZERO = new CRBlockPartials.ModelTransform(0.0, 0.0, 0.0, 0.0F, 0.0F, 0.0F);

      public static CRBlockPartials.ModelTransform of(double x, double y, double z, float rx, float ry, float rz) {
         return new CRBlockPartials.ModelTransform(x, y, z, rx, ry, rz);
      }

      public static CRBlockPartials.ModelTransform of(double x, double y, double z) {
         return of(x, y, z, 0.0F, 0.0F, 0.0F);
      }

      public static CRBlockPartials.ModelTransform of(double x, double z) {
         return of(x, 0.0, z);
      }
   }

   public static final class TrackCasingSpec {
      public final PartialModel model;
      public final CRBlockPartials.ModelTransform transform;
      public final List<CRBlockPartials.ModelTransform> additionalTransforms = new ArrayList<>();
      private CRBlockPartials.TrackCasingSpec altSpec;
      private final Map<TrackType, CRBlockPartials.TrackCasingSpec> specsByTrackType = new HashMap<>();
      private final int topSurfacePixelHeight;
      private double xShift = 0.0;
      private double zShift = 0.0;
      private boolean shiftSet = false;

      public TrackCasingSpec(PartialModel model, int topSurfacePixelHeight) {
         this(model, CRBlockPartials.ModelTransform.ZERO, topSurfacePixelHeight);
      }

      public TrackCasingSpec(PartialModel model, CRBlockPartials.ModelTransform transform, int topSurfacePixelHeight) {
         this.model = model;
         this.transform = transform;
         this.topSurfacePixelHeight = topSurfacePixelHeight;
      }

      public CRBlockPartials.TrackCasingSpec getFor(@Nullable TrackType type) {
         return type != null && this.specsByTrackType.containsKey(type) ? this.specsByTrackType.get(type) : this;
      }

      public CRBlockPartials.TrackCasingSpec addTransform(CRBlockPartials.ModelTransform transform) {
         this.additionalTransforms.add(transform);
         return this;
      }

      public CRBlockPartials.TrackCasingSpec addTransform(double x, double z) {
         return this.addTransform(CRBlockPartials.ModelTransform.of(x, z));
      }

      public CRBlockPartials.TrackCasingSpec withAltSpec(@Nullable CRBlockPartials.TrackCasingSpec altSpec) {
         this.altSpec = altSpec;
         return this;
      }

      public CRBlockPartials.TrackCasingSpec getAltSpec() {
         return this.altSpec != null ? this.altSpec : this;
      }

      public int getTopSurfacePixelHeight(boolean alt) {
         return alt && this.altSpec != null ? this.altSpec.topSurfacePixelHeight : this.topSurfacePixelHeight;
      }

      @Nullable
      public CRBlockPartials.TrackCasingSpec getAltSpec(@Nullable TrackType type) {
         if (type == null) {
            return this.getAltSpec();
         } else if (this.altSpec != null && this.altSpec.specsByTrackType.containsKey(type)) {
            return this.altSpec.specsByTrackType.get(type);
         } else {
            return this.specsByTrackType.containsKey(type) && this.specsByTrackType.get(type).altSpec != null ? this.specsByTrackType.get(type).altSpec : null;
         }
      }

      public CRBlockPartials.TrackCasingSpec getNonNullAltSpec(@Nullable TrackType type) {
         CRBlockPartials.TrackCasingSpec spec = this.getAltSpec(type);
         if (spec == null) {
            spec = this.getAltSpec();
         }

         return spec;
      }

      public int getTopSurfacePixelHeight(@Nullable TrackType type, boolean alt) {
         if (type == null) {
            return this.getTopSurfacePixelHeight(alt);
         }

         CRBlockPartials.TrackCasingSpec altSpec;
         return alt && (altSpec = this.getAltSpec(type)) != null ? altSpec.topSurfacePixelHeight : this.getTopSurfacePixelHeight(alt);
      }

      public CRBlockPartials.TrackCasingSpec withTrackType(@NotNull TrackType type, @Nullable CRBlockPartials.TrackCasingSpec spec) {
         if (spec == null) {
            this.specsByTrackType.remove(type);
         } else {
            this.specsByTrackType.put(type, spec);
         }

         return this;
      }

      public CRBlockPartials.TrackCasingSpec overlayShift(double x, double z) {
         this.xShift = x;
         this.zShift = z;
         this.shiftSet = true;
         return this;
      }

      public double getXShift() {
         return this.xShift;
      }

      public double getZShift() {
         return this.zShift;
      }

      public double getXShift(@Nullable TrackType type) {
         return this.getFor(type).shiftSet ? this.getFor(type).getXShift() : this.getXShift();
      }

      public double getZShift(@Nullable TrackType type) {
         return this.getFor(type).shiftSet ? this.getFor(type).getZShift() : this.getZShift();
      }

      public CRBlockPartials.TrackCasingSpec copy() {
         CRBlockPartials.TrackCasingSpec copy = new CRBlockPartials.TrackCasingSpec(this.model, this.transform, this.topSurfacePixelHeight);
         copy.xShift = this.xShift;
         copy.zShift = this.zShift;
         copy.shiftSet = this.shiftSet;
         copy.additionalTransforms.addAll(this.additionalTransforms);
         return copy;
      }
   }
}

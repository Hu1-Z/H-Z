package dev.lopyluna.dndesires.register.client;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.lopyluna.dndesires.DnDesires;
import java.util.EnumMap;
import java.util.Map;
import net.createmod.catnip.lang.Lang;
import net.minecraft.world.item.DyeColor;

public class DesiresPartialModels {
   public static final PartialModel TOP_PANEL = block("omni_gearbox/panels/top");
   public static final PartialModel BOTTOM_PANEL = block("omni_gearbox/panels/bottom");
   public static final PartialModel NORTH_PANEL = block("omni_gearbox/panels/north");
   public static final PartialModel EAST_PANEL = block("omni_gearbox/panels/east");
   public static final PartialModel SOUTH_PANEL = block("omni_gearbox/panels/south");
   public static final PartialModel WEST_PANEL = block("omni_gearbox/panels/west");
   public static final PartialModel GOLDEN_MIXER_POLE = block("gold_mixer/pole");
   public static final PartialModel GOLDEN_MIXER_HEAD = block("gold_mixer/head");
   public static final PartialModel COG_CRANK_HANDLE = block("cog_crank/handle");
   public static final PartialModel SPUD_BASE = block("spud_sentry/base");
   public static final PartialModel SPUD_CANNON = block("spud_sentry/cannon");
   public static final PartialModel SPUD_GEAR = block("spud_sentry/gear");
   public static final PartialModel MULTIMETER_HEAD = block("gauge/multimeter/head");
   public static final PartialModel GAUGE_NEEDLE = block("fluid_gauge/needle");
   public static final PartialModel INDUSTRIAL_FAN_POWER = block("industrial_fan/cog");
   public static final PartialModel INDUSTRIAL_FAN_INNER = block("industrial_fan/propeller");
   public static final PartialModel HYDRAULIC_HEAD = block("hydraulic_press/head");
   public static final PartialModel FRAME = block("stirling_engine/frame");
   public static final PartialModel ENGINE_PISTON = block("stirling_engine/piston");
   public static final PartialModel ENGINE_LINKAGE = block("stirling_engine/linkage");
   public static final PartialModel FLYWHEEL = block("powered_flywheel/flywheel");
   public static final Map<DyeColor, PartialModel> DYED_PROPELLERS = new EnumMap<>(DyeColor.class);

   private static PartialModel block(String path) {
      return PartialModel.of(DnDesires.loc("block/" + path));
   }

   public static void init() {
   }

   static {
      for (DyeColor color : DyeColor.values()) {
         DYED_PROPELLERS.put(color, block(Lang.asId(color.name()) + "_propeller"));
      }
   }
}

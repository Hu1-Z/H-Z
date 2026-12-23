package com.railwayteam.railways.registry;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.CTType;
import java.util.EnumMap;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.createmod.catnip.render.SpriteShifter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CRSpriteShifts {
   public static final CTSpriteShiftEntry FUEL_TANK = getCT(AllCTTypes.RECTANGLE, "fuel_tank");
   public static final CTSpriteShiftEntry FUEL_TANK_TOP = getCT(AllCTTypes.RECTANGLE, "fuel_tank_top");
   public static final CTSpriteShiftEntry FUEL_TANK_INNER = getCT(AllCTTypes.RECTANGLE, "fuel_tank_inner");
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> SLASHED_LOCOMETAL = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> RIVETED_LOCOMETAL = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> LOCOMETAL_VENT = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> RIVETED_LOCOMETAL_PILLAR = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> SMOKEBOX = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> BRASS_WRAPPED_SMOKEBOX = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> COPPER_WRAPPED_SMOKEBOX = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> IRON_WRAPPED_SMOKEBOX = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> BRASS_WRAPPED_LOCOMETAL = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> COPPER_WRAPPED_LOCOMETAL = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> IRON_WRAPPED_LOCOMETAL = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> BOILER_SIDE = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> BRASS_WRAPPED_BOILER_SIDE = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> COPPER_WRAPPED_BOILER_SIDE = new EnumMap<>(PalettesColor.class);
   public static final EnumMap<PalettesColor, CTSpriteShiftEntry> IRON_WRAPPED_BOILER_SIDE = new EnumMap<>(PalettesColor.class);
   public static CRPalettes.WindowTypeList<CRPalettes.PalettesColorList<CTSpriteShiftEntry>> WINDOWS = new CRPalettes.WindowTypeList<>(
      windowType -> new CRPalettes.PalettesColorList<>(colorx -> locometalVertical(colorx, windowType.getTextureName()))
   );

   public static EnumMap<PalettesColor, CTSpriteShiftEntry> getSmokebox(@Nullable CRPalettes.Wrapping wrapping) {
      if (wrapping == null) {
         return SMOKEBOX;
      }

      return switch (wrapping) {
         case BRASS -> BRASS_WRAPPED_SMOKEBOX;
         case COPPER -> COPPER_WRAPPED_SMOKEBOX;
         case IRON -> IRON_WRAPPED_SMOKEBOX;
      };
   }

   private static void initLocometal(@NotNull PalettesColor color) {
      SLASHED_LOCOMETAL.put(color, locometalOmni(color, "slashed"));
      RIVETED_LOCOMETAL.put(color, locometalOmni(color, "riveted"));
      LOCOMETAL_VENT.put(color, locometalOmni(color, "vent"));
      RIVETED_LOCOMETAL_PILLAR.put(color, locometalVerticalPinkmachine(color, "riveted_pillar_side"));
      SMOKEBOX.put(color, locometalVerticalPinkmachine(color, "tank_side"));
      BRASS_WRAPPED_SMOKEBOX.put(color, locometalVerticalPinkmachine(color, "wrapped_tank_side"));
      COPPER_WRAPPED_SMOKEBOX.put(color, locometalVerticalPinkmachine(color, "copper_wrapped_tank_side"));
      IRON_WRAPPED_SMOKEBOX.put(color, locometalVerticalPinkmachine(color, "iron_wrapped_tank_side"));
      BRASS_WRAPPED_LOCOMETAL.put(color, locometalOmni(color, "wrapped_slashed"));
      COPPER_WRAPPED_LOCOMETAL.put(color, locometalOmni(color, "copper_wrapped_slashed"));
      IRON_WRAPPED_LOCOMETAL.put(color, locometalOmni(color, "iron_wrapped_slashed"));
      BOILER_SIDE.put(color, locometalHorizontalKryppers(color, "boiler_side"));
      BRASS_WRAPPED_BOILER_SIDE.put(color, locometalHorizontalKryppers(color, "wrapped_boiler_side"));
      COPPER_WRAPPED_BOILER_SIDE.put(color, locometalHorizontalKryppers(color, "copper_wrapped_boiler_side"));
      IRON_WRAPPED_BOILER_SIDE.put(color, locometalHorizontalKryppers(color, "iron_wrapped_boiler_side"));
   }

   private static CTSpriteShiftEntry locometalOmni(@NotNull PalettesColor color, String name) {
      String colorName = color.getSerializedName();
      return omni("palettes/" + colorName + "/" + name);
   }

   private static CTSpriteShiftEntry locometalHorizontalKryppers(@NotNull PalettesColor color, String name) {
      String colorName = color.getSerializedName();
      return horizontalKryppers("palettes/" + colorName + "/" + name);
   }

   private static CTSpriteShiftEntry locometalVertical(@NotNull PalettesColor color, String name) {
      String colorName = color.getSerializedName();
      return vertical("palettes/" + colorName + "/" + name);
   }

   private static CTSpriteShiftEntry locometalVerticalPinkmachine(@NotNull PalettesColor color, String name) {
      String colorName = color.getSerializedName();
      return verticalPinkmachine("palettes/" + colorName + "/" + name);
   }

   private static CTSpriteShiftEntry omni(String name) {
      return getCT(AllCTTypes.OMNIDIRECTIONAL, name);
   }

   private static CTSpriteShiftEntry horizontal(String name) {
      return getCT(AllCTTypes.HORIZONTAL, name);
   }

   private static CTSpriteShiftEntry horizontalKryppers(String name) {
      return getCT(AllCTTypes.HORIZONTAL_KRYPPERS, name);
   }

   private static CTSpriteShiftEntry vertical(String name) {
      return getCT(AllCTTypes.VERTICAL, name);
   }

   private static CTSpriteShiftEntry verticalPinkmachine(String name) {
      return getCT(CRCTTypes.VERTICAL_PINKMACHINE, name);
   }

   private static SpriteShiftEntry get(String originalLocation, String targetLocation) {
      return SpriteShifter.get(Railways.asResource(originalLocation), Railways.asResource(targetLocation));
   }

   private static CTSpriteShiftEntry getCT(CTType type, String blockTextureName, String connectedTextureName) {
      return CTSpriteShifter.getCT(type, Railways.asResource("block/" + blockTextureName), Railways.asResource("block/" + connectedTextureName + "_connected"));
   }

   private static CTSpriteShiftEntry getCT(CTType type, String blockTextureName) {
      return getCT(type, blockTextureName, blockTextureName);
   }

   public static void register() {
   }

   static {
      for (PalettesColor color : PalettesColor.values()) {
         initLocometal(color);
      }
   }
}

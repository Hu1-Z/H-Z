package com.railwayteam.railways.content.palettes;

import com.railwayteam.railways.util.Utils;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.tterrag.registrate.util.entry.BlockEntry;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable.EnumCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum PalettesColor implements StringRepresentable {
   NETHERITE(28, "netherite", 5129289, MapColor.COLOR_BLACK, () -> () -> Blocks.NETHERITE_BLOCK),
   BROWN(12, "brown", 5653049, MapColor.COLOR_BROWN, AllPaletteStoneTypes.SCORIA),
   MAROON(16, "maroon", 7545394, MapColor.COLOR_RED),
   RED(14, "red", 9777984, MapColor.COLOR_RED, AllPaletteStoneTypes.CRIMSITE),
   VERMILION(29, "vermilion", 11356231, MapColor.COLOR_RED),
   ORANGE(1, "orange", 13065806, MapColor.COLOR_ORANGE),
   GRANITE(17, "granite", 10841428, MapColor.COLOR_ORANGE, AllPaletteStoneTypes.GRANITE),
   DRIPSTONE(18, "dripstone", 9794396, MapColor.COLOR_YELLOW, AllPaletteStoneTypes.DRIPSTONE),
   OCHRUM(19, "ochrum", 11504724, MapColor.COLOR_YELLOW, AllPaletteStoneTypes.OCHRUM),
   YELLOW(4, "yellow", 13867594, MapColor.COLOR_YELLOW),
   CHARTREUSE(20, "chartreuse", 8367946, MapColor.COLOR_LIGHT_GREEN),
   OLIVE_GREEN(30, "olive_green", 4813626, MapColor.COLOR_LIGHT_GREEN),
   LIME(5, "lime", 4098090, MapColor.COLOR_LIGHT_GREEN),
   GREEN(13, "green", 1733943, MapColor.COLOR_GREEN),
   PINE_GREEN(21, "pine_green", 938801, MapColor.COLOR_GREEN),
   CYAN(9, "cyan", 1795415, MapColor.COLOR_CYAN, AllPaletteStoneTypes.VERIDIUM),
   SEA_GREEN(31, "sea_green", 2842213, MapColor.COLOR_CYAN),
   TURQUOISE(22, "turquoise", 1671807, MapColor.COLOR_CYAN),
   LIGHT_BLUE(3, "light_blue", 5285312, MapColor.COLOR_LIGHT_BLUE),
   BLUE(11, "blue", 4415614, MapColor.COLOR_BLUE, AllPaletteStoneTypes.ASURINE),
   ROYAL_BLUE(23, "royal_blue", 3619945, MapColor.COLOR_BLUE),
   PURPLE(10, "purple", 6766485, MapColor.COLOR_PURPLE),
   MAGENTA(2, "magenta", 11286131, MapColor.COLOR_MAGENTA),
   PINK(6, "pink", 14510485, MapColor.COLOR_PINK),
   WHITE(0, "white", 15132398, MapColor.SNOW, AllPaletteStoneTypes.CALCITE),
   DIORITE(24, "diorite", 12566724, MapColor.SNOW, AllPaletteStoneTypes.DIORITE),
   LIMESTONE(25, "limestone", 13749438, MapColor.COLOR_LIGHT_GRAY, AllPaletteStoneTypes.LIMESTONE),
   LIGHT_GRAY(8, "light_gray", 9934742, MapColor.COLOR_LIGHT_GRAY, AllPaletteStoneTypes.ANDESITE),
   TUFF(26, "tuff", 7763568, MapColor.COLOR_LIGHT_GRAY, AllPaletteStoneTypes.TUFF),
   GRAY(7, "gray", 5526613, MapColor.COLOR_GRAY, AllPaletteStoneTypes.DEEPSLATE),
   SCORCHIA(27, "scorchia", 2633775, MapColor.COLOR_GRAY, AllPaletteStoneTypes.SCORCHIA),
   BLACK(15, "black", 2631984, MapColor.COLOR_BLACK);

   private static final IntFunction<PalettesColor> BY_ID = ByIdMap.continuous(PalettesColor::getId, values(), OutOfBoundsStrategy.ZERO);
   public static final EnumCodec<PalettesColor> CODEC = StringRepresentable.fromEnum(PalettesColor::values);
   private final int id;
   @NotNull
   private final String name;
   private final int diffuseColor;
   @NotNull
   private final MapColor mapColor;
   @Nullable
   private final Supplier<Supplier<Block>> associatedBlock;

   PalettesColor(int id, @NotNull String name, int diffuseColor, @NotNull MapColor mapColor) {
      this(id, name, diffuseColor, mapColor, (Supplier<Supplier<Block>>)null);
   }

   PalettesColor(int id, @NotNull String name, int diffuseColor, @NotNull MapColor mapColor, @NotNull AllPaletteStoneTypes stoneType) {
      this(id, name, diffuseColor, mapColor, () -> () -> (Block)((BlockEntry)stoneType.getVariants().registeredBlocks.get(5)).get());
   }

   PalettesColor(int id, @NotNull String name, int diffuseColor, @NotNull MapColor mapColor, @Nullable Supplier<Supplier<Block>> associatedBlock) {
      this.id = id;
      this.name = name;
      this.diffuseColor = diffuseColor;
      this.mapColor = mapColor;
      this.associatedBlock = associatedBlock;
   }

   public boolean isMainSeries() {
      return this.id < 16;
   }

   public boolean isNetherite() {
      return this == NETHERITE;
   }

   @Nullable
   public DyeColor toDyeColor() {
      return this.isMainSeries() ? DyeColor.byId(this.id) : null;
   }

   @NotNull
   public DyeColor toDyeColor(@NotNull DyeColor fallback) {
      return this.isMainSeries() ? DyeColor.byId(this.id) : fallback;
   }

   public int getId() {
      return this.id;
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   public int getDiffuseColor() {
      return this.diffuseColor;
   }

   @NotNull
   public MapColor getMapColor() {
      return this.mapColor;
   }

   @Nullable
   public Block getAssociatedBlock() {
      return this.associatedBlock == null ? null : this.associatedBlock.get().get();
   }

   @NotNull
   public String getSerializedName() {
      return this.name;
   }

   @NotNull
   public String getPaintNameId() {
      return "fluid.railways.paint." + this.getSerializedName();
   }

   @NotNull
   public MutableComponent getPaintName() {
      return Component.translatable(this.getPaintNameId());
   }

   public static PalettesColor fromDyeColor(DyeColor dyeColor) {
      return byId(dyeColor.getId());
   }

   public static PalettesColor byId(int colorId) {
      return BY_ID.apply(colorId);
   }

   @Nullable
   @Contract("_,!null->!null;_,null->_")
   public static PalettesColor byName(String translationKey, @Nullable PalettesColor fallback) {
      PalettesColor palettesColor = (PalettesColor)CODEC.byName(translationKey);
      return palettesColor != null ? palettesColor : fallback;
   }

   static {
      if (Utils.isDevEnv()) {
         int[] counts = new int[values().length];

         for (PalettesColor color : values()) {
            counts[color.id]++;
         }

         for (int count : counts) {
            if (count != 1) {
               throw new IllegalStateException("Duplicate or missing id found in PalettesColor");
            }
         }
      }
   }
}

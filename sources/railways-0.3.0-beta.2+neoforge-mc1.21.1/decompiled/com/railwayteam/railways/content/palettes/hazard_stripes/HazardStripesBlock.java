package com.railwayteam.railways.content.palettes.hazard_stripes;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public abstract class HazardStripesBlock extends Block implements IWrenchable {
   protected final PalettesColor mainColor;
   protected final PalettesColor baseColor;

   public static NonNullFunction<Properties, HazardStripesBlock> create(boolean isAxial, PalettesColor mainColor, PalettesColor baseColor) {
      return isAxial ? axial(mainColor, baseColor) : directional(mainColor, baseColor);
   }

   public static NonNullFunction<Properties, HazardStripesBlock> axial(PalettesColor mainColor, PalettesColor baseColor) {
      return properties -> new AxialHazardStripesBlock(properties, mainColor, baseColor);
   }

   public static NonNullFunction<Properties, HazardStripesBlock> directional(PalettesColor mainColor, PalettesColor baseColor) {
      return properties -> new DirectionalHazardStripesBlock(properties, mainColor, baseColor);
   }

   public HazardStripesBlock(Properties properties, PalettesColor mainColor, PalettesColor baseColor) {
      super(properties);
      this.mainColor = mainColor;
      this.baseColor = baseColor;
   }

   public PalettesColor getMainColor() {
      return this.mainColor;
   }

   public PalettesColor getBaseColor() {
      return this.baseColor;
   }

   public abstract int getYRot(BlockState var1);
}

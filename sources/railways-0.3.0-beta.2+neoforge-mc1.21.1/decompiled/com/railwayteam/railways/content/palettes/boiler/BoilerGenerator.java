package com.railwayteam.railways.content.palettes.boiler;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.boiler.neoforge.BoilerGeneratorImpl;
import com.railwayteam.railways.registry.CRPalettes;
import com.simibubi.create.foundation.data.SpecialBlockStateGen;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class BoilerGenerator extends SpecialBlockStateGen {
   @NotNull
   protected final PalettesColor color;
   @Nullable
   protected final CRPalettes.Wrapping wrapping;

   protected BoilerGenerator(@NotNull PalettesColor color, @Nullable CRPalettes.Wrapping wrapping) {
      this.color = color;
      this.wrapping = wrapping;
   }

   public static BoilerGenerator create(@NotNull PalettesColor color, @Nullable CRPalettes.Wrapping wrapping) {
      return BoilerGeneratorImpl.create(color, wrapping);
   }

   protected int getXRotation(BlockState state) {
      return 0;
   }

   protected int getYRotation(BlockState state) {
      return 0;
   }
}

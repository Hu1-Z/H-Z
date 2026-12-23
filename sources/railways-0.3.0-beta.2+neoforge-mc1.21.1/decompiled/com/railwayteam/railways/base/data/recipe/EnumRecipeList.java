package com.railwayteam.railways.base.data.recipe;

import com.railwayteam.railways.base.EnumFilledList;
import com.railwayteam.railways.content.palettes.PalettesColor;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.NotNull;

public class EnumRecipeList<E extends Enum<E>> extends EnumFilledList<E, RailwaysRecipeProvider.GeneratedRecipe> {
   public EnumRecipeList(Class<E> clazz, Function<@NotNull E, RailwaysRecipeProvider.GeneratedRecipe> filler) {
      super(clazz, filler);
   }

   public static class DyedOnlyPalettesRecipeList extends EnumRecipeList.PalettesRecipeList {
      public DyedOnlyPalettesRecipeList(Function<@NotNull PalettesColor, RailwaysRecipeProvider.GeneratedRecipe> filler) {
         super(filler);
      }

      protected boolean filter(PalettesColor value) {
         return !value.isNetherite();
      }
   }

   public static class PalettesRecipeList extends EnumRecipeList<PalettesColor> {
      public PalettesRecipeList(Function<@NotNull PalettesColor, RailwaysRecipeProvider.GeneratedRecipe> filler) {
         super(PalettesColor.class, filler);
      }
   }

   public static class VanillaDyedOnlyPalettesRecipeList extends EnumRecipeList.PalettesRecipeList {
      public VanillaDyedOnlyPalettesRecipeList(BiFunction<PalettesColor, DyeColor, RailwaysRecipeProvider.GeneratedRecipe> filler) {
         super(c -> filler.apply(c, c.toDyeColor()));
      }

      protected boolean filter(PalettesColor value) {
         return value.isMainSeries();
      }
   }
}

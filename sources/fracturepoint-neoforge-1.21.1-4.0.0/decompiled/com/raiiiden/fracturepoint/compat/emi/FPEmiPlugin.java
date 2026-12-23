package com.raiiiden.fracturepoint.compat.emi;

import com.raiiiden.fracturepoint.init.FPBlocks;
import com.raiiiden.fracturepoint.init.FPMenus;
import com.raiiiden.fracturepoint.init.FPRecipes;
import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;

@EmiEntrypoint
public class FPEmiPlugin implements EmiPlugin {
   private final EmiRecipeCategory industrialPress = category(
      WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS, EmiStack.of((ItemLike)FPBlocks.INDUSTRIAL_PRESS.get())
   );
   private final EmiRecipeCategory ballisticsBench = category(
      WorkstationBlock.WorkstationKind.BALLISTICS_BENCH, EmiStack.of((ItemLike)FPBlocks.BALLISTICS_BENCH.get())
   );

   public void register(EmiRegistry registry) {
      registry.addCategory(this.industrialPress);
      registry.addCategory(this.ballisticsBench);
      registry.addWorkstation(this.industrialPress, EmiStack.of((ItemLike)FPBlocks.INDUSTRIAL_PRESS.get()));
      registry.addWorkstation(this.ballisticsBench, EmiStack.of((ItemLike)FPBlocks.BALLISTICS_BENCH.get()));

      for (RecipeHolder<WorkstationRecipe> recipe : registry.getRecipeManager().getAllRecipesFor((RecipeType)FPRecipes.INDUSTRIAL_PRESS_TYPE.get())) {
         registry.addRecipe(new WorkstationEmiRecipe(WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS, this.industrialPress, recipe));
      }

      for (RecipeHolder<WorkstationRecipe> recipe : registry.getRecipeManager().getAllRecipesFor((RecipeType)FPRecipes.BALLISTICS_BENCH_TYPE.get())) {
         registry.addRecipe(new WorkstationEmiRecipe(WorkstationBlock.WorkstationKind.BALLISTICS_BENCH, this.ballisticsBench, recipe));
      }

      registry.addRecipeHandler((MenuType)FPMenus.WORKSTATION.get(), new WorkstationEmiRecipeHandler());
   }

   private static EmiRecipeCategory category(WorkstationBlock.WorkstationKind kind, EmiStack icon) {
      return new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath("fracturepoint", kind.getName()), icon);
   }
}

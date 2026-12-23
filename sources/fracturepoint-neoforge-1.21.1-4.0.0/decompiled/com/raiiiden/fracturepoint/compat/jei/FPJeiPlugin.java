package com.raiiiden.fracturepoint.compat.jei;

import com.raiiiden.fracturepoint.init.FPBlocks;
import com.raiiiden.fracturepoint.init.FPMenus;
import com.raiiiden.fracturepoint.init.FPRecipes;
import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationMenu;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ItemLike;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.NotNull;

@JeiPlugin
public class FPJeiPlugin implements IModPlugin {
   private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("fracturepoint", "jei_plugin");
   public static final RecipeType<WorkstationRecipe> INDUSTRIAL_PRESS = RecipeType.create("fracturepoint", "industrial_press", WorkstationRecipe.class);
   public static final RecipeType<WorkstationRecipe> BALLISTICS_BENCH = RecipeType.create("fracturepoint", "ballistics_bench", WorkstationRecipe.class);

   @NotNull
   public ResourceLocation getPluginUid() {
      return ID;
   }

   public void registerCategories(IRecipeCategoryRegistration registration) {
      if (!useNativeEmiIntegration()) {
         IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
         registration.addRecipeCategories(
            new IRecipeCategory[]{
               new WorkstationRecipeCategory(
                  WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS, INDUSTRIAL_PRESS, guiHelper, (ItemLike)FPBlocks.INDUSTRIAL_PRESS.get()
               ),
               new WorkstationRecipeCategory(
                  WorkstationBlock.WorkstationKind.BALLISTICS_BENCH, BALLISTICS_BENCH, guiHelper, (ItemLike)FPBlocks.BALLISTICS_BENCH.get()
               )
            }
         );
      }
   }

   public void registerRecipes(IRecipeRegistration registration) {
      if (!useNativeEmiIntegration()) {
         ClientLevel level = Minecraft.getInstance().level;
         if (level != null) {
            RecipeManager recipes = level.getRecipeManager();
            registration.addRecipes(
               INDUSTRIAL_PRESS,
               recipes.getAllRecipesFor((net.minecraft.world.item.crafting.RecipeType)FPRecipes.INDUSTRIAL_PRESS_TYPE.get())
                  .stream()
                  .map(RecipeHolder::value)
                  .toList()
            );
            registration.addRecipes(
               BALLISTICS_BENCH,
               recipes.getAllRecipesFor((net.minecraft.world.item.crafting.RecipeType)FPRecipes.BALLISTICS_BENCH_TYPE.get())
                  .stream()
                  .map(RecipeHolder::value)
                  .toList()
            );
         }
      }
   }

   public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
      if (!useNativeEmiIntegration()) {
         registration.addRecipeCatalyst((ItemLike)FPBlocks.INDUSTRIAL_PRESS.get(), new RecipeType[]{INDUSTRIAL_PRESS});
         registration.addRecipeCatalyst((ItemLike)FPBlocks.BALLISTICS_BENCH.get(), new RecipeType[]{BALLISTICS_BENCH});
      }
   }

   public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
      if (!useNativeEmiIntegration()) {
         for (WorkstationBlock.WorkstationKind kind : WorkstationBlock.WorkstationKind.values()) {
            RecipeType<WorkstationRecipe> type = kind == WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS ? INDUSTRIAL_PRESS : BALLISTICS_BENCH;
            registration.addRecipeTransferHandler(WorkstationMenu.class, (MenuType)FPMenus.WORKSTATION.get(), type, 0, kind.inputSlots(), kind.totalSlots(), 36);
         }
      }
   }

   private static boolean useNativeEmiIntegration() {
      return ModList.get().isLoaded("emi");
   }
}

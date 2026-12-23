package com.raiiiden.fracturepoint.compat.rei;

import com.raiiiden.fracturepoint.init.FPBlocks;
import com.raiiiden.fracturepoint.init.FPRecipes;
import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandlerRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.forge.REIPluginClient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;

@REIPluginClient
public class FPReiPlugin implements REIClientPlugin {
   public static final CategoryIdentifier<WorkstationReiDisplay> INDUSTRIAL_PRESS = CategoryIdentifier.of("fracturepoint", "industrial_press");
   public static final CategoryIdentifier<WorkstationReiDisplay> BALLISTICS_BENCH = CategoryIdentifier.of("fracturepoint", "ballistics_bench");

   public void registerCategories(CategoryRegistry registry) {
      registry.add(
         new WorkstationReiCategory(
            WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS, INDUSTRIAL_PRESS, EntryStacks.of((ItemLike)FPBlocks.INDUSTRIAL_PRESS.get())
         )
      );
      registry.add(
         new WorkstationReiCategory(
            WorkstationBlock.WorkstationKind.BALLISTICS_BENCH, BALLISTICS_BENCH, EntryStacks.of((ItemLike)FPBlocks.BALLISTICS_BENCH.get())
         )
      );
      registry.addWorkstations(INDUSTRIAL_PRESS, new EntryStack[]{EntryStacks.of((ItemLike)FPBlocks.INDUSTRIAL_PRESS.get())});
      registry.addWorkstations(BALLISTICS_BENCH, new EntryStack[]{EntryStacks.of((ItemLike)FPBlocks.BALLISTICS_BENCH.get())});
   }

   public void registerDisplays(DisplayRegistry registry) {
      registry.registerRecipeFiller(
         WorkstationRecipe.class,
         (RecipeType)FPRecipes.INDUSTRIAL_PRESS_TYPE.get(),
         recipe -> new WorkstationReiDisplay(WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS, INDUSTRIAL_PRESS, recipe)
      );
      registry.registerRecipeFiller(
         WorkstationRecipe.class,
         (RecipeType)FPRecipes.BALLISTICS_BENCH_TYPE.get(),
         recipe -> new WorkstationReiDisplay(WorkstationBlock.WorkstationKind.BALLISTICS_BENCH, BALLISTICS_BENCH, recipe)
      );
   }

   public void registerTransferHandlers(TransferHandlerRegistry registry) {
      registry.register(new WorkstationReiTransferHandler(WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS, INDUSTRIAL_PRESS));
      registry.register(new WorkstationReiTransferHandler(WorkstationBlock.WorkstationKind.BALLISTICS_BENCH, BALLISTICS_BENCH));
   }
}

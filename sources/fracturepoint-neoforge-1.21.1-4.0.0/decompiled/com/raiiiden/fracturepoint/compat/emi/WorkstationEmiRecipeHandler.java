package com.raiiiden.fracturepoint.compat.emi;

import com.raiiiden.fracturepoint.workstation.WorkstationMenu;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.inventory.Slot;

public class WorkstationEmiRecipeHandler implements StandardRecipeHandler<WorkstationMenu> {
   public List<Slot> getInputSources(WorkstationMenu menu) {
      List<Slot> slots = new ArrayList<>();
      slots.addAll(this.getCraftingSlots(menu));
      slots.addAll(menu.slots.subList(menu.getKind().totalSlots(), menu.slots.size()));
      return slots;
   }

   public List<Slot> getCraftingSlots(WorkstationMenu menu) {
      return menu.slots.subList(0, menu.getKind().inputSlots());
   }

   public Slot getOutputSlot(WorkstationMenu menu) {
      return menu.getSlot(menu.getKind().outputSlot());
   }

   public boolean supportsRecipe(EmiRecipe recipe) {
      return recipe instanceof WorkstationEmiRecipe;
   }

   public boolean canCraft(EmiRecipe recipe, EmiCraftContext<WorkstationMenu> context) {
      return matchesOpenWorkstation(recipe, context) && super.canCraft(recipe, context);
   }

   public boolean craft(EmiRecipe recipe, EmiCraftContext<WorkstationMenu> context) {
      return matchesOpenWorkstation(recipe, context) && super.craft(recipe, context);
   }

   private static boolean matchesOpenWorkstation(EmiRecipe recipe, EmiCraftContext<WorkstationMenu> context) {
      return recipe instanceof WorkstationEmiRecipe workstationRecipe && workstationRecipe.kind() == ((WorkstationMenu)context.getScreenHandler()).getKind();
   }
}

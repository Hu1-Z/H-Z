package top.cnpcplus.anvil;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import top.cnpcplus.anvil.client.AnvilClientData;
import top.cnpcplus.craftingview.RecipeAvailability;

public final class AnvilCraftHandler {
   public static final int EXP_MIN = -32767;
   public static final int EXP_MAX = 32767;

   private AnvilCraftHandler() {
   }

   @SubscribeEvent
   public static void onAnvilUpdate(AnvilUpdateEvent event) {
      Player player = event.getPlayer();
      if (player != null) {
         ItemStack left = event.getLeft();
         ItemStack right = event.getRight();
         if (!left.isEmpty() && !right.isEmpty()) {
            List<AnvilRecipeData> list = player.level().isClientSide() ? AnvilClientData.get() : AnvilRecipeRegistry.list(player.level().registryAccess());
            if (!list.isEmpty()) {
               for (AnvilRecipeData d : list) {
                  if (!d.result.isEmpty()
                     && !d.inputA.isEmpty()
                     && !d.inputB.isEmpty()
                     && (
                        matchesSlot(d.inputA, left, d.nameOnly) && matchesSlot(d.inputB, right, d.nameOnly)
                           || d.shapeless && matchesSlot(d.inputA, right, d.nameOnly) && matchesSlot(d.inputB, left, d.nameOnly)
                     )) {
                     if (!RecipeAvailability.allows(d.availability, player)) {
                        event.setCanceled(true);
                        return;
                     } else {
                        event.setOutput(d.result.copy());
                        event.setCost(Math.max(-32767, Math.min(32767, d.expCost)));
                        event.setMaterialCost(1);
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean matchesSlot(ItemStack recipe, ItemStack stack, boolean nameOnly) {
      return !nameOnly
         ? ItemStack.isSameItemSameComponents(recipe, stack)
         : stack.is(recipe.getItem()) && stack.getHoverName().getString().equals(recipe.getHoverName().getString());
   }
}

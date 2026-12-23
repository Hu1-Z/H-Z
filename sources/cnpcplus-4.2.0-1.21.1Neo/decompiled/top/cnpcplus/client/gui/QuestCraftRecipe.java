package top.cnpcplus.client.gui;

import java.util.List;
import net.minecraft.world.item.ItemStack;

record QuestCraftRecipe(
   String station,
   String id,
   String name,
   ItemStack output,
   List<ItemStack> inputs,
   int columns,
   int rows,
   List<ItemStack> previewOutputs,
   boolean genericFuelAllowed
) {
   QuestCraftRecipe(String station, String id, String name, ItemStack output, List<ItemStack> inputs, int columns, int rows, List<ItemStack> previewOutputs) {
      this(station, id, name, output, inputs, columns, rows, previewOutputs, false);
   }

   QuestCraftRecipe(String station, String id, String name, ItemStack output, List<ItemStack> inputs, int columns, int rows) {
      this(station, id, name, output, inputs, columns, rows, List.of(output), false);
   }

   QuestCraftRecipe(String station, String id, String name, ItemStack output, List<ItemStack> inputs) {
      this(station, id, name, output, inputs, defaultColumns(station), defaultRows(station));
   }

   QuestCraftRecipe(String station, String id, String name, List<ItemStack> outputs, List<ItemStack> inputs, int columns, int rows) {
      this(station, id, name, outputs.stream().filter(stack -> !stack.isEmpty()).findFirst().orElse(ItemStack.EMPTY), inputs, columns, rows, outputs, false);
   }

   QuestCraftRecipe {
      output = output.copy();
      inputs = inputs.stream().<ItemStack>map(ItemStack::copy).toList();
      previewOutputs = previewOutputs.stream().<ItemStack>map(ItemStack::copy).toList();
   }

   ItemStack inputAt(int position) {
      int var10000;
      if (this.station.equals("brewing")) {
         switch (position) {
            case 1:
               var10000 = 3;
               break;
            case 2:
            default:
               var10000 = -1;
               break;
            case 3:
               var10000 = 0;
               break;
            case 4:
               var10000 = 1;
               break;
            case 5:
               var10000 = 2;
         }
      } else {
         var10000 = position;
      }

      int index = var10000;
      return index >= 0 && index < this.inputs.size() ? this.inputs.get(index) : ItemStack.EMPTY;
   }

   ItemStack previewOutputAt(int position) {
      return position >= 0 && position < this.previewOutputs.size() ? this.previewOutputs.get(position) : ItemStack.EMPTY;
   }

   private static int defaultColumns(String station) {
      return switch (station) {
         case "grindstone" -> 1;
         case "anvil" -> 2;
         case "smithing" -> 3;
         case "brewing" -> 3;
         case "drop" -> 2;
         default -> 1;
      };
   }

   private static int defaultRows(String station) {
      return !station.equals("brewing") && !station.equals("grindstone") && !station.equals("drop") ? 1 : 2;
   }
}

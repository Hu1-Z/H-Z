package signplates.compat;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import java.util.HashSet;
import net.minecraft.world.item.ItemStack;
import signplates.PlateAppearance;
import signplates.PlateStyle;
import signplates.init.SignPlatesModItems;
import signplates.item.SignPlateBlockItem;

@EmiEntrypoint
public final class PlateEmiPlugin implements EmiPlugin {
   public void register(EmiRegistry registry) {
      SignPlateBlockItem item = (SignPlateBlockItem)SignPlatesModItems.PLATE.get();
      registry.setDefaultComparison(item, Comparison.compareData(stackx -> PlateStyle.appearance(stackx.getItemStack())));
      HashSet<PlateAppearance> present = new HashSet<>();

      for (EmiStack stack : EmiApi.getIndexStacks()) {
         if (item.equals(stack.getKey())) {
            present.add(PlateStyle.appearance(stack.getItemStack()));
         }
      }

      for (ItemStack stack : PlateBrowserStacks.all()) {
         if (present.add(PlateStyle.appearance(stack))) {
            registry.addEmiStack(EmiStack.of(stack));
         }
      }
   }
}

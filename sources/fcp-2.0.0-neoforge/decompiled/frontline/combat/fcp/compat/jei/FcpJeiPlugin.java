package frontline.combat.fcp.compat.jei;

import frontline.combat.fcp.init.ModBlocks;
import frontline.combat.fcp.init.ModItems;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

@JeiPlugin
public class FcpJeiPlugin implements IModPlugin {
   public ResourceLocation getPluginUid() {
      return ResourceLocation.fromNamespaceAndPath("fcp", "jei");
   }

   public void onRuntimeAvailable(IJeiRuntime runtime) {
      runtime.getIngredientManager()
         .removeIngredientsAtRuntime(
            VanillaTypes.ITEM_STACK, List.of(new ItemStack((ItemLike)ModBlocks.REARM_STATION.get()), new ItemStack((ItemLike)ModItems.MINE.get()))
         );
   }
}

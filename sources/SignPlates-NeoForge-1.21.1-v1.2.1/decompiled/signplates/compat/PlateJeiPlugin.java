package signplates.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import signplates.PlateAppearance;
import signplates.PlateCatalog;
import signplates.PlateLayers;
import signplates.PlateStyle;
import signplates.init.SignPlatesModItems;

@JeiPlugin
public final class PlateJeiPlugin implements IModPlugin {
   public ResourceLocation getPluginUid() {
      return ResourceLocation.fromNamespaceAndPath("sign_plates", "designer");
   }

   public void registerItemSubtypes(ISubtypeRegistration registration) {
      registration.registerSubtypeInterpreter(
         (Item)SignPlatesModItems.PLATE.get(),
         new ISubtypeInterpreter<ItemStack>() {
            public Object getSubtypeData(ItemStack stack, UidContext context) {
               return PlateStyle.appearance(stack);
            }

            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
               PlateAppearance a = PlateStyle.appearance(stack);
               return PlateCatalog.SYMBOLS.get(a.symbol())
                  + "/"
                  + PlateLayers.FRAMES.get(a.frame()).id()
                  + "/"
                  + PlateLayers.BACKGROUNDS.get(a.background()).id()
                  + "/"
                  + a.tint().getSerializedName()
                  + "/"
                  + a.glow()
                  + "/"
                  + a.light();
            }
         }
      );
   }

   public void registerExtraIngredients(IExtraIngredientRegistration registration) {
      registration.addExtraItemStacks(PlateBrowserStacks.all());
   }
}

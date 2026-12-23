package net.mehvahdjukaar.supplementaries.integration;

import com.misterpemodder.shulkerboxtooltip.api.ShulkerBoxTooltipApi;
import com.misterpemodder.shulkerboxtooltip.api.provider.PreviewProviderRegistry;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.integration.platform.ShulkerBoxTooltipCompatImpl;
import net.mehvahdjukaar.supplementaries.integration.shulkerboxtooltip.LunchBasketPreviewProvider;
import net.mehvahdjukaar.supplementaries.integration.shulkerboxtooltip.SackPreviewProvider;
import net.mehvahdjukaar.supplementaries.integration.shulkerboxtooltip.SafePreviewProvider;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ShulkerBoxTooltipCompat implements ShulkerBoxTooltipApi {
   public static boolean hasPreviewProvider(ItemStack stack) {
      return ShulkerBoxTooltipApi.getPreviewProviderForStack(stack) != null;
   }

   public void registerProviders(PreviewProviderRegistry registry) {
      registry.register(Supplementaries.res("safe"), new SafePreviewProvider(), new Item[]{ModRegistry.SAFE_ITEM.get()});
      registry.register(Supplementaries.res("sack"), new SackPreviewProvider(), new Item[]{ModRegistry.SACK_ITEM.get()});
      registry.register(Supplementaries.res("lunch_basket"), new LunchBasketPreviewProvider(), new Item[]{ModRegistry.LUNCH_BASKET_ITEM.get()});
   }

   public static void setup() {
      ShulkerBoxTooltipCompatImpl.setup();
   }
}

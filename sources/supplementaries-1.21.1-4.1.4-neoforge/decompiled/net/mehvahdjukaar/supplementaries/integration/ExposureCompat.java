package net.mehvahdjukaar.supplementaries.integration;

import io.github.mortuusars.exposure.world.item.AlbumItem;
import io.github.mortuusars.exposure.world.item.PhotographItem;
import io.github.mortuusars.exposure.world.item.StackedPhotographsItem;
import io.github.mortuusars.exposure.world.item.component.album.AlbumPage;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ExposureCompat {
   public static boolean isPictureItem(Item item) {
      return item instanceof PhotographItem || item instanceof StackedPhotographsItem || item instanceof AlbumItem;
   }

   public static int getMaxPictureCount(ItemStack itemstack) {
      Item item = itemstack.getItem();
      if (item instanceof StackedPhotographsItem spi) {
         return spi.getPhotographs(itemstack).size();
      } else {
         return item instanceof AlbumItem ai
            ? (int)ai.getContent(itemstack).pages().stream().<ItemStack>map(AlbumPage::photograph).filter(p -> p.getItem() instanceof PhotographItem).count()
            : 1;
      }
   }
}

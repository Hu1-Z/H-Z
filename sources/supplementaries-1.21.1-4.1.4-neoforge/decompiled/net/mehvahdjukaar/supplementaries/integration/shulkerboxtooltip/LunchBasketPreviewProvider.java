package net.mehvahdjukaar.supplementaries.integration.shulkerboxtooltip;

import com.misterpemodder.shulkerboxtooltip.api.PreviewContext;
import com.misterpemodder.shulkerboxtooltip.api.provider.BlockEntityPreviewProvider;
import com.misterpemodder.shulkerboxtooltip.api.renderer.PreviewRenderer;
import net.mehvahdjukaar.supplementaries.common.block.tiles.LunchBoxBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public final class LunchBasketPreviewProvider extends BlockEntityPreviewProvider {
   @OnlyIn(Dist.CLIENT)
   private static PreviewRenderer renderer;

   public LunchBasketPreviewProvider() {
      super(LunchBoxBlockTile.getUnlockedSlots(), true);
   }

   public int getInventoryMaxSize(PreviewContext context) {
      return LunchBoxBlockTile.getUnlockedSlots();
   }

   @OnlyIn(Dist.CLIENT)
   public PreviewRenderer getRenderer() {
      if (renderer == null) {
         renderer = new VariableSizePreviewRenderer(LunchBoxBlockTile::getUnlockedSlots, ModTextures.LUNCH_BASKET_GUI_TEXTURE);
      }

      return renderer;
   }
}

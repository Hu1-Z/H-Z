package net.mehvahdjukaar.supplementaries.integration.create;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.minecraft.network.chat.MutableComponent;

public class ItemDisplayDisplaySource extends SingleLineDisplaySource {
   protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
      MutableComponent combined = EMPTY_LINE.copy();
      if (context.getSourceBlockEntity() instanceof ItemDisplayTile te && !te.isEmpty()) {
         combined = combined.append(te.getDisplayedItem().getHoverName());
      }

      return combined;
   }

   public int getPassiveRefreshTicks() {
      return 20;
   }

   protected String getTranslationKey() {
      return "item_name";
   }

   protected boolean allowsLabeling(DisplayLinkContext context) {
      return true;
   }

   protected String getFlapDisplayLayoutName(DisplayLinkContext context) {
      return "Number";
   }
}

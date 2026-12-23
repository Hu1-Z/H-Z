package net.mehvahdjukaar.supplementaries.integration.create;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.content.trains.display.FlapDisplaySection;
import net.mehvahdjukaar.supplementaries.common.block.tiles.NoticeBoardBlockTile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.network.Filterable;

public class NoticeBoardDisplaySource extends SingleLineDisplaySource {
   protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
      if (context.getSourceBlockEntity() instanceof NoticeBoardBlockTile tile) {
         tile.updateText();
         Filterable<String> text = tile.getText();
         if (text != null) {
            return Component.literal((String)text.get(false));
         }
      }

      return Component.empty();
   }

   protected boolean allowsLabeling(DisplayLinkContext context) {
      return false;
   }

   protected String getFlapDisplayLayoutName(DisplayLinkContext context) {
      return "Instant";
   }

   protected FlapDisplaySection createSectionForValue(DisplayLinkContext context, int size) {
      return new FlapDisplaySection(size * 7.0F, "instant", false, false);
   }

   protected String getTranslationKey() {
      return "notice_board";
   }
}

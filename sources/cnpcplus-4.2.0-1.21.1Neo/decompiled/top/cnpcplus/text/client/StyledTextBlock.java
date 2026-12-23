package top.cnpcplus.text.client;

import net.minecraft.commands.CommandSourceStack;
import noppes.npcs.client.TextBlockClient;
import top.cnpcplus.text.StyledText;

public final class StyledTextBlock extends TextBlockClient {
   public StyledTextBlock(String name, StyledText value, int width, int color, Object... obs) {
      super(name, "", width, color, new Object[0]);
      this.lines.clear();

      for (StyledText.Line line : StyledTextRender.lines(StyledTextRender.format(value, obs), width, false)) {
         this.lines.add(line.component());
      }
   }

   public StyledTextBlock(CommandSourceStack sender, StyledText value, int width, int color, Object... obs) {
      super(sender, "", width, color, new Object[0]);
      this.lines.clear();

      for (StyledText.Line line : StyledTextRender.lines(StyledTextRender.format(value, obs), width, false)) {
         this.lines.add(line.component());
      }
   }

   public StyledTextBlock(StyledText value, int width, boolean mcFont, Object... obs) {
      super("", width, mcFont, new Object[0]);
      this.lines.clear();

      for (StyledText.Line line : StyledTextRender.lines(StyledTextRender.format(value, obs), width, mcFont)) {
         this.lines.add(line.component());
      }
   }
}

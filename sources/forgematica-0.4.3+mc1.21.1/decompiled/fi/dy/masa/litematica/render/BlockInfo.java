package fi.dy.masa.litematica.render;

import fi.dy.masa.litematica.util.ItemUtils;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.game.BlockUtils;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class BlockInfo {
   private final String title;
   private final BlockState state;
   private final ItemStack stack;
   private final String blockRegistryName;
   private final String stackName;
   private final List<String> props;
   private final int totalWidth;
   private final int totalHeight;
   private boolean useBackgroundMask = false;

   public BlockInfo(BlockState state, String titleKey) {
      String pre = GuiBase.TXT_WHITE + GuiBase.TXT_BOLD;
      this.title = pre + StringUtils.translate(titleKey, new Object[0]) + GuiBase.TXT_RST;
      this.state = state;
      this.stack = ItemUtils.getItemForState(this.state);
      ResourceLocation rl = BuiltInRegistries.BLOCK.getKey(this.state.getBlock());
      this.blockRegistryName = rl.toString();
      this.stackName = this.stack.getHoverName().getString();
      int w = StringUtils.getStringWidth(this.stackName) + 20;
      w = Math.max(w, StringUtils.getStringWidth(this.blockRegistryName));
      w = Math.max(w, StringUtils.getStringWidth(this.title));
      this.props = BlockUtils.getFormattedBlockStateProperties(this.state, " = ");
      this.totalWidth = w + 40;
      this.totalHeight = this.props.size() * (StringUtils.getFontHeight() + 2) + 60;
   }

   public int getTotalWidth() {
      return this.totalWidth;
   }

   public int getTotalHeight() {
      return this.totalHeight;
   }

   public void toggleUseBackgroundMask(boolean toggle) {
      this.useBackgroundMask = toggle;
   }

   public void render(int x, int y, Minecraft mc, GuiGraphics drawContext) {
      if (this.state != null) {
         fi.dy.masa.malilib.render.RenderUtils.drawOutlinedBox(x, y, this.totalWidth, this.totalHeight, -16777216, -6710887);
         Font textRenderer = mc.font;
         int x1 = x + 10;
         y += 4;
         drawContext.drawString(textRenderer, this.title, x1, y, -1, false);
         y += 12;
         fi.dy.masa.malilib.render.RenderUtils.enableDiffuseLightingGui3D();
         fi.dy.masa.malilib.render.RenderUtils.drawRect(x1, y, 16, 16, 553648127);
         drawContext.renderItem(this.stack, x1, y);
         drawContext.renderItemDecorations(textRenderer, this.stack, x1, y);
         fi.dy.masa.malilib.render.RenderUtils.disableDiffuseLighting();
         drawContext.drawString(textRenderer, this.stackName, x1 + 20, y + 4, -1, false);
         y += 20;
         drawContext.drawString(textRenderer, this.blockRegistryName, x1, y, -12558081, false);
         y += 9 + 4;
         fi.dy.masa.malilib.render.RenderUtils.renderText(x1, y, -5197648, this.props, drawContext);
      }
   }
}

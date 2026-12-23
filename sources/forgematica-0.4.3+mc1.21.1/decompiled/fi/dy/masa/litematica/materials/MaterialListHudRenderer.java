package fi.dy.masa.litematica.materials;

import com.mojang.blaze3d.vertex.PoseStack;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.mixin.screen.IMixinHandledScreen;
import fi.dy.masa.litematica.render.infohud.IInfoHudRenderer;
import fi.dy.masa.litematica.render.infohud.RenderPhase;
import fi.dy.masa.litematica.util.RayTraceUtils;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.malilib.config.HudAlignment;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.Color4f;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.InventoryUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class MaterialListHudRenderer implements IInfoHudRenderer {
   protected static BlockState lastLookedAtBlock = Blocks.AIR.defaultBlockState();
   protected static ItemStack lastLookedAtBlocksItem = ItemStack.EMPTY;
   protected final MaterialListBase materialList;
   protected final MaterialListSorter sorter;
   protected boolean shouldRender;
   protected long lastUpdateTime;

   public MaterialListHudRenderer(MaterialListBase materialList) {
      this.materialList = materialList;
      this.sorter = new MaterialListSorter(materialList);
   }

   @Override
   public boolean getShouldRenderText(RenderPhase phase) {
      return false;
   }

   @Override
   public boolean getShouldRenderCustom() {
      return this.shouldRender;
   }

   @Override
   public boolean shouldRenderInGuis() {
      return Configs.Generic.RENDER_MATERIALS_IN_GUI.getBooleanValue();
   }

   public void toggleShouldRender() {
      this.shouldRender = !this.shouldRender;
   }

   @Override
   public List<String> getText(RenderPhase phase) {
      return Collections.emptyList();
   }

   @Override
   public int render(int xOffset, int yOffset, HudAlignment alignment, GuiGraphics drawContext) {
      Minecraft mc = Minecraft.getInstance();
      long currentTime = System.currentTimeMillis();
      List<MaterialListEntry> list;
      if (currentTime - this.lastUpdateTime > 2000L) {
         MaterialListUtils.updateAvailableCounts(this.materialList.getMaterialsAll(), mc.player);
         list = this.materialList.getMaterialsMissingOnly(true);
         Collections.sort(list, this.sorter);
         this.lastUpdateTime = currentTime;
      } else {
         list = this.materialList.getMaterialsMissingOnly(false);
      }

      if (list.size() == 0) {
         return 0;
      }

      Font font = mc.font;
      double scale = Configs.InfoOverlays.MATERIAL_LIST_HUD_SCALE.getDoubleValue();
      int maxLines = Configs.InfoOverlays.MATERIAL_LIST_HUD_MAX_LINES.getIntegerValue();
      int bgMargin = 2;
      int lineHeight = 16;
      int contentHeight = Math.min(list.size(), maxLines) * lineHeight + bgMargin + 10;
      int maxTextLength = 0;
      int maxCountLength = 0;
      int posX = xOffset + bgMargin;
      int posY = yOffset + bgMargin;
      int bgColor = -1610612736;
      int textColor = -1;
      boolean useBackground = true;
      boolean useShadow = false;
      int size = Math.min(list.size(), maxLines);
      if (scale == 0.0) {
         return 0;
      }

      for (int i = 0; i < size; i++) {
         MaterialListEntry entry = list.get(i);
         maxTextLength = Math.max(maxTextLength, font.width(entry.getStack().getHoverName().getString()));
         int multiplier = this.materialList.getMultiplier();
         int count = multiplier == 1 ? entry.getCountMissing() - entry.getCountAvailable() : entry.getCountTotal();
         count *= multiplier;
         String strCount = GuiBase.TXT_RED + this.getFormattedCountString(count, entry.getStack().getMaxStackSize()) + GuiBase.TXT_RST;
         maxCountLength = Math.max(maxCountLength, font.width(strCount));
      }

      int maxLineLength = maxTextLength + maxCountLength + 30;
      switch (alignment) {
         case TOP_RIGHT:
         case BOTTOM_RIGHT:
            posX = (int)(GuiUtils.getScaledWindowWidth() / scale - maxLineLength - xOffset - bgMargin);
            break;
         case CENTER:
            posX = (int)(GuiUtils.getScaledWindowWidth() / scale / 2.0 - maxLineLength / 2 - xOffset);
      }

      if (scale != 1.0 && scale != 0.0) {
         yOffset = (int)(yOffset / scale);
      }

      posY = RenderUtils.getHudPosY(posY, yOffset, contentHeight, scale, alignment);
      posY += RenderUtils.getHudOffsetForPotions(alignment, scale, mc.player);
      PoseStack matrixStack = drawContext.pose();
      if (scale != 1.0) {
         matrixStack.pushPose();
         matrixStack.scale((float)scale, (float)scale, (float)scale);
      }

      if (useBackground) {
         int x1 = posX - bgMargin;
         int y1 = posY - bgMargin;
         int x2 = x1 + maxLineLength + bgMargin * 2;
         int y2 = y1 + contentHeight + bgMargin;
         drawContext.fill(x1, y1, x2, y2, bgColor);
      }

      int x = posX;
      int y = posY + 12;
      RenderUtils.setupBlend();

      for (int i = 0; i < size; i++) {
         drawContext.renderItem(list.get(i).getStack(), x, y);
         y += lineHeight;
      }

      String title = GuiBase.TXT_BOLD + StringUtils.translate("litematica.gui.button.material_list", new Object[0]) + GuiBase.TXT_RST;
      drawContext.drawString(font, title, posX + 2, posY + 2, textColor, useShadow);
      int itemCountTextColor = Configs.Colors.MATERIAL_LIST_HUD_ITEM_COUNTS.getIntegerValue();
      x = posX + 18;
      y = posY + 16;

      for (int i = 0; i < size; i++) {
         MaterialListEntry entry = list.get(i);
         String text = entry.getStack().getHoverName().getString();
         int multiplier = this.materialList.getMultiplier();
         int count = multiplier == 1 ? entry.getCountMissing() - entry.getCountAvailable() : entry.getCountTotal();
         count *= multiplier;
         String strCount = this.getFormattedCountString(count, entry.getStack().getMaxStackSize());
         int cntLen = font.width(strCount);
         int cntPosX = posX + maxLineLength - cntLen - 2;
         drawContext.drawString(font, text, x, y, textColor, useShadow);
         drawContext.drawString(font, strCount, cntPosX, y, itemCountTextColor, useShadow);
         y += lineHeight;
      }

      if (scale != 1.0) {
         matrixStack.popPose();
      }

      return contentHeight + 4;
   }

   protected String getFormattedCountString(int count, int maxStackSize) {
      int stacks = count / maxStackSize;
      int remainder = count % maxStackSize;
      double boxCount = count / (27.0 * maxStackSize);
      if (count > maxStackSize) {
         if (boxCount >= 1.0) {
            return String.format("%d (%.2f %s)", count, boxCount, StringUtils.translate("litematica.gui.label.material_list.abbr.shulker_box", new Object[0]));
         } else {
            return remainder > 0
               ? String.format("%d (%d x %d + %d)", count, stacks, maxStackSize, remainder)
               : String.format("%d (%d x %d)", count, stacks, maxStackSize);
         }
      } else {
         return String.format("%d", count);
      }
   }

   public static void renderLookedAtBlockInInventory(AbstractContainerScreen<?> gui, Minecraft mc) {
      if (Configs.Generic.HIGHLIGHT_BLOCK_IN_INV.getBooleanValue()) {
         RayTraceUtils.RayTraceWrapper traceWrapper = RayTraceUtils.getGenericTrace(mc.level, mc.player, 10.0);
         if (traceWrapper != null && traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.SCHEMATIC_BLOCK) {
            BlockPos pos = traceWrapper.getBlockHitResult().getBlockPos();
            BlockState state = SchematicWorldHandler.getSchematicWorld().getBlockState(pos);
            if (state != lastLookedAtBlock) {
               lastLookedAtBlock = state;
               lastLookedAtBlocksItem = MaterialCache.getInstance().getRequiredBuildItemForState(state);
            }

            Color4f color = Configs.Colors.HIGHTLIGHT_BLOCK_IN_INV_COLOR.getColor();
            highlightSlotsWithItem(lastLookedAtBlocksItem, gui, color, mc);
         }
      }
   }

   public static void highlightSlotsWithItem(ItemStack referenceItem, AbstractContainerScreen<?> gui, Color4f color, Minecraft mc) {
      List<Slot> slots = gui.getMenu().slots;
      RenderUtils.setupBlend();
      int guiX = ((IMixinHandledScreen)gui).litematica_getX();
      int guiY = ((IMixinHandledScreen)gui).litematica_getY();

      for (Slot slot : slots) {
         if (slot.hasItem()
            && (
               InventoryUtils.areStacksEqualIgnoreNbt(slot.getItem(), referenceItem)
                  || fi.dy.masa.litematica.util.InventoryUtils.doesShulkerBoxContainItem(slot.getItem(), referenceItem)
                  || fi.dy.masa.litematica.util.InventoryUtils.doesBundleContainItem(slot.getItem(), referenceItem)
            )) {
            renderOutlinedBox(guiX + slot.x, guiY + slot.y, 16, 16, color.intValue, color.intValue | 0xFF000000, 1.0F);
         }
      }

      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void renderOutlinedBox(int x, int y, int width, int height, int colorBg, int colorBorder, float zLevel) {
      RenderUtils.drawRect(x + 1, y + 1, width - 2, height - 2, colorBg, zLevel);
      RenderUtils.drawOutline(x, y, width, height, 1, colorBorder, zLevel);
   }
}

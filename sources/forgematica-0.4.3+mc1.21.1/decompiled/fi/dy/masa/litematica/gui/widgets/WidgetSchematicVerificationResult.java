package fi.dy.masa.litematica.gui.widgets;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.gui.GuiSchematicVerifier;
import fi.dy.masa.litematica.gui.Icons;
import fi.dy.masa.litematica.schematic.verifier.SchematicVerifier;
import fi.dy.masa.litematica.util.ItemUtils;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntrySortable;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.PositionUtils;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.game.BlockUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import org.joml.Quaternionf;

public class WidgetSchematicVerificationResult extends WidgetListEntrySortable<GuiSchematicVerifier.BlockMismatchEntry> {
   private static final SingleThreadedRandomSource RAND = new SingleThreadedRandomSource(0L);
   public static final String HEADER_EXPECTED = "litematica.gui.label.schematic_verifier.expected";
   public static final String HEADER_FOUND = "litematica.gui.label.schematic_verifier.found";
   public static final String HEADER_COUNT = "litematica.gui.label.schematic_verifier.count";
   private static int maxNameLengthExpected;
   private static int maxNameLengthFound;
   private static int maxCountLength;
   private final BlockRenderDispatcher blockModelShapes;
   private final GuiSchematicVerifier guiSchematicVerifier;
   private final WidgetListSchematicVerificationResults listWidget;
   private final SchematicVerifier verifier;
   private final GuiSchematicVerifier.BlockMismatchEntry mismatchEntry;
   @Nullable
   private final String header1;
   @Nullable
   private final String header2;
   @Nullable
   private final String header3;
   @Nullable
   private final WidgetSchematicVerificationResult.BlockMismatchInfo mismatchInfo;
   private final int count;
   private final boolean isOdd;
   @Nullable
   private final ButtonGeneric buttonIgnore;

   public WidgetSchematicVerificationResult(
      int x,
      int y,
      int width,
      int height,
      boolean isOdd,
      WidgetListSchematicVerificationResults listWidget,
      GuiSchematicVerifier guiSchematicVerifier,
      GuiSchematicVerifier.BlockMismatchEntry entry,
      int listIndex
   ) {
      super(x, y, width, height, entry, listIndex);
      this.columnCount = 3;
      this.blockModelShapes = this.mc.getBlockRenderer();
      this.mismatchEntry = entry;
      this.guiSchematicVerifier = guiSchematicVerifier;
      this.listWidget = listWidget;
      this.verifier = guiSchematicVerifier.getPlacement().getSchematicVerifier();
      this.isOdd = isOdd;
      if (entry.header1 != null && entry.header2 != null) {
         this.header1 = entry.header1;
         this.header2 = entry.header2;
         this.header3 = GuiBase.TXT_BOLD + StringUtils.translate("litematica.gui.label.schematic_verifier.count", new Object[0]) + GuiBase.TXT_RST;
         this.mismatchInfo = null;
         this.count = 0;
         this.buttonIgnore = null;
      } else if (entry.header1 != null) {
         this.header1 = entry.header1;
         this.header2 = null;
         this.header3 = null;
         this.mismatchInfo = null;
         this.count = 0;
         this.buttonIgnore = null;
      } else {
         this.header1 = null;
         this.header2 = null;
         this.header3 = null;
         this.mismatchInfo = new WidgetSchematicVerificationResult.BlockMismatchInfo(entry.blockMismatch.stateExpected, entry.blockMismatch.stateFound);
         this.count = entry.blockMismatch.count;
         if (entry.mismatchType != SchematicVerifier.MismatchType.CORRECT_STATE) {
            this.buttonIgnore = this.createButton(this.x + this.width, y + 1, WidgetSchematicVerificationResult.ButtonListener.ButtonType.IGNORE_MISMATCH);
         } else {
            this.buttonIgnore = null;
         }
      }
   }

   public static void setMaxNameLengths(List<SchematicVerifier.BlockMismatch> mismatches) {
      maxNameLengthExpected = StringUtils.getStringWidth(
         GuiBase.TXT_BOLD + StringUtils.translate("litematica.gui.label.schematic_verifier.expected", new Object[0]) + GuiBase.TXT_RST
      );
      maxNameLengthFound = StringUtils.getStringWidth(
         GuiBase.TXT_BOLD + StringUtils.translate("litematica.gui.label.schematic_verifier.found", new Object[0]) + GuiBase.TXT_RST
      );
      maxCountLength = 7 * StringUtils.getStringWidth("8");

      for (SchematicVerifier.BlockMismatch entry : mismatches) {
         ItemStack stack = ItemUtils.getItemForState(entry.stateExpected);
         String name = WidgetSchematicVerificationResult.BlockMismatchInfo.getDisplayName(entry.stateExpected, stack);
         maxNameLengthExpected = Math.max(maxNameLengthExpected, StringUtils.getStringWidth(name));
         stack = ItemUtils.getItemForState(entry.stateFound);
         name = WidgetSchematicVerificationResult.BlockMismatchInfo.getDisplayName(entry.stateFound, stack);
         maxNameLengthFound = Math.max(maxNameLengthFound, StringUtils.getStringWidth(name));
      }

      maxCountLength = Math.max(
         maxCountLength,
         StringUtils.getStringWidth(GuiBase.TXT_BOLD + StringUtils.translate("litematica.gui.label.schematic_verifier.count", new Object[0]) + GuiBase.TXT_RST)
      );
   }

   private ButtonGeneric createButton(int x, int y, WidgetSchematicVerificationResult.ButtonListener.ButtonType type) {
      ButtonGeneric button = new ButtonGeneric(x, y, -1, true, type.getDisplayName(), new Object[0]);
      return (ButtonGeneric)this.addButton(button, new WidgetSchematicVerificationResult.ButtonListener(type, this.mismatchEntry, this.guiSchematicVerifier));
   }

   protected int getCurrentSortColumn() {
      return this.verifier.getSortCriteria().ordinal();
   }

   protected boolean getSortInReverse() {
      return this.verifier.getSortInReverse();
   }

   protected int getColumnPosX(int column) {
      int x1 = this.x + 4;
      int x2 = x1 + maxNameLengthExpected + 40;
      int x3 = x2 + maxNameLengthFound + 40;
      switch (column) {
         case 0:
            return x1;
         case 1:
            return x2;
         case 2:
            return x3;
         case 3:
            return x3 + maxCountLength + 20;
         default:
            return x1;
      }
   }

   protected boolean onMouseClickedImpl(int mouseX, int mouseY, int mouseButton) {
      if (super.onMouseClickedImpl(mouseX, mouseY, mouseButton)) {
         return true;
      }

      if (this.mismatchEntry.type != GuiSchematicVerifier.BlockMismatchEntry.Type.HEADER) {
         return false;
      }

      int column = this.getMouseOverColumn(mouseX, mouseY);
      switch (column) {
         case 0:
            this.verifier.setSortCriteria(SchematicVerifier.SortCriteria.NAME_EXPECTED);
            break;
         case 1:
            this.verifier.setSortCriteria(SchematicVerifier.SortCriteria.NAME_FOUND);
            break;
         case 2:
            this.verifier.setSortCriteria(SchematicVerifier.SortCriteria.COUNT);
            break;
         default:
            return false;
      }

      this.listWidget.refreshEntries();
      return true;
   }

   public boolean canSelectAt(int mouseX, int mouseY, int mouseButton) {
      return (this.buttonIgnore == null || mouseX < this.buttonIgnore.getX()) && super.canSelectAt(mouseX, mouseY, mouseButton);
   }

   protected boolean shouldRenderAsSelected() {
      if (this.mismatchEntry.type == GuiSchematicVerifier.BlockMismatchEntry.Type.CATEGORY_TITLE) {
         return this.verifier.isMismatchCategorySelected(this.mismatchEntry.mismatchType);
      } else {
         return this.mismatchEntry.type == GuiSchematicVerifier.BlockMismatchEntry.Type.DATA
            ? this.verifier.isMismatchEntrySelected(this.mismatchEntry.blockMismatch)
            : false;
      }
   }

   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      selected = this.shouldRenderAsSelected();
      int color = -1607454672;
      if (selected) {
         color = -1603243920;
      } else if (this.isMouseOver(mouseX, mouseY)) {
         color = -1605349296;
      } else if (this.isOdd) {
         color = -1609560048;
      }

      RenderUtils.drawRect(this.x, this.y, this.width, this.height, color);
      if (selected) {
         RenderUtils.drawOutline(this.x, this.y, this.width, this.height, -2039584);
      }

      int x1 = this.getColumnPosX(0);
      int x2 = this.getColumnPosX(1);
      int x3 = this.getColumnPosX(2);
      int y = this.y + 7;
      int var19 = -1;
      if (this.header1 != null && this.header2 != null) {
         this.drawString(x1, y, var19, this.header1, drawContext);
         this.drawString(x2, y, var19, this.header2, drawContext);
         this.drawString(x3, y, var19, this.header3, drawContext);
         this.renderColumnHeader(mouseX, mouseY, Icons.ARROW_DOWN, Icons.ARROW_UP);
      } else if (this.header1 != null) {
         this.drawString(this.x + 4, this.y + 7, var19, this.header1, drawContext);
      } else if (this.mismatchInfo != null
         && (this.mismatchEntry.mismatchType != SchematicVerifier.MismatchType.CORRECT_STATE || !this.mismatchEntry.blockMismatch.stateExpected.isAir())) {
         this.drawString(x1 + 20, y, var19, this.mismatchInfo.nameExpected, drawContext);
         if (this.mismatchEntry.mismatchType != SchematicVerifier.MismatchType.CORRECT_STATE) {
            this.drawString(x2 + 20, y, var19, this.mismatchInfo.nameFound, drawContext);
         }

         this.drawString(x3, y, var19, String.valueOf(this.count), drawContext);
         y = this.y + 3;
         RenderUtils.drawRect(x1, y, 16, 16, 553648127);
         boolean useBlockModelConfig = Configs.Visuals.SCHEMATIC_VERIFIER_BLOCK_MODELS.getBooleanValue();
         boolean hasModelExpected = this.mismatchInfo.stateExpected.getRenderShape() == RenderShape.MODEL;
         boolean hasModelFound = this.mismatchInfo.stateFound.getRenderShape() == RenderShape.MODEL;
         boolean isAirItemExpected = this.mismatchInfo.stackExpected.isEmpty();
         boolean isAirItemFound = this.mismatchInfo.stackFound.isEmpty();
         boolean useBlockModelExpected = hasModelExpected
            && (isAirItemExpected || useBlockModelConfig || this.mismatchInfo.stateExpected.getBlock() == Blocks.FLOWER_POT);
         boolean useBlockModelFound = hasModelFound && (isAirItemFound || useBlockModelConfig || this.mismatchInfo.stateFound.getBlock() == Blocks.FLOWER_POT);
         if (useBlockModelExpected) {
            BakedModel model = this.blockModelShapes.getBlockModel(this.mismatchInfo.stateExpected);
            renderModelInGui(x1, y, 1.0F, model, this.mismatchInfo.stateExpected, drawContext, this.mc);
         } else {
            drawContext.renderItem(this.mismatchInfo.stackExpected, x1, y);
            drawContext.renderItemDecorations(this.textRenderer, this.mismatchInfo.stackExpected, x1, y);
         }

         if (this.mismatchEntry.mismatchType != SchematicVerifier.MismatchType.CORRECT_STATE) {
            RenderUtils.drawRect(x2, y, 16, 16, 553648127);
            if (useBlockModelFound) {
               BakedModel model = this.blockModelShapes.getBlockModel(this.mismatchInfo.stateFound);
               renderModelInGui(x2, y, 1.0F, model, this.mismatchInfo.stateFound, drawContext, this.mc);
            } else {
               drawContext.renderItem(this.mismatchInfo.stackFound, x2, y);
               drawContext.renderItemDecorations(this.textRenderer, this.mismatchInfo.stackFound, x2, y);
            }
         }

         RenderSystem.disableBlend();
      }

      super.render(mouseX, mouseY, selected, drawContext);
   }

   public void postRenderHovered(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      if (this.mismatchInfo != null && this.buttonIgnore != null && mouseX < this.buttonIgnore.getX()) {
         PoseStack matrixStack = drawContext.pose();
         matrixStack.pushPose();
         matrixStack.translate(0.0F, 0.0F, 200.0F);
         int x = mouseX + 10;
         int y = mouseY;
         int width = this.mismatchInfo.getTotalWidth();
         int height = this.mismatchInfo.getTotalHeight();
         if (x + width > GuiUtils.getCurrentScreen().width) {
            x = mouseX - width - 10;
         }

         if (y + height > GuiUtils.getCurrentScreen().height) {
            y = mouseY - height - 2;
         }

         this.mismatchInfo.toggleUseBackgroundMask(true);
         this.mismatchInfo.render(x, y, this.mc, drawContext);
         matrixStack.popPose();
      }
   }

   public static void renderModelInGui(int x, int y, float z, BakedModel model, BlockState state, GuiGraphics drawContext, Minecraft mc) {
      PoseStack matrixStack = drawContext.pose();
      if (state.getBlock() != Blocks.AIR) {
         RenderUtils.bindTexture(InventoryMenu.BLOCK_ATLAS);
         mc.getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS).setFilter(false, false);
         RenderUtils.setupBlend();
         RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
         matrixStack.pushPose();
         matrixStack.translate(x + 8.0, y + 8.0, z + 100.0);
         matrixStack.scale(16.0F, -16.0F, 16.0F);
         Quaternionf rot = new Quaternionf().rotationXYZ((float) (Math.PI / 6), (float) (Math.PI * 5.0 / 4.0), 0.0F);
         matrixStack.mulPose(rot);
         matrixStack.scale(0.625F, 0.625F, 0.625F);
         matrixStack.translate(-0.5, -0.5, -0.5);
         renderModel(model, state, matrixStack);
         matrixStack.popPose();
      }
   }

   private static void renderModel(BakedModel model, BlockState state, PoseStack matrixStack) {
      if (!model.isCustomRenderer()) {
         BufferSource immediate = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
         VertexConsumer vertexConsumer = immediate.getBuffer(RenderType.translucent());
         Pose matrixEntry = matrixStack.last();
         int l = LightTexture.pack(15, 15);
         int[] light = new int[]{l, l, l, l};
         float[] brightness = new float[]{0.75F, 0.75F, 0.75F, 1.0F};
         RenderSystem.setShader(GameRenderer::getRendertypeTranslucentShader);
         Lighting.setupFor3DItems();

         for (Direction face : PositionUtils.ALL_DIRECTIONS) {
            RAND.setSeed(0L);
            renderQuads(model.getQuads(state, face, RAND), brightness, light, matrixEntry, vertexConsumer);
         }

         RAND.setSeed(0L);
         renderQuads(model.getQuads(state, null, RAND), brightness, light, matrixEntry, vertexConsumer);
         immediate.endBatch();
      }
   }

   private static void renderQuads(List<BakedQuad> quads, float[] brightness, int[] light, Pose matrixEntry, VertexConsumer vertexConsumer) {
      for (BakedQuad quad : quads) {
         renderQuad(quad, brightness, light, matrixEntry, vertexConsumer);
      }
   }

   private static void renderQuad(BakedQuad quad, float[] brightness, int[] light, Pose matrixEntry, VertexConsumer vertexConsumer) {
      vertexConsumer.putBulkData(matrixEntry, quad, brightness, 1.0F, 1.0F, 1.0F, 1.0F, light, OverlayTexture.NO_OVERLAY, true);
   }

   public static class BlockMismatchInfo {
      private final BlockState stateExpected;
      private final BlockState stateFound;
      private final ItemStack stackExpected;
      private final ItemStack stackFound;
      private final String blockRegistrynameExpected;
      private final String blockRegistrynameFound;
      private final String nameExpected;
      private final String nameFound;
      private final int totalWidth;
      private final int totalHeight;
      private final int columnWidthExpected;
      private boolean useBackgroundMask = false;

      public BlockMismatchInfo(BlockState stateExpected, BlockState stateFound) {
         this.stateExpected = stateExpected;
         this.stateFound = stateFound;
         this.stackExpected = ItemUtils.getItemForState(this.stateExpected);
         this.stackFound = ItemUtils.getItemForState(this.stateFound);
         Block blockExpected = this.stateExpected.getBlock();
         Block blockFound = this.stateFound.getBlock();
         ResourceLocation rl1 = BuiltInRegistries.BLOCK.getKey(blockExpected);
         ResourceLocation rl2 = BuiltInRegistries.BLOCK.getKey(blockFound);
         this.blockRegistrynameExpected = rl1 != null ? rl1.toString() : "<null>";
         this.blockRegistrynameFound = rl2 != null ? rl2.toString() : "<null>";
         this.nameExpected = getDisplayName(stateExpected, this.stackExpected);
         this.nameFound = getDisplayName(stateFound, this.stackFound);
         List<String> propsExpected = BlockUtils.getFormattedBlockStateProperties(this.stateExpected, " = ");
         List<String> propsFound = BlockUtils.getFormattedBlockStateProperties(this.stateFound, " = ");
         int w1 = Math.max(StringUtils.getStringWidth(this.nameExpected) + 20, StringUtils.getStringWidth(this.blockRegistrynameExpected));
         int w2 = Math.max(StringUtils.getStringWidth(this.nameFound) + 20, StringUtils.getStringWidth(this.blockRegistrynameFound));
         w1 = Math.max(w1, fi.dy.masa.litematica.render.RenderUtils.getMaxStringRenderLength(propsExpected));
         w2 = Math.max(w2, fi.dy.masa.litematica.render.RenderUtils.getMaxStringRenderLength(propsFound));
         this.columnWidthExpected = w1;
         this.totalWidth = this.columnWidthExpected + w2 + 40;
         this.totalHeight = Math.max(propsExpected.size(), propsFound.size()) * (StringUtils.getFontHeight() + 2) + 60;
      }

      public static String getDisplayName(BlockState state, ItemStack stack) {
         Block block = state.getBlock();
         String key = block.getDescriptionId() + ".name";
         String name = StringUtils.translate(key, new Object[0]);
         return !key.equals(name) ? name : stack.getHoverName().getString();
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
         if (this.stateExpected != null && this.stateFound != null) {
            PoseStack matrixStack = drawContext.pose();
            matrixStack.pushPose();
            RenderUtils.drawOutlinedBox(x, y, this.totalWidth, this.totalHeight, -16777216, -6710887);
            int x1 = x + 10;
            int x2 = x + this.columnWidthExpected + 30;
            y += 4;
            Font textRenderer = mc.font;
            String pre = GuiBase.TXT_WHITE + GuiBase.TXT_BOLD;
            String strExpected = pre + StringUtils.translate("litematica.gui.label.schematic_verifier.expected", new Object[0]) + GuiBase.TXT_RST;
            String strFound = pre + StringUtils.translate("litematica.gui.label.schematic_verifier.found", new Object[0]) + GuiBase.TXT_RST;
            drawContext.drawString(textRenderer, strExpected, x1, y, -1, false);
            drawContext.drawString(textRenderer, strFound, x2, y, -1, false);
            y += 12;
            boolean useBlockModelConfig = Configs.Visuals.SCHEMATIC_VERIFIER_BLOCK_MODELS.getBooleanValue();
            boolean hasModelExpected = this.stateExpected.getRenderShape() == RenderShape.MODEL;
            boolean hasModelFound = this.stateFound.getRenderShape() == RenderShape.MODEL;
            boolean isAirItemExpected = this.stackExpected.isEmpty();
            boolean isAirItemFound = this.stackFound.isEmpty();
            boolean useBlockModelExpected = hasModelExpected
               && (isAirItemExpected || useBlockModelConfig || this.stateExpected.getBlock() == Blocks.FLOWER_POT);
            boolean useBlockModelFound = hasModelFound && (isAirItemFound || useBlockModelConfig || this.stateFound.getBlock() == Blocks.FLOWER_POT);
            BlockRenderDispatcher blockModelShapes = mc.getBlockRenderer();
            RenderUtils.drawRect(x1, y, 16, 16, 1354809536);
            RenderUtils.drawRect(x2, y, 16, 16, 1354809536);
            int iconY = y;
            drawContext.drawString(textRenderer, this.nameExpected, x1 + 20, y + 4, -1, false);
            drawContext.drawString(textRenderer, this.nameFound, x2 + 20, y + 4, -1, false);
            y += 20;
            drawContext.drawString(textRenderer, this.blockRegistrynameExpected, x1, y, -12558081, false);
            drawContext.drawString(textRenderer, this.blockRegistrynameFound, x2, y, -12558081, false);
            y += StringUtils.getFontHeight() + 4;
            List<String> propsExpected = BlockUtils.getFormattedBlockStateProperties(this.stateExpected, " = ");
            List<String> propsFound = BlockUtils.getFormattedBlockStateProperties(this.stateFound, " = ");
            RenderUtils.renderText(x1, y, -5197648, propsExpected, drawContext);
            RenderUtils.renderText(x2, y, -5197648, propsFound, drawContext);
            if (useBlockModelExpected) {
               BakedModel model = blockModelShapes.getBlockModel(this.stateExpected);
               WidgetSchematicVerificationResult.renderModelInGui(x1, iconY, 1.0F, model, this.stateExpected, drawContext, mc);
            } else {
               drawContext.renderItem(this.stackExpected, x1, iconY);
               drawContext.renderItemDecorations(textRenderer, this.stackExpected, x1, iconY);
            }

            if (useBlockModelFound) {
               BakedModel model = blockModelShapes.getBlockModel(this.stateFound);
               WidgetSchematicVerificationResult.renderModelInGui(x2, iconY, 1.0F, model, this.stateFound, drawContext, mc);
            } else {
               drawContext.renderItem(this.stackFound, x2, iconY);
               drawContext.renderItemDecorations(textRenderer, this.stackFound, x2, iconY);
            }

            matrixStack.popPose();
         }
      }
   }

   private static class ButtonListener implements IButtonActionListener {
      private final WidgetSchematicVerificationResult.ButtonListener.ButtonType type;
      private final GuiSchematicVerifier guiSchematicVerifier;
      private final GuiSchematicVerifier.BlockMismatchEntry mismatchEntry;

      public ButtonListener(
         WidgetSchematicVerificationResult.ButtonListener.ButtonType type,
         GuiSchematicVerifier.BlockMismatchEntry mismatchEntry,
         GuiSchematicVerifier guiSchematicVerifier
      ) {
         this.type = type;
         this.mismatchEntry = mismatchEntry;
         this.guiSchematicVerifier = guiSchematicVerifier;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         if (this.type == WidgetSchematicVerificationResult.ButtonListener.ButtonType.IGNORE_MISMATCH) {
            this.guiSchematicVerifier.getPlacement().getSchematicVerifier().ignoreStateMismatch(this.mismatchEntry.blockMismatch);
            this.guiSchematicVerifier.initGui();
         }
      }

      public enum ButtonType {
         IGNORE_MISMATCH("litematica.gui.button.schematic_verifier.ignore");

         private final String translationKey;

         ButtonType(String translationKey) {
            this.translationKey = translationKey;
         }

         public String getDisplayName() {
            return StringUtils.translate(this.translationKey, new Object[0]);
         }
      }
   }
}

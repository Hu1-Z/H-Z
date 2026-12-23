package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Locale;
import net.mehvahdjukaar.moonlight.api.client.util.LOD;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil.RenderProperties;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.moonlight.api.util.math.ColorUtils;
import net.mehvahdjukaar.supplementaries.client.TextUtils;
import net.mehvahdjukaar.supplementaries.common.block.tiles.NoticeBoardBlockTile;
import net.mehvahdjukaar.supplementaries.common.network.ServerBoundRequestMapDataPacket;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.ExposureCompatClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.item.ComplexItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.joml.Matrix4f;

public class NoticeBoardBlockTileRenderer implements BlockEntityRenderer<NoticeBoardBlockTile> {
   private static final float PAPER_X_MARGIN = 0.1875F;
   private static final float PAPER_Y_MARGIN = 0.125F;
   private final ItemRenderer itemRenderer;
   private final MapRenderer mapRenderer;
   private final Font font;

   public NoticeBoardBlockTileRenderer(Context context) {
      Minecraft minecraft = Minecraft.getInstance();
      this.itemRenderer = minecraft.getItemRenderer();
      this.mapRenderer = minecraft.gameRenderer.getMapRenderer();
      this.font = context.getFont();
   }

   public static void renderNoticeBoardContent(
      MapRenderer mapRenderer,
      Font font,
      ItemRenderer itemRenderer,
      NoticeBoardBlockTile tile,
      PoseStack poseStack,
      MultiBufferSource buffer,
      int frontLight,
      int overlay,
      ItemStack stack,
      Direction dir,
      LOD lod
   ) {
      if (tile.isGlowing()) {
         frontLight = 15728880;
      }

      if (stack.getItem() instanceof ComplexItem) {
         renderMap(mapRenderer, tile, poseStack, buffer, frontLight, stack);
      } else {
         if (CompatHandler.EXPOSURE) {
            ResourceLocation text = ExposureCompatClient.getPictureTextureForRenderer(stack, tile.getPageIndex());
            if (text != null) {
               renderPicture(poseStack, buffer, frontLight, text);
               return;
            }
         }

         Filterable<String> text = tile.getText();
         if (text != null) {
            if (lod.isNearMed()) {
               renderText(font, tile, poseStack, buffer, frontLight, dir, lod, text);
            }
         } else {
            Material pattern = tile.getCachedPattern();
            if (pattern != null) {
               renderBannerPattern(tile, poseStack, buffer, frontLight, pattern);
            } else if (!tile.isNormalItem()) {
               renderNormalItem(itemRenderer, tile, poseStack, buffer, frontLight, overlay, stack);
            }
         }
      }
   }

   private static void renderNormalItem(
      ItemRenderer itemRenderer, NoticeBoardBlockTile tile, PoseStack poseStack, MultiBufferSource buffer, int frontLight, int overlay, ItemStack stack
   ) {
      BakedModel model = itemRenderer.getModel(stack, tile.getLevel(), null, 0);
      poseStack.translate(0.0, 0.0, 0.015675);
      poseStack.scale(-0.5F, 0.5F, -0.5F);
      itemRenderer.render(stack, ItemDisplayContext.FIXED, true, poseStack, buffer, frontLight, overlay, model);
   }

   private static void renderPicture(PoseStack poseStack, MultiBufferSource buffer, int frontLight, ResourceLocation text) {
      VertexConsumer builder = buffer.getBuffer(RenderType.text(text));
      int lu = VertexUtil.lightU(frontLight);
      int lv = VertexUtil.lightV(frontLight);
      poseStack.translate(0.0F, 0.0F, 0.008F);
      VertexUtil.addQuad(builder, poseStack, -0.5F, -0.5F, 0.5F, 0.5F, 1.0F, 0.0F, 0.0F, 1.0F, 255, 255, 255, 255, lu, lv);
   }

   private static void renderBannerPattern(NoticeBoardBlockTile tile, PoseStack poseStack, MultiBufferSource buffer, int frontLight, Material pattern) {
      VertexConsumer builder = pattern.buffer(buffer, RenderType::entityNoOutline);
      int i = tile.getDyeColor().getTextColor();
      float scale = 0.5F;
      int b = (int)(scale * ARGB32.blue(i));
      int g = (int)(scale * ARGB32.green(i));
      int r = (int)(scale * ARGB32.red(i));
      int lu = VertexUtil.lightU(frontLight);
      int lv = VertexUtil.lightV(frontLight);
      poseStack.translate(0.0F, 0.0F, 0.008F);
      VertexUtil.addQuad(builder, poseStack, -0.4375F, -0.4375F, 0.4375F, 0.4375F, 0.15625F, 0.0625F, 0.59375F, 0.9375F, r, g, b, 255, lu, lv);
   }

   private static void renderText(
      Font font, NoticeBoardBlockTile tile, PoseStack poseStack, MultiBufferSource buffer, int frontLight, Direction dir, LOD lod, Filterable<String> text
   ) {
      String page = (String)text.get(Minecraft.getInstance().isTextFilteringEnabled());
      poseStack.pushPose();
      poseStack.translate(0.0, 0.5, 0.008);
      if (MiscUtils.getFestivity().isAprilsFool()) {
         float d0 = ColorUtils.getShading(dir.step());
         TextUtils.renderBeeMovie(poseStack, buffer, frontLight, font, d0);
         poseStack.popPose();
      } else {
         String bookName = tile.getItem(0).getHoverName().getString().toLowerCase(Locale.ROOT);
         if (bookName.equals("credits")) {
            float d0 = ColorUtils.getShading(dir.step());
            TextUtils.renderCredits(poseStack, buffer, frontLight, font, d0);
            poseStack.popPose();
         } else {
            RenderProperties textProperties = tile.getTextHolder().computeRenderProperties(frontLight, dir.step(), lod::isVeryNear);
            if (tile.needsVisualUpdate()) {
               updateAndCacheLines(font, tile, page, textProperties);
            }

            List<FormattedCharSequence> rendererLines = tile.getCachedLines();
            float scale = tile.getFontScale();
            poseStack.scale(scale, -scale, scale);
            int numberOfLines = rendererLines.size();
            boolean centered = ClientConfigs.Blocks.NOTICE_BOARD_CENTERED_TEXT.get();
            boolean missingno = bookName.equals("missingno");

            for (int lin = 0; lin < numberOfLines; lin++) {
               FormattedCharSequence str = rendererLines.get(lin);
               float dx = centered ? -font.width(str) / 2.0F + 0.5F : -0.3125F / scale;
               float dy = (1.0F / scale - 8 * numberOfLines) / 2.0F + 0.5F;
               Matrix4f pose = poseStack.last().pose();
               if (missingno) {
                  font.drawInBatch("§ka", dx, dy + 8 * lin, textProperties.textColor(), false, pose, buffer, DisplayMode.NORMAL, 0, frontLight);
               } else if (textProperties.outline()) {
                  font.drawInBatch8xOutline(
                     str, dx, dy + 8 * lin, textProperties.textColor(), textProperties.darkenedColor(), pose, buffer, textProperties.light()
                  );
               } else {
                  font.drawInBatch(str, dx, dy + 8 * lin, textProperties.darkenedColor(), false, pose, buffer, DisplayMode.NORMAL, 0, textProperties.light());
               }
            }

            poseStack.popPose();
         }
      }
   }

   private static void renderMap(
      MapRenderer mapRenderer, NoticeBoardBlockTile tile, PoseStack poseStack, MultiBufferSource buffer, int frontLight, ItemStack stack
   ) {
      MapId mapId = (MapId)stack.get(DataComponents.MAP_ID);
      MapItemSavedData mapData = MapItem.getSavedData(mapId, tile.getLevel());
      if (mapData != null) {
         poseStack.pushPose();
         poseStack.translate(0.0, 0.0, 0.008);
         poseStack.scale(0.0078125F, -0.0078125F, -0.0078125F);
         poseStack.translate(-64.0, -64.0, 0.0);
         mapRenderer.render(poseStack, buffer, mapId, mapData, true, frontLight);
         poseStack.popPose();
      } else {
         NetworkHelper.sendToServer(new ServerBoundRequestMapDataPacket(tile.getBlockPos()));
      }
   }

   private static void updateAndCacheLines(Font font, NoticeBoardBlockTile tile, String page, RenderProperties textProperties) {
      float paperWidth = 0.625F;
      float paperHeight = 0.75F;
      MutableComponent var8;
      if (TextUtil.parseText(page, tile.getLevel().registryAccess()) instanceof MutableComponent mc) {
         var8 = mc.setStyle(textProperties.style());
      } else {
         var8 = Component.literal(page).setStyle(textProperties.style());
      }

      Pair<List<FormattedCharSequence>, Float> p = TextUtil.fitLinesToBox(font, var8, paperWidth, paperHeight);
      tile.setFontScale((Float)p.getSecond());
      tile.setCachedPageLines((List<FormattedCharSequence>)p.getFirst());
   }

   public int getFrontLight(Level world, BlockPos pos, Direction dir) {
      return LevelRenderer.getLightColor(world, pos.relative(dir));
   }

   public void render(NoticeBoardBlockTile tile, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int combinedLightIn, int overlay) {
      if (!tile.shouldSkipTileRenderer()) {
         Level level = tile.getLevel();
         if (level == null) {
            return;
         }

         ItemStack stack = tile.getDisplayedItem();
         if (stack.isEmpty()) {
            return;
         }

         Direction dir = tile.getDirection();
         float yaw = -dir.toYRot();
         BlockPos pos = tile.getBlockPos();
         LOD lod = LOD.at(tile);
         if (lod.isPlaneCulled(dir, 0.0F, 0.0F)) {
            return;
         }

         int frontLight = this.getFrontLight(level, pos, dir);
         poseStack.pushPose();
         poseStack.translate(0.5, 0.5, 0.5);
         poseStack.mulPose(RotHlpr.rot((int)yaw));
         poseStack.translate(0.0, 0.0, 0.5);
         renderNoticeBoardContent(this.mapRenderer, this.font, this.itemRenderer, tile, poseStack, buffer, frontLight, overlay, stack, dir, lod);
         poseStack.popPose();
      }
   }
}

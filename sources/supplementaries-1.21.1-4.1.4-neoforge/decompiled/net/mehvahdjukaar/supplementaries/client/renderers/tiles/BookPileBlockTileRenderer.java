package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.function.Function;
import net.mehvahdjukaar.moonlight.api.client.model.BakedQuadBuilder;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileHorizontalBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BookPileBlockTileRenderer implements BlockEntityRenderer<BookPileBlockTile> {
   public BookPileBlockTileRenderer(Context context) {
   }

   public static void renderBookPile(
      boolean horizontal,
      BookPileBlockTile.BooksList books,
      PoseStack matrixStack,
      Function<BookPileBlockTile.BookVisualData, VertexConsumer> bufferIn,
      int light,
      int overlay,
      BlockState state
   ) {
      if (horizontal) {
         renderHorizontal(books, state, matrixStack, bufferIn, light, overlay);
      } else {
         renderVertical(books, state, matrixStack, bufferIn, light, overlay);
      }
   }

   private static void renderHorizontal(
      BookPileBlockTile.BooksList visualBooks,
      BlockState state,
      PoseStack poseStack,
      Function<BookPileBlockTile.BookVisualData, VertexConsumer> buffer,
      int light,
      int overlay
   ) {
      int books = Math.min((Integer)state.getValue(BookPileBlock.BOOKS), visualBooks.size());
      Direction dir = (Direction)state.getValue(BookPileHorizontalBlock.FACING);
      poseStack.translate(0.5, 0.5, 0.5);
      poseStack.mulPose(RotHlpr.rot(dir));
      poseStack.translate(-0.5, -0.6875, -0.5);
      float angle = (float) (Math.PI / 16);
      switch (books) {
         case 1:
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(0));
            break;
         case 2:
            poseStack.translate(-0.1875F, 0.0F, 0.0F);
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(0));
            poseStack.translate(0.3125F, 0.0F, 0.0625F);
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(1), 0.0F, angle);
            break;
         case 3:
            poseStack.translate(-0.3125F, 0.0F, 0.0F);
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(0));
            poseStack.translate(0.25F, 0.0F, -0.0625F);
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(1));
            poseStack.translate(0.3125F, 0.0F, 0.0625F);
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(2), 0.0F, angle);
            break;
         case 4:
            poseStack.translate(-0.375F, 0.0F, 0.0F);
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(0));
            poseStack.translate(0.25F, 0.0F, -0.0625F);
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(1));
            poseStack.translate(0.25F, 0.0F, 0.0625F);
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(2));
            poseStack.translate(0.25F, 0.0F, -0.0625F);
            renderBook(poseStack, buffer, light, overlay, visualBooks.get(3));
      }
   }

   private static void renderVertical(
      BookPileBlockTile.BooksList booksList,
      BlockState state,
      PoseStack matrixStack,
      Function<BookPileBlockTile.BookVisualData, VertexConsumer> builder,
      int light,
      int overlay
   ) {
      int maxBooks = Math.min((Integer)state.getValue(BookPileBlock.BOOKS), booksList.size());
      matrixStack.translate(0.0F, -0.375F, 0.0F);
      float zRot = (float) (-Math.PI / 2);

      for (int i = 0; i < maxBooks; i++) {
         BookPileBlockTile.BookVisualData b = booksList.get(i);
         renderBook(matrixStack, builder, light, overlay, b, b.getAngle(), zRot);
         matrixStack.translate(0.0F, 0.25F, 0.0F);
      }
   }

   private static void renderBook(
      PoseStack poseStack, Function<BookPileBlockTile.BookVisualData, VertexConsumer> vertexBuilder, int light, int overlay, BookPileBlockTile.BookVisualData b
   ) {
      renderBook(poseStack, vertexBuilder, light, overlay, b, 0.0F, 0.0F);
   }

   private static void renderBook(
      PoseStack poseStack,
      Function<BookPileBlockTile.BookVisualData, VertexConsumer> vertexBuilder,
      int light,
      int overlay,
      BookPileBlockTile.BookVisualData b,
      float xRot,
      float zRot
   ) {
      VertexConsumer builder = vertexBuilder.apply(b);
      if (builder != null) {
         poseStack.pushPose();
         poseStack.translate(0.5, 0.5, 0.5);
         if (zRot != 0.0F) {
            poseStack.mulPose(Axis.ZP.rotation(zRot));
         }

         if (xRot != 0.0F) {
            poseStack.mulPose(Axis.XP.rotation(xRot));
         }

         poseStack.translate(-0.5, -0.3125, -0.5);
         Minecraft mc = Minecraft.getInstance();
         ModelManager modelManager = mc.getModelManager();
         ModelBlockRenderer renderer = mc.getBlockRenderer().getModelRenderer();
         BakedModel model = ClientHelper.getModel(modelManager, b.getModel());
         if (model != null) {
            renderer.renderModel(poseStack.last(), builder, null, model, 1.0F, 1.0F, 1.0F, light, overlay);
         } else {
            Supplementaries.error("Book model not found");
         }

         poseStack.popPose();
         if (builder instanceof BakedQuadBuilder ac) {
            try {
               ac.close();
            } catch (Exception e) {
               Supplementaries.error();
            }
         }
      }
   }

   public boolean shouldRender(BookPileBlockTile blockEntity, Vec3 cameraPos) {
      return ClientConfigs.Tweaks.BOOK_GLINT.get();
   }

   public void render(BookPileBlockTile tile, float partialTicks, PoseStack matrixStack, MultiBufferSource bufferIn, int light, int overlay) {
      BlockState state = tile.getBlockState();
      renderBookPile(tile.horizontal, tile.booksVisuals, matrixStack, v -> v.getBuilder(bufferIn), light, overlay, state);
   }
}

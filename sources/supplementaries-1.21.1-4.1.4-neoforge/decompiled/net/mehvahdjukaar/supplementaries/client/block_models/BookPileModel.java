package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.mehvahdjukaar.moonlight.api.client.model.BakedQuadBuilder;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBakedModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.supplementaries.client.DummySprite;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.BookPileBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileHorizontalBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BookPileModel implements CustomBakedModel {
   public BookPileModel(ModelState transform, Function<Material, TextureAtlasSprite> spriteGetter) {
   }

   public List<BakedQuad> getBlockQuads(BlockState state, Direction direction, RandomSource randomSource, RenderType renderType, ExtraModelData extraModelData) {
      if (direction != null) {
         return List.of();
      }

      List<BakedQuad> quads = new ArrayList<>();
      BookPileBlockTile.BooksList books = (BookPileBlockTile.BooksList)extraModelData.get(BookPileBlockTile.BOOKS_KEY);
      if (books != null) {
         BookPileBlockTileRenderer.renderBookPile(state.getBlock() instanceof BookPileHorizontalBlock, books, new PoseStack(), b -> {
            BakedQuadBuilder builder = BakedQuadBuilder.create(DummySprite.INSTANCE, quads::add);
            builder.setAutoDirection();
            return builder;
         }, 0, OverlayTexture.NO_OVERLAY, state);
      }

      return quads;
   }

   public TextureAtlasSprite getBlockParticle(ExtraModelData extraModelData) {
      return Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getBlockModel(Blocks.BOOKSHELF.defaultBlockState()).getParticleIcon();
   }

   public boolean useAmbientOcclusion() {
      return true;
   }

   public boolean isGui3d() {
      return false;
   }

   public boolean usesBlockLight() {
      return false;
   }

   public boolean isCustomRenderer() {
      return true;
   }

   public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
   }

   public ItemTransforms getTransforms() {
      return ItemTransforms.NO_TRANSFORMS;
   }
}

package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.mehvahdjukaar.moonlight.api.client.model.BakedQuadBuilder;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBakedModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.DummySprite;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.BuntingBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BuntingBlockTile;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;

public class RopeBuntingsBakedModel implements CustomBakedModel {
   public RopeBuntingsBakedModel(ModelState transform, Function<Material, TextureAtlasSprite> spriteGetter) {
   }

   public List<BakedQuad> getBlockQuads(BlockState state, Direction side, RandomSource rand, RenderType renderType, ExtraModelData data) {
      List<BakedQuad> quads = new ArrayList<>();
      Boolean b = (Boolean)data.get(BuntingBlockTile.IS_FANCY);
      if (b != null && !b) {
         DyeColor north = (DyeColor)data.get(BuntingBlockTile.NORTH_BUNTING);
         DyeColor south = (DyeColor)data.get(BuntingBlockTile.SOUTH_BUNTING);
         DyeColor east = (DyeColor)data.get(BuntingBlockTile.EAST_BUNTING);
         DyeColor west = (DyeColor)data.get(BuntingBlockTile.WEST_BUNTING);
         PoseStack poseStack = new PoseStack();
         poseStack.translate(0.5, 0.5, 0.5);

         try {
            BakedQuadBuilder builder = BakedQuadBuilder.create(DummySprite.INSTANCE, quads::add);

            try {
               builder.setAutoDirection();
               builder.setAmbientOcclusion(false);
               if (north != null) {
                  BuntingBlockTileRenderer.renderBunting(
                     north, Direction.NORTH, 0.0F, poseStack, builder, null, 0, OverlayTexture.NO_OVERLAY, BlockPos.ZERO, 0L
                  );
               }

               if (south != null) {
                  BuntingBlockTileRenderer.renderBunting(
                     south, Direction.SOUTH, 0.0F, poseStack, builder, null, 0, OverlayTexture.NO_OVERLAY, BlockPos.ZERO, 0L
                  );
               }

               if (east != null) {
                  BuntingBlockTileRenderer.renderBunting(east, Direction.EAST, 0.0F, poseStack, builder, null, 0, OverlayTexture.NO_OVERLAY, BlockPos.ZERO, 0L);
               }

               if (west != null) {
                  BuntingBlockTileRenderer.renderBunting(west, Direction.WEST, 0.0F, poseStack, builder, null, 0, OverlayTexture.NO_OVERLAY, BlockPos.ZERO, 0L);
               }
            } catch (Throwable var17) {
               if (builder != null) {
                  try {
                     builder.close();
                  } catch (Throwable var16) {
                     var17.addSuppressed(var16);
                  }
               }

               throw var17;
            }

            if (builder != null) {
               builder.close();
            }
         } catch (Exception ignored) {
            Supplementaries.error();
         }
      }

      return quads;
   }

   public TextureAtlasSprite getBlockParticle(ExtraModelData extraModelData) {
      return null;
   }

   public boolean useAmbientOcclusion() {
      return false;
   }

   public boolean isGui3d() {
      return false;
   }

   public boolean usesBlockLight() {
      return false;
   }

   public boolean isCustomRenderer() {
      return false;
   }

   public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
   }

   public ItemTransforms getTransforms() {
      return ItemTransforms.NO_TRANSFORMS;
   }
}

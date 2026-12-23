package net.mehvahdjukaar.supplementaries.client.block_models;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.client.model.BakedQuadsTransformer;
import net.mehvahdjukaar.moonlight.api.client.model.CustomBakedModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.client.FlowerBoxModelsManager;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlowerBoxBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FlowerBoxBlockTile;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class FlowerBoxBakedModel implements CustomBakedModel {
   private final BakedModel box;
   private final BlockModelShaper blockModelShaper;
   private final ModelState rotation;
   private final ThreadLocal<BlockPos> posHack = ThreadLocal.withInitial(() -> BlockPos.ZERO);

   public FlowerBoxBakedModel(BakedModel box, ModelState rotation) {
      this.box = box;
      this.blockModelShaper = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper();
      this.rotation = rotation;
   }

   public ExtraModelData getModelData(@NotNull ExtraModelData tileData, BlockPos pos, BlockState state, BlockAndTintGetter level) {
      this.posHack.set(pos);
      return tileData;
   }

   public List<BakedQuad> getBlockQuads(BlockState state, Direction side, RandomSource rand, RenderType renderType, ExtraModelData data) {
      BlockPos pos = this.posHack.get();
      List<BakedQuad> quads = new ArrayList<>();

      try {
         quads.addAll(this.box.getQuads(state, side, rand));
      } catch (Exception var15) {
      }

      try {
         if (state != null) {
            BlockState[] flowers = new BlockState[]{
               (BlockState)data.get(FlowerBoxBlockTile.FLOWER_0),
               (BlockState)data.get(FlowerBoxBlockTile.FLOWER_1),
               (BlockState)data.get(FlowerBoxBlockTile.FLOWER_2)
            };
            PoseStack poseStack = new PoseStack();
            Matrix4f rot = this.rotation.getRotation().getMatrix();
            poseStack.mulPose(rot);
            poseStack.translate(-0.3125, 0.0, 0.0);
            if (state.getValue(FlowerBoxBlock.ATTACHMENT) != AttachFace.WALL) {
               poseStack.translate(0.0, 0.0, -0.3125);
            }

            float scale = 0.625F;
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0.5, 0.5, 1.0);
            float offset = (pos.getX() + pos.getZ()) % 2 == 0 ? 0.001F : -0.001F;
            if (((Direction)state.getValue(FlowerBoxBlock.FACING)).getAxisDirection() == AxisDirection.POSITIVE) {
               offset = -offset;
            }

            poseStack.translate(offset, offset, offset);

            for (int i = 0; i < 3; i++) {
               BlockState flower = flowers[i];
               if (flower != null && !flower.isAir()) {
                  poseStack.pushPose();
                  poseStack.translate(0.5 * i, 0.0, 0.0);
                  if (flower.hasProperty(BlockStateProperties.FLOWER_AMOUNT)) {
                     poseStack.translate(scale / 4.0F, 0.0F, scale / 4.0F);
                  }

                  this.addBlockToModel(i, quads, flower, pos, poseStack, side, rand);
                  if (flower.hasProperty(DoublePlantBlock.HALF)) {
                     poseStack.translate(0.0F, scale, 0.0F);
                     this.addBlockToModel(i, quads, (BlockState)flower.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), pos, poseStack, side, rand);
                  }

                  poseStack.popPose();
               }
            }
         }
      } catch (Exception var16) {
      }

      return quads;
   }

   private void addBlockToModel(
      int index, List<BakedQuad> quads, BlockState state, BlockPos pos, PoseStack poseStack, @Nullable Direction side, @NotNull RandomSource rand
   ) {
      ModelResourceLocation modelRes = FlowerBoxModelsManager.INSTANCE.getSpecialFlowerModel(state.getBlock().asItem());
      BakedModel model;
      if (modelRes != null) {
         if (state.hasProperty(DoublePlantBlock.HALF) && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER) {
            return;
         }

         model = ClientHelper.getModel(this.blockModelShaper.getModelManager(), modelRes);
      } else {
         model = this.blockModelShaper.getBlockModel(state);
      }

      List<BakedQuad> mimicQuads = model.getQuads(state, side, rand);
      if (!mimicQuads.isEmpty()) {
         poseStack.pushPose();
         if (modelRes == null) {
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            poseStack.scale(0.6249F, 0.6249F, 0.6249F);
         } else {
            poseStack.translate(-0.5F, -0.3125F, -0.5F);
            if (CommonConfigs.Building.FLOWER_BOX_SIMPLE_MODE.get()) {
               poseStack.scale(1.6F, 1.6F, 1.6F);
            }
         }

         Matrix4f matrix = poseStack.last().pose();
         poseStack.popPose();
         BakedQuadsTransformer transformer = BakedQuadsTransformer.create()
            .applyingTransform(matrix)
            .applyingShade(false)
            .applyingAmbientOcclusion(true)
            .applyingTintIndex(index);
         List<BakedQuad> collection = transformer.transformAll(mimicQuads);
         quads.addAll(collection);
      }
   }

   public TextureAtlasSprite getBlockParticle(ExtraModelData extraModelData) {
      return this.box.getParticleIcon();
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
      return false;
   }

   public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
   }

   public ItemTransforms getTransforms() {
      return ItemTransforms.NO_TRANSFORMS;
   }
}

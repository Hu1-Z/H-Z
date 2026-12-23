package fi.dy.masa.litematica.render.schematic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.mixin.render.IMixinBlockRenderManager;
import fi.dy.masa.litematica.render.schematic.ao.AOProcessor;
import fi.dy.masa.litematica.render.schematic.ao.AOProcessorModern;
import fi.dy.masa.malilib.util.PositionUtils;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.BitRandomSource;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Experimental;

public class BlockModelRendererSchematic {
   public static final ThreadLocal<AOProcessorModern.BC> CACHE = ThreadLocal.withInitial(AOProcessorModern.BC::new);
   private final SingleThreadedRandomSource random = new SingleThreadedRandomSource(0L);
   private final BlockColors colorMap;
   private final LiquidBlockRenderer liquidRenderer;
   private ModelManager bakedManager;

   public BlockModelRendererSchematic(BlockColors blockColorsIn) {
      this.colorMap = blockColorsIn;
      this.liquidRenderer = new LiquidBlockRenderer();
   }

   public void setBakedManager(ModelManager manager) {
      this.bakedManager = manager;
   }

   public static void enableCache() {
      if (Configs.Visuals.RENDER_AO_MODERN_ENABLE.getBooleanValue()) {
         CACHE.get().enable();
      }
   }

   public static void disableCache() {
      if (Configs.Visuals.RENDER_AO_MODERN_ENABLE.getBooleanValue()) {
         CACHE.get().disable();
      }
   }

   public boolean renderModel(
      BlockAndTintGetter worldIn, BakedModel modelIn, BlockState stateIn, BlockPos posIn, PoseStack matrixStack, VertexConsumer vertexConsumer, long rand
   ) {
      boolean ao = Minecraft.useAmbientOcclusion() && stateIn.getLightEmission() == 0 && modelIn.useAmbientOcclusion();
      Vec3 offset = stateIn.getOffset(worldIn, posIn);
      matrixStack.translate((float)offset.x, (float)offset.y, (float)offset.z);
      int overlay = OverlayTexture.NO_OVERLAY;

      try {
         return ao
            ? this.renderModelSmooth(worldIn, modelIn, stateIn, posIn, matrixStack, vertexConsumer, this.random, rand, overlay)
            : this.renderModelFlat(worldIn, modelIn, stateIn, posIn, matrixStack, vertexConsumer, this.random, rand, overlay);
      } catch (Throwable throwable) {
         CrashReport crashreport = CrashReport.forThrowable(throwable, "Tesselating block model");
         CrashReportCategory crashreportcategory = crashreport.addCategory("Block model being tesselated");
         CrashReportCategory.populateBlockDetails(crashreportcategory, worldIn, posIn, stateIn);
         crashreportcategory.setDetail("Using AO", ao);
         throw new ReportedException(crashreport);
      }
   }

   private boolean renderModelSmooth(
      BlockAndTintGetter worldIn,
      BakedModel modelIn,
      BlockState stateIn,
      BlockPos posIn,
      PoseStack matrixStack,
      VertexConsumer vertexConsumer,
      BitRandomSource random,
      long seedIn,
      int overlay
   ) {
      boolean renderedSomething = false;
      float[] quadBounds = new float[PositionUtils.ALL_DIRECTIONS.length * 2];
      BitSet bitset = new BitSet(3);
      AOProcessor aoFace = AOProcessor.get();
      MutableBlockPos mutablePos = posIn.mutable();

      for (Direction side : PositionUtils.ALL_DIRECTIONS) {
         random.setSeed(seedIn);
         List<BakedQuad> quads = modelIn.getQuads(stateIn, side, random);
         if (!quads.isEmpty()) {
            mutablePos.setWithOffset(posIn, side);
            if (this.shouldRenderModelSide(worldIn, stateIn, posIn, side, mutablePos)) {
               this.renderQuadsSmooth(worldIn, stateIn, posIn, matrixStack, vertexConsumer, quads, quadBounds, bitset, aoFace, overlay);
               renderedSomething = true;
            }
         }
      }

      random.setSeed(seedIn);
      List<BakedQuad> quads = modelIn.getQuads(stateIn, null, random);
      if (!quads.isEmpty()) {
         this.renderQuadsSmooth(worldIn, stateIn, posIn, matrixStack, vertexConsumer, quads, quadBounds, bitset, aoFace, overlay);
         renderedSomething = true;
      }

      return renderedSomething;
   }

   private boolean renderModelFlat(
      BlockAndTintGetter worldIn,
      BakedModel modelIn,
      BlockState stateIn,
      BlockPos posIn,
      PoseStack matrixStack,
      VertexConsumer vertexConsumer,
      BitRandomSource random,
      long seedIn,
      int overlay
   ) {
      boolean renderedSomething = false;
      BitSet bitset = new BitSet(3);
      MutableBlockPos mutablePos = posIn.mutable();

      for (Direction side : PositionUtils.ALL_DIRECTIONS) {
         random.setSeed(seedIn);
         List<BakedQuad> quads = modelIn.getQuads(stateIn, side, random);
         if (!quads.isEmpty()) {
            mutablePos.setWithOffset(posIn, side);
            if (this.shouldRenderModelSide(worldIn, stateIn, posIn, side, mutablePos)) {
               int light = LevelRenderer.getLightColor(worldIn, stateIn, mutablePos);
               this.renderQuadsFlat(worldIn, stateIn, posIn, light, overlay, false, matrixStack, vertexConsumer, quads, bitset);
               renderedSomething = true;
            }
         }
      }

      random.setSeed(seedIn);
      List<BakedQuad> quads = modelIn.getQuads(stateIn, null, random);
      if (!quads.isEmpty()) {
         this.renderQuadsFlat(worldIn, stateIn, posIn, -1, overlay, true, matrixStack, vertexConsumer, quads, bitset);
         renderedSomething = true;
      }

      return renderedSomething;
   }

   protected boolean shouldRenderModelSide(BlockAndTintGetter worldIn, BlockState stateIn, BlockPos posIn, Direction side, BlockPos mutable) {
      return DataManager.getRenderLayerRange().isPositionAtRenderEdgeOnSide(posIn, side)
         || Configs.Visuals.RENDER_BLOCKS_AS_TRANSLUCENT.getBooleanValue() && Configs.Visuals.RENDER_TRANSLUCENT_INNER_SIDES.getBooleanValue()
         || Block.shouldRenderFace(stateIn, worldIn, posIn, side, mutable);
   }

   private void renderQuadsSmooth(
      BlockAndTintGetter world,
      BlockState state,
      BlockPos pos,
      PoseStack matrixStack,
      VertexConsumer vertexConsumer,
      List<BakedQuad> list,
      float[] box,
      BitSet flags,
      AOProcessor aoCalc,
      int overlay
   ) {
      int size = list.size();

      for (BakedQuad bakedQuad : list) {
         this.getQuadDimensions(world, state, pos, bakedQuad.getVertices(), bakedQuad.getDirection(), box, flags);
         aoCalc.apply(world, state, pos, bakedQuad.getDirection(), box, flags, bakedQuad.isShade());
         this.renderQuad(world, state, pos, vertexConsumer, matrixStack, bakedQuad, aoCalc.brightness, aoCalc.light, overlay);
      }
   }

   private void renderQuadsFlat(
      BlockAndTintGetter world,
      BlockState state,
      BlockPos pos,
      int light,
      int overlay,
      boolean useWorldLight,
      PoseStack matrixStack,
      VertexConsumer vertexConsumer,
      List<BakedQuad> list,
      BitSet flags
   ) {
      for (BakedQuad bakedQuad : list) {
         if (useWorldLight) {
            this.getQuadDimensions(world, state, pos, bakedQuad.getVertices(), bakedQuad.getDirection(), null, flags);
            BlockPos blockPos = flags.get(0) ? pos.relative(bakedQuad.getDirection()) : pos;
            light = LevelRenderer.getLightColor(world, state, blockPos);
         }

         float b = world.getShade(bakedQuad.getDirection(), bakedQuad.isShade());
         int[] lo = new int[]{light, light, light, light};
         float[] bo = new float[]{b, b, b, b};
         this.renderQuad(world, state, pos, vertexConsumer, matrixStack, bakedQuad, bo, lo, overlay);
      }
   }

   private void renderQuad(
      BlockAndTintGetter world,
      BlockState state,
      BlockPos pos,
      VertexConsumer vertexConsumer,
      PoseStack matrixStack,
      BakedQuad quad,
      float[] brightness,
      int[] light,
      int overlay
   ) {
      float r;
      float g;
      float b;
      if (quad.isTinted()) {
         int color = this.colorMap.getColor(state, world, pos, quad.getTintIndex());
         r = (color >> 16 & 0xFF) / 255.0F;
         g = (color >> 8 & 0xFF) / 255.0F;
         b = (color & 0xFF) / 255.0F;
      } else {
         r = 1.0F;
         g = 1.0F;
         b = 1.0F;
      }

      float a = 1.0F;
      vertexConsumer.putBulkData(matrixStack.last(), quad, brightness, r, g, b, a, light, overlay, true);
   }

   private void getQuadDimensions(
      BlockAndTintGetter world, BlockState state, BlockPos pos, int[] vertexData, Direction face, @Nullable float[] box, BitSet flags
   ) {
      float minX = 32.0F;
      float minY = 32.0F;
      float minZ = 32.0F;
      float maxX = -32.0F;
      float maxY = -32.0F;
      float maxZ = -32.0F;
      int vertexSize = vertexData.length / 4;

      for (int index = 0; index < 4; index++) {
         float x = Float.intBitsToFloat(vertexData[index * vertexSize]);
         float y = Float.intBitsToFloat(vertexData[index * vertexSize + 1]);
         float z = Float.intBitsToFloat(vertexData[index * vertexSize + 2]);
         minX = Math.min(minX, x);
         minY = Math.min(minY, y);
         minZ = Math.min(minZ, z);
         maxX = Math.max(maxX, x);
         maxY = Math.max(maxY, y);
         maxZ = Math.max(maxZ, z);
      }

      if (box != null) {
         box[Direction.WEST.get3DDataValue()] = minX;
         box[Direction.EAST.get3DDataValue()] = maxX;
         box[Direction.DOWN.get3DDataValue()] = minY;
         box[Direction.UP.get3DDataValue()] = maxY;
         box[Direction.NORTH.get3DDataValue()] = minZ;
         box[Direction.SOUTH.get3DDataValue()] = maxZ;
         box[Direction.WEST.get3DDataValue() + 6] = 1.0F - minX;
         box[Direction.EAST.get3DDataValue() + 6] = 1.0F - maxX;
         box[Direction.DOWN.get3DDataValue() + 6] = 1.0F - minY;
         box[Direction.UP.get3DDataValue() + 6] = 1.0F - maxY;
         box[Direction.NORTH.get3DDataValue() + 6] = 1.0F - minZ;
         box[Direction.SOUTH.get3DDataValue() + 6] = 1.0F - maxZ;
      }

      float min = 1.0E-4F;
      float max = 0.9999F;
      switch (face) {
         case DOWN:
            flags.set(1, minX >= min || minZ >= min || maxX <= max || maxZ <= max);
            flags.set(0, minY == maxY && (minY < min || state.isCollisionShapeFullBlock(world, pos)));
            break;
         case UP:
            flags.set(1, minX >= min || minZ >= min || maxX <= max || maxZ <= max);
            flags.set(0, minY == maxY && (maxY > max || state.isCollisionShapeFullBlock(world, pos)));
            break;
         case NORTH:
            flags.set(1, minX >= min || minY >= min || maxX <= max || maxY <= max);
            flags.set(0, minZ == maxZ && (minZ < min || state.isCollisionShapeFullBlock(world, pos)));
            break;
         case SOUTH:
            flags.set(1, minX >= min || minY >= min || maxX <= max || maxY <= max);
            flags.set(0, minZ == maxZ && (maxZ > max || state.isCollisionShapeFullBlock(world, pos)));
            break;
         case WEST:
            flags.set(1, minY >= min || minZ >= min || maxY <= max || maxZ <= max);
            flags.set(0, minX == maxX && (minX < min || state.isCollisionShapeFullBlock(world, pos)));
            break;
         case EAST:
            flags.set(1, minY >= min || minZ >= min || maxY <= max || maxZ <= max);
            flags.set(0, minX == maxX && (maxX > max || state.isCollisionShapeFullBlock(world, pos)));
      }
   }

   @Experimental
   public void renderBlockEntity(
      VertexConsumer vertexConsumer,
      PoseStack matrixStack,
      @Nullable BlockState stateIn,
      BakedModel modelIn,
      float red,
      float green,
      float blue,
      int light,
      int overlay
   ) {
      RandomSource rand = RandomSource.create();
      long life = 42L;

      for (Direction side : PositionUtils.ALL_DIRECTIONS) {
         rand.setSeed(life);
         this.renderBlockEntityQuads(vertexConsumer, matrixStack, red, green, blue, modelIn.getQuads(stateIn, side, rand), light, overlay);
      }

      rand.setSeed(life);
      this.renderBlockEntityQuads(vertexConsumer, matrixStack, red, green, blue, modelIn.getQuads(stateIn, null, rand), light, overlay);
   }

   @Experimental
   private void renderBlockEntityQuads(
      VertexConsumer vertexConsumer, PoseStack matrixStack, float red, float green, float blue, List<BakedQuad> quads, int light, int overlay
   ) {
      for (BakedQuad quad : quads) {
         float h;
         float g;
         float f;
         if (quad.isTinted()) {
            f = Mth.clamp(red, 0.0F, 1.0F);
            g = Mth.clamp(green, 0.0F, 1.0F);
            h = Mth.clamp(blue, 0.0F, 1.0F);
         } else {
            h = 1.0F;
            g = 1.0F;
            f = 1.0F;
         }

         vertexConsumer.putBulkData(matrixStack.last(), quad, f, g, h, 1.0F, light, overlay);
      }
   }

   @Experimental
   public void renderLiquid(VertexConsumer consumer, BlockAndTintGetter world, BlockPos pos, BlockState stateIn, FluidState fluid) {
      try {
         this.liquidRenderer.tesselate(world, pos, consumer, stateIn, fluid);
      } catch (Throwable var9) {
         CrashReport crashReport = CrashReport.forThrowable(var9, "Tesselating liquid in world");
         CrashReportCategory crashReportSection = crashReport.addCategory("Block being tesselated");
         CrashReportCategory.populateBlockDetails(crashReportSection, world, pos, null);
         throw new ReportedException(crashReport);
      }
   }

   public BakedModel getBakedModel(BlockState stateIn) {
      return this.bakedManager.getBlockModelShaper().getBlockModel(stateIn);
   }

   @Experimental
   public boolean renderBlockEntity(MultiBufferSource consumer, PoseStack matrixStack, BlockState stateIn, int light, int overlay) {
      RenderShape blockRenderType = stateIn.getRenderShape();
      if (blockRenderType == RenderShape.INVISIBLE) {
         return false;
      }

      switch (blockRenderType) {
         case MODEL:
            BakedModel bakedModel = this.getBakedModel(stateIn);
            int i = this.colorMap.getColor(stateIn, null, null, 0);
            float red = (i >> 16 & 0xFF) / 255.0F;
            float green = (i >> 8 & 0xFF) / 255.0F;
            float blue = (i & 0xFF) / 255.0F;
            this.renderBlockEntity(
               consumer.getBuffer(ItemBlockRenderTypes.getRenderType(stateIn, false)), matrixStack, stateIn, bakedModel, red, green, blue, light, overlay
            );
            break;
         case ENTITYBLOCK_ANIMATED:
            ((IMixinBlockRenderManager)Minecraft.getInstance().getBlockRenderer())
               .litematica_getBuiltinRenderer()
               .renderByItem(new ItemStack(stateIn.getBlock()), ItemDisplayContext.NONE, matrixStack, consumer, light, overlay);
      }

      return true;
   }
}

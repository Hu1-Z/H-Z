package software.bernie.geckolib.renderer.specialty;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.IntIntImmutablePair;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.util.RenderUtil;

public abstract class DynamicGeoBlockRenderer<T extends BlockEntity & GeoAnimatable> extends GeoBlockRenderer<T> {
   protected static final IntIntPair NO_SIZE = IntIntImmutablePair.of(0, 0);
   protected static Map<ResourceLocation, IntIntPair> TEXTURE_DIMENSIONS_CACHE = new Object2ObjectOpenHashMap();
   protected ResourceLocation textureOverride = null;

   public DynamicGeoBlockRenderer(GeoModel<T> model) {
      super(model);
   }

   @Nullable
   protected ResourceLocation getTextureOverrideForBone(GeoBone bone, T animatable, float partialTick) {
      return null;
   }

   @Nullable
   protected RenderType getRenderTypeOverrideForBone(
      GeoBone bone, T animatable, ResourceLocation texturePath, MultiBufferSource bufferSource, float partialTick
   ) {
      return null;
   }

   protected boolean boneRenderOverride(
      PoseStack poseStack,
      GeoBone bone,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      return false;
   }

   @Override
   public void renderRecursively(
      PoseStack poseStack,
      T animatable,
      GeoBone bone,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      poseStack.pushPose();
      if (bone.isTrackingMatrices()) {
         RenderUtil.translateMatrixToBone(poseStack, bone);
         RenderUtil.translateToPivotPoint(poseStack, bone);
         RenderUtil.rotateMatrixAroundBone(poseStack, bone);
         RenderUtil.scaleMatrixForBone(poseStack, bone);
         Matrix4f poseState = new Matrix4f(poseStack.last().pose());
         Matrix4f localMatrix = RenderUtil.invertAndMultiplyMatrices(poseState, this.blockRenderTranslations);
         Matrix4f worldState = new Matrix4f(localMatrix);
         BlockPos pos = this.animatable.getBlockPos();
         bone.setModelSpaceMatrix(RenderUtil.invertAndMultiplyMatrices(poseState, this.modelRenderTranslations));
         bone.setLocalSpaceMatrix(localMatrix);
         bone.setWorldSpaceMatrix(worldState.translateLocal(new Vector3f(pos.getX(), pos.getY(), pos.getZ())));
         RenderUtil.translateAwayFromPivotPoint(poseStack, bone);
      } else {
         RenderUtil.prepMatrixForBone(poseStack, bone);
      }

      buffer = this.checkAndRefreshBuffer(false, buffer, bufferSource, renderType);
      this.textureOverride = this.getTextureOverrideForBone(bone, this.animatable, partialTick);
      ResourceLocation texture = this.textureOverride == null ? this.getTextureLocation(this.animatable) : this.textureOverride;
      RenderType renderTypeOverride = this.getRenderTypeOverrideForBone(bone, this.animatable, texture, bufferSource, partialTick);
      if (this.textureOverride != null && renderTypeOverride == null) {
         renderTypeOverride = this.getRenderType(this.animatable, texture, bufferSource, partialTick);
      }

      if (renderTypeOverride != null) {
         buffer = bufferSource.getBuffer(renderTypeOverride);
      }

      if (!this.boneRenderOverride(poseStack, bone, bufferSource, buffer, partialTick, packedLight, packedOverlay, colour)) {
         super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, colour);
      }

      if (renderTypeOverride != null) {
         buffer = bufferSource.getBuffer(renderType);
      }

      if (!isReRender) {
         this.applyRenderLayersForBone(poseStack, animatable, bone, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
      }

      buffer = this.checkAndRefreshBuffer(isReRender, buffer, bufferSource, renderType);
      super.renderChildBones(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
      poseStack.popPose();
   }

   public void postRender(
      PoseStack poseStack,
      T animatable,
      BakedGeoModel model,
      MultiBufferSource bufferSource,
      @Nullable VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      this.textureOverride = null;
      super.postRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
   }

   @Override
   public void createVerticesOfQuad(GeoQuad quad, Matrix4f poseState, Vector3f normal, VertexConsumer buffer, int packedLight, int packedOverlay, int colour) {
      if (this.textureOverride == null) {
         super.createVerticesOfQuad(quad, poseState, normal, buffer, packedLight, packedOverlay, colour);
      } else {
         IntIntPair boneTextureSize = this.computeTextureSize(this.textureOverride);
         IntIntPair blockTextureSize = this.computeTextureSize(this.getTextureLocation(this.animatable));
         if (boneTextureSize != NO_SIZE && blockTextureSize != NO_SIZE) {
            Vector3f vertexPos = new Vector3f();

            for (GeoVertex vertex : quad.vertices()) {
               poseState.transformPosition(vertex.position(), vertexPos);
               float texU = vertex.texU() * blockTextureSize.firstInt() / boneTextureSize.firstInt();
               float texV = vertex.texV() * blockTextureSize.secondInt() / boneTextureSize.secondInt();
               buffer.addVertex(vertexPos.x(), vertexPos.y(), vertexPos.z(), colour, texU, texV, packedOverlay, packedLight, normal.x(), normal.y(), normal.z());
            }
         } else {
            super.createVerticesOfQuad(quad, poseState, normal, buffer, packedLight, packedOverlay, colour);
         }
      }
   }

   protected IntIntPair computeTextureSize(ResourceLocation texture) {
      return TEXTURE_DIMENSIONS_CACHE.computeIfAbsent(texture, id -> {
         IntIntPair dimensions = RenderUtil.getTextureDimensions(id);
         return dimensions == null ? NO_SIZE : dimensions;
      });
   }
}

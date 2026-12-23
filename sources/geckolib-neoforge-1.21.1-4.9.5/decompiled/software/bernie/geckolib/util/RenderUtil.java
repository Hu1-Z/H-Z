package software.bernie.geckolib.util;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.ints.IntIntImmutablePair;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.GeckoLibConstants;
import software.bernie.geckolib.GeckoLibServices;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;
import software.bernie.geckolib.util.helper.LevelRendererGeckoLibAccess;

public final class RenderUtil {
   public static boolean isRenderingInWorld() {
      return Minecraft.getInstance().levelRenderer instanceof LevelRendererGeckoLibAccess access && access.geckolib$isRenderingInWorld();
   }

   public static void translateMatrixToBone(PoseStack poseStack, GeoBone bone) {
      poseStack.translate(-bone.getPosX() / 16.0F, bone.getPosY() / 16.0F, bone.getPosZ() / 16.0F);
   }

   public static void rotateMatrixAroundBone(PoseStack poseStack, GeoBone bone) {
      optionalRotateZYX(poseStack, bone.getRotZ(), bone.getRotY(), bone.getRotX());
   }

   public static void rotateMatrixAroundCube(PoseStack poseStack, GeoCube cube) {
      Vec3 rotation = cube.rotation();
      optionalRotateZYX(poseStack, rotation.z(), rotation.y(), rotation.x());
   }

   public static void scaleMatrixForBone(PoseStack poseStack, GeoBone bone) {
      poseStack.scale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
   }

   public static void translateToPivotPoint(PoseStack poseStack, GeoCube cube) {
      Vec3 pivot = cube.pivot();
      poseStack.translate(pivot.x() / 16.0, pivot.y() / 16.0, pivot.z() / 16.0);
   }

   public static void translateToPivotPoint(PoseStack poseStack, GeoBone bone) {
      poseStack.translate(bone.getPivotX() / 16.0F, bone.getPivotY() / 16.0F, bone.getPivotZ() / 16.0F);
   }

   public static void translateAwayFromPivotPoint(PoseStack poseStack, GeoCube cube) {
      Vec3 pivot = cube.pivot();
      poseStack.translate(-pivot.x() / 16.0, -pivot.y() / 16.0, -pivot.z() / 16.0);
   }

   public static void translateAwayFromPivotPoint(PoseStack poseStack, GeoBone bone) {
      poseStack.translate(-bone.getPivotX() / 16.0F, -bone.getPivotY() / 16.0F, -bone.getPivotZ() / 16.0F);
   }

   public static void translateAndRotateMatrixForBone(PoseStack poseStack, GeoBone bone) {
      translateToPivotPoint(poseStack, bone);
      rotateMatrixAroundBone(poseStack, bone);
   }

   public static void prepMatrixForBone(PoseStack poseStack, GeoBone bone) {
      translateMatrixToBone(poseStack, bone);
      if (bone.getRotX() != 0.0F
         || bone.getRotY() != 0.0F
         || bone.getRotZ() != 0.0F
         || bone.getScaleX() != 1.0F
         || bone.getScaleY() != 1.0F
         || bone.getScaleZ() != 1.0F) {
         translateToPivotPoint(poseStack, bone);
         rotateMatrixAroundBone(poseStack, bone);
         scaleMatrixForBone(poseStack, bone);
         translateAwayFromPivotPoint(poseStack, bone);
      }
   }

   public static Matrix4f invertAndMultiplyMatrices(Matrix4f baseMatrix, Matrix4f inputMatrix) {
      inputMatrix = new Matrix4f(inputMatrix);
      inputMatrix.invert();
      inputMatrix.mul(baseMatrix);
      return inputMatrix;
   }

   public static void faceRotation(PoseStack poseStack, Entity animatable, float partialTick) {
      poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()) - 90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot())));
   }

   public static Matrix4f translateMatrix(Matrix4f matrix, Vector3f vector) {
      return matrix.translateLocal(vector);
   }

   @Nullable
   public static IntIntPair getTextureDimensions(@Nullable ResourceLocation texture) {
      if (texture == null) {
         return null;
      }

      Minecraft mc = Minecraft.getInstance();

      AbstractTexture originalTexture;
      NativeImage image;
      try {
         originalTexture = (AbstractTexture)mc.submit(() -> mc.getTextureManager().getTexture(texture)).get();
         if (originalTexture instanceof DynamicTexture dynamicTexture) {
            image = dynamicTexture.getPixels();
            if (image == null) {
               return null;
            }
         } else {
            Resource resource = (Resource)mc.getResourceManager().getResource(texture).orElse(null);
            if (resource == null) {
               return null;
            }

            try (InputStream stream = resource.open()) {
               image = NativeImage.read(stream);
            }
         }
      } catch (Exception ex) {
         GeckoLibConstants.LOGGER.warn("Failed to load image for id {}", texture, ex);
         return null;
      }

      IntIntPair dimensions = IntIntImmutablePair.of(image.getWidth(), image.getHeight());
      if (!(originalTexture instanceof DynamicTexture)) {
         image.close();
      }

      return dimensions;
   }

   public static double getCurrentSystemTick() {
      return System.nanoTime() / 1000000.0 / 50.0;
   }

   public static double getCurrentTick() {
      return Blaze3D.getTime() * 20.0;
   }

   public static float booleanToFloat(boolean input) {
      return input ? 1.0F : 0.0F;
   }

   public static Vec3 arrayToVec(double[] array) {
      double x;
      double y;
      double z;
      if (array.length == 1) {
         x = y = z = array[0];
      } else {
         x = array[0];
         y = array[1];
         z = array[2];
      }

      return x == 0.0 && y == 0.0 && z == 0.0 ? Vec3.ZERO : new Vec3(x, y, z);
   }

   public static void matchModelPartRot(ModelPart from, GeoBone to) {
      to.updateRotation(-from.xRot, -from.yRot, from.zRot);
   }

   public static void matchModelPartScale(ModelPart from, GeoBone to) {
      to.updateScale(from.xScale, from.yScale, from.zScale);
   }

   public static void fixInvertedFlatCube(GeoCube cube, Vector3f normal) {
      if (normal.x() < 0.0F && cube.size().x() == 0.0) {
         normal.mul(-1.0F, 1.0F, 1.0F);
      }

      if (normal.y() < 0.0F && cube.size().y() == 0.0) {
         normal.mul(1.0F, -1.0F, 1.0F);
      }

      if (normal.z() < 0.0F && cube.size().z() == 0.0) {
         normal.mul(1.0F, 1.0F, -1.0F);
      }
   }

   public static boolean isFlatQuad(GeoCube cube, GeoQuad quad) {
      return cube.size().get(quad.direction().getAxis()) == 0.0;
   }

   public static boolean isFacingCamera(Vector3f normal, Vector3f position) {
      return RenderSystem.getVertexSorting() == VertexSorting.ORTHOGRAPHIC_Z ? normal.z() >= 0.0F : normal.dot(position) <= 0.0F;
   }

   public static void optionalRotateZYX(PoseStack poseStack, double z, double y, double x) {
      if (z != 0.0 || y != 0.0 || x != 0.0) {
         Quaternionf quat = new Quaternionf();
         if (x == 0.0 && y == 0.0) {
            quat.rotationZ((float)z);
         } else if (x == 0.0 && z == 0.0) {
            quat.rotationY((float)y);
         } else if (y == 0.0 && z == 0.0) {
            quat.rotationX((float)x);
         } else {
            quat.rotationZYX((float)z, (float)y, (float)x);
         }

         poseStack.mulPose(quat);
      }
   }

   public static float getDirectionAngle(Direction direction) {
      return switch (direction) {
         case SOUTH -> 90.0F;
         case NORTH -> 270.0F;
         case EAST -> 180.0F;
         default -> 0.0F;
      };
   }

   public static double lerpYaw(double delta, double start, double end) {
      start = Mth.wrapDegrees(start);
      end = Mth.wrapDegrees(end);
      double diff = start - end;
      end = !(diff > 180.0) && !(diff < -180.0) ? end : start + Math.copySign(360.0 - Math.abs(diff), diff);
      return Mth.lerp(delta, start, end);
   }

   @Nullable
   public static GeoModel<?> getGeoModelForEntityType(EntityType<?> entityType) {
      EntityRenderer<?> renderer = (EntityRenderer<?>)Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(entityType);
      return renderer instanceof GeoRenderer<?> geoRenderer ? geoRenderer.getGeoModel() : null;
   }

   @Nullable
   public static GeoAnimatable getReplacedAnimatable(EntityType<?> entityType) {
      EntityRenderer<?> renderer = (EntityRenderer<?>)Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(entityType);
      return renderer instanceof GeoReplacedEntityRenderer<?, ?> replacedEntityRenderer ? replacedEntityRenderer.getAnimatable() : null;
   }

   @Nullable
   public static GeoModel<?> getGeoModelForEntity(Entity entity) {
      return Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity) instanceof GeoRenderer<?> geoRenderer ? geoRenderer.getGeoModel() : null;
   }

   @Nullable
   public static GeoModel<?> getGeoModelForItem(ItemStack item) {
      return GeckoLibServices.Client.ITEM_RENDERING.getGeoModelForItem(item);
   }

   @Nullable
   public static GeoModel<?> getGeoModelForBlock(BlockEntity blockEntity) {
      return Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(blockEntity) instanceof GeoRenderer<?> geoRenderer
         ? geoRenderer.getGeoModel()
         : null;
   }

   @Nullable
   public static GeoModel<?> getGeoModelForArmor(ItemStack stack) {
      return GeckoLibServices.Client.ITEM_RENDERING.getGeoModelForArmor(stack);
   }
}

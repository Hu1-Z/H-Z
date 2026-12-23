package com.moulberry.axiom.render.annotations;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.MissingTextureImage;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.annotations.AnnotationHistoryElement;
import com.moulberry.axiom.annotations.AnnotationUpdateAction;
import com.moulberry.axiom.annotations.data.AnnotationData;
import com.moulberry.axiom.annotations.data.ImageAnnotationData;
import com.moulberry.axiom.core_rendering.AxiomGpuTexture;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.utils.Authorization;
import com.moulberry.axiom.utils.ColourUtils;
import com.moulberry.axiom.utils.RenderHelper;
import java.awt.image.BufferedImage;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_156;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_4076;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public class ImageAnnotation implements Annotation {
   private final ImageAnnotationData data;
   private final Gizmo gizmo;
   private final Quaternionf additionalRotation = new Quaternionf();
   private AxiomVertexData vertexData = new AxiomVertexData();
   private float lastVertexDataWidth = -1.0F;
   private float lastVertexDataHeight = -1.0F;
   private class_1043 dynamicTexture = null;
   private CompletableFuture<BufferedImage> future;
   private boolean error = false;

   public ImageAnnotation(ImageAnnotationData data) {
      this.data = data;
      this.gizmo = new Gizmo(new class_243(data.position()));
      this.gizmo.translationSnapping = 16;
      this.gizmo.enableRotation = true;
      this.gizmo.rotationSnapRadians = (float) (Math.PI / 180.0);
   }

   @Override
   public AnnotationData getData() {
      return this.data;
   }

   @Override
   public class_4076 getMinSectionY() {
      return class_4076.method_18680(new class_243(this.data.position()));
   }

   @Override
   public class_4076 getMaxSection() {
      return class_4076.method_18680(new class_243(this.data.position()));
   }

   @Nullable
   @Override
   public Gizmo getGizmo() {
      return this.gizmo;
   }

   @Override
   public void render(AxiomWorldRenderContext rc, UUID uuid, class_276 renderTarget) {
      if (this.error) {
         this.renderImage(rc, uuid, this.data.width(), this.data.width(), MissingTextureImage.getTextureId(), renderTarget);
      } else if (this.dynamicTexture == null) {
         this.createTexture();
         this.renderImage(rc, uuid, this.data.width(), this.data.width(), MissingTextureImage.getTextureId(), renderTarget);
      } else if (this.dynamicTexture.method_4525() != null) {
         float height = this.data.width() * this.dynamicTexture.method_4525().method_4323() / this.dynamicTexture.method_4525().method_4307();
         this.renderImage(rc, uuid, this.data.width(), height, new AxiomGpuTexture(this.dynamicTexture.method_4624()), renderTarget);
      }
   }

   private void createTexture() {
      if (this.future != null) {
         if (this.future.isDone()) {
            this.tryUploadtexture();
         }
      } else {
         this.future = downloadTexture(this.data.imageUrl());
      }
   }

   private void tryUploadtexture() {
      BufferedImage image;
      try {
         image = this.future.join();
      } catch (Exception e) {
         Axiom.LOGGER.error("Failed to download annotation image", e);
         this.error = true;
         return;
      }

      if (image == null) {
         this.error = true;
      } else {
         int width = image.getWidth();
         int height = image.getHeight();
         class_1011 nativeImage = new class_1011(width, height, true);

         for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
               int argb = image.getRGB(x, y);
               nativeImage.method_4305(x, y, ColourUtils.argbToAbgr(argb));
            }
         }

         this.dynamicTexture = VersionUtilsClient.helperCreateFromNativeImageDynamicTexture(null, nativeImage);
      }
   }

   private static CompletableFuture<BufferedImage> downloadTexture(String imageUrl) {
      CompletableFuture<BufferedImage> future = new CompletableFuture<>();
      class_156.method_18349().execute(() -> {
         HttpURLConnection connection = null;
         Axiom.LOGGER.info("Downloading image annotation from: {}", imageUrl);

         try {
            connection = (HttpURLConnection)new URL(imageUrl).openConnection();
            connection.setRequestProperty("User-Agent", Authorization.getUserAgent());
            connection.setDoInput(true);
            connection.setDoOutput(false);
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);
            if (connection.getResponseCode() / 100 == 2) {
               future.complete(ImageIO.read(connection.getInputStream()));
               connection = null;
               return;
            }

            future.completeExceptionally(new RuntimeException("Unable to download image: " + connection.getResponseCode()));
         } catch (Throwable t) {
            future.completeExceptionally(t);
            return;
         } finally {
            if (connection != null) {
               connection.disconnect();
            }
         }
      });
      return future;
   }

   private void renderImage(AxiomWorldRenderContext rc, UUID uuid, float width, float height, AxiomGpuTexture texture, class_276 renderTarget) {
      float directionXRot;
      float directionYRot;
      switch (this.data.direction()) {
         case field_11036:
            directionXRot = -90.0F;
            directionYRot = this.data.fallbackYaw() - 180.0F;
            break;
         case field_11033:
            directionXRot = 90.0F;
            directionYRot = this.data.fallbackYaw() - 180.0F;
            break;
         default:
            directionXRot = 0.0F;
            directionYRot = this.data.direction().method_10144();
      }

      Quaternionf quaternionf = new Quaternionf();
      switch (this.data.billboardMode()) {
         case 0:
            quaternionf.rotationYXZ((float) (-Math.PI / 180.0) * directionYRot, (float) (Math.PI / 180.0) * directionXRot, 0.0F);
            break;
         case 1:
            quaternionf.rotationYXZ((float) (-Math.PI / 180.0) * directionYRot, (float) (Math.PI / 180.0) * -rc.xRot(), 0.0F);
            break;
         case 2:
            quaternionf.rotationYXZ((float) (-Math.PI / 180.0) * (rc.yRot() - 180.0F), (float) (Math.PI / 180.0) * directionXRot, 0.0F);
            break;
         default:
            quaternionf.rotationYXZ((float) (-Math.PI / 180.0) * (rc.yRot() - 180.0F), (float) (Math.PI / 180.0) * -rc.xRot(), 0.0F);
      }

      Gizmo.GizmoRotation gizmoRotation = this.gizmo.popRotation();
      if (gizmoRotation != null && gizmoRotation.radians() != 0.0F) {
         Quaternionf inverse = new Quaternionf(quaternionf).invert();
         quaternionf.premul(this.additionalRotation);
         quaternionf.premul(gizmoRotation.toQuaternion());
         Quaternionf previousRotation = new Quaternionf(this.additionalRotation);
         quaternionf.mul(inverse, this.additionalRotation);
         if (!Objects.equals(previousRotation, this.additionalRotation)) {
            Annotations.push(
               new AnnotationHistoryElement(
                  new AnnotationUpdateAction.RotateAnnotation(uuid, previousRotation),
                  new AnnotationUpdateAction.RotateAnnotation(uuid, new Quaternionf(this.additionalRotation))
               )
            );
         }
      } else {
         quaternionf.premul(this.additionalRotation);
         Gizmo.GizmoRotation peeked = this.gizmo.peekGizmoRotation();
         if (peeked != null) {
            quaternionf.premul(peeked.toQuaternion());
         }
      }

      if (!this.gizmo.isGrabbed()) {
         this.gizmo.moveToVecInstantly(new class_243(this.data.position()));
         this.additionalRotation.set(this.data.rotation());
      }

      if (this.lastVertexDataWidth != width || this.lastVertexDataHeight != height) {
         this.lastVertexDataWidth = width;
         this.lastVertexDataHeight = height;
         this.vertexData.update(class_5596.field_27382, class_290.field_1585, builder -> {
            float halfWidth = width / 2.0F;
            float halfHeight = height / 2.0F;
            builder.method_22912(-halfWidth, halfHeight, 0.0F).method_22913(0.0F, 0.0F);
            builder.method_22912(halfWidth, halfHeight, 0.0F).method_22913(1.0F, 0.0F);
            builder.method_22912(halfWidth, -halfHeight, 0.0F).method_22913(1.0F, 1.0F);
            builder.method_22912(-halfWidth, -halfHeight, 0.0F).method_22913(0.0F, 1.0F);
         });
      }

      class_243 position = this.gizmo.getInterpPosition();
      class_4587 matrices = rc.poseStack();
      matrices.method_22903();
      matrices.method_22904(position.field_1352 - rc.x(), position.field_1351 - rc.y(), position.field_1350 - rc.z());
      matrices.method_22907(quaternionf);
      RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, this.data.opacity());
      AxiomRenderer.setMainTexture(texture);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.IMAGE_ANNOTATION_PIPELINE, renderTarget, this.vertexData.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.popModelViewStack();
      matrices.method_22909();
   }

   @Override
   public void sectionChanged() {
   }

   @Override
   public void close() {
      if (this.dynamicTexture != null) {
         this.dynamicTexture.close();
         this.dynamicTexture = null;
      }

      if (this.vertexData != null) {
         this.vertexData.close();
         this.vertexData = null;
      }

      this.future = null;
   }
}

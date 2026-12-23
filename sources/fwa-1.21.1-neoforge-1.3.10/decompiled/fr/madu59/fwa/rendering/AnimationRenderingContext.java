package fr.madu59.fwa.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.Vec3;

public class AnimationRenderingContext {
   private static long frameCount = 0L;
   private final PoseStack poseStack;
   private final MultiBufferSource bufferSource;
   private final double nowTick;
   private final Camera camera;
   private final Vec3 cameraPos;
   private final boolean isShadow;
   private final Frustum frustum;

   public AnimationRenderingContext(PoseStack poseStack, Camera camera, MultiBufferSource bufferSource, Frustum frustum, double nowTick, boolean isShadow) {
      if (poseStack == null) {
         poseStack = new PoseStack();
      }

      this.poseStack = poseStack;
      this.bufferSource = bufferSource;
      this.nowTick = nowTick;
      this.camera = camera;
      this.cameraPos = camera.getPosition();
      this.isShadow = isShadow;
      this.frustum = frustum;
      if (!isShadow) {
         frameCount++;
      }
   }

   public AnimationRenderingContext(PoseStack poseStack, Vec3 cameraPos, MultiBufferSource bufferSource, Frustum frustum, double nowTick, boolean isShadow) {
      if (poseStack == null) {
         poseStack = new PoseStack();
      }

      this.poseStack = poseStack;
      this.bufferSource = bufferSource;
      this.nowTick = nowTick;
      this.camera = Minecraft.getInstance().gameRenderer.getMainCamera();
      this.cameraPos = cameraPos;
      this.isShadow = isShadow;
      this.frustum = frustum;
      if (!isShadow) {
         frameCount++;
      }
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public MultiBufferSource getBufferSource() {
      return this.bufferSource;
   }

   public double getNowTick() {
      return this.nowTick;
   }

   public Vec3 getCameraPos() {
      return this.cameraPos;
   }

   public Camera getCamera() {
      return this.camera;
   }

   public boolean isShadow() {
      return this.isShadow;
   }

   public Frustum getFrustum() {
      return this.frustum;
   }

   public long getFrameCount() {
      return frameCount;
   }
}

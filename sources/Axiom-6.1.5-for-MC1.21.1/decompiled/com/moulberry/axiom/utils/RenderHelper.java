package com.moulberry.axiom.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.core_rendering.AxiomGpuTexture;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.hooks.MinecraftExt;
import net.minecraft.class_1041;
import net.minecraft.class_276;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_5944;
import net.minecraft.class_8251;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public class RenderHelper {
   public static float baseLineWidth = 2.5F;
   public static final boolean IS_INVERTED_Z = false;
   private static float previousFogStart = 0.0F;

   public static boolean isOpenGl() {
      return true;
   }

   public static void pushMainRenderTarget(class_276 target) {
      ((MinecraftExt)class_310.method_1551()).axiom$pushMainRenderTarget(target);
   }

   public static void popMainRenderTarget() {
      ((MinecraftExt)class_310.method_1551()).axiom$popMainRenderTarget();
   }

   public static void updateBaseLineWidth(class_1041 window) {
      double screenScaleFactor = window.field_5181 * window.field_5196 / 2073600.0;
      baseLineWidth = Math.max(2.5F, (float)(Math.sqrt(screenScaleFactor) * 2.5));
   }

   public static void tryApplyModelViewMatrix() {
      RenderSystem.applyModelViewMatrix();
      AxiomRenderer.dirtyDynamicUniforms();
   }

   public static void tryFlush(class_332 guiGraphics) {
      guiGraphics.method_51452();
   }

   public static void legacyEndRenderBufferBatch() {
      class_310.method_1551().method_22940().method_23000().method_22993();
   }

   public static class_276 getMainRenderTarget() {
      return class_310.method_1551().method_1522();
   }

   public static boolean isZZeroToOne() {
      return false;
   }

   public static float getFarFromProjectionMatrix(Matrix4fc matrix4f) {
      if (isZZeroToOne()) {
         float near = matrix4f.m32() / matrix4f.m22();
         float far = matrix4f.m32() / (matrix4f.m22() - matrix4f.m23());
         return Math.max(near, far);
      } else {
         return Math.max(matrix4f.perspectiveFar(), matrix4f.perspectiveNear());
      }
   }

   public static void setOrthoProjectionMatrix(float width, float height) {
      RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, width, height, 0.0F, 1000.0F, 3000.0F), class_8251.field_43361);
   }

   public static void setPerspectiveProjectionMatrix(float zNear, float zFar, float fov, float width, float height) {
      Matrix4f matrix = new Matrix4f();
      matrix.perspective((float)Math.toRadians(fov), width / height, zNear, zFar, isZZeroToOne());
      RenderSystem.setProjectionMatrix(matrix, class_8251.field_43360);
   }

   public static void setupShader(class_5944 shaderInstance, Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
      class_1041 window = class_310.method_1551().method_22683();
      setupShader(shaderInstance, modelViewMatrix, projectionMatrix, window.method_4489(), window.method_4506());
   }

   public static void setupShader(class_5944 shaderInstance, Matrix4f modelViewMatrix, Matrix4f projectionMatrix, float screenWidth, float screenHeight) {
      RenderSystem.assertOnRenderThread();

      for (int index = 0; index < 12; index++) {
         bindSampler(shaderInstance, "Sampler" + index, RenderSystem.getShaderTexture(index));
      }

      if (shaderInstance.field_29470 != null) {
         shaderInstance.field_29470.method_1250(modelViewMatrix);
      }

      if (shaderInstance.field_29471 != null) {
         shaderInstance.field_29471.method_1250(projectionMatrix);
      }

      if (shaderInstance.field_29474 != null) {
         shaderInstance.field_29474.method_1253(RenderSystem.getShaderColor());
      }

      if (shaderInstance.field_42231 != null) {
         shaderInstance.field_42231.method_1251(RenderSystem.getShaderGlintAlpha());
      }

      if (shaderInstance.field_29477 != null) {
         shaderInstance.field_29477.method_1251(RenderSystem.getShaderFogStart());
      }

      if (shaderInstance.field_29478 != null) {
         shaderInstance.field_29478.method_1251(RenderSystem.getShaderFogEnd());
      }

      if (shaderInstance.field_29479 != null) {
         shaderInstance.field_29479.method_1253(RenderSystem.getShaderFogColor());
      }

      if (shaderInstance.field_36373 != null) {
         shaderInstance.field_36373.method_35649(RenderSystem.getShaderFogShape().method_40036());
      }

      if (shaderInstance.field_29472 != null) {
         shaderInstance.field_29472.method_1250(RenderSystem.getTextureMatrix());
      }

      if (shaderInstance.field_29481 != null) {
         shaderInstance.field_29481.method_1251(RenderSystem.getShaderGameTime());
      }

      if (shaderInstance.field_29473 != null) {
         shaderInstance.field_29473.method_1255(screenWidth, screenHeight);
      }

      if (shaderInstance.field_29480 != null) {
         shaderInstance.field_29480.method_1251(RenderSystem.getShaderLineWidth());
      }

      RenderSystem.setupShaderLights(shaderInstance);
      shaderInstance.method_34586();
   }

   public static void finishShader(class_5944 shaderInstance) {
      shaderInstance.method_34585();
   }

   public static void pushDisableFog() {
      previousFogStart = RenderSystem.getShaderFogStart();
      RenderSystem.setShaderFogStart(Float.MAX_VALUE);
   }

   public static void popDisableFog() {
      RenderSystem.setShaderFogStart(previousFogStart);
   }

   public static void pushModelViewMatrix(Matrix4f matrix4f) {
      Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
      modelViewStack.pushMatrix();
      modelViewStack.set(matrix4f);
      tryApplyModelViewMatrix();
   }

   public static void pushModelViewStackWithIdentity() {
      Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
      modelViewStack.pushMatrix();
      modelViewStack.identity();
      tryApplyModelViewMatrix();
   }

   public static void popModelViewStack() {
      Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
      modelViewStack.popMatrix();
      tryApplyModelViewMatrix();
   }

   public static void setupFlatLighting() {
      RenderSystem.setShaderLights(new Vector3f(0.0F, 0.0F, 1.0F), new Vector3f(0.0F, 0.0F, 1.0F));
   }

   public static void setup3DLighting() {
      class_308.method_24211();
   }

   public static void bindSampler(class_5944 compiledShaderProgram, String name, int rawTextureId) {
      compiledShaderProgram.method_34583(name, rawTextureId);
   }

   public static void bindSampler(class_5944 compiledShaderProgram, String name, AxiomGpuTexture textureId) {
      compiledShaderProgram.method_34583(name, textureId.glId());
   }
}

package com.moulberry.axiom;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.core_rendering.AxiomGpuTexture;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.utils.ColourUtils;
import com.moulberry.axiom.versioning.input_events.LegacyCharacterEvent;
import com.moulberry.axiom.versioning.input_events.LegacyKeyEvent;
import java.net.URI;
import java.util.function.Supplier;
import net.minecraft.class_1011;
import net.minecraft.class_1041;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_1297;
import net.minecraft.class_156;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_293;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_338;
import net.minecraft.class_364;
import net.minecraft.class_407;
import net.minecraft.class_4071;
import net.minecraft.class_4184;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_5944;
import net.minecraft.class_6367;
import net.minecraft.class_8016;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;

public class VersionUtilsClient {
   public static void PoseStack_rotate(class_4587 poseStack, Quaternionf by) {
      poseStack.method_22907(by);
   }

   public static void openLinkScreen(String url) {
      URI uri;
      try {
         uri = new URI(url);
      } catch (Exception ignored) {
         return;
      }

      class_310.method_1551().field_1705.field_2035.method_1507(new class_407(open -> {
         if (open) {
            class_156.method_668().method_673(uri);
         }

         class_310.method_1551().field_1705.field_2035.method_1507(null);
      }, url, false));
   }

   public static boolean RenderTarget_hasDepth(class_276 renderTarget) {
      return renderTarget.field_1478;
   }

   public static void Blaze3D_openUri(URI uri) {
      class_156.method_668().method_673(uri);
   }

   public static void RenderPass_setUniform(Dummy renderPass, String name, AxiomGpuTexture textureView, Dummy sampler) {
      VersionUtils.doNothing4(renderPass, name, textureView, sampler);
   }

   public static Dummy RenderSystem_getCompiledPipeline(Dummy renderPipeline) {
      return renderPipeline;
   }

   public static void GuiGraphics_text(class_332 graphics, class_327 font, class_2561 str, int x, int y, int color) {
      graphics.method_27535(font, str, x, y, color);
   }

   public static Matrix4fc RenderSystem_getModelViewMatrixCopy() {
      return new Matrix4f(RenderSystem.getModelViewMatrix());
   }

   public static class_338 Gui_Hud_getChat(class_329 gui) {
      return gui.method_1743();
   }

   public static boolean Gui_Hud_isHidden(class_329 gui) {
      return gui.field_2035.field_1690.field_1842;
   }

   public static void Minecraft_LevelExtractor_allChanged(class_310 mc) {
      mc.field_1769.method_3279();
   }

   public static class_437 Gui_screen(class_329 gui) {
      return gui.field_2035.field_1755;
   }

   public static class_4071 Gui_overlay(class_329 gui) {
      return gui.field_2035.method_18506();
   }

   public static void Gui_setScreen(class_329 gui, class_437 screen) {
      gui.field_2035.method_1507(screen);
   }

   public static class_243 Camera_position(class_4184 camera) {
      return camera.method_19326();
   }

   public static class_293 DefaultVertexFormat_POSITION_COLOR_NORMAL_LINE_WIDTH() {
      return class_290.field_29337;
   }

   public static class_4588 VertexConsumer_setLineWidth(class_4588 vertexConsumer, float lineWidth) {
      return legacySetLineWidthIgnored(vertexConsumer, lineWidth);
   }

   public static class_4588 legacySetLineWidthIgnored(class_4588 vertexConsumer, float lineWidth) {
      return vertexConsumer;
   }

   public static boolean legacyGuiEventListenerKeyPressed(class_364 guiEventListener, LegacyKeyEvent keyEvent) {
      return guiEventListener.method_25404(keyEvent.key(), keyEvent.scancode(), keyEvent.modifiers());
   }

   public static boolean GuiEventListener_keyPressed(class_364 guiEventListener, LegacyKeyEvent keyEvent) {
      return legacyGuiEventListenerKeyPressed(guiEventListener, keyEvent);
   }

   public static boolean legacyGuiEventListenerCharTyped(class_364 guiEventListener, LegacyCharacterEvent characterEvent) {
      return guiEventListener.method_25400(characterEvent.character(), characterEvent.modifiers());
   }

   public static boolean GuiEventListener_charTyped(class_364 guiEventListener, LegacyCharacterEvent characterEvent) {
      return legacyGuiEventListenerCharTyped(guiEventListener, characterEvent);
   }

   public static boolean legacyKeyMappingMatches(class_304 keyMapping, LegacyKeyEvent keyEvent) {
      return keyMapping.method_1417(keyEvent.key(), keyEvent.scancode());
   }

   public static boolean KeyMapping_matches(class_304 keyMapping, LegacyKeyEvent keyEvent) {
      return legacyKeyMappingMatches(keyMapping, keyEvent);
   }

   public static boolean InputQuirks_REPLACE_CTRL_KEY_WITH_CMD_KEY() {
      return class_310.field_1703;
   }

   public static class_1297 Minecraft_getCameraEntity(class_310 minecraft) {
      return minecraft.field_1719;
   }

   public static boolean wasteFirstBoolean(Object ignored, boolean value) {
      return value;
   }

   public static boolean Minecraft_hasShiftDown(class_310 minecraft) {
      return wasteFirstBoolean(minecraft, class_437.method_25442());
   }

   public static boolean Minecraft_hasControlDown(class_310 minecraft) {
      return wasteFirstBoolean(minecraft, class_437.method_25441());
   }

   public static boolean Minecraft_hasAltDown(class_310 minecraft) {
      return wasteFirstBoolean(minecraft, class_437.method_25443());
   }

   public static long Window_handle(class_1041 window) {
      return window.method_4490();
   }

   public static float getPartialTick(class_310 minecraft) {
      return minecraft.method_60646().method_60637(true);
   }

   public static void RenderPass_drawIndexed(Dummy renderPass, int indexCount, int instanceCount, int firstIndex, int vertexOffset, int firstInstance) {
      legacyDrawIndexed(renderPass, indexCount, instanceCount, firstIndex, vertexOffset, firstInstance);
   }

   public static void legacyDrawIndexed(Dummy renderPass, int indexCount, int instanceCount, int firstIndex, int vertexOffset, int firstInstance) {
   }

   public static AxiomGpuTexture GpuTextureView_texture(AxiomGpuTexture textureView) {
      return textureView;
   }

   public static AxiomGpuTexture RenderTarget_getDepthTextureView(class_276 renderTarget) {
      return new AxiomGpuTexture(renderTarget.method_30278());
   }

   public static AxiomGpuTexture RenderTarget_getColorTextureView(class_276 renderTarget) {
      return new AxiomGpuTexture(renderTarget.method_30277());
   }

   public static AxiomGpuTexture AbstractTexture_getTextureView(class_1044 abstractTexture) {
      return new AxiomGpuTexture(abstractTexture.method_4624());
   }

   public static void RenderSystem_setShaderTexture(int binding, AxiomGpuTexture texture) {
      RenderSystem.setShaderTexture(binding, texture.glId());
   }

   public static AxiomGpuTexture RenderSystem_getShaderTexture(int binding) {
      return new AxiomGpuTexture(RenderSystem.getShaderTexture(binding));
   }

   public static AxiomGpuTexture RenderTarget_getDepthTexture(class_276 renderTarget) {
      return new AxiomGpuTexture(renderTarget.method_30278());
   }

   public static AxiomGpuTexture RenderTarget_getColorTexture(class_276 renderTarget) {
      return new AxiomGpuTexture(renderTarget.method_30277());
   }

   public static AxiomGpuTexture DynamicTexture_getTexture(class_1043 dynamicTexture) {
      return new AxiomGpuTexture(dynamicTexture.method_4624());
   }

   public static class_1043 DynamicTexture_newFromNativeImage(Supplier<String> name, class_1011 nativeImage) {
      return helperCreateFromNativeImageDynamicTexture(name, nativeImage);
   }

   public static class_1043 helperCreateFromNativeImageDynamicTexture(Supplier<String> name, class_1011 nativeImage) {
      return new class_1043(nativeImage);
   }

   public static class_1043 DynamicTexture_newWithSize(String name, int width, int height, boolean clear) {
      return helperCreateNewWithSizeDynamicTexture(name, width, height, clear);
   }

   public static class_1043 helperCreateNewWithSizeDynamicTexture(String name, int width, int height, boolean clear) {
      return new class_1043(width, height, clear);
   }

   public static class_6367 TextureTarget_new(String name, int width, int height, Dummy colorFormat, Dummy depthFormat) {
      return legacyCreateNewTextureTarget(name, width, height, colorFormat, depthFormat);
   }

   public static class_6367 legacyCreateNewTextureTarget(String name, int width, int height, Dummy colorFormat, Dummy depthFormat) {
      return new class_6367(width, height, depthFormat != null, class_310.field_1703);
   }

   private static void RenderTarget_resize(class_276 renderTarget, int width, int height) {
      renderTarget.method_1234(width, height, class_310.field_1703);
   }

   private static int NativeImage_getPixel(class_1011 nativeImage, int x, int y) {
      return ColourUtils.abgrToArgb(nativeImage.method_4315(x, y));
   }

   private static void NativeImage_setPixel(class_1011 nativeImage, int x, int y, int argb) {
      nativeImage.method_4305(x, y, ColourUtils.argbToAbgr(argb));
   }

   private static void GlStateManager_clear(int clearFlags) {
      GlStateManager._clear(clearFlags, class_310.field_1703);
   }

   private static int CompiledShaderProgram_getProgramId(class_5944 compiledShaderProgram) {
      return compiledShaderProgram.method_1270();
   }

   private static void GuiGraphicsExtractor_blitSprite(
      class_332 guiGraphics, Dummy pipeline, class_2960 resourceLocation, int x, int y, int width, int height, int colour
   ) {
      genericBlitSprite(guiGraphics, pipeline, resourceLocation, x, y, width, height, colour);
   }

   private static void GuiGraphicsExtractor_blitSprite(class_332 guiGraphics, Dummy pipeline, class_2960 resourceLocation, int x, int y, int width, int height) {
      genericBlitSprite(guiGraphics, pipeline, resourceLocation, x, y, width, height);
   }

   public static void genericBlitSprite(class_332 guiGraphics, Dummy pipeline, class_2960 resourceLocation, int x, int y, int width, int height) {
      guiGraphics.method_52706(resourceLocation, x, y, width, height);
   }

   public static void genericBlitSprite(class_332 guiGraphics, Dummy pipeline, class_2960 resourceLocation, int x, int y, int width, int height, int colour) {
      guiGraphics.method_52706(resourceLocation, x, y, width, height);
   }

   public static void legacyBlitSprite(class_332 guiGraphics, class_2960 resourceLocation, int x, int y, int width, int height, int colour) {
      class_2960 newLocation = class_2960.method_60655(resourceLocation.method_12836(), "textures/gui/sprites/" + resourceLocation.method_12832() + ".png");
      genericInnerBlit(guiGraphics, newLocation, x, x + width, y, y + height, 0.0F, 1.0F, 0.0F, 1.0F, colour);
   }

   public static void GuiGraphicsExtractor_blit(
      class_332 guiGraphics, Dummy pipeline, class_2960 resourceLocation, int x, int y, float texX, float texY, int w, int h, int atlasW, int atlasH
   ) {
      genericBlit(guiGraphics, pipeline, resourceLocation, x, y, texX, texY, w, h, atlasW, atlasH, -1);
   }

   public static void GuiGraphicsExtractor_blit(
      class_332 guiGraphics,
      Dummy pipeline,
      class_2960 resourceLocation,
      int x,
      int y,
      float texX,
      float texY,
      int w,
      int h,
      int atlasW,
      int atlasH,
      int colour
   ) {
      genericBlit(guiGraphics, pipeline, resourceLocation, x, y, texX, texY, w, h, atlasW, atlasH, colour);
   }

   public static void genericBlit(
      class_332 guiGraphics,
      Dummy pipeline,
      class_2960 resourceLocation,
      int x,
      int y,
      float texX,
      float texY,
      int w,
      int h,
      int atlasW,
      int atlasH,
      int colour
   ) {
      genericBlit(guiGraphics, pipeline, resourceLocation, x, y, texX, texY, w, h, w, h, atlasW, atlasH, colour);
   }

   public static void GuiGraphicsExtractor_blit(
      class_332 guiGraphics,
      Dummy pipeline,
      class_2960 resourceLocation,
      int x,
      int y,
      float texX,
      float texY,
      int w,
      int h,
      int texW,
      int texH,
      int atlasW,
      int atlasH
   ) {
      genericBlit(guiGraphics, pipeline, resourceLocation, x, y, texX, texY, w, h, texW, texH, atlasW, atlasH, -1);
   }

   public static void GuiGraphicsExtractor_blit(
      class_332 guiGraphics,
      Dummy pipeline,
      class_2960 resourceLocation,
      int x,
      int y,
      float texX,
      float texY,
      int w,
      int h,
      int texW,
      int texH,
      int atlasW,
      int atlasH,
      int colour
   ) {
      genericBlit(guiGraphics, pipeline, resourceLocation, x, y, texX, texY, w, h, texW, texH, atlasW, atlasH, colour);
   }

   public static void genericBlit(
      class_332 guiGraphics,
      Dummy pipeline,
      class_2960 resourceLocation,
      int x,
      int y,
      float texX,
      float texY,
      int w,
      int h,
      int texW,
      int texH,
      int atlasW,
      int atlasH,
      int colour
   ) {
      genericInnerBlit(guiGraphics, resourceLocation, x, x + w, y, y + h, texX / atlasW, (texX + texW) / atlasW, texY / atlasH, (texY + texH) / atlasH, colour);
   }

   private static void genericInnerBlit(
      class_332 guiGraphics, class_2960 resourceLocation, int left, int right, int top, int bottom, float u0, float u1, float v0, float v1, int colour
   ) {
      Matrix4f matrix = guiGraphics.method_51448().method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      AxiomRenderer.setMainTexture(resourceLocation);

      try (AxiomVertexData vertexData = new AxiomVertexData()) {
         vertexData.update(class_5596.field_27382, class_290.field_1575, bufferBuilder -> {
            bufferBuilder.method_22918(matrix, left, top, 0.0F).method_22913(u0, v0).method_39415(colour);
            bufferBuilder.method_22918(matrix, left, bottom, 0.0F).method_22913(u0, v1).method_39415(colour);
            bufferBuilder.method_22918(matrix, right, bottom, 0.0F).method_22913(u1, v1).method_39415(colour);
            bufferBuilder.method_22918(matrix, right, top, 0.0F).method_22913(u1, v0).method_39415(colour);
         });
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.POSITION_TEX_COLOR, null, vertexData.upload());
      }
   }

   public static void blit256(class_332 guiGraphics, class_2960 resourceLocation, int x, int y, int u, int v, int w, int h) {
      guiGraphics.method_25302(resourceLocation, x, y, u, v, w, h);
   }

   private static class_4588 BufferBuilder_addVertex(class_4588 bufferBuilder, class_4665 pose, float x, float y, float z) {
      return bufferBuilder.method_56824(pose, x, y, z);
   }

   private static class_4588 BufferBuilder_addVertex(class_4588 bufferBuilder, Matrix4f matrix, float x, float y, float z) {
      return bufferBuilder.method_22918(matrix, x, y, z);
   }

   public static class_4588 helperOldAddVertex(class_4588 bufferBuilder, Matrix4f pose, float x, float y, float z) {
      throw new AssertionError();
   }

   private static class_4588 BufferBuilder_addVertex(class_4588 bufferBuilder, float x, float y, float z) {
      return bufferBuilder.method_22912(x, y, z);
   }

   public static class_4588 helperOldAddVertex(class_4588 bufferBuilder, float x, float y, float z) {
      throw new AssertionError();
   }

   private static class_4588 VertexConsumer_setUv(class_4588 bufferBuilder, float u, float v) {
      return bufferBuilder.method_22913(u, v);
   }

   private static class_4588 VertexConsumer_setUv1(class_4588 bufferBuilder, int u, int v) {
      return bufferBuilder.method_60796(u, v);
   }

   private static class_4588 VertexConsumer_setUv2(class_4588 bufferBuilder, int u, int v) {
      return bufferBuilder.method_22921(u, v);
   }

   private static class_4588 VertexConsumer_setNormal(class_4588 bufferBuilder, float x, float y, float z) {
      return bufferBuilder.method_22914(x, y, z);
   }

   private static class_4588 VertexConsumer_setNormal(class_4588 vertexConsumer, class_4665 pose, float x, float y, float z) {
      return vertexConsumer.method_60831(pose, x, y, z);
   }

   private static class_4588 VertexConsumer_setColor(class_4588 bufferBuilder, int color) {
      return bufferBuilder.method_39415(color);
   }

   private static class_4588 VertexConsumer_setColor(class_4588 bufferBuilder, int r, int g, int b, int a) {
      return bufferBuilder.method_1336(r, g, b, a);
   }

   private static class_4588 VertexConsumer_setColor(class_4588 bufferBuilder, float r, float g, float b, float a) {
      return bufferBuilder.method_22915(r, g, b, a);
   }

   private static class_9801 BufferBuilder_build(class_287 bufferBuilder) {
      return bufferBuilder.method_60794();
   }

   public static class_9801 helperOldBufferBuilderEndOrDiscard(class_287 bufferBuilder) {
      throw new AssertionError();
   }

   private static class_9801 BufferBuilder_buildOrThrow(class_287 bufferBuilder) {
      return bufferBuilder.method_60800();
   }

   public static class_9801 helperOldBufferBuilderEnd(class_287 bufferBuilder) {
      throw new AssertionError();
   }

   private static void MeshData_close(class_9801 meshData) {
      meshData.close();
   }

   public static void PoseStack_mulPose(class_4587 poseStack, Matrix4fc matrix4fc) {
      poseStack.method_34425(matrix4fcToMatrix4f(matrix4fc));
   }

   public static Matrix4f matrix4fcToMatrix4f(Matrix4fc matrix4fc) {
      return matrix4fc instanceof Matrix4f matrix4f ? matrix4f : new Matrix4f(matrix4fc);
   }

   private static void clearFocus(class_437 screen) {
      screen.method_48267();
   }

   public static void helperClearFocus(class_437 screen) {
      class_8016 componentPath = screen.method_48218();
      if (componentPath != null) {
         componentPath.method_48195(false);
      }
   }
}

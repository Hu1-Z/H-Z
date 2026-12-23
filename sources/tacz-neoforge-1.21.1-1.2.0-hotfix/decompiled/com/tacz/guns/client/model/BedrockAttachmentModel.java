package com.tacz.guns.client.model;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.client.model.bedrock.BedrockCube;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.model.bedrock.ModelRendererWrapper;
import com.tacz.guns.client.model.functional.BeamRenderer;
import com.tacz.guns.client.model.functional.RangefinderImpactPredictionRender;
import com.tacz.guns.client.model.functional.TextShowRender;
import com.tacz.guns.client.renderer.scope.ScopeLensRenderer;
import com.tacz.guns.client.resource.pojo.display.attachment.ScopeLensConfig;
import com.tacz.guns.client.resource.pojo.display.gun.TextShow;
import com.tacz.guns.client.resource.pojo.model.BedrockModelPOJO;
import com.tacz.guns.client.resource.pojo.model.BedrockVersion;
import com.tacz.guns.client.resource.pojo.model.BonesItem;
import com.tacz.guns.client.util.FirstPersonRenderMath;
import com.tacz.guns.compat.ar.ARCompat;
import com.tacz.guns.compat.iris.IrisCompat;
import com.tacz.guns.config.ClientConfig;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.util.RenderHelper;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public class BedrockAttachmentModel extends BedrockAnimatedModel {
   private static final String SCOPE_VIEW_NODE = "scope_view";
   private static final String SCOPE_BODY_NODE = "scope_body";
   private static final String OCULAR_RING_NODE = "ocular_ring";
   private static final String DIVISION_NODE = "division";
   private static final String OCULAR_NODE = "ocular";
   private static final String OCULAR_SIGHT_NODE = "ocular_sight";
   private static final String OCULAR_SCOPE_NODE = "ocular_scope";
   private static final Pattern OCULAR_PATTERN = Pattern.compile("^(ocular|ocular_sight|ocular_scope)(_(\\d+))?$");
   private static final String RANGEFINDER_IMPACT_PREDICTION_NODE = "rangefinder_impact_prediction_pos";
   private static final Pattern LASER_BEAM_PATTERN = Pattern.compile("^laser_beam(_(\\d+))?$");
   protected List<List<BedrockPart>> scopeViewPaths;
   @Nullable
   protected List<BedrockPart> scopeBodyPath;
   @Nullable
   protected List<BedrockPart> ocularRingPath;
   protected List<List<BedrockPart>> ocularNodePaths;
   protected List<Boolean> isScopeOcular;
   protected List<List<BedrockPart>> divisionNodePaths;
   @Nullable
   protected List<List<BedrockPart>> laserBeamPaths;
   @Nullable
   private ItemStack currentGunItem;
   @Nullable
   private ItemStack attachmentItem;
   private boolean isScope = false;
   private boolean isSight = false;
   private ScopeLensConfig scopeLens = new ScopeLensConfig();
   private float scopeViewRadiusModifier = 1.0F;

   public BedrockAttachmentModel(BedrockModelPOJO pojo, BedrockVersion version) {
      super(pojo, version);
      this.scopeViewPaths = new ArrayList<>();
      this.ocularNodePaths = new ArrayList<>();
      this.isScopeOcular = new ArrayList<>();
      this.divisionNodePaths = new ArrayList<>();
      this.laserBeamPaths = new ArrayList<>();
      List<BedrockPart> path = this.getPath(this.modelMap.get("scope_view"));

      for (int i = 2; path != null; path = this.getPath(this.modelMap.get("scope_view_" + i++))) {
         this.scopeViewPaths.add(path);
      }

      TreeMap<Integer, BedrockAttachmentModel.OcularWrapper> map = new TreeMap<>();

      for (Entry<String, ModelRendererWrapper> entry : this.modelMap.entrySet()) {
         Matcher matcher = OCULAR_PATTERN.matcher(entry.getKey());
         if (matcher.matches()) {
            int num = 1;
            String numStr = matcher.group(3);
            if (numStr != null) {
               num = Integer.parseInt(numStr);
            }

            String type = matcher.group(1);
            boolean isScope = "ocular_scope".equals(type);
            map.put(num, new BedrockAttachmentModel.OcularWrapper(entry.getValue(), isScope));
         }

         if (LASER_BEAM_PATTERN.matcher(entry.getKey()).find()) {
            this.laserBeamPaths.add(this.getPath(entry.getValue()));
         }
      }

      for (BedrockAttachmentModel.OcularWrapper wrapper : map.values()) {
         this.ocularNodePaths.add(this.getPath(wrapper.renderer));
         this.isScopeOcular.add(wrapper.isScope);
      }

      ModelRendererWrapper divisionModel = this.modelMap.get("division");
      path = this.getPath(this.modelMap.get("division"));
      int var14 = 2;

      while (path != null) {
         this.divisionNodePaths.add(path);
         divisionModel.setHidden(true);
         divisionModel = this.modelMap.get("division_" + var14++);
         path = this.getPath(divisionModel);
      }

      this.scopeBodyPath = this.getPath(this.modelMap.get("scope_body"));
      this.ocularRingPath = this.getPath(this.modelMap.get("ocular_ring"));
   }

   @Override
   protected float getExtraCubeInflate(BonesItem bone) {
      if (ClientConfig.CLIENT_CONFIG_SPEC != null && ClientConfig.CLIENT_CONFIG_SPEC.isLoaded() && (Boolean)RenderConfig.ENABLE_OCULAR_INFLATE.get()) {
         for (int i = 0; bone != null && i < this.indexBones.size(); i++) {
            if (OCULAR_PATTERN.matcher(bone.getName()).matches()) {
               return ((Double)RenderConfig.OCULAR_INFLATE.get()).floatValue();
            }

            bone = this.indexBones.get(bone.getParent());
         }

         return 0.0F;
      } else {
         return 0.0F;
      }
   }

   @Nullable
   public List<BedrockPart> getScopeViewPath(int viewSwitchCount) {
      if (this.scopeViewPaths.isEmpty()) {
         return null;
      } else {
         return viewSwitchCount >= this.scopeViewPaths.size() ? this.scopeViewPaths.get(0) : this.scopeViewPaths.get(viewSwitchCount);
      }
   }

   public void setIsScope(boolean isScope) {
      this.isScope = isScope;
   }

   public void setIsSight(boolean isSight) {
      this.isSight = isSight;
   }

   public boolean isScope() {
      return this.isScope;
   }

   public boolean isSight() {
      return this.isSight;
   }

   public void setScopeLens(ScopeLensConfig scopeLens) {
      this.scopeLens = scopeLens;
   }

   public void setScopeViewRadiusModifier(float scopeViewRadiusModifier) {
      this.scopeViewRadiusModifier = scopeViewRadiusModifier;
   }

   public void setTextShowList(Map<String, TextShow> textShowList) {
      textShowList.forEach((name, textShow) -> this.setFunctionalRenderer(name, bedrockPart -> new TextShowRender(this, textShow, this.currentGunItem)));
      boolean hasRangefinder = textShowList.values().stream().anyMatch(textShow -> textShow.getRangefinder() != null);
      if (hasRangefinder && this.modelMap.containsKey("rangefinder_impact_prediction_pos")) {
         this.setFunctionalRenderer("rangefinder_impact_prediction_pos", bedrockPart -> new RangefinderImpactPredictionRender(this));
      }
   }

   public void render(
      @Nullable ItemStack attachmentItem,
      ItemStack currentGunItem,
      PoseStack matrixStack,
      ItemDisplayContext transformType,
      RenderType renderType,
      int light,
      int overlay
   ) {
      this.render(attachmentItem, currentGunItem, matrixStack, transformType, renderType, light, overlay, 1.0F);
   }

   public void render(
      @Nullable ItemStack attachmentItem,
      ItemStack currentGunItem,
      PoseStack matrixStack,
      ItemDisplayContext transformType,
      RenderType renderType,
      int light,
      int overlay,
      float alpha
   ) {
      this.render(attachmentItem, currentGunItem, matrixStack, transformType, renderType, light, overlay, alpha, RenderHelper.getBufferSource(transformType));
   }

   public void render(
      @Nullable ItemStack attachmentItem,
      ItemStack currentGunItem,
      PoseStack matrixStack,
      ItemDisplayContext transformType,
      RenderType renderType,
      int light,
      int overlay,
      float alpha,
      MultiBufferSource bufferSource
   ) {
      this.currentGunItem = currentGunItem;
      this.attachmentItem = attachmentItem;
      if (transformType.firstPerson()) {
         if (this.isScope && this.isSight) {
            this.renderBoth(matrixStack, transformType, renderType, light, overlay, bufferSource);
         } else if (this.isScope) {
            this.renderScope(matrixStack, transformType, renderType, light, overlay, bufferSource);
         } else if (this.isSight) {
            this.renderSight(matrixStack, transformType, renderType, light, overlay, bufferSource);
         }
      } else {
         if (this.scopeBodyPath != null) {
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath, alpha, bufferSource);
         }

         if (this.ocularRingPath != null) {
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularRingPath, alpha, bufferSource);
         }
      }

      if (!this.isScope && !this.isSight && this.laserBeamPaths != null) {
         for (List<BedrockPart> entry : this.laserBeamPaths) {
            BeamRenderer.renderLaserBeam(attachmentItem, matrixStack, transformType, entry, bufferSource);
         }
      }

      super.render(matrixStack, transformType, renderType, light, overlay, 1.0F, 1.0F, 1.0F, alpha, bufferSource);
      if ((this.isScope || this.isSight) && this.laserBeamPaths != null) {
         for (List<BedrockPart> entry : this.laserBeamPaths) {
            BeamRenderer.renderLaserBeam(attachmentItem, matrixStack, transformType, entry, bufferSource);
         }
      }
   }

   private Vector3f getBedrockPartCenter(PoseStack poseStack, @Nonnull List<BedrockPart> path) {
      poseStack.pushPose();

      for (BedrockPart part : path) {
         part.translateAndRotateAndScale(poseStack);
      }

      Vector3f result = FirstPersonRenderMath.viewPosition(RenderSystem.getModelViewMatrix(), poseStack.last().pose());
      poseStack.popPose();
      return result;
   }

   private void renderTempPart(
      PoseStack poseStack,
      ItemDisplayContext transformType,
      RenderType renderType,
      int light,
      int overlay,
      @Nonnull List<BedrockPart> path,
      MultiBufferSource bufferSource
   ) {
      this.renderTempPart(poseStack, transformType, renderType, light, overlay, path, 1.0F, bufferSource);
   }

   private void renderTempPart(
      PoseStack poseStack,
      ItemDisplayContext transformType,
      RenderType renderType,
      int light,
      int overlay,
      @Nonnull List<BedrockPart> path,
      float alpha,
      MultiBufferSource bufferSource
   ) {
      poseStack.pushPose();

      for (int i = 0; i < path.size() - 1; i++) {
         path.get(i).translateAndRotateAndScale(poseStack);
      }

      BedrockPart part = path.get(path.size() - 1);
      part.visible = true;
      VertexConsumer vertexConsumer = bufferSource.getBuffer(renderType);
      part.render(poseStack, transformType, vertexConsumer, light, overlay, 1.0F, 1.0F, 1.0F, alpha, bufferSource);
      if (!IrisCompat.endBatch(bufferSource)) {
         RenderHelper.endBatch(bufferSource, renderType);
      }

      part.visible = false;
      poseStack.popPose();
   }

   private void renderOcularStencil(
      PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, boolean isScope, MultiBufferSource bufferSource
   ) {
      if (!this.ocularNodePaths.isEmpty()) {
         RenderSystem.colorMask(false, false, false, false);
         RenderSystem.depthMask(false);
         RenderSystem.stencilMask(255);
         RenderSystem.stencilOp(7680, 7680, 7681);

         for (int i = this.ocularNodePaths.size() - 1; i >= 0; i--) {
            if (isScope == this.isScopeOcular.get(i)) {
               RenderSystem.stencilFunc(516, i + 1, 255);
               this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularNodePaths.get(i), bufferSource);
            }
         }

         RenderSystem.stencilOp(7680, 7680, 7680);
         RenderSystem.depthMask(true);
         RenderSystem.colorMask(true, true, true, true);
      }
   }

   private void renderDivisionOnly(
      PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, MultiBufferSource bufferSource
   ) {
      if (!this.divisionNodePaths.isEmpty()) {
         RenderSystem.disableDepthTest();

         for (int i = 0; i < this.divisionNodePaths.size(); i++) {
            RenderSystem.stencilFunc(514, i + 1, 255);
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.divisionNodePaths.get(i), bufferSource);
         }

         RenderSystem.enableDepthTest();
      }
   }

   private void renderOcularAndDivision(
      PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, boolean selective, MultiBufferSource bufferSource
   ) {
      if (!this.ocularNodePaths.isEmpty()) {
         RenderSystem.stencilOp(7680, 7680, 5386);
         RenderSystem.colorMask(false, false, false, false);
         RenderSystem.depthMask(false);
         float rad = 80.0F * this.scopeViewRadiusModifier;
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            rad *= IClientPlayerGunOperator.fromLocalPlayer(player)
               .getClientAimingProgress(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
         }

         Matrix4f viewToRender = FirstPersonRenderMath.viewToRender(RenderSystem.getModelViewMatrix());

         for (int i = 0; i < this.ocularNodePaths.size(); i++) {
            if (!selective || this.isScopeOcular.get(i)) {
               RenderSystem.stencilFunc(514, i + 1, 255);
               Vector3f ocularCenter = this.getBedrockPartCenter(matrixStack, this.ocularNodePaths.get(i));
               float centerX = ocularCenter.x() * 16.0F * 90.0F;
               float centerY = ocularCenter.y() * 16.0F * 90.0F;
               BufferBuilder builder = Tesselator.getInstance().begin(Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
               builder.addVertex(viewToRender, centerX, centerY, -90.0F).setColor(255, 255, 255, 255);

               for (int j = 0; j <= 90; j++) {
                  float angle = j * (float) (Math.PI * 2) / 90.0F;
                  float sin = Mth.sin(angle);
                  float cos = Mth.cos(angle);
                  builder.addVertex(viewToRender, centerX + cos * rad, centerY + sin * rad, -90.0F).setColor(255, 255, 255, 255);
               }

               BufferUploader.drawWithShader(builder.buildOrThrow());
            }
         }

         RenderSystem.depthMask(true);
         RenderSystem.colorMask(true, true, true, true);
         RenderSystem.stencilOp(7680, 7680, 7680);

         for (int i = 0; i < this.ocularNodePaths.size() && i < this.divisionNodePaths.size(); i++) {
            if (i > 127) {
               throw new IllegalArgumentException("Index of oculus is out of range for 127");
            }

            if (selective && !this.isScopeOcular.get(i)) {
               RenderSystem.stencilFunc(514, i + 1, 255);
               this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.divisionNodePaths.get(i), bufferSource);
            } else {
               RenderSystem.stencilFunc(514, i + 1, 255);
               this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularNodePaths.get(i), bufferSource);
               int b = ~(i + 1) & 0xFF;
               RenderSystem.stencilFunc(514, b, 255);
               Vector3f center = this.getBedrockPartCenter(matrixStack, this.ocularNodePaths.get(i));
               List<BedrockPart> ocular = this.ocularNodePaths.get(i);
               List<BedrockPart> division = this.divisionNodePaths.get(i);
               if (!ScopeLensRenderer.capture(
                  center.x() * 16.0F * 90.0F,
                  center.y() * 16.0F * 90.0F,
                  rad,
                  b,
                  this.scopeLens,
                  bounds -> this.captureLensBounds(matrixStack, ocular, bounds),
                  buffers -> this.captureLensDivision(matrixStack, transformType, renderType, light, overlay, division, buffers)
               )) {
                  this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.divisionNodePaths.get(i), bufferSource);
               }
            }
         }
      }
   }

   private void captureLensBounds(PoseStack poseStack, List<BedrockPart> path, VertexConsumer bounds) {
      poseStack.pushPose();

      try {
         for (int i = 0; i < path.size() - 1; i++) {
            path.get(i).translateAndRotateAndScale(poseStack);
         }

         this.captureLensPartBounds(poseStack, path.get(path.size() - 1), bounds);
      } finally {
         poseStack.popPose();
      }
   }

   private void captureLensPartBounds(PoseStack poseStack, BedrockPart part, VertexConsumer bounds) {
      poseStack.pushPose();
      part.translateAndRotateAndScale(poseStack);
      ObjectListIterator var4 = part.cubes.iterator();

      while (var4.hasNext()) {
         BedrockCube cube = (BedrockCube)var4.next();
         cube.compile(poseStack.last(), bounds, 0, 0, 1.0F, 1.0F, 1.0F, 1.0F);
      }

      var4 = part.children.iterator();

      while (var4.hasNext()) {
         BedrockPart child = (BedrockPart)var4.next();
         this.captureLensPartBounds(poseStack, child, bounds);
      }

      poseStack.popPose();
   }

   private void captureLensDivision(
      PoseStack poseStack, ItemDisplayContext context, RenderType type, int light, int overlay, List<BedrockPart> division, MultiBufferSource buffers
   ) {
      List<IFunctionalRenderer> previous = this.delegateRenderers;
      this.delegateRenderers = new ArrayList<>();

      try {
         this.renderTempPart(poseStack, context, type, light, overlay, division, buffers);

         for (int i = 0; i < this.delegateRenderers.size(); i++) {
            this.delegateRenderers.get(i).render(poseStack, buffers.getBuffer(type), context, light, overlay, buffers);
         }
      } finally {
         this.delegateRenderers = previous;
      }
   }

   private void renderBoth(
      PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, MultiBufferSource bufferSource
   ) {
      if (ARCompat.shouldAccelerate()) {
         this.renderBothAccelerated(matrixStack, transformType, renderType, light, overlay, bufferSource);
      } else {
         RenderHelper.enableItemEntityStencilTest();
         RenderSystem.clearStencil(0);
         RenderSystem.clear(1024, Minecraft.ON_OSX);
         if (this.ocularRingPath != null) {
            RenderSystem.stencilFunc(519, 0, 255);
            RenderSystem.stencilOp(7680, 7680, 7680);
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularRingPath, bufferSource);
         }

         this.renderOcularStencil(matrixStack, transformType, renderType, light, overlay, true, bufferSource);
         if (this.scopeBodyPath != null) {
            RenderSystem.stencilFunc(514, 0, 255);
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath, bufferSource);
         }

         this.renderOcularStencil(matrixStack, transformType, renderType, light, overlay, false, bufferSource);
         this.renderOcularAndDivision(matrixStack, transformType, renderType, light, overlay, true, bufferSource);
         RenderSystem.stencilFunc(519, 0, 255);
         RenderHelper.disableItemEntityStencilTest();
         super.render(matrixStack, transformType, renderType, light, overlay, bufferSource);
      }
   }

   private void renderSight(
      PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, MultiBufferSource bufferSource
   ) {
      if (ARCompat.shouldAccelerate()) {
         this.renderSightAccelerated(matrixStack, transformType, renderType, light, overlay, bufferSource);
      } else {
         RenderHelper.enableItemEntityStencilTest();
         RenderSystem.clearStencil(0);
         RenderSystem.clear(1024, Minecraft.ON_OSX);
         this.renderOcularStencil(matrixStack, transformType, renderType, light, overlay, false, bufferSource);
         this.renderDivisionOnly(matrixStack, transformType, renderType, light, overlay, bufferSource);
         RenderSystem.stencilFunc(519, 0, 255);
         RenderHelper.disableItemEntityStencilTest();
         if (this.scopeBodyPath != null) {
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath, bufferSource);
         }

         super.render(matrixStack, transformType, renderType, light, overlay, bufferSource);
      }
   }

   private void renderScope(
      PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, MultiBufferSource bufferSource
   ) {
      if (ARCompat.shouldAccelerate()) {
         this.renderScopeAccelerated(matrixStack, transformType, renderType, light, overlay, bufferSource);
      } else {
         RenderHelper.enableItemEntityStencilTest();
         RenderSystem.clearStencil(0);
         RenderSystem.clear(1024, Minecraft.ON_OSX);
         if (this.ocularRingPath != null) {
            RenderSystem.stencilFunc(519, 0, 255);
            RenderSystem.stencilOp(7680, 7680, 7680);
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularRingPath, bufferSource);
         }

         this.renderOcularStencil(matrixStack, transformType, renderType, light, overlay, false, bufferSource);
         if (this.scopeBodyPath != null) {
            RenderSystem.stencilFunc(514, 0, 255);
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath, bufferSource);
         }

         this.renderOcularAndDivision(matrixStack, transformType, renderType, light, overlay, false, bufferSource);
         RenderSystem.stencilFunc(519, 0, 255);
         RenderHelper.disableItemEntityStencilTest();
         super.render(matrixStack, transformType, renderType, light, overlay, bufferSource);
      }
   }

   public void renderBothAccelerated(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay) {
      this.renderBothAccelerated(matrixStack, transformType, renderType, light, overlay, RenderHelper.getBufferSource(transformType));
   }

   public void renderBothAccelerated(
      PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, MultiBufferSource bufferSource
   ) {
      PoseStack poseStack = new PoseStack();
      poseStack.last().pose().set(matrixStack.last().pose());
      poseStack.last().normal().set(matrixStack.last().normal());
      Runnable before = ARCompat.getRenderBeforeFunction();
      Runnable after = ARCompat.getRenderAfterFunction();
      ARCompat.setRenderLayer(-943);
      ARCompat.setRenderBeforeFunction(() -> {
         before.run();
         RenderHelper.enableItemEntityStencilTest();
         RenderSystem.clearStencil(0);
         RenderSystem.clear(1024, Minecraft.ON_OSX);
         RenderSystem.stencilFunc(519, 0, 255);
         RenderSystem.stencilOp(7680, 7680, 7680);
      });
      ARCompat.setRenderAfterFunction(() -> {
         RenderHelper.disableItemEntityStencilTest();
         after.run();
      });
      if (this.ocularRingPath != null) {
         this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularRingPath, bufferSource);
      }

      ARCompat.resetRenderLayer();
      ARCompat.resetRenderBeforeFunction();
      ARCompat.resetRenderAfterFunction();
      ARCompat.setRenderLayer(-942);
      ARCompat.setRenderBeforeFunction(() -> {
         before.run();
         RenderHelper.enableItemEntityStencilTest();
         ARCompat.disableAcceleration();
         int vao = GL11.glGetInteger(34229);
         BufferUploader.invalidate();
         this.renderOcularStencil(poseStack, transformType, renderType, light, overlay, true, bufferSource);
         GL30.glBindVertexArray(vao);
         ARCompat.resetAcceleration();
         RenderSystem.stencilFunc(514, 0, 255);
      });
      ARCompat.setRenderAfterFunction(() -> {
         ARCompat.disableAcceleration();
         int vao = GL11.glGetInteger(34229);
         BufferUploader.invalidate();
         this.renderOcularStencil(poseStack, transformType, renderType, light, overlay, false, bufferSource);
         this.renderOcularAndDivision(poseStack, transformType, renderType, light, overlay, true, bufferSource);
         GL30.glBindVertexArray(vao);
         ARCompat.resetAcceleration();
         RenderSystem.stencilFunc(519, 0, 255);
         RenderHelper.disableItemEntityStencilTest();
         after.run();
      });
      if (this.scopeBodyPath != null) {
         this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath, bufferSource);
      }

      ARCompat.resetRenderLayer();
      ARCompat.resetRenderBeforeFunction();
      ARCompat.resetRenderAfterFunction();
      ARCompat.setRenderLayer(-941);
      super.render(matrixStack, transformType, renderType, light, overlay, bufferSource);
      ARCompat.resetRenderLayer();
   }

   private void renderSightAccelerated(
      PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, MultiBufferSource bufferSource
   ) {
      PoseStack poseStack = new PoseStack();
      poseStack.last().pose().set(matrixStack.last().pose());
      poseStack.last().normal().set(matrixStack.last().normal());
      Runnable before = ARCompat.getRenderBeforeFunction();
      ARCompat.setRenderLayer(-943);
      ARCompat.setRenderBeforeFunction(() -> {
         before.run();
         RenderHelper.enableItemEntityStencilTest();
         RenderSystem.clearStencil(0);
         RenderSystem.clear(1024, Minecraft.ON_OSX);
         ARCompat.disableAcceleration();
         int vao = GL11.glGetInteger(34229);
         BufferUploader.invalidate();
         this.renderOcularStencil(poseStack, transformType, renderType, light, overlay, false, bufferSource);
         this.renderDivisionOnly(poseStack, transformType, renderType, light, overlay, bufferSource);
         GL30.glBindVertexArray(vao);
         ARCompat.resetAcceleration();
         RenderSystem.stencilFunc(519, 0, 255);
         RenderHelper.disableItemEntityStencilTest();
      });
      if (this.scopeBodyPath != null) {
         this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath, bufferSource);
      }

      super.render(matrixStack, transformType, renderType, light, overlay, bufferSource);
      ARCompat.resetRenderLayer();
      ARCompat.resetRenderBeforeFunction();
   }

   private void renderScopeAccelerated(
      PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, MultiBufferSource bufferSource
   ) {
      PoseStack poseStack = new PoseStack();
      poseStack.last().pose().set(matrixStack.last().pose());
      poseStack.last().normal().set(matrixStack.last().normal());
      Runnable before = ARCompat.getRenderBeforeFunction();
      Runnable after = ARCompat.getRenderAfterFunction();
      ARCompat.setRenderLayer(-943);
      ARCompat.setRenderBeforeFunction(() -> {
         before.run();
         RenderHelper.enableItemEntityStencilTest();
         RenderSystem.clearStencil(0);
         RenderSystem.clear(1024, Minecraft.ON_OSX);
         RenderSystem.stencilFunc(519, 0, 255);
         RenderSystem.stencilOp(7680, 7680, 7680);
      });
      ARCompat.setRenderAfterFunction(() -> {
         RenderHelper.disableItemEntityStencilTest();
         after.run();
      });
      if (this.ocularRingPath != null) {
         this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularRingPath, bufferSource);
      }

      ARCompat.resetRenderLayer();
      ARCompat.resetRenderBeforeFunction();
      ARCompat.resetRenderAfterFunction();
      ARCompat.setRenderLayer(-942);
      ARCompat.setRenderBeforeFunction(() -> {
         before.run();
         RenderHelper.enableItemEntityStencilTest();
         ARCompat.disableAcceleration();
         int vao = GL11.glGetInteger(34229);
         BufferUploader.invalidate();
         this.renderOcularStencil(poseStack, transformType, renderType, light, overlay, false, bufferSource);
         GL30.glBindVertexArray(vao);
         ARCompat.resetAcceleration();
         RenderSystem.stencilFunc(514, 0, 255);
      });
      ARCompat.setRenderAfterFunction(() -> {
         ARCompat.disableAcceleration();
         int vao = GL11.glGetInteger(34229);
         BufferUploader.invalidate();
         this.renderOcularAndDivision(poseStack, transformType, renderType, light, overlay, false, bufferSource);
         GL30.glBindVertexArray(vao);
         ARCompat.resetAcceleration();
         RenderSystem.stencilFunc(519, 0, 255);
         RenderHelper.disableItemEntityStencilTest();
         after.run();
      });
      if (this.scopeBodyPath != null) {
         this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath, bufferSource);
      }

      ARCompat.resetRenderLayer();
      ARCompat.resetRenderBeforeFunction();
      ARCompat.resetRenderAfterFunction();
      ARCompat.setRenderLayer(-941);
      super.render(matrixStack, transformType, renderType, light, overlay, bufferSource);
      ARCompat.resetRenderLayer();
   }

   private static class OcularWrapper {
      public ModelRendererWrapper renderer;
      public boolean isScope;

      public OcularWrapper(ModelRendererWrapper renderer, boolean isScope) {
         this.renderer = renderer;
         this.isScope = isScope;
      }
   }
}

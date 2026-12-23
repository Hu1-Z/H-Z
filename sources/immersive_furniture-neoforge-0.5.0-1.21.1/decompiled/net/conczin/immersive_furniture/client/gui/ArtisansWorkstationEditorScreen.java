package net.conczin.immersive_furniture.client.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Axis;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.client.Utils;
import net.conczin.immersive_furniture.client.gui.components.EffectsComponent;
import net.conczin.immersive_furniture.client.gui.components.MaterialsComponent;
import net.conczin.immersive_furniture.client.gui.components.ModelComponent;
import net.conczin.immersive_furniture.client.gui.components.ParticlesComponent;
import net.conczin.immersive_furniture.client.gui.components.SettingsComponent;
import net.conczin.immersive_furniture.client.gui.components.SoundsComponent;
import net.conczin.immersive_furniture.client.gui.components.SpritesComponent;
import net.conczin.immersive_furniture.client.gui.widgets.StateImageButton;
import net.conczin.immersive_furniture.client.model.ClientModelUtils;
import net.conczin.immersive_furniture.client.model.DynamicAtlas;
import net.conczin.immersive_furniture.config.Config;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.FurnitureDataManager;
import net.conczin.immersive_furniture.data.ModelUtils;
import net.conczin.immersive_furniture.utils.ScopedLock;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ArtisansWorkstationEditorScreen extends ArtisansWorkstationScreen {
   public static final ResourceLocation TEXTURE_CHECKERPLANE = Common.locate("textures/gui/checkerplane.png");
   public static final int TOOLS_WIDTH = 100;
   float camYaw = (float) (-Math.PI * 3.0 / 4.0);
   float camPitch = (float) (-Math.PI / 4);
   float camZoom = 100.0F;
   public FurnitureData data;
   public List<FurnitureData.Element> selectedElements = new LinkedList<>();
   public ArtisansWorkstationEditorScreen.HoverResult hoverResult;
   static final int MAX_HISTORY_SIZE = 20;
   private String lastHistoryHash = "";
   private final Deque<CompoundTag> history = new ArrayDeque<>(20);
   private List<CompoundTag> copiedElements = new LinkedList<>();
   private long lastAutosaveTime = 0L;
   ArtisansWorkstationEditorScreen.DraggingContext draggingContext;
   boolean isRotatingView;
   int lastMouseX;
   int lastMouseY;
   int elementShift = 0;
   final MaterialsComponent materialsComponent = new MaterialsComponent(this);
   final ParticlesComponent particlesComponent = new ParticlesComponent(this);
   final SoundsComponent poundsComponent = new SoundsComponent(this);
   final ModelComponent modelComponent = new ModelComponent(this);
   final EffectsComponent effectsComponent = new EffectsComponent(this);
   final SettingsComponent settingsComponent = new SettingsComponent(this);
   final SpritesComponent spritesComponent = new SpritesComponent(this);
   ArtisansWorkstationEditorScreen.Page currentPage = ArtisansWorkstationEditorScreen.Page.MODEL;
   boolean backwardsCheckerPlane = true;

   public ArtisansWorkstationEditorScreen(FurnitureData data) {
      this.data = data;
   }

   @Override
   public void init() {
      super.init();
      this.clearWidgets();
      this.minecraft = Minecraft.getInstance();
      switch (this.currentPage) {
         case MODEL:
            this.modelComponent.init(this.leftPos, this.topPos, 100, this.windowHeight);
            break;
         case MATERIALS:
            this.materialsComponent.init(this.leftPos, this.topPos, 100, this.windowHeight);
            break;
         case PARTICLES:
            this.particlesComponent.init(this.leftPos, this.topPos, 100, this.windowHeight);
            break;
         case SOUNDS:
            this.poundsComponent.init(this.leftPos, this.topPos, 100, this.windowHeight);
            break;
         case EFFECTS:
            this.effectsComponent.init(this.leftPos, this.topPos, 100, this.windowHeight);
            break;
         case SETTINGS:
            this.settingsComponent.init(this.leftPos, this.topPos, 100, this.windowHeight);
            break;
         case SPRITES:
            this.spritesComponent.init(this.leftPos, this.topPos, 100, this.windowHeight);
      }

      MutableComponent text = Component.translatable("gui.immersive_furniture.tab.cancel");
      StateImageButton button = new StateImageButton(this.leftPos + 4, this.getTopControlY(), 26, 28, 130, 56, TEXTURE, 256, 256, b -> this.cancel(), text);
      button.setTooltip(Tooltip.create(text));
      button.setEnabled(false);
      this.addRenderableWidget(button);
      int x = 16;
      this.addRenderableWidget(this.pagePageButton(ArtisansWorkstationEditorScreen.Page.MODEL, x, 0));
      x += 26;
      if (this.isFirstElement(FurnitureData.ElementType.PARTICLE_EMITTER)) {
         this.addRenderableWidget(this.pagePageButton(ArtisansWorkstationEditorScreen.Page.PARTICLES, x, 156));
         x += 26;
      } else if (this.isFirstElement(FurnitureData.ElementType.SOUND_EMITTER)) {
         this.addRenderableWidget(this.pagePageButton(ArtisansWorkstationEditorScreen.Page.SOUNDS, x, 182));
         x += 26;
      } else if (this.isFirstElement(FurnitureData.ElementType.ELEMENT)) {
         this.addRenderableWidget(this.pagePageButton(ArtisansWorkstationEditorScreen.Page.MATERIALS, x, 26));
         x += 26;
         this.addRenderableWidget(this.pagePageButton(ArtisansWorkstationEditorScreen.Page.EFFECTS, x, 52));
         x += 26;
      } else if (this.isFirstElement(FurnitureData.ElementType.SPRITE) && this.getFirstElement().filter(e -> !e.sprite.item).isPresent()) {
         this.addRenderableWidget(this.pagePageButton(ArtisansWorkstationEditorScreen.Page.SPRITES, x, 104));
         x += 26;
         this.addRenderableWidget(this.pagePageButton(ArtisansWorkstationEditorScreen.Page.EFFECTS, x, 52));
         x += 26;
      }

      this.addRenderableWidget(this.pagePageButton(ArtisansWorkstationEditorScreen.Page.SETTINGS, x, 78));
      MutableComponent helpText = Component.translatable("gui.immersive_furniture.tab.help");
      StateImageButton helpButton = new StateImageButton(
         this.leftPos + this.windowWidth - 30, this.getTopControlY(), 26, 28, 208, 56, TEXTURE, 256, 256, b -> this.openHelp(), helpText
      );
      helpButton.setEnabled(false);
      helpButton.setTooltip(Tooltip.create(helpText));
      this.addRenderableWidget(helpButton);
      this.sideButton(this.getWindowSizeTooltip(), this.topPos + this.windowHeight - 19, 160 + windowSize.ordinal() * 16, 224, false, b -> {
         this.cycleWindowSize();
         this.init();
      });
      this.sideButton(
         this.nightMode ? "gui.immersive_furniture.nightmode" : "gui.immersive_furniture.daymode",
         this.topPos + this.windowHeight - 36,
         208,
         160,
         this.nightMode,
         b -> {
            this.nightMode = !this.nightMode;
            this.init();
         }
      );
      this.sideButton("gui.immersive_furniture.backwards_checkerplane", this.topPos + this.windowHeight - 53, 224, 160, this.backwardsCheckerPlane, b -> {
         this.backwardsCheckerPlane = !this.backwardsCheckerPlane;
         this.init();
      });
      this.sideButton("gui.immersive_furniture.current_state", this.topPos + this.windowHeight - 70, 208 + this.currentState * 16, 224, false, b -> {
         this.currentState = this.currentState == 0 ? 1 : 0;
         this.init();
      });
      this.addHistory();
   }

   private void sideButton(String tooltip, int y, int u, int v, boolean enabled, OnPress action) {
      this.sideButton(Component.translatable(tooltip), y, u, v, enabled, action);
   }

   private void sideButton(Component text, int y, int u, int v, boolean enabled, OnPress action) {
      StateImageButton state = new StateImageButton(this.getWindowSizeButtonX(), y, 16, 16, u, v, TEXTURE, 256, 256, action, text);
      state.setTooltip(Tooltip.create(text));
      state.setEnabled(enabled);
      this.addRenderableWidget(state);
   }

   private int getTopControlY() {
      return this.topPos - 24;
   }

   private void cancel() {
      if (this.lastCriticalActionAttempt + 5000L > System.currentTimeMillis()) {
         Minecraft.getInstance().setScreen(new ArtisansWorkstationLibraryScreen());
      } else {
         this.lastCriticalActionAttempt = System.currentTimeMillis();
         this.setError("gui.immersive_furniture.cancel_confirm");
      }
   }

   private StateImageButton pagePageButton(ArtisansWorkstationEditorScreen.Page page, int x, int u) {
      MutableComponent text = Component.translatable("gui.immersive_furniture.tab." + page.name().toLowerCase(Locale.ROOT));
      StateImageButton button = new StateImageButton(
         100 + (this.windowWidth - 100 - 26 * ArtisansWorkstationEditorScreen.Page.values().length) / 2 + this.leftPos + x,
         this.getTopControlY(),
         26,
         28,
         u,
         56,
         TEXTURE,
         256,
         256,
         b -> {
            this.currentPage = page;
            this.init();
         },
         text
      );
      button.setTooltip(Tooltip.create(text));
      button.setEnabled(this.currentPage == page);
      return button;
   }

   private void openHelp() {
      try {
         Util.getPlatform().openUri("https://github.com/Luke100000/immersiveFurniture/wiki/Help");
      } catch (Exception e) {
         Common.logger.error(e);
      }
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      super.renderBackground(graphics, mouseX, mouseY, delta);
      this.drawRectangle(graphics, this.leftPos, this.topPos, 100, this.windowHeight);
      this.drawRectangle(graphics, this.leftPos + 100, this.topPos, this.windowWidth - 100, this.windowHeight);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      super.render(graphics, mouseX, mouseY, delta);
      this.data.dirty();
      graphics.enableScissor(this.leftPos + 100 + 3, this.topPos + 3, this.leftPos + this.windowWidth - 3, this.topPos + this.windowHeight - 3);
      this.drawModel(
         graphics,
         this.data,
         this.getRightPaneCenterX(),
         this.topPos + this.windowHeight / 2,
         this.getPreviewZoom(),
         this.camYaw,
         this.camPitch,
         mouseX,
         mouseY
      );
      graphics.disableScissor();
      graphics.pose().translate(0.0F, 0.0F, 2048.0F);
      switch (this.currentPage) {
         case MODEL:
            this.modelComponent.render(graphics);
            break;
         case MATERIALS:
            this.materialsComponent.render(graphics);
            break;
         case PARTICLES:
            this.particlesComponent.render(graphics);
            break;
         case SOUNDS:
            this.poundsComponent.render(graphics);
         case EFFECTS:
         default:
            break;
         case SETTINGS:
            this.settingsComponent.render(graphics);
            break;
         case SPRITES:
            this.spritesComponent.render(graphics);
      }

      this.renderError(graphics, this.height / 2);
   }

   public Vector3f quantVector(Vector3f normal, float offset, boolean quantize) {
      normal.mul(offset);
      float stepSize = quantize ? 4.0F : 1.0F;
      normal.x = (float)Math.floor(normal.x * stepSize + 0.5F) / stepSize;
      normal.y = (float)Math.floor(normal.y * stepSize + 0.5F) / stepSize;
      normal.z = (float)Math.floor(normal.z * stepSize + 0.5F) / stepSize;
      return normal;
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (this.isRotatingView) {
         this.camYaw += (float)(dragX * 0.015F);
         this.camPitch -= (float)(dragY * 0.015F);
      }

      if (this.draggingContext == null) {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }

      float offset = this.draggingContext.getOffset(mouseX, mouseY);
      Vector3f local = this.quantVector(this.draggingContext.direction.step(), offset, false);
      Vector3f global = this.quantVector(this.draggingContext.getNormal(), offset, hasControlDown() && !this.draggingContext.resize);
      Vector3f normal;
      Vector3f normal2;
      if (this.draggingContext.resize) {
         if (hasShiftDown()) {
            normal = new Vector3f(local);
            normal2 = local.negate();
         } else {
            Vector3f o = new Vector3f(local).sub(global).mul(0.5F);
            normal = new Vector3f(local).sub(o);
            normal2 = new Vector3f(0.0F).sub(o);
         }
      } else {
         normal = global;
         normal2 = global;
      }

      Vector3f fNormal = new Vector3f(normal);
      Vector3f fNormal2 = new Vector3f(normal2);
      ModelUtils.rotate(fNormal, this.draggingContext.element.axis, -this.draggingContext.element.rotation);
      ModelUtils.rotate(fNormal, this.draggingContext.element.axis, this.draggingContext.element.rotation);
      ModelUtils.rotate(fNormal2, this.draggingContext.element.axis, -this.draggingContext.element.rotation);
      ModelUtils.rotate(fNormal2, this.draggingContext.element.axis, this.draggingContext.element.rotation);

      for (FurnitureData.Element element : this.selectedElements) {
         if (this.draggingContext.originalFrom.containsKey(element)) {
            Vector3f originalFrom = this.draggingContext.originalFrom.get(element);
            Vector3f originalTo = this.draggingContext.originalTo.get(element);
            if (this.draggingContext.direction != Direction.DOWN
               && this.draggingContext.direction != Direction.WEST
               && this.draggingContext.direction != Direction.NORTH) {
               element.to.x = Math.max(element.from.x, originalTo.x + fNormal.x);
               element.to.y = Math.max(element.from.y, originalTo.y + fNormal.y);
               element.to.z = Math.max(element.from.z, originalTo.z + fNormal.z);
               element.from.x = Math.min(element.to.x, originalFrom.x + fNormal2.x);
               element.from.y = Math.min(element.to.y, originalFrom.y + fNormal2.y);
               element.from.z = Math.min(element.to.z, originalFrom.z + fNormal2.z);
            } else {
               element.from.x = Math.min(element.to.x, originalFrom.x + fNormal.x);
               element.from.y = Math.min(element.to.y, originalFrom.y + fNormal.y);
               element.from.z = Math.min(element.to.z, originalFrom.z + fNormal.z);
               element.to.x = Math.max(element.from.x, originalTo.x + fNormal2.x);
               element.to.y = Math.max(element.from.y, originalTo.y + fNormal2.y);
               element.to.z = Math.max(element.from.z, originalTo.z + fNormal2.z);
            }

            element.sanityCheck();
         }
      }

      if (this.currentPage == ArtisansWorkstationEditorScreen.Page.MODEL) {
         this.modelComponent.update();
      }

      return true;
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if ((button == 0 || button == 1) && this.hoverResult != null) {
         boolean doubleClick = this.lastMouseX == (int)mouseX && this.lastMouseY == (int)mouseY;
         if (button == 0 && hasShiftDown() && this.selectedElements.contains(this.hoverResult.element)) {
            this.selectedElements.remove(this.hoverResult.element);
         } else {
            this.selectElement(this.hoverResult.element(), hasShiftDown() || this.selectedElements.size() > 1 && !doubleClick);
         }

         if (this.currentPage == ArtisansWorkstationEditorScreen.Page.MATERIALS
            || this.currentPage == ArtisansWorkstationEditorScreen.Page.SOUNDS
            || this.currentPage == ArtisansWorkstationEditorScreen.Page.PARTICLES
            || this.currentPage == ArtisansWorkstationEditorScreen.Page.SPRITES) {
            if (this.isFirstElement(FurnitureData.ElementType.ELEMENT)) {
               this.currentPage = ArtisansWorkstationEditorScreen.Page.MATERIALS;
            } else if (this.isFirstElement(FurnitureData.ElementType.SOUND_EMITTER)) {
               this.currentPage = ArtisansWorkstationEditorScreen.Page.SOUNDS;
            } else if (this.isFirstElement(FurnitureData.ElementType.PARTICLE_EMITTER)) {
               this.currentPage = ArtisansWorkstationEditorScreen.Page.PARTICLES;
            } else if (this.isFirstElement(FurnitureData.ElementType.SPRITE)) {
               this.currentPage = ArtisansWorkstationEditorScreen.Page.SPRITES;
            }
         }

         this.draggingContext = new ArtisansWorkstationEditorScreen.DraggingContext(
            this.hoverResult.element(), this.hoverResult.direction(), mouseX, mouseY, button == 1
         );
         this.isRotatingView = false;
         this.init();
      } else {
         this.isRotatingView = this.isOverRightWindow(mouseX, mouseY);
      }

      this.lastMouseX = (int)mouseX;
      this.lastMouseY = (int)mouseY;
      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (this.draggingContext != null) {
         this.draggingContext = null;
      }

      if (!this.selectedElements.isEmpty()
         && this.hoverResult == null
         && this.lastMouseX == (int)mouseX
         && this.lastMouseY == (int)mouseY
         && this.isOverRightWindow(mouseX, mouseY)) {
         this.selectedElements.clear();
         this.init();
      }

      this.addHistory();
      return super.mouseReleased(mouseX, mouseY, button);
   }

   private boolean isOverRightWindow(double mouseX, double mouseY) {
      return mouseX > this.leftPos + 100 && mouseX < this.leftPos + this.windowWidth && mouseY > this.topPos && mouseY < this.topPos + this.windowHeight;
   }

   public int getRightPaneCenterX() {
      return this.leftPos + 100 + (this.windowWidth - 100) / 2;
   }

   private float getPreviewZoom() {
      float widthScale = (this.windowWidth - 100) / 180.0F;
      float heightScale = this.windowHeight / 180.0F;
      return this.camZoom * Math.min(widthScale, heightScale);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (isCopy(keyCode)) {
         this.copiedElements = this.selectedElements.stream().map(FurnitureData.Element::toTag).toList();
      } else if (isCut(keyCode)) {
         if (!this.selectedElements.isEmpty()) {
            this.copiedElements = this.selectedElements.stream().map(FurnitureData.Element::toTag).toList();
            this.data.elements.removeAll(this.selectedElements);
            this.selectedElements.clear();
            this.init();
         }
      } else if (isPaste(keyCode)) {
         if (!this.copiedElements.isEmpty()) {
            this.selectedElements.clear();

            for (CompoundTag copiedElement : this.copiedElements) {
               FurnitureData.Element element = new FurnitureData.Element(copiedElement);
               this.data.elements.add(element);
               this.selectedElements.add(element);
            }

            this.init();
         }
      } else if (keyCode == 261) {
         if (!this.selectedElements.isEmpty() && this.isOverRightWindow(this.lastMouseX, this.lastMouseY)) {
            this.data.elements.removeAll(this.selectedElements);
            this.selectedElements.clear();
            this.init();
         }
      } else if (keyCode == 68 && hasControlDown() && !hasShiftDown() && !hasAltDown()) {
         this.modelComponent.duplicateElements();
      } else if (keyCode == 65 && hasControlDown() && !hasShiftDown() && !hasAltDown()) {
         this.selectedElements.clear();
         this.selectedElements.addAll(this.data.elements);
         this.init();
      } else if (keyCode == 77 && hasControlDown() && !hasShiftDown() && !hasAltDown()) {
         if (!this.selectedElements.isEmpty() && !this.copiedElements.isEmpty()) {
            FurnitureData.Element element = new FurnitureData.Element(this.copiedElements.get(0));

            for (FurnitureData.Element selectedElement : this.selectedElements) {
               selectedElement.material = new FurnitureData.Material(element.material);
               selectedElement.color = element.color;
               selectedElement.emission = element.emission;
            }

            this.init();
         }
      } else if (isUndo(keyCode)) {
         if (!this.history.isEmpty() && this.lastHistoryHash.equals(this.data.getHash())) {
            this.history.removeFirst();
         }

         if (!this.history.isEmpty()) {
            CompoundTag oldData = this.history.removeFirst();
            if (oldData != null) {
               this.data = new FurnitureData(oldData);
               this.selectedElements.clear();
               this.init();
            }
         }
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   public static boolean isUndo(int keyCode) {
      return (keyCode == 89 || keyCode == 90) && hasControlDown() && !hasShiftDown() && !hasAltDown();
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (hasShiftDown()) {
         this.elementShift += mouseY > 0.0 ? 1 : -1;
      } else {
         this.camZoom = Math.max(20.0F, Math.min(120.0F, this.camZoom + (float)scrollY * 0.1F * this.camZoom));
      }

      return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
   }

   public void mouseMoved(double mouseX, double mouseY) {
      super.mouseMoved(mouseX, mouseY);
      this.elementShift = 0;
   }

   protected void drawModel(GuiGraphics graphics, FurnitureData data, int x, int y, float size, float yaw, float pitch, int mouseX, int mouseY) {
      graphics.pose().pushPose();
      graphics.pose().translate(x, y, 1024.0);
      graphics.pose().last().pose().mul(new Matrix4f().scaling(size));
      graphics.pose().mulPose(new Quaternionf().rotateX(pitch).rotateY(yaw));
      graphics.pose().translate(-data.size.x / 2.0F, data.size.y / 2.0F, -data.size.z / 2.0F);
      graphics.pose().last().pose().mul(new Matrix4f().scaling(1.0F, -1.0F, 1.0F));
      Lighting.setupForEntityInInventory(Axis.XP.rotationDegrees(180.0F));
      this.renderModel(graphics, data, yaw, pitch, true);
      Lighting.setupFor3DItems();
      graphics.pose().pushPose();
      this.checkerPlane(graphics, data.size.x, data.size.z);
      graphics.pose().mulPose(new Quaternionf().rotateX((float) (Math.PI / 2)));
      graphics.pose().translate(0.0F, data.size.z, 0.0F);
      graphics.pose().scale(1.0F, 1.0F, -1.0F);
      if (this.backwardsCheckerPlane) {
         this.checkerPlane(graphics, data.size.x, data.size.y);
      }

      graphics.pose().popPose();
      Matrix4f pose = graphics.pose().last().pose();
      graphics.pose().popPose();
      List<ArtisansWorkstationEditorScreen.HoverResult> results = new LinkedList<>();

      for (FurnitureData.Element element : data.elements) {
         if (element.isMasked(this.currentState)) {
            Utils.Ray ray = Utils.inverseTransformRay(mouseX, mouseY, pose, element);
            Utils.RaycastResult raycastResult = Utils.raycast(ray, element);
            if (raycastResult != null) {
               results.add(new ArtisansWorkstationEditorScreen.HoverResult(element, raycastResult.face(), raycastResult.distance()));
            }
         }
      }

      if (!results.isEmpty() && this.isOverRightWindow(mouseX, mouseY)) {
         results.sort((a, b) -> Float.compare(b.depth, a.depth));
         int index = 0;
         if (!this.selectedElements.isEmpty() && (!hasShiftDown() || this.selectedElements.size() <= 1)) {
            for (int i = 0; i < results.size(); i++) {
               if (this.selectedElements.contains(results.get(i).element())) {
                  index = i;
                  break;
               }
            }
         }

         this.hoverResult = results.get((index + this.elementShift) % results.size());
         float selectionWidth = this.selectedElements.contains(this.hoverResult.element()) ? 1.25F : 1.0F;
         this.drawSelection(graphics, this.hoverResult.element(), pose, selectionWidth, false);
      } else {
         this.hoverResult = null;
      }

      graphics.flush();

      for (FurnitureData.Element selectedElement : this.selectedElements) {
         this.drawSelection(graphics, selectedElement, pose, 0.6F, true);
      }

      for (FurnitureData.Element element : data.elements) {
         if (element.isMasked(this.currentState) && element.type != FurnitureData.ElementType.ELEMENT && element.type != FurnitureData.ElementType.SPRITE) {
            this.drawSelection(graphics, element, pose, 0.4F, true);
         }
      }
   }

   void checkerPlane(GuiGraphics graphics, float w, float h) {
      RenderSystem.setShaderTexture(0, TEXTURE_CHECKERPLANE);
      RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
      RenderSystem.disableCull();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
      Matrix4f matrix4f = graphics.pose().last().pose();
      BufferBuilder builder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      builder.addVertex(matrix4f, 0.0F, 0.001F, 0.0F).setUv(0.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, 0.5F);
      builder.addVertex(matrix4f, 0.0F, 0.001F, h).setUv(0.0F, h / 8.0F).setColor(1.0F, 1.0F, 1.0F, 0.5F);
      builder.addVertex(matrix4f, w, 0.001F, h).setUv(w / 8.0F, h / 8.0F).setColor(1.0F, 1.0F, 1.0F, 0.5F);
      builder.addVertex(matrix4f, w, 0.001F, 0.0F).setUv(w / 8.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, 0.5F);
      BufferUploader.drawWithShader(builder.buildOrThrow());
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
   }

   void drawSelection(GuiGraphics graphics, FurnitureData.Element element, Matrix4f pose, float width, boolean overlay) {
      float[] fs = ClientModelUtils.getShapeData(element);

      for (Direction facing : Direction.values()) {
         Vector3f[] vertices = ClientModelUtils.getVertices(element, facing, fs, pose);

         for (int i = 0; i < 4; i++) {
            Vector3f vertex = vertices[i];
            Vector3f nextVertex = vertices[(i + 1) % 4];
            float adjustedWidth = element.type == FurnitureData.ElementType.PLAYER_POSE && facing == Direction.NORTH ? 1.5F + width * 0.5F : width;
            this.line(
               graphics, vertex.x(), vertex.y(), vertex.z(), nextVertex.x(), nextVertex.y(), nextVertex.z(), adjustedWidth, overlay, 0.0F, 0.0F, 0.0F, 1.0F
            );
         }
      }
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   public void addHistory() {
      String hash = this.data.getHash();
      if (!this.lastHistoryHash.equals(hash)) {
         this.lastHistoryHash = hash;
         if (this.history.size() >= 20) {
            this.history.removeLast();
         }

         this.history.addFirst(this.data.toTag());
         int autosaveInterval = Config.getInstance().autosaveInterval;
         if (autosaveInterval >= 0) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastAutosaveTime > autosaveInterval * 1000L) {
               FurnitureData snapshot;
               try (ScopedLock.Guard ignored = DynamicAtlas.SCRATCH.bakeLock.acquire()) {
                  snapshot = new FurnitureData(this.data.toTag());
               }

               this.settingsComponent.finish(snapshot);
               FurnitureDataManager.save(snapshot, ResourceLocation.fromNamespaceAndPath("local", "autosave"));
               this.lastAutosaveTime = currentTime;
            }
         }
      }
   }

   public Optional<FurnitureData.Element> getFirstElement() {
      return this.selectedElements.isEmpty() ? Optional.empty() : Optional.of(this.selectedElements.get(0));
   }

   public boolean isFirstElement(FurnitureData.ElementType type) {
      return this.getFirstElement().filter(e -> e.type == type).isPresent();
   }

   public void selectElement(FurnitureData.Element element, boolean add) {
      if (!add) {
         this.selectedElements.clear();
      }

      if (!this.selectedElements.contains(element)) {
         this.selectedElements.add(element);
      }
   }

   final class DraggingContext {
      private final FurnitureData.Element element;
      private Direction direction;
      private boolean autoDirectionLock;
      private final double x;
      private final double y;
      private final boolean resize;
      private final Map<FurnitureData.Element, Vector3f> originalFrom = new HashMap<>();
      private final Map<FurnitureData.Element, Vector3f> originalTo = new HashMap<>();
      private final boolean isFlat;

      DraggingContext(FurnitureData.Element element, Direction direction, double x, double y, boolean resize) {
         this.element = element;
         this.direction = direction;
         this.x = x;
         this.y = y;
         this.resize = resize;

         for (FurnitureData.Element e : ArtisansWorkstationEditorScreen.this.selectedElements) {
            this.originalFrom.put(e, new Vector3f(e.from));
            this.originalTo.put(e, new Vector3f(e.to));
         }

         this.isFlat = element.isFlat();
      }

      public float getOffset(double mouseX, double mouseY) {
         Vector3f normal = this.getNormal();
         Quaternionf q = new Quaternionf().rotateX(ArtisansWorkstationEditorScreen.this.camPitch).rotateY(ArtisansWorkstationEditorScreen.this.camYaw);
         q.transform(normal.mul(1.0F, -1.0F, 1.0F)).normalize();
         Vector3f screenNormal = new Vector3f(normal.x, normal.y, 0.0F).normalize();
         Vector3f drag = new Vector3f((float)(mouseX - this.x), (float)(mouseY - this.y), 0.0F);
         float proj = drag.dot(screenNormal);
         if ((this.isFlat || Screen.hasAltDown()) && drag.lengthSquared() > 2.0F) {
            Direction bestDirection = this.direction;
            float bestDot = 0.0F;

            for (Direction value : Direction.values()) {
               if (!this.autoDirectionLock || value == this.direction || value == this.direction.getOpposite()) {
                  Vector3f directionNormal = this.element.getGlobalDirectionNormal(value);
                  q.transform(directionNormal.mul(1.0F, -1.0F, 1.0F)).normalize();
                  Vector3f directionScreenNormal = directionNormal.normalize();
                  float dot = directionScreenNormal.dot(drag);
                  if (dot > bestDot) {
                     bestDirection = value;
                     bestDot = dot;
                  }
               }
            }

            this.direction = bestDirection;
            this.autoDirectionLock = true;
         }

         float viewDot = (float)Math.sqrt(1.0F - normal.z * normal.z);
         return proj / ArtisansWorkstationEditorScreen.this.getPreviewZoom() * 16.0F / viewDot;
      }

      private Vector3f getNormal() {
         return this.element.getGlobalDirectionNormal(this.direction);
      }
   }

   public record HoverResult(FurnitureData.Element element, Direction direction, float depth) {
   }

   public enum Page {
      MODEL,
      MATERIALS,
      PARTICLES,
      SOUNDS,
      EFFECTS,
      SETTINGS,
      SPRITES;
   }
}

package com.concorddeco.client.guide;

import com.concorddeco.init.Category;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModItems;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class GuideScreen extends Screen {
   private static final int HEADER = 36;
   private static final float DEFAULT_YAW = (float)Math.toRadians(215.0);
   private static final float DEFAULT_PITCH = (float)Math.toRadians(28.0);
   private static final float DEPTH = 1500.0F;
   static final int MARGIN = 4;
   @Nullable
   private final Screen parent;
   private final ItemStack stack;
   private final List<GuideScene> scenes;
   private int index;
   private float time;
   private boolean paused;
   private long lastFrame = Util.getMillis();
   private long switchedAt = Util.getMillis();
   private final long openedAt = Util.getMillis();
   private float yaw = DEFAULT_YAW;
   private float pitch = DEFAULT_PITCH;
   private float zoom = 1.0F;
   private boolean dragging;
   private boolean scrubbing;

   public GuideScreen(@Nullable Screen parent, ItemStack stack) {
      super(stack.getHoverName());
      this.parent = parent;
      this.stack = stack.copyWithCount(1);
      this.scenes = GuideLibrary.scenesFor(this.stack);
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void onClose() {
      Minecraft.getInstance().setScreen(this.parent);
   }

   private GuideScene scene() {
      return this.scenes.get(this.index);
   }

   private void show(int index) {
      int clamped = Mth.clamp(index, 0, this.scenes.size() - 1);
      if (clamped != this.index) {
         pageTurn();
      }

      this.switchedAt = Util.getMillis();
      this.index = clamped;
      this.time = 0.0F;
      this.paused = false;
   }

   static void pageTurn() {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.scenes.isEmpty()) {
         this.onClose();
      } else {
         long now = Util.getMillis();
         float delta = (float)Math.min(100L, now - this.lastFrame) / 50.0F;
         this.lastFrame = now;
         GuideScene scene = this.scene();
         if (!this.paused && !this.scrubbing) {
            this.time = Math.min(scene.duration, this.time + delta);
         }

         renderPaper(graphics, this.width, this.height);
         int top = 36;
         int bottom = this.height - this.footer();
         int calloutWidth = this.calloutWidth();
         int stageRight = this.width - calloutWidth - 20;
         int popupWidth = Math.round(stageRight * 0.55F);
         float open = 0.0F;

         for (GuideScene.Element element : scene.elements) {
            if (element instanceof GuideScene.Popup popup) {
               open = Math.max(open, popup.openness(this.time));
            }
         }

         AABB bounds = scene.bounds;
         Vec3 center = bounds.getCenter();
         double size = Math.max(
            2.5, Math.sqrt(bounds.getXsize() * bounds.getXsize() + bounds.getYsize() * bounds.getYsize() + bounds.getZsize() * bounds.getZsize())
         );
         float fullPixels = (float)(Math.min(stageRight - 16, (bottom - top) * 1.15F) / size) * 1.15F;
         float asidePixels = Math.min(fullPixels, (float)((stageRight - popupWidth * 0.8F) / size) * 1.2F);
         float pixels = Mth.lerp(open, fullPixels, asidePixels) * this.zoom;
         float cx = Mth.lerp(open, stageRight / 2.0F + 6.0F, (popupWidth * 0.8F + stageRight) / 2.0F + 10.0F);
         float cy = (top + bottom) / 2.0F + 6.0F;
         float sway = this.dragging ? 0.0F : Mth.sin((float)now / 2600.0F) * 0.05F;
         float viewYaw = this.yaw + sway;
         Matrix4f view = new Matrix4f()
            .translate(cx, cy, 1500.0F)
            .scale(pixels, -pixels, pixels)
            .rotateX(this.pitch)
            .rotateY(viewYaw)
            .translate((float)(-center.x), (float)(-center.y), (float)(-center.z));
         GuideScene.Frame frame = new GuideScene.Frame(graphics, this.font, this.time, view, pixels, 5, top, this.width - 4 - 1, bottom);
         frame.popupWidth = popupWidth;
         frame.elements = scene.elements;
         graphics.enableScissor(5, top, this.width - 4 - 1, bottom);

         for (GuideScene.Element element : scene.elements) {
            element.renderUnder(frame);
         }

         PoseStack pose = graphics.pose();
         pose.pushPose();
         pose.translate(cx, cy, 1500.0F);
         pose.scale(pixels, -pixels, pixels);
         pose.mulPose(Axis.XP.rotation(this.pitch));
         pose.mulPose(Axis.YP.rotation(viewYaw));
         pose.translate(-center.x, -center.y, -center.z);
         Lighting.setupFor3DItems();

         for (GuideScene.Element element : scene.elements) {
            element.render3D(frame, pose, graphics.bufferSource());
         }

         graphics.flush();
         pose.popPose();
         RenderSystem.clear(256, Minecraft.ON_OSX);

         for (GuideScene.Element element : scene.elements) {
            element.render2D(frame);
         }

         this.renderCallouts(frame, calloutWidth);
         graphics.disableScissor();
         this.renderHeader(graphics);
         this.renderFooter(graphics, mouseX, mouseY);
         this.renderFades(graphics, top, bottom);
      }
   }

   private int calloutWidth() {
      return Mth.clamp(this.width / 3, 120, 200);
   }

   static void renderPaper(GuiGraphics g, int width, int height) {
      g.fillGradient(0, 0, width, height, -14789230, -15319184);

      for (int x = 0; x < width; x += 8) {
         g.fill(x, 0, x + 1, height, x % 40 == 0 ? 520093695 : 184549375);
      }

      for (int y = 0; y < height; y += 8) {
         g.fill(0, y, width, y + 1, y % 40 == 0 ? 520093695 : 184549375);
      }

      g.fillGradient(0, 0, width, 40, 805306368, 0);
      g.fillGradient(0, height - 40, width, height, 0, 805306368);
      GuideDraw.frame(g, 4, 4, width - 4, height - 4, -1593835521);
      GuideDraw.frame(g, 6, 6, width - 4 - 2, height - 4 - 2, 1090519039);
   }

   private void renderCallouts(GuideScene.Frame frame, int width) {
      GuiGraphics g = frame.graphics;
      int x = this.width - width - 14;
      float y = frame.top + 10;
      frame.callouts.sort(Comparator.comparingInt(calloutx -> calloutx.start));

      for (GuideScene.Callout callout : frame.callouts) {
         List<FormattedCharSequence> lines = this.font.split(callout.text, width - 18);
         int height = lines.size() * 10 + 10;
         int bx = x + Math.round((1.0F - callout.slide) * 24.0F);
         int by = Math.round(y);
         float alpha = callout.alpha;
         if (callout.anchor != null) {
            Vector3f point = frame.project(callout.anchor);
            float fromY = by + 8.0F;
            float elbowX = bx - 8.0F;
            int leader = GuideDraw.fade(callout.color, alpha * 0.8F);
            GuideDraw.line(g, bx, fromY, elbowX, fromY, 1.0F, leader);
            GuideDraw.line(g, elbowX, fromY, point.x, point.y, 1.0F, leader);
            GuideDraw.disc(g, Math.round(point.x), Math.round(point.y), 1, GuideDraw.fade(callout.color, alpha));
            GuideDraw.ring(g, point.x, point.y, 3.5F, 1.0F, GuideDraw.fade(callout.color, alpha * 0.7F));
         }

         GuideDraw.panel(g, bx, by, bx + width, by + height, callout.color, alpha);
         if (alpha > 0.05F) {
            for (int i = 0; i < lines.size(); i++) {
               g.drawString(this.font, lines.get(i), bx + 9, by + 6 + i * 10, GuideDraw.fade(-854017, alpha), false);
            }
         }

         y += (height + 7) * Math.min(1.0F, alpha * 1.6F);
      }
   }

   private void renderHeader(GuiGraphics g) {
      int left = 10;
      int right = this.width - 4 - 6;
      g.fill(left, 34, right, 35, -1862270977);
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(left, 9.0F, 0.0F);
      pose.scale(1.4F, 1.4F, 1.0F);
      g.renderItem(this.stack, 0, 0);
      pose.popPose();
      Component sheet = GuideLibrary.tr("counter", this.index + 1, this.scenes.size());
      Component sceneTitle = this.scene().title;
      int stampWidth = Math.max(this.font.width(sheet), this.font.width(sceneTitle)) + 14;
      int stampLeft = right - stampWidth;
      GuideDraw.frame(g, stampLeft, 8, right, 31, -1325400065);
      g.fill(stampLeft + 1, 18, right - 1, 19, 1627389951);
      g.drawString(this.font, sheet, stampLeft + 7, 10, -5256986, false);
      g.drawString(this.font, sceneTitle, stampLeft + 7, 21, -854017, false);
      int textLeft = left + 30;
      int titleRoom = stampLeft - textLeft - 10;
      pose.pushPose();
      pose.translate(textLeft, 9.0F, 0.0F);
      float titleScale = Math.min(1.2F, (float)titleRoom / Math.max(1, this.font.width(this.title)));
      pose.scale(titleScale, titleScale, 1.0F);
      g.drawString(this.font, this.title, 0, 0, -854017, false);
      pose.popPose();
      Component subtitle = this.categoryName().copy().append(Component.literal("  ·  ")).append(GuideLibrary.tr("subtitle"));
      g.drawString(this.font, subtitle, textLeft, 22, -5256986, false);
   }

   private Component categoryName() {
      DecoBlock block = DecoBlock.of(this.stack.getItem());
      if (block == null && this.stack.is(ModItems.GUIDE_BOOK.get())) {
         return Component.literal("Concord's Deco");
      }

      Category category = block != null
         ? block.category()
         : ModItems.WORKBENCH
            .stream()
            .filter(entry -> entry.item().get() == this.stack.getItem())
            .map(ModItems.WorkbenchItem::category)
            .findFirst()
            .orElse(Category.UTILITY);
      return Component.translatable("category.concord_deco." + category.folder());
   }

   private int footer() {
      return this.showHint() ? 50 : 40;
   }

   private boolean showHint() {
      return this.height >= 280 && this.font.width(GuideLibrary.tr("hint")) < this.width - 24;
   }

   private void renderFooter(GuiGraphics g, int mouseX, int mouseY) {
      int top = this.height - this.footer();
      g.fill(10, top, this.width - 4 - 6, top + 1, -1862270977);
      GuideScene scene = this.scene();
      int barLeft = this.barLeft();
      int barRight = this.barRight();
      int barY = this.barY();
      float progress = scene.duration <= 0 ? 1.0F : this.time / scene.duration;
      int filled = barLeft + Math.round((barRight - barLeft) * progress);
      boolean barHovered = this.overBar(mouseX, mouseY);
      g.fill(barLeft, barY, barRight, barY + 1, 1358954495);
      g.fill(barLeft, barY - 1, filled, barY + 2, -854017);
      g.fill(barLeft, barY - 4, barLeft + 1, barY + 5, -854017);
      g.fill(barRight - 1, barY - 4, barRight, barY + 5, -854017);

      for (int keyframe : scene.keyframes) {
         int kx = barLeft + Math.round((float)((barRight - barLeft) * keyframe) / scene.duration);
         g.fill(kx, barY - 2, kx + 1, barY + 3, keyframe <= this.time ? -854017 : -2130706433);
      }

      GuideDraw.diamond(g, filled, barY, !barHovered && !this.scrubbing ? 3 : 4, -7275);
      int px = 12;
      if (this.paused) {
         g.fill(px, barY - 4, px + 2, barY + 5, -854017);
         g.fill(px + 4, barY - 4, px + 6, barY + 5, -854017);
      } else {
         for (int i = 0; i < 9; i++) {
            int half = Math.min(i, 8 - i) / 2 + 1;
            g.fill(px, barY - 4 + i, px + half * 2, barY - 3 + i, -854017);
         }
      }

      String clock = String.format("%d:%02d", (int)(this.time / 20.0F) / 60, (int)(this.time / 20.0F) % 60);
      g.drawString(this.font, clock, barRight + 6, barY - 4, -5256986, false);
      this.renderChapters(g, mouseX, mouseY, this.chaptersY());
      if (this.showHint()) {
         Component hint = GuideLibrary.tr("hint");
         g.drawString(this.font, hint, (this.width - this.font.width(hint)) / 2, this.height - 4 - 12, -1597449488, false);
      }
   }

   private int barY() {
      return this.height - this.footer() + 9;
   }

   private int chaptersY() {
      return this.height - this.footer() + 18;
   }

   private int barLeft() {
      return 26;
   }

   private int barRight() {
      return this.width - 4 - 34;
   }

   private boolean overBar(double mouseX, double mouseY) {
      int barY = this.barY();
      return mouseX >= this.barLeft() - 4 && mouseX <= this.barRight() + 4 && mouseY >= barY - 6 && mouseY <= barY + 6;
   }

   private void renderChapters(GuiGraphics g, int mouseX, int mouseY, int y) {
      boolean compact = this.chaptersWidth(false) > this.width - 40;
      int x = (this.width - this.chaptersWidth(compact)) / 2;
      boolean finished = this.time >= this.scene().duration - 30;

      for (int i = 0; i < this.scenes.size(); i++) {
         Component label = this.chapterLabel(i, compact);
         int w = this.font.width(label) + 12;
         boolean current = i == this.index;
         boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 14;
         boolean beckon = finished && i == this.index + 1;
         float pulse = beckon ? 0.5F + 0.5F * Mth.sin((float)Util.getMillis() / 180.0F) : 0.0F;
         if (current) {
            g.fill(x, y, x + w, y + 14, -854017);
         } else if (hovered) {
            g.fill(x, y, x + w, y + 14, 822083583);
         }

         GuideDraw.frame(
            g, x, y, x + w, y + 14, current ? -854017 : (beckon ? GuideDraw.fade(-7275, 0.4F + pulse * 0.6F) : (i < this.index ? -1056964609 : 1627389951))
         );
         g.drawString(this.font, label, x + 6, y + 3, current ? -15848110 : (i < this.index ? -854017 : -5256986), false);
         x += w + 4;
      }
   }

   private Component chapterLabel(int i, boolean compact) {
      return compact ? Component.literal(String.valueOf(i + 1)) : Component.literal(i + 1 + ". ").append(this.scenes.get(i).title);
   }

   private int chaptersWidth(boolean compact) {
      int total = 0;

      for (int i = 0; i < this.scenes.size(); i++) {
         total += this.font.width(this.chapterLabel(i, compact)) + 16;
      }

      return total - 4;
   }

   private int chapterAt(double mouseX, double mouseY) {
      int y = this.chaptersY();
      if (!(mouseY < y) && !(mouseY >= y + 14)) {
         boolean compact = this.chaptersWidth(false) > this.width - 40;
         int x = (this.width - this.chaptersWidth(compact)) / 2;

         for (int i = 0; i < this.scenes.size(); i++) {
            int w = this.font.width(this.chapterLabel(i, compact)) + 12;
            if (mouseX >= x && mouseX < x + w) {
               return i;
            }

            x += w + 4;
         }

         return -1;
      } else {
         return -1;
      }
   }

   private void renderFades(GuiGraphics g, int top, int bottom) {
      long now = Util.getMillis();
      float open = 1.0F - GuideDraw.clamp01((float)(now - this.openedAt) / 300.0F);
      if (open > 0.0F) {
         g.fill(0, 0, this.width, this.height, GuideDraw.fade(-15319184, open));
      }

      float change = 1.0F - GuideDraw.clamp01((float)(now - this.switchedAt) / 280.0F);
      if (change > 0.0F) {
         g.fill(5, top, this.width - 4 - 1, bottom, GuideDraw.fade(-15319184, change * 0.85F));
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         int chapter = this.chapterAt(mouseX, mouseY);
         if (chapter >= 0) {
            this.show(chapter);
            return true;
         }

         if (this.overBar(mouseX, mouseY)) {
            this.scrubbing = true;
            this.scrub(mouseX);
            return true;
         }

         if (mouseY > 36.0 && mouseY < this.height - this.footer()) {
            this.dragging = true;
            return true;
         }
      }

      if (button == 1) {
         this.paused = !this.paused;
         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.dragging = false;
      this.scrubbing = false;
      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (this.scrubbing) {
         this.scrub(mouseX);
         return true;
      } else if (this.dragging) {
         this.yaw += (float)dragX * 0.012F;
         this.pitch = Mth.clamp(this.pitch + (float)dragY * 0.012F, -0.2F, 1.45F);
         return true;
      } else {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }
   }

   private void scrub(double mouseX) {
      float progress = GuideDraw.clamp01((float)(mouseX - this.barLeft()) / (this.barRight() - this.barLeft()));
      this.time = progress * this.scene().duration;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      this.zoom = Mth.clamp(this.zoom * (delta > 0.0 ? 1.12F : 0.89285713F), 0.5F, 3.0F);
      return true;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      switch (keyCode) {
         case 32:
            if (this.time >= this.scene().duration) {
               this.show(this.index);
            } else {
               this.paused = !this.paused;
            }

            return true;
         case 65:
         case 263:
            if (this.index > 0) {
               this.show(this.index - 1);
            }

            return true;
         case 67:
            this.yaw = DEFAULT_YAW;
            this.pitch = DEFAULT_PITCH;
            this.zoom = 1.0F;
            return true;
         case 68:
         case 262:
            if (this.index < this.scenes.size() - 1) {
               this.show(this.index + 1);
            }

            return true;
         case 82:
            this.show(this.index);
            return true;
         default:
            return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }
}

package dev.rilith.swinginglanterns.client.ui.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.compat.iris.IrisItemIdentityGuard;
import dev.rilith.swinginglanterns.client.ui.core.TextFit;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiItem;
import dev.rilith.swinginglanterns.client.ui.core.UiTexture;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewFrame;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class YarnLegacyCanvas implements UiCanvas {
   private static final boolean FRAME_BATCH = true;
   private static final boolean ITEM_DEPTH_RESET = true;
   private static final float OVERLAY_Z = 400.0F;
   private static final float TEXT_Z_STEP = 0.04F;
   private static final float MAX_RUNNING_Z = 2000.0F;
   private static final int MAX_DEPTH = 32;
   private static final int TEXT_ALPHA_FLOOR = 8;
   private final Minecraft minecraft;
   private final Font font;
   private final ToIntFunction<String> width;
   private final ImmediatePreviewRenderer previewRenderer;
   private GuiGraphics graphics;
   private final float[] alphaStack = new float[32];
   private int alphaDepth;
   private float alpha = 1.0F;
   private final int[] clipMirror = new int[128];
   private int clipDepth;
   private int poseDepth;
   private int overlayDepth;
   private boolean framePushed;
   private boolean frameBatched;
   private float baseZ;
   private float runningZ;
   private final Vector3f cornerA = new Vector3f();
   private final Vector3f cornerB = new Vector3f();
   private final int[] rect = new int[4];

   public YarnLegacyCanvas(Minecraft minecraft) {
      this.minecraft = minecraft;
      this.font = minecraft.font;
      this.width = this::textWidth;
      this.previewRenderer = new ImmediatePreviewRenderer(minecraft);
   }

   public void begin(GuiGraphics graphics) {
      this.graphics = graphics;
      this.alphaDepth = 0;
      this.alpha = 1.0F;
      this.clipDepth = 0;
      this.poseDepth = 0;
      this.overlayDepth = 0;
      this.frameBatched = false;
      this.runningZ = 0.0F;
      graphics.pose().pushPose();
      this.framePushed = true;
      this.baseZ = graphics.pose().last().pose().m32();
   }

   public void runFrame(Runnable body) {
      GuiGraphics g = this.graphics;
      if (g != null) {
         this.frameBatched = true;

         try {
            g.drawManaged(body);
         } finally {
            this.frameBatched = false;
         }
      }
   }

   public void end() {
      GuiGraphics g = this.graphics;
      this.graphics = null;
      this.frameBatched = false;
      this.alphaDepth = 0;
      this.alpha = 1.0F;
      this.overlayDepth = 0;
      if (g != null) {
         try {
            while (this.clipDepth > 0) {
               this.clipDepth--;
               g.disableScissor();
            }

            while (this.poseDepth > 0) {
               this.poseDepth--;
               g.pose().popPose();
            }

            if (this.framePushed) {
               this.framePushed = false;
               g.pose().popPose();
            }

            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            g.flush();
         } catch (RuntimeException failure) {
            SwingingLanterns.LOGGER.warn("Settings screen: the frame could not be closed cleanly", failure);
         }
      }
   }

   @Override
   public int width() {
      return this.minecraft.getWindow().getGuiScaledWidth();
   }

   @Override
   public int height() {
      return this.minecraft.getWindow().getGuiScaledHeight();
   }

   @Override
   public int guiScale() {
      return Math.max(1, (int)Math.round(this.minecraft.getWindow().getGuiScale()));
   }

   @Override
   public float physicalScale() {
      return this.guiScale();
   }

   @Override
   public boolean supportsZoom() {
      return false;
   }

   @Override
   public void fill(int x0, int y0, int x1, int y1, int argb) {
      if (this.graphics != null && x1 > x0 && y1 > y0) {
         int c = this.mulAlpha(argb);
         if (c >>> 24 != 0) {
            this.placeZ();
            this.graphics.fill(x0, y0, x1, y1, c);
         }
      }
   }

   @Override
   public void gradientV(int x0, int y0, int x1, int y1, int argbTop, int argbBottom) {
      if (this.graphics != null && x1 > x0 && y1 > y0) {
         int top = this.mulAlpha(argbTop);
         int bottom = this.mulAlpha(argbBottom);
         if (top >>> 24 != 0 || bottom >>> 24 != 0) {
            this.placeZ();
            this.graphics.fillGradient(x0, y0, x1, y1, top, bottom);
         }
      }
   }

   @Override
   public int textWidth(String s) {
      return s != null && !s.isEmpty() ? this.font.width(s) : 0;
   }

   @Override
   public int lineHeight() {
      return 9;
   }

   @Override
   public String trim(String s, int maxWidth) {
      return TextFit.trim(s, maxWidth, this.width);
   }

   @Override
   public List<String> wrap(String s, int maxWidth) {
      return TextFit.wrap(s, maxWidth, this.width);
   }

   @Override
   public void text(String s, int x, int y, int argb, boolean shadow) {
      if (this.graphics != null && s != null && !s.isEmpty()) {
         int c = this.mulAlpha(argb);
         if (c >>> 24 >= 8) {
            this.placeZ();
            this.graphics.drawString(this.font, s, x, y, c, shadow);
            if (shadow && this.runningZ < 2000.0F) {
               this.runningZ += 0.04F;
            }
         }
      }
   }

   @Override
   public void blit(UiTexture t, int x, int y, int w, int h, float u, float v, int regionW, int regionH, int argb) {
      if (this.graphics != null && t != null && w > 0 && h > 0 && regionW > 0 && regionH > 0) {
         ResourceLocation id = identifier(t);
         if (id != null) {
            int c = this.mulAlpha(argb);
            if (c >>> 24 != 0) {
               GuiGraphics g = this.graphics;
               this.placeZ();
               g.setColor((c >>> 16 & 0xFF) / 255.0F, (c >>> 8 & 0xFF) / 255.0F, (c & 0xFF) / 255.0F, (c >>> 24) / 255.0F);

               try {
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  g.blit(id, x, y, w, h, u, v, regionW, regionH, t.width(), t.height());
               } finally {
                  RenderSystem.disableBlend();
                  g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
               }
            }
         }
      }
   }

   @Override
   public void item(UiItem item, int x, int y) {
      if (this.graphics != null && item != null && !(this.alpha < 0.5F)) {
         YarnLegacyCanvas.ItemIcon icon = icon(item);
         if (icon.stack != null && !icon.failed) {
            GuiGraphics g = this.graphics;
            this.placeZ();
            long shaderIdentity = IrisItemIdentityGuard.save();

            label45: {
               try {
                  g.renderItem(icon.stack, x, y);
                  break label45;
               } catch (RuntimeException | LinkageError failure) {
                  icon.failed = true;
                  SwingingLanterns.LOGGER.warn("Settings screen: the item {} could not be drawn and is left out", item, failure);
               } finally {
                  IrisItemIdentityGuard.restore(shaderIdentity);
               }

               return;
            }

            this.clearDepth(x, y, x + 16, y + 16);
         }
      }
   }

   @Override
   public void pushClip(int x0, int y0, int x1, int y1) {
      if (this.graphics != null) {
         int[] r = this.absolute(x0, y0, Math.max(x0, x1), Math.max(y0, y1));
         if (this.clipDepth > 0 && this.clipDepth <= 32) {
            int at = (this.clipDepth - 1) * 4;
            int ix0 = Math.max(r[0], this.clipMirror[at]);
            int iy0 = Math.max(r[1], this.clipMirror[at + 1]);
            int ix1 = Math.min(r[2], this.clipMirror[at + 2]);
            int iy1 = Math.min(r[3], this.clipMirror[at + 3]);
            if (ix1 <= ix0 || iy1 <= iy0) {
               iy1 = 0;
               ix1 = 0;
               iy0 = 0;
               ix0 = 0;
            }

            r[0] = ix0;
            r[1] = iy0;
            r[2] = ix1;
            r[3] = iy1;
         }

         if (this.clipDepth < 32) {
            System.arraycopy(r, 0, this.clipMirror, this.clipDepth * 4, 4);
         }

         this.clipDepth++;
         this.graphics.enableScissor(r[0], r[1], r[2], r[3]);
      }
   }

   @Override
   public void popClip() {
      if (this.graphics != null && this.clipDepth != 0) {
         this.clipDepth--;
         this.graphics.disableScissor();
      }
   }

   @Override
   public void push() {
      if (this.graphics != null) {
         this.graphics.pose().pushPose();
         this.poseDepth++;
      }
   }

   @Override
   public void pop() {
      if (this.graphics != null && this.poseDepth != 0) {
         this.poseDepth--;
         this.graphics.pose().popPose();
      }
   }

   @Override
   public void translate(float dx, float dy) {
      if (this.graphics != null) {
         this.graphics.pose().translate(dx, dy, 0.0F);
      }
   }

   @Override
   public void scale(float s) {
      if (this.graphics != null) {
         this.graphics.pose().scale(s, s, 1.0F);
      }
   }

   @Override
   public void pushAlpha(float a) {
      float clamped = a != a ? 0.0F : Math.max(0.0F, Math.min(1.0F, a));
      if (this.alphaDepth < 32) {
         this.alphaStack[this.alphaDepth] = this.alpha;
      }

      this.alphaDepth++;
      this.alpha *= clamped;
   }

   @Override
   public void popAlpha() {
      if (this.alphaDepth != 0) {
         this.alphaDepth--;
         this.alpha = this.alphaDepth < 32 ? this.alphaStack[this.alphaDepth] : this.alpha;
         if (this.alphaDepth == 0) {
            this.alpha = 1.0F;
         }
      }
   }

   @Override
   public void batch(Runnable sameLayerFills) {
      GuiGraphics g = this.graphics;
      if (g != null) {
         if (this.frameBatched) {
            sameLayerFills.run();
         } else {
            this.frameBatched = true;

            try {
               g.drawManaged(sameLayerFills);
            } finally {
               this.frameBatched = false;
            }
         }
      }
   }

   @Override
   public void beginOverlay() {
      if (this.graphics != null) {
         this.overlayDepth++;
      }
   }

   @Override
   public void endOverlay() {
      if (this.overlayDepth > 0) {
         this.overlayDepth--;
      }
   }

   @Override
   public void cursor(UiCursor c) {
   }

   @Override
   public void preview(PreviewFrame frame, int x0, int y0, int x1, int y1) {
      if (this.graphics != null
         && frame != null
         && x1 - x0 >= 1
         && y1 - y0 >= 1
         && frame.scale() > 0.0F
         && frame.count() != 0
         && !frame.health().backendFailed()) {
         if (this.clipDepth > 0 && this.clipDepth <= 32) {
            int at = (this.clipDepth - 1) * 4;
            if (Math.min(x1, this.clipMirror[at + 2]) <= Math.max(x0, this.clipMirror[at])
               || Math.min(y1, this.clipMirror[at + 3]) <= Math.max(y0, this.clipMirror[at + 1])) {
               return;
            }
         }

         this.previewRenderer.draw(this.graphics, frame, x0, y0, x1, y1);
      }
   }

   private void placeZ() {
      Matrix4f m = this.graphics.pose().last().pose();
      m.m32(this.baseZ + this.runningZ + (this.overlayDepth > 0 ? 400.0F : 0.0F));
   }

   private void clearDepth(int x0, int y0, int x1, int y1) {
      GuiGraphics g = this.graphics;
      int[] r = this.absolute(x0, y0, x1, y1);
      if (r[2] > r[0] && r[3] > r[1]) {
         g.enableScissor(r[0], r[1], r[2], r[3]);

         try {
            RenderSystem.depthMask(true);
            RenderSystem.clear(256, Minecraft.ON_OSX);
         } finally {
            g.disableScissor();
         }
      }
   }

   private int[] absolute(int x0, int y0, int x1, int y1) {
      Matrix4f m = this.graphics.pose().last().pose();
      m.transformPosition(x0, y0, 0.0F, this.cornerA);
      m.transformPosition(x1, y1, 0.0F, this.cornerB);
      this.rect[0] = (int)Math.floor(Math.min(this.cornerA.x, this.cornerB.x));
      this.rect[1] = (int)Math.floor(Math.min(this.cornerA.y, this.cornerB.y));
      this.rect[2] = (int)Math.floor(Math.max(this.cornerA.x, this.cornerB.x));
      this.rect[3] = (int)Math.floor(Math.max(this.cornerA.y, this.cornerB.y));
      return this.rect;
   }

   private int mulAlpha(int argb) {
      if (this.alpha >= 1.0F) {
         return argb;
      }

      int a = Math.round((argb >>> 24) * this.alpha);
      return a << 24 | argb & 16777215;
   }

   private static ResourceLocation identifier(UiTexture t) {
      Object handle = t.adapterHandle();
      if (handle instanceof ResourceLocation id) {
         return id;
      } else {
         if (handle == YarnLegacyCanvas.Unresolved.INSTANCE) {
            return null;
         }

         ResourceLocation id = ResourceLocation.tryParse(t.id());
         t.setAdapterHandle(id != null ? id : YarnLegacyCanvas.Unresolved.INSTANCE);
         return id;
      }
   }

   private static YarnLegacyCanvas.ItemIcon icon(UiItem item) {
      if (item.adapterHandle() instanceof YarnLegacyCanvas.ItemIcon icon) {
         return icon;
      } else {
         YarnLegacyCanvas.ItemIcon resolved = YarnLegacyCanvas.ItemIcon.NONE;

         try {
            for (String id : item.ids()) {
               ResourceLocation rid = ResourceLocation.tryParse(id);
               if (rid != null && BuiltInRegistries.ITEM.containsKey(rid)) {
                  resolved = new YarnLegacyCanvas.ItemIcon(new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(rid)));
                  break;
               }
            }
         } catch (RuntimeException | LinkageError failure) {
            resolved = YarnLegacyCanvas.ItemIcon.NONE;
            SwingingLanterns.LOGGER.warn("Settings screen: the item {} could not be made and is left out", item, failure);
         }

         item.setAdapterHandle(resolved);
         return resolved;
      }
   }

   private static final class ItemIcon {
      static final YarnLegacyCanvas.ItemIcon NONE = new YarnLegacyCanvas.ItemIcon(null);
      final ItemStack stack;
      boolean failed;

      ItemIcon(ItemStack stack) {
         this.stack = stack;
      }
   }

   private enum Unresolved {
      INSTANCE;
   }
}

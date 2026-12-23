package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.AutoQuality;
import dev.rilith.swinginglanterns.client.ui.anim.UiClock;
import dev.rilith.swinginglanterns.client.ui.core.Rect;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.input.FocusChain;
import dev.rilith.swinginglanterns.client.ui.input.PointerCapture;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public final class UiContext {
   public static final float REDUCED_MOTION_STEP_MS = 10000.0F;
   private static final int MAX_DEPTH = 32;
   private static final int MAX_TEXT_ENTRIES = 4096;
   private final UiPlatform platform;
   private final UiClock clock = new UiClock();
   private final AutoQuality quality = new AutoQuality();
   private final FocusChain focus = new FocusChain();
   private final PointerCapture pointer = new PointerCapture();
   private final UiContext.TooltipRequest tooltip = new UiContext.TooltipRequest();
   private final HashMap<String, UiContext.TextEntry> text = new HashMap<>();
   private UiCanvas canvas;
   private double mouseX = -1000000.0;
   private double mouseY = -1000000.0;
   private final int[] origins = new int[64];
   private int originDepth;
   private int originX;
   private int originY;
   private final int[] clips = new int[128];
   private int clipDepth;
   private int clipX0 = Integer.MIN_VALUE;
   private int clipY0 = Integer.MIN_VALUE;
   private int clipX1 = Integer.MAX_VALUE;
   private int clipY1 = Integer.MAX_VALUE;
   private boolean hoverBlocked;
   private UiCursor cursor = UiCursor.DEFAULT;
   private boolean reducedMotion;
   private long lastSliderTickMs = Long.MIN_VALUE;
   private String measuredLanguage;
   private int measuredWidth = -1;
   private int measuredHeight = -1;
   private int measuredGuiScale = -1;
   private int textEpoch;

   public UiContext(UiPlatform platform) {
      this.platform = Objects.requireNonNull(platform, "platform");
   }

   public UiPlatform platform() {
      return this.platform;
   }

   public UiClock clock() {
      return this.clock;
   }

   public long now() {
      return this.clock.nowMs();
   }

   public float dt() {
      return this.clock.dtMs();
   }

   public float stepMs() {
      return this.reducedMotion ? 10000.0F : this.clock.dtMs();
   }

   public FocusChain focus() {
      return this.focus;
   }

   public PointerCapture pointer() {
      return this.pointer;
   }

   public AutoQuality quality() {
      return this.quality;
   }

   public boolean reducedMotion() {
      return this.reducedMotion;
   }

   public boolean ambientMotion() {
      return !this.reducedMotion;
   }

   public boolean extrasRun() {
      return !this.reducedMotion && this.quality.extrasEnabled();
   }

   public UiCanvas canvas() {
      return this.canvas;
   }

   public void attachCanvas(UiCanvas canvas) {
      this.canvas = canvas;
      this.checkTextCache(canvas);
   }

   public void beginFrame(UiCanvas c, int mouseX, int mouseY) {
      this.canvas = c;
      this.clock.beginFrame(this.platform.millis());
      this.quality.frame(this.clock.rawDtMs());
      this.reducedMotion = this.platform.reducedMotion();
      this.checkTextCache(c);
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.resetStacks();
      this.hoverBlocked = false;
      this.tooltip.clear();
      this.cursor = UiCursor.DEFAULT;
   }

   public void endFrame(UiCanvas c) {
      c.cursor(this.cursor);
   }

   public void beginEvent(double x, double y, boolean pointerPress) {
      this.mouseX = x;
      this.mouseY = y;
      this.resetStacks();
      if (pointerPress) {
         this.focus.pointerUsed();
      }
   }

   public void beginKeyEvent() {
      this.resetStacks();
   }

   public void pushOrigin(int dx, int dy) {
      if (this.originDepth >= 32) {
         throw new IllegalStateException("origin stack overflow");
      }

      this.origins[this.originDepth * 2] = this.originX;
      this.origins[this.originDepth * 2 + 1] = this.originY;
      this.originDepth++;
      this.originX += dx;
      this.originY += dy;
   }

   public void popOrigin() {
      if (this.originDepth == 0) {
         throw new IllegalStateException("popOrigin without pushOrigin");
      }

      this.originDepth--;
      this.originX = this.origins[this.originDepth * 2];
      this.originY = this.origins[this.originDepth * 2 + 1];
   }

   public int originX() {
      return this.originX;
   }

   public int originY() {
      return this.originY;
   }

   public double mouseX() {
      return this.mouseX - this.originX;
   }

   public double mouseY() {
      return this.mouseY - this.originY;
   }

   public double screenMouseX() {
      return this.mouseX;
   }

   public double screenMouseY() {
      return this.mouseY;
   }

   public void pushHoverClip(int x0, int y0, int x1, int y1) {
      if (this.clipDepth >= 32) {
         throw new IllegalStateException("hover clip stack overflow");
      }

      int base = this.clipDepth * 4;
      this.clips[base] = this.clipX0;
      this.clips[base + 1] = this.clipY0;
      this.clips[base + 2] = this.clipX1;
      this.clips[base + 3] = this.clipY1;
      this.clipDepth++;
      this.clipX0 = Math.max(this.clipX0, x0 + this.originX);
      this.clipY0 = Math.max(this.clipY0, y0 + this.originY);
      this.clipX1 = Math.min(this.clipX1, x1 + this.originX);
      this.clipY1 = Math.min(this.clipY1, y1 + this.originY);
   }

   public void popHoverClip() {
      if (this.clipDepth == 0) {
         throw new IllegalStateException("popHoverClip without pushHoverClip");
      }

      this.clipDepth--;
      int base = this.clipDepth * 4;
      this.clipX0 = this.clips[base];
      this.clipY0 = this.clips[base + 1];
      this.clipX1 = this.clips[base + 2];
      this.clipY1 = this.clips[base + 3];
   }

   public void setHoverBlocked(boolean blocked) {
      this.hoverBlocked = blocked;
   }

   public boolean hoverBlocked() {
      return this.hoverBlocked;
   }

   public boolean mouseOver(int x, int y, int w, int h) {
      if (!this.hoverBlocked && !(this.mouseX < this.clipX0) && !(this.mouseY < this.clipY0) && !(this.mouseX >= this.clipX1) && !(this.mouseY >= this.clipY1)) {
         double lx = this.mouseX - this.originX;
         double ly = this.mouseY - this.originY;
         return lx >= x && ly >= y && lx < x + w && ly < y + h;
      } else {
         return false;
      }
   }

   public void capture(Widget owner, int button, double localX, double localY) {
      this.pointer.begin(owner, button, localX, localY, this.originX, this.originY);
   }

   public int textWidth(String s) {
      if (s != null && !s.isEmpty()) {
         UiContext.TextEntry e = this.entry(s);
         if (e.width < 0) {
            e.width = this.measurer().textWidth(s);
         }

         return e.width;
      } else {
         return 0;
      }
   }

   public int lineHeight() {
      return this.measurer().lineHeight();
   }

   public String trim(String s, int maxWidth) {
      if (s != null && !s.isEmpty()) {
         UiContext.TextEntry e = this.entry(s);
         if (e.trimWidth0 == maxWidth && e.trim0 != null) {
            return e.trim0;
         }

         if (e.trimWidth1 == maxWidth && e.trim1 != null) {
            return e.trim1;
         }

         String trimmed = this.measurer().trim(s, maxWidth);
         if (e.trimSlot == 0) {
            e.trimWidth0 = maxWidth;
            e.trim0 = trimmed;
         } else {
            e.trimWidth1 = maxWidth;
            e.trim1 = trimmed;
         }

         e.trimSlot ^= 1;
         return trimmed;
      } else {
         return "";
      }
   }

   public List<String> wrap(String s, int maxWidth) {
      if (s == null) {
         s = "";
      }

      UiContext.TextEntry e = this.entry(s);
      if (e.wrapWidth0 == maxWidth && e.wrap0 != null) {
         return e.wrap0;
      }

      if (e.wrapWidth1 == maxWidth && e.wrap1 != null) {
         return e.wrap1;
      }

      List<String> lines = List.copyOf(this.measurer().wrap(s, maxWidth));
      if (e.wrapSlot == 0) {
         e.wrapWidth0 = maxWidth;
         e.wrap0 = lines;
      } else {
         e.wrapWidth1 = maxWidth;
         e.wrap1 = lines;
      }

      e.wrapSlot ^= 1;
      return lines;
   }

   public int textEpoch() {
      return this.textEpoch;
   }

   public void invalidateText() {
      this.text.clear();
      this.textEpoch++;
   }

   public String tr(String key, Object... args) {
      return this.platform.tr(key, args);
   }

   public void requestTooltip(Object owner, String title, String body, int x, int y, int w, int h) {
      this.requestTooltip(owner, title, body, x, y, w, h, false);
   }

   public void requestTooltip(Object owner, String title, String body, int x, int y, int w, int h, boolean immediate) {
      if (owner != null && (title != null || body != null)) {
         this.tooltip.set(owner, title, body, x + this.originX, y + this.originY, x + w + this.originX, y + h + this.originY, immediate);
      }
   }

   public void requestTooltip(Object owner, String title, String body, Rect anchor) {
      this.requestTooltip(owner, title, body, anchor.x(), anchor.y(), anchor.w(), anchor.h(), false);
   }

   public void requestTooltipAbove(Object owner, String body, int x, int w, int lineY) {
      if (owner != null && body != null) {
         this.tooltip.set(owner, null, body, x + this.originX, lineY + this.originY, x + w + this.originX, lineY + this.originY, false);
         this.tooltip.placeWithin(w, false);
      }
   }

   public void requestTooltipBelow(Object owner, String body, int x, int w, int topY) {
      if (owner != null && body != null) {
         this.tooltip.set(owner, null, body, x + this.originX, topY + this.originY, x + w + this.originX, topY + this.originY, false);
         this.tooltip.placeWithin(w, true);
      }
   }

   public UiContext.TooltipRequest tooltip() {
      return this.tooltip;
   }

   public void requestCursor(UiCursor c) {
      this.cursor = c == null ? UiCursor.DEFAULT : c;
   }

   public UiCursor cursorRequest() {
      return this.cursor;
   }

   public void play(UiSound sound) {
      if (sound != null) {
         this.platform.playSound(sound.id(), sound.pitch(), sound.volume());
      }
   }

   public void play(UiSound sound, float pitchOffset) {
      if (sound != null) {
         this.platform.playSound(sound.id(), sound.pitch() + pitchOffset, sound.volume());
      }
   }

   public void playClick() {
      this.play(UiSound.CLICK);
   }

   public boolean playSliderTick(float fraction) {
      long now = this.platform.millis();
      if (this.lastSliderTickMs != Long.MIN_VALUE && now - this.lastSliderTickMs < 40L) {
         return false;
      }

      this.lastSliderTickMs = now;
      this.platform.playSound("minecraft:ui.button.click", UiSound.sliderTickPitch(fraction), 0.08F);
      return true;
   }

   public void narrate(String s) {
      if (s != null && !s.isEmpty()) {
         this.platform.narrate(s);
      }
   }

   private void resetStacks() {
      this.originDepth = 0;
      this.originX = 0;
      this.originY = 0;
      this.clipDepth = 0;
      this.clipX0 = Integer.MIN_VALUE;
      this.clipY0 = Integer.MIN_VALUE;
      this.clipX1 = Integer.MAX_VALUE;
      this.clipY1 = Integer.MAX_VALUE;
   }

   private void checkTextCache(UiCanvas c) {
      if (c != null) {
         String language = this.platform.languageCode();
         if (!Objects.equals(language, this.measuredLanguage)
            || c.width() != this.measuredWidth
            || c.height() != this.measuredHeight
            || c.guiScale() != this.measuredGuiScale) {
            if (this.measuredWidth >= 0) {
               this.invalidateText();
            }

            this.measuredLanguage = language;
            this.measuredWidth = c.width();
            this.measuredHeight = c.height();
            this.measuredGuiScale = c.guiScale();
         }
      }
   }

   private UiCanvas measurer() {
      if (this.canvas == null) {
         throw new IllegalStateException("no canvas to measure text with yet: attachCanvas or beginFrame first");
      } else {
         return this.canvas;
      }
   }

   private UiContext.TextEntry entry(String s) {
      UiContext.TextEntry e = this.text.get(s);
      if (e == null) {
         if (this.text.size() >= 4096) {
            this.text.clear();
         }

         e = new UiContext.TextEntry();
         this.text.put(s, e);
      }

      return e;
   }

   private static final class TextEntry {
      int width = -1;
      int trimWidth0 = Integer.MIN_VALUE;
      int trimWidth1 = Integer.MIN_VALUE;
      String trim0;
      String trim1;
      int trimSlot;
      int wrapWidth0 = Integer.MIN_VALUE;
      int wrapWidth1 = Integer.MIN_VALUE;
      List<String> wrap0;
      List<String> wrap1;
      int wrapSlot;
   }

   public static final class TooltipRequest {
      private boolean active;
      private Object owner;
      private String title;
      private String body;
      private int x0;
      private int y0;
      private int x1;
      private int y1;
      private boolean immediate;
      private int withinWidth;
      private boolean below;

      void set(Object owner, String title, String body, int x0, int y0, int x1, int y1, boolean immediate) {
         this.active = true;
         this.owner = owner;
         this.title = title;
         this.body = body;
         this.x0 = x0;
         this.y0 = y0;
         this.x1 = x1;
         this.y1 = y1;
         this.immediate = immediate;
         this.withinWidth = 0;
         this.below = false;
      }

      void placeWithin(int width, boolean under) {
         this.withinWidth = Math.max(1, width);
         this.below = under;
      }

      void clear() {
         this.active = false;
         this.owner = null;
         this.title = null;
         this.body = null;
         this.immediate = false;
         this.withinWidth = 0;
         this.below = false;
      }

      public boolean aboveWithin() {
         return this.withinWidth > 0 && !this.below;
      }

      public boolean belowWithin() {
         return this.withinWidth > 0 && this.below;
      }

      public int withinWidth() {
         return this.withinWidth;
      }

      public boolean active() {
         return this.active;
      }

      public Object owner() {
         return this.owner;
      }

      public String title() {
         return this.title;
      }

      public String body() {
         return this.body;
      }

      public int x0() {
         return this.x0;
      }

      public int y0() {
         return this.y0;
      }

      public int x1() {
         return this.x1;
      }

      public int y1() {
         return this.y1;
      }

      public boolean immediate() {
         return this.immediate;
      }
   }
}

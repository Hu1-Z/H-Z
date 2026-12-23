package dev.rilith.swinginglanterns.client.ui.preview;

import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Tween;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiItem;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.layout.ScreenLayout;
import dev.rilith.swinginglanterns.client.ui.state.UiStateStore;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import dev.rilith.swinginglanterns.client.ui.widget.Badge;
import dev.rilith.swinginglanterns.client.ui.widget.UiContext;
import dev.rilith.swinginglanterns.client.ui.widget.Widget;
import dev.rilith.swinginglanterns.config.LanternConfig;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import java.util.regex.Pattern;

public final class PreviewPanel extends Widget {
   private static final String KEY = "gui.swinginglanterns.preview.";
   public static final int TITLE_H = 12;
   public static final int GAP = 4;
   public static final int TOOLBAR_H = 16;
   public static final int PAD_X = 3;
   public static final int TOOL_GAP = 3;
   public static final int TOOL_W = 16;
   public static final int SEGMENT_W = 16;
   public static final int HANDLE_W = 14;
   public static final int RESET_MIN_WIDTH = 150;
   public static final int CHIP_MAX_LINES = 3;
   private static final int CHIP_PAD_X = 4;
   private static final int CHIP_INSET = 4;
   private static final int CHIP_GAP = 3;
   private static final int CHIP_ICON_GAP = 3;
   private static final int HINT_TIP_INSET = 2;
   public static final float CLICK_SLOP_PX = 3.0F;
   public static final long DOUBLE_CLICK_MS = 350L;
   public static final float HALO_DAY_ALPHA = 0.25F;
   public static final float HALO_NIGHT_ALPHA = 0.55F;
   public static final float HALO_RADIUS_BLOCKS = 1.2F;
   public static final float HINT_FADE_MS = 400.0F;
   public static final long NO_PHYSICS_HINT_MS = 2500L;
   public static final float BLAST_RING_MS = 400.0F;
   public static final float BLAST_FLASH_MS = 200.0F;
   public static final float BLAST_FLASH_ALPHA = 0.4F;
   public static final float HALO_INTRO_MS = 600.0F;
   private static final String DOT = " · ";
   private final PreviewScene scene;
   private final UiStateStore store;
   private final Supplier<LanternConfig> config;
   private final PreviewWeatherFx weather = new PreviewWeatherFx(1592597079);
   private final IntUnaryOperator signRandom;
   private String signLine;
   private PreviewPanel.Page page = PreviewPanel.Page.QUICK;
   private boolean compact;
   private boolean collapsed;
   private boolean chevronShowsCollapsed;
   private boolean drawsBackground = true;
   private Runnable onCollapseToggle;
   private Runnable onOpenAddons;
   private boolean promotion = true;
   private UiStateStore.Sky sky;
   private boolean night;
   private boolean roof;
   private String hoverPresetName;
   private boolean notVisibleHint;
   private OfficialAddon demo;
   private String focusTypeId;
   private boolean layoutDirty = true;
   private int layoutEpoch = Integer.MIN_VALUE;
   private int vx;
   private int vy;
   private int vw;
   private int vh;
   private int titleY;
   private int toolbarRows = 1;
   private final int[] toolWidths = new int[5];
   private final Widget[] toolOrder = new Widget[5];
   private final PreviewPanel.SkyControl skyControl = new PreviewPanel.SkyControl();
   private final PreviewPanel.ToolButton nightButton = new PreviewPanel.ToolButton(Sprites.MOON, "gui.swinginglanterns.preview.night", true, this::toggleNight);
   private final PreviewPanel.ToolButton roofButton = new PreviewPanel.ToolButton(Sprites.ROOF, "gui.swinginglanterns.preview.indoors", true, this::toggleRoof);
   private final PreviewPanel.ToolButton actionButton = new PreviewPanel.ToolButton(Sprites.GUST, "gui.swinginglanterns.preview.gust", false, this::runAction);
   private final PreviewPanel.ToolButton resetButton = new PreviewPanel.ToolButton(
      Sprites.CAMERA_RESET, "gui.swinginglanterns.preview.reset_view", false, this::resetViewAction
   );
   private final PreviewPanel.ToolButton collapseButton = new PreviewPanel.ToolButton(
      Sprites.CHEVRON_DOWN, "gui.swinginglanterns.preview.hide", false, this::toggleCollapsed
   );
   private final List<Widget> focusables = List.of(this.collapseButton, this.skyControl, this.nightButton, this.roofButton, this.actionButton, this.resetButton);
   private final Badge demoBadge = Badge.literal(Badge.Variant.DEMO, "");
   private int textEpoch = Integer.MIN_VALUE;
   private String title = "";
   private String caption = "";
   private int captionState = -1;
   private final String[] captionParts = new String[3];
   private int captionPartCount;
   private final String[] captionLines = new String[3];
   private int captionLineCount;
   private int captionLinesWidth = -1;
   private boolean captionLinesDirty = true;
   private String hint = "";
   private String hintNoPhysics = "";
   private String ribbon = "";
   private String ribbonFor;
   private String demoText = "";
   private OfficialAddon demoTextFor;
   private String perfNote = "";
   private String perfNoteShort = "";
   private String physicsOff = "";
   private String notShown = "";
   private String typesHidden = "";
   private int typesHiddenFor = -1;
   private String addonsStill = "";
   private String unavailable = "";
   private String addonSlot = "";
   private final PreviewPanel.Chip perfChip = new PreviewPanel.Chip();
   private final PreviewPanel.Chip physicsOffChip = new PreviewPanel.Chip();
   private final PreviewPanel.Chip notShownChip = new PreviewPanel.Chip();
   private final PreviewPanel.Chip typesHiddenChip = new PreviewPanel.Chip();
   private String gustLabel = "";
   private String blastLabel = "";
   private boolean actionIsBlast;
   private boolean pressing;
   private boolean orbiting;
   private boolean pressOnHook;
   private double lastX;
   private double lastY;
   private long lastClickMs = Long.MIN_VALUE;
   private double lastClickX;
   private double lastClickY;
   private boolean hookHovered;
   private final Object hookTooltip = new Object();
   private final Object hintTooltip = new Object();
   private String hintTipText;
   private boolean chipHovered;
   private String hintTipBody;
   private String hintTipFor;
   private int hintTipWidth = -1;
   private int hintTipEpoch = Integer.MIN_VALUE;
   private final Tween hintAlpha = new Tween(1.0F);
   private long noPhysicsHintUntil = Long.MIN_VALUE;
   private final Tween ribbonAlpha = new Tween(0.0F);
   private long blastStartMs = Long.MIN_VALUE;
   private final Tween haloIntro = new Tween(0.0F);
   private final Tween captionInset = new Tween(0.0F);
   private boolean captionInsetSet;
   private boolean introStarted;
   private float flicker = 1.0F;
   private long nextFlickerMs;
   private int flickerSeed = 19088743;
   private int jitterSeed = 2135587861;
   private boolean statesRead;
   private boolean weatherStarted;

   public PreviewPanel(UiStateStore store, Supplier<LanternConfig> config) {
      this(store, config, new PreviewScene());
   }

   public PreviewPanel(UiStateStore store, Supplier<LanternConfig> config, PreviewScene scene) {
      this(store, config, scene, null);
   }

   public PreviewPanel(UiStateStore store, Supplier<LanternConfig> config, PreviewScene scene, IntUnaryOperator signRandom) {
      this.store = store;
      this.config = config;
      this.scene = scene;
      this.signRandom = signRandom != null ? signRandom : new Random()::nextInt;
      LanternConfig opening = this.currentConfig();
      this.signLine = PreviewSignQuotes.pick(this.signRandom, null, opening != null && opening.physicsEnabled);
      this.sky = store != null ? store.sky() : UiStateStore.Sky.CLEAR;
      this.night = store != null && store.night();
      this.roof = store != null && store.roof();
      boolean hintDone = store != null && store.previewHintDismissed();
      this.hintAlpha.snap(hintDone ? 0.0F : 1.0F);
      this.nightButton.on = this.night;
      this.roofButton.on = this.roof;

      for (Widget tool : this.focusables) {
         tool.setFocusable(true);
      }
   }

   public PreviewScene scene() {
      return this.scene;
   }

   public String signLine() {
      return this.signLine;
   }

   public void setPage(PreviewPanel.Page page) {
      this.page = page != null ? page : PreviewPanel.Page.OTHER;
   }

   public PreviewPanel.Page page() {
      return this.page;
   }

   public void setCompact(boolean compact) {
      if (this.compact != compact) {
         this.compact = compact;
         this.layoutDirty = true;
      }
   }

   public boolean compact() {
      return this.compact;
   }

   public void setCollapsed(boolean collapsed) {
      if (this.collapsed != collapsed) {
         this.collapsed = collapsed;
         this.layoutDirty = true;
      }
   }

   public boolean collapsed() {
      return this.collapsed;
   }

   public void setOnCollapseToggle(Runnable onCollapseToggle) {
      this.onCollapseToggle = onCollapseToggle;
   }

   public void setOnOpenAddons(Runnable onOpenAddons) {
      this.onOpenAddons = onOpenAddons;
   }

   public void setPromotion(boolean promotion) {
      this.promotion = promotion;
   }

   public void setDrawsBackground(boolean drawsBackground) {
      this.drawsBackground = drawsBackground;
   }

   public void setHoverPreview(LanternConfig scratch, String presetName, UiContext ctx) {
      boolean on = scratch != null && presetName != null;
      this.hoverPresetName = on ? presetName : null;
      this.scene.setHoverConfig(on ? scratch : null, ctx != null && ctx.reducedMotion());
   }

   public void clearHoverPreview(UiContext ctx) {
      this.setHoverPreview(null, null, ctx);
   }

   public void setNotVisibleHint(boolean show) {
      this.notVisibleHint = show;
   }

   public void setDemo(OfficialAddon addon) {
      this.demo = addon;
      this.scene.setDemo(addon != null ? addon.modId() : null);
   }

   public OfficialAddon demo() {
      return this.demo;
   }

   public void setFocusAddon(String typeId) {
      this.focusTypeId = typeId;
      this.scene.setFocusType(typeId);
   }

   public List<Widget> focusables() {
      return this.focusables;
   }

   public void gameTick() {
      this.scene.slowTick();
   }

   public void gust() {
      this.scene.gust();
   }

   public boolean blast(UiContext ctx) {
      if (!this.scene.blast(this.currentConfig())) {
         return false;
      }

      this.blastStartMs = ctx.now();
      ctx.play(UiSound.BLAST);
      return true;
   }

   public boolean testPush(UiContext ctx) {
      boolean moved = this.scene.testPush(this.currentConfig());
      if (moved) {
         ctx.play(UiSound.PUSH_LANTERN, this.jitter());
      }

      return moved;
   }

   public void resetView(UiContext ctx) {
      this.scene.camera().resetView(ctx.now(), ctx.reducedMotion());
   }

   public UiStateStore.Sky sky() {
      return this.sky;
   }

   public boolean night() {
      return this.night;
   }

   public boolean roof() {
      return this.roof;
   }

   public void setSky(UiStateStore.Sky sky) {
      this.sky = sky != null ? sky : UiStateStore.Sky.CLEAR;
      if (this.store != null) {
         this.store.setSky(this.sky);
      }
   }

   public void setNight(boolean night) {
      this.night = night;
      this.nightButton.on = night;
      if (this.store != null) {
         this.store.setNight(night);
      }
   }

   public void setRoof(boolean roof) {
      this.roof = roof;
      this.roofButton.on = roof;
      if (this.store != null) {
         this.store.setRoof(roof);
      }
   }

   public int viewportX() {
      return this.vx;
   }

   public int viewportY() {
      return this.vy;
   }

   public int viewportWidth() {
      return this.vw;
   }

   public int viewportHeight() {
      return this.vh;
   }

   public int toolbarRows() {
      return this.toolbarRows;
   }

   private LanternConfig currentConfig() {
      LanternConfig live = this.config != null ? this.config.get() : null;
      return live != null ? live : this.scene.config();
   }

   @Override
   protected void onBoundsChanged() {
      this.layoutDirty = true;
   }

   private void layOut(UiContext ctx) {
      this.layoutDirty = false;
      this.layoutEpoch = ctx.textEpoch();
      if (this.compact) {
         this.vx = this.x + 1;
         this.vy = this.y + 1;
         this.vw = Math.max(0, this.w - 2);
         this.vh = Math.max(0, this.h - 2);
         this.hideTools();
      } else {
         ScreenLayout.PreviewChrome chrome = ScreenLayout.previewChrome(this.x, this.y, this.w, this.h);
         int innerX = chrome.viewport().x();
         int innerW = chrome.viewport().w();
         this.collapseButton.setVisible(true);
         boolean blast = this.actionIsBlast;
         int actionLabel = ctx.textWidth(blast ? this.blastLabel : this.gustLabel);
         int actionWide = 16 + actionLabel + 4;
         boolean reset = this.w >= 150;
         int[] widths = this.toolWidths;
         widths[0] = 64;
         widths[1] = 16;
         widths[2] = 16;
         widths[3] = actionWide;
         widths[4] = reset ? 16 : 0;
         int oneRow = widths[0] + widths[1] + widths[2] + widths[3] + (reset ? widths[4] + 3 : 0) + 9;
         if (oneRow > innerW || this.w < 170) {
            widths[3] = 16;
         }

         this.actionButton.showLabel = widths[3] > 16;
         this.toolbarRows = chrome.toolbarRows();
         this.titleY = chrome.title().y();
         this.vx = innerX;
         this.vy = chrome.viewport().y();
         this.vw = innerW;
         this.vh = chrome.viewport().h();
         int ty = chrome.toolbar().y();
         this.collapseButton.setBounds(this.x + this.w - 3 - 10, this.titleY + 1, 10, 10);
         int cx = innerX;
         int row = 0;
         Widget[] tools = this.toolOrder;
         tools[0] = this.skyControl;
         tools[1] = this.nightButton;
         tools[2] = this.roofButton;
         tools[3] = this.actionButton;
         tools[4] = this.resetButton;

         for (int i = 0; i < tools.length; i++) {
            Widget tool = tools[i];
            int tw = widths[i];
            if (tw <= 0) {
               tool.setVisible(false);
            } else {
               tool.setVisible(true);
               if (cx > innerX && cx + tw > innerX + innerW && row == 0 && this.toolbarRows > 1) {
                  row = 1;
                  cx = innerX;
               }

               tool.setBounds(cx, ty + row * 20, tw, 16);
               cx += tw + 3;
            }
         }
      }
   }

   private void hideTools() {
      int i = 0;

      for (int n = this.focusables.size(); i < n; i++) {
         this.focusables.get(i).setVisible(false);
      }
   }

   private void translate(UiContext ctx) {
      this.textEpoch = ctx.textEpoch();
      this.title = ctx.tr("gui.swinginglanterns.preview.title").toUpperCase(Locale.ROOT);
      this.hint = ctx.tr("gui.swinginglanterns.preview.hint");
      this.hintNoPhysics = ctx.tr("gui.swinginglanterns.preview.hint.no_physics");
      this.perfNote = ctx.tr("gui.swinginglanterns.preview.perf_note");
      this.perfNoteShort = ctx.tr("gui.swinginglanterns.preview.perf_note.short");
      this.physicsOff = ctx.tr("gui.swinginglanterns.preview.physics_off");
      this.notShown = ctx.tr("gui.swinginglanterns.preview.not_shown");
      this.addonsStill = ctx.tr("gui.swinginglanterns.preview.addons_still");
      this.unavailable = ctx.tr("gui.swinginglanterns.preview.unavailable");
      this.addonSlot = ctx.tr("gui.swinginglanterns.preview.addon_slot");
      this.gustLabel = ctx.tr("gui.swinginglanterns.preview.gust.short");
      this.blastLabel = ctx.tr("gui.swinginglanterns.preview.blast");
      this.showSignLine(ctx);
      this.skyControl.translate(ctx);

      for (Widget tool : this.focusables) {
         if (tool instanceof PreviewPanel.ToolButton button) {
            button.translate(ctx);
         }
      }

      this.captionState = -1;
      this.ribbonFor = null;
      this.demoTextFor = null;
      this.typesHiddenFor = -1;
      this.layoutDirty = true;
   }

   private void refreshDynamicText(UiContext ctx) {
      int state = this.sky.ordinal() | (this.night ? 8 : 0) | (this.roof ? 16 : 0);
      if (state != this.captionState) {
         this.captionState = state;
         this.captionPartCount = 0;
         this.captionParts[this.captionPartCount++] = ctx.tr("gui.swinginglanterns.preview." + (this.roof ? "indoors" : "outdoors"));
         if (!this.night || this.sky != UiStateStore.Sky.CLEAR) {
            this.captionParts[this.captionPartCount++] = ctx.tr(skyKey(this.sky));
         }

         if (this.night) {
            this.captionParts[this.captionPartCount++] = ctx.tr("gui.swinginglanterns.preview.night");
         }

         StringBuilder text = new StringBuilder(this.captionParts[0]);

         for (int i = 1; i < this.captionPartCount; i++) {
            text.append(" · ").append(this.captionParts[i]);
         }

         this.caption = text.toString();
         this.captionLinesDirty = true;
      }

      if (this.hoverPresetName != null && !this.hoverPresetName.equals(this.ribbonFor)) {
         this.ribbonFor = this.hoverPresetName;
         this.ribbon = ctx.tr("gui.swinginglanterns.preview.previewing", this.hoverPresetName);
      }

      if (this.demo != null && this.demo != this.demoTextFor) {
         this.demoTextFor = this.demo;
         this.demoText = ctx.tr("gui.swinginglanterns.preview.demo", ctx.tr(this.demo.langPrefix() + ".name"));
         this.demoBadge.setText(this.demoText);
      }

      int hidden = this.scene.hiddenTypes();
      if (hidden != this.typesHiddenFor) {
         this.typesHiddenFor = hidden;
         this.typesHidden = hidden > 0 ? ctx.tr("gui.swinginglanterns.preview.types_hidden", hidden) : "";
      }
   }

   static String skyKey(UiStateStore.Sky sky) {
      return switch (sky) {
         case RAIN -> "gui.swinginglanterns.preview.rain";
         case STORM -> "gui.swinginglanterns.preview.storm";
         case SNOW -> "gui.swinginglanterns.preview.snow";
         default -> "gui.swinginglanterns.preview.sky.clear";
      };
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      if (this.textEpoch != ctx.textEpoch()) {
         this.translate(ctx);
      }

      boolean blast = this.page == PreviewPanel.Page.PHYSICS;
      if (blast != this.actionIsBlast) {
         this.actionIsBlast = blast;
         this.actionButton
            .setIcon(blast ? Sprites.BLAST : Sprites.GUST, blast ? "gui.swinginglanterns.preview.blast" : "gui.swinginglanterns.preview.gust", ctx);
         this.layoutDirty = true;
      }

      if (this.layoutDirty || this.layoutEpoch != ctx.textEpoch()) {
         this.layOut(ctx);
      }

      this.syncCollapseIcon(ctx);
      if (this.drawsBackground) {
         Paint.roundPanel(c, this.x, this.y, this.w, this.h, 3, -300083695, -12899037);
      }

      if (this.collapsed) {
         this.hideTools();
         Sprites.draw(c, Sprites.CHEVRON_LEFT, this.x + (this.w - 8) / 2, this.y + 4, this.isHovered() ? -529187 : -8031649);
         if (this.isHovered()) {
            ctx.requestCursor(UiCursor.POINTER);
         }
      } else {
         LanternConfig live = this.currentConfig();
         UiPlatform platform = ctx.platform();
         if (!this.statesRead) {
            this.statesRead = true;
            this.scene.setStates(platform.previewStates());
            this.scene.setCapabilities(platform.previewCapabilities());
         }

         this.refreshDynamicText(ctx);
         long now = ctx.now();
         boolean reduced = ctx.reducedMotion();
         if (!this.introStarted) {
            this.introStarted = true;
            if (reduced) {
               this.haloIntro.snap(1.0F);
            } else {
               this.haloIntro.start(0.0F, 1.0F, now, 600.0F, Easing.OUT_CUBIC);
            }
         }

         this.scene.setEnvironment(this.sky, this.night, this.roof);
         this.scene
            .setHookWanted(
               this.promotion
                  && (this.page == PreviewPanel.Page.QUICK || this.page == PreviewPanel.Page.ADDONS)
                  && this.scene.officialMissing()
                  && (this.store == null || !this.store.promoDismissed())
            );
         int ox = ctx.originX();
         int oy = ctx.originY();
         this.layoutCaption(ctx, Math.max(0, this.vw - 8));
         float inset = 10 * (Math.max(0, this.captionLineCount - 1) + (this.scene.addonsStill() ? 1 : 0));
         if (this.captionInsetSet && !reduced) {
            if (this.captionInset.target() != inset) {
               this.captionInset.retarget(inset, now, 300.0F, Easing.OUT_CUBIC);
            }
         } else {
            this.captionInsetSet = true;
            this.captionInset.snap(inset);
         }

         this.scene.setFitInsetBottom(this.captionInset.value(now));
         this.scene.update(live, ctx.dt(), now, this.vx + ox, this.vy + oy, this.vx + this.vw + ox, this.vy + this.vh + oy, reduced, ctx.ambientMotion());
         if (!this.scene.simulates() && PreviewSignQuotes.asksForAClick(this.signLine)) {
            this.signLine = PreviewSignQuotes.pick(this.signRandom, this.signLine, false);
            this.showSignLine(ctx);
         }

         this.weather.setState(this.sky, this.night, this.roof, now, reduced || !this.weatherStarted);
         this.weatherStarted = true;
         boolean storm = this.sky == UiStateStore.Sky.STORM && !platform.hideLightningFlashes() && !reduced;
         float slant = !this.scene.wind().outdoors() || this.sky != UiStateStore.Sky.RAIN && this.sky != UiStateStore.Sky.STORM ? 0.0F : 1.0F;
         this.weather.step(ctx.dt(), this.vw, this.vh, storm, slant, !reduced);
         if (!this.compact) {
            Paint.trackedText(c, this.title, this.x + 3 + 3, this.titleY + 2, -8031649, 1, false);
         }

         if (this.vw > 0 && this.vh > 0) {
            this.renderViewport(c, ctx, live, ox, oy, now);
         }

         if (!this.compact) {
            this.collapseButton.draw(c, ctx);
            this.skyControl.draw(c, ctx);
            this.nightButton.draw(c, ctx);
            this.roofButton.draw(c, ctx);
            boolean physicsOn = live.physicsEnabled;
            this.actionButton.setEnabled(!this.actionIsBlast || physicsOn && live.physicsExplosionBurstEnabled);
            this.actionButton.draw(c, ctx);
            this.resetButton.draw(c, ctx);
         }
      }
   }

   private void renderViewport(UiCanvas c, UiContext ctx, LanternConfig live, int ox, int oy, long now) {
      PreviewFrame frame = this.scene.frame();
      boolean failed = frame.health().backendFailed();
      c.pushClip(this.vx, this.vy, this.vx + this.vw, this.vy + this.vh);
      this.weather.renderBack(c, this.vx, this.vy, this.vw, this.vh, now);
      if (!failed) {
         this.drawHalo(c, ctx, ox, oy, now);
         this.drawFocusGlow(c, ox, oy);
         this.drawHook(c, ctx, ox, oy);
      }

      c.popClip();
      if (failed) {
         this.drawUnavailable(c, ctx);
      } else {
         c.preview(frame, this.vx + ox, this.vy + oy, this.vx + this.vw + ox, this.vy + this.vh + oy);
      }

      c.pushClip(this.vx, this.vy, this.vx + this.vw, this.vy + this.vh);
      if (!failed && this.scene.signFallback()) {
         int size = Math.max(8, Math.round(this.scene.signFallbackSize()));
         int sx = Math.round(this.scene.signFallbackX()) - ox - size / 2;
         int sy = Math.round(this.scene.signFallbackY()) - oy - size / 2;
         Sprites.drawWhole(c, Sprites.ADDON_SIGNS, sx, sy, size, size, -1);
      }

      this.weather.renderFront(c, this.vx, this.vy, this.vw, this.vh, now);
      this.drawBlast(c, ctx, ox, oy, now);
      this.drawDemoOutline(c, ox, oy);
      this.drawCaptionAndHint(c, ctx, now);
      this.drawTopLayer(c, ctx, live, now);
      c.popClip();
      Paint.roundBorder(c, this.vx - 1, this.vy - 1, this.vw + 2, this.vh + 2, 2, -12899037);
      this.viewportCursor(ctx, ox, oy);
   }

   private void drawHalo(UiCanvas c, UiContext ctx, int ox, int oy, long now) {
      PreviewBody lantern = this.scene.lantern();
      if (lantern != null) {
         if (ctx.ambientMotion()) {
            if (now >= this.nextFlickerMs) {
               this.flicker = 1.0F + 0.06F * (this.nextRandom() * 2.0F - 1.0F);
               this.nextFlickerMs = now + 90L + (long)(this.nextRandom() * 110.0F);
            }
         } else {
            this.flicker = 1.0F;
         }

         float intro = this.haloIntro.value(now);
         float introFlicker = 1.0F;
         if (this.haloIntro.running(now)) {
            float p = this.haloIntro.progress(now);
            if (p > 0.18F && p < 0.26F || p > 0.42F && p < 0.48F) {
               introFlicker = 0.4F;
            }
         }

         float nightAmount = this.scene.nightAmount();
         float alpha = (0.25F + 0.3F * nightAmount) * this.flicker * intro * introFlicker;
         float scale = this.scene.camera().scale();
         int radius = Math.max(4, Math.round(1.2F * scale));
         int cx = Math.round(lantern.screenX()) - ox;
         int cy = Math.round(lantern.screenY()) - oy;
         Sprites.drawWhole(c, Sprites.GLOW, cx - radius, cy - radius, radius * 2, radius * 2, Theme.withAlpha(-20416, alpha));
      }
   }

   private void drawFocusGlow(UiCanvas c, int ox, int oy) {
      if (this.focusTypeId != null) {
         PreviewBody body = null;

         for (int i = 0; i < 6; i++) {
            PreviewBody candidate = this.scene.body(i);
            if (candidate != null && candidate.wanted() && this.focusTypeId.equals(candidate.typeId())) {
               body = candidate;
               break;
            }
         }

         if (body != null) {
            int radius = Math.max(6, Math.round(this.scene.camera().scale()));
            int cx = Math.round(body.screenX()) - ox;
            int cy = Math.round(body.screenY()) - oy;
            Sprites.drawWhole(c, Sprites.GLOW, cx - radius, cy - radius, radius * 2, radius * 2, 1442820935);
         }
      }
   }

   private void drawHook(UiCanvas c, UiContext ctx, int ox, int oy) {
      this.hookHovered = false;
      if (this.scene.hookVisible()) {
         int hx = Math.round(this.scene.hookScreenX()) - ox - Sprites.HOOK.w() / 2;
         int hy = Math.round(this.scene.hookScreenY()) - oy;
         this.hookHovered = ctx.mouseOver(hx - 2, hy, Sprites.HOOK.w() + 4, Sprites.HOOK.h() + 2);
         Sprites.draw(c, Sprites.HOOK, hx, hy, Theme.mulAlpha(-14502, this.hookHovered ? 1.0F : 0.4F));
         if (this.hookHovered) {
            ctx.requestTooltip(this.hookTooltip, null, this.addonSlot, hx, hy, Sprites.HOOK.w(), Sprites.HOOK.h());
         }
      }
   }

   private void drawUnavailable(UiCanvas c, UiContext ctx) {
      int cx = this.vx + this.vw / 2;
      int cy = this.vy + this.vh / 2;
      c.push();
      c.translate(cx - 24, cy - 34);
      c.scale(3.0F);
      c.item(UiItem.LANTERN, 0, 0);
      c.pop();
      List<String> lines = ctx.wrap(this.unavailable, Math.max(20, this.vw - 12));
      int ty = cy + 18;

      for (int i = 0; i < lines.size(); i++) {
         String line = lines.get(i);
         c.text(line, cx - ctx.textWidth(line) / 2, ty + i * 10, -4018534, true);
      }
   }

   private void drawBlast(UiCanvas c, UiContext ctx, int ox, int oy, long now) {
      if (this.blastStartMs != Long.MIN_VALUE) {
         float t = (float)(now - this.blastStartMs) / 400.0F;
         if (t >= 1.0F) {
            this.blastStartMs = Long.MIN_VALUE;
         } else {
            int cx = Math.round(this.scene.blastScreenX()) - ox;
            int cy = Math.round(this.scene.blastScreenY()) - oy;
            int radius = Math.max(2, Math.round(4.0F + (this.scene.blastScreenReach() - 4.0F) * Easing.OUT_CUBIC.apply(t)));
            Paint.ring(c, cx, cy, radius, Theme.mulAlpha(-14502, 1.0F - t));
            float flashT = (float)(now - this.blastStartMs) / 200.0F;
            if (flashT < 1.0F && !ctx.platform().hideLightningFlashes() && !ctx.reducedMotion()) {
               c.fill(this.vx, this.vy, this.vx + this.vw, this.vy + this.vh, Theme.withAlpha(-1, 0.4F * (1.0F - flashT)));
            }
         }
      }
   }

   private void drawDemoOutline(UiCanvas c, int ox, int oy) {
      PreviewBody body = this.scene.demoBody();
      if (body != null && !(body.presence() < 0.5F)) {
         int bx = Math.round(body.outlineLeft()) - ox;
         int by = Math.round(body.outlineTop()) - oy;
         int bw = Math.max(1, Math.round(body.outlineRight()) - ox - bx);
         int bh = Math.max(1, Math.round(body.outlineBottom()) - oy - by);
         Paint.dashedOutline(c, bx, by, bw, bh, 2, -1467874);
      }
   }

   private void drawCaptionAndHint(UiCanvas c, UiContext ctx, long now) {
      this.hintTipText = null;
      int baseline = this.vy + this.vh - 9 - 2;
      int maxWidth = Math.max(0, this.vw - 8);
      this.layoutCaption(ctx, maxWidth);

      for (int i = 0; i < this.captionLineCount; i++) {
         int line = baseline - 10 * (this.captionLineCount - 1 - i);
         c.text(this.captionLines[i], this.vx + 4, line, -1, true);
      }

      int captionWidth = this.captionLineCount > 0 ? ctx.textWidth(this.captionLines[this.captionLineCount - 1]) : 0;
      int above = Math.max(0, this.captionLineCount - 1);
      if (this.scene.addonsStill()) {
         String still = ctx.trim(this.addonsStill, maxWidth);
         above++;
         c.text(still, this.vx + 4, baseline - 10 * above, -529187, true);
      }

      boolean physicsOn = this.scene.simulates();
      float alpha = this.hintAlpha.value(now);
      String text = physicsOn ? this.hint : this.hintNoPhysics;
      if (now < this.noPhysicsHintUntil && !physicsOn) {
         float left = (float)(this.noPhysicsHintUntil - now) / 2500.0F;
         alpha = Math.max(alpha, Math.min(1.0F, left * 4.0F));
      }

      if (!(alpha <= 0.02F) && !text.isEmpty()) {
         int colour = Theme.withAlpha(-1, 0.7F * alpha);
         int hintWidth = ctx.textWidth(text);
         int lineAbove = baseline - 10 * (above + 1);
         if (captionWidth + 12 + hintWidth <= this.vw - 8) {
            c.text(text, this.vx + this.vw - 4 - hintWidth, baseline, colour, true);
         } else if (hintWidth <= maxWidth) {
            c.text(text, this.vx + this.vw - 4 - hintWidth, lineAbove, colour, true);
         } else if (now < this.noPhysicsHintUntil && !physicsOn) {
            List<String> lines = ctx.wrap(text, maxWidth);
            int count = Math.min(2, lines.size());
            int line = baseline - 10 * (above + count);

            for (int i = 0; i < count; i++) {
               String shown = lines.get(i);
               c.text(shown, this.vx + this.vw - 4 - ctx.textWidth(shown), line + i * 10, colour, true);
            }
         } else if (!this.hookHovered && ctx.mouseOver(this.vx, this.vy, this.vw, this.vh)) {
            this.hintTipText = text;
         }
      }
   }

   private void layoutCaption(UiContext ctx, int maxWidth) {
      if (this.captionLinesDirty || this.captionLinesWidth != maxWidth) {
         this.captionLinesDirty = false;
         this.captionLinesWidth = maxWidth;
         if (this.captionPartCount > 1 && ctx.textWidth(this.caption) > maxWidth) {
            int count = 0;
            String line = null;

            for (int i = this.captionPartCount - 1; i >= 0; i--) {
               String part = this.captionParts[i];
               if (line == null) {
                  line = part;
               } else {
                  String joined = part + " · " + line;
                  if (ctx.textWidth(joined) <= maxWidth) {
                     line = joined;
                  } else {
                     this.captionLines[count++] = line;
                     line = part;
                  }
               }
            }

            this.captionLines[count++] = line;
            int i = 0;

            for (int j = count - 1; i < j; j--) {
               String swap = this.captionLines[i];
               this.captionLines[i] = this.captionLines[j];
               this.captionLines[j] = swap;
               i++;
            }

            for (int ix = 0; ix < count; ix++) {
               this.captionLines[ix] = ctx.trim(this.captionLines[ix], maxWidth);
            }

            this.captionLineCount = count;
         } else {
            this.captionLines[0] = ctx.trim(this.caption, maxWidth);
            this.captionLineCount = 1;
         }
      }
   }

   private void drawTopLayer(UiCanvas c, UiContext ctx, LanternConfig live, long now) {
      int top = this.vy + 4;
      this.chipHovered = false;
      float target = this.hoverPresetName != null ? 1.0F : 0.0F;
      this.ribbonAlpha.retarget(target, now, ctx.reducedMotion() ? 0.0F : 100.0F, Easing.LINEAR);
      float ribbonA = this.ribbonAlpha.value(now);
      if (ribbonA > 0.01F && !this.ribbon.isEmpty()) {
         String shown = ctx.trim(this.ribbon, Math.max(0, this.vw - 18));
         int tw = ctx.textWidth(shown);
         int rw = tw + 10;
         int rx = this.vx + (this.vw - rw) / 2;
         c.pushAlpha(ribbonA);
         Paint.roundPanel(c, rx, top, rw, 13, 2, -651487739, -1467874);
         c.text(shown, rx + 5, top + 3, -14502, false);
         c.popAlpha();
         top += 16;
      }

      if (this.demo != null && this.scene.demoBody() != null) {
         int bw = Math.min(this.demoBadge.preferredWidth(ctx), Math.max(0, this.vw - 8));
         this.demoBadge.setBounds(this.vx + (this.vw - bw) / 2, top, bw, 10);
         this.demoBadge.draw(c, ctx);
         top += 13;
      }

      boolean physicsOn = live.physicsEnabled;
      if (this.page == PreviewPanel.Page.PERFORMANCE) {
         top = this.drawNoteChip(c, ctx, this.perfChip, this.perfNote, this.perfNoteShort, top);
      }

      if (this.page == PreviewPanel.Page.PHYSICS && !physicsOn) {
         top = this.drawChip(c, ctx, this.physicsOffChip, this.physicsOff, top);
      }

      if (this.notVisibleHint) {
         top = this.drawChip(c, ctx, this.notShownChip, this.notShown, top);
      }

      if (this.page == PreviewPanel.Page.ADDONS && !this.typesHidden.isEmpty()) {
         top = this.drawChip(c, ctx, this.typesHiddenChip, this.typesHidden, top);
      }

      if (this.hintTipText != null && !this.chipHovered) {
         int width = Math.max(1, this.vw - 4);
         ctx.requestTooltipBelow(this.hintTooltip, this.hintTipBody(ctx, this.hintTipText, width), this.vx + 2, width, top);
      }
   }

   private String hintTipBody(UiContext ctx, String text, int width) {
      if (text.equals(this.hintTipFor) && width == this.hintTipWidth && this.hintTipEpoch == ctx.textEpoch()) {
         return this.hintTipBody;
      }

      this.hintTipFor = text;
      this.hintTipWidth = width;
      this.hintTipEpoch = ctx.textEpoch();
      int room = Math.max(1, Math.min(200, width) - 10);
      if (ctx.textWidth(text) > room && text.contains(" · ")) {
         StringBuilder body = new StringBuilder();
         String line = null;

         for (String part : text.split(Pattern.quote(" · "))) {
            if (line == null) {
               line = part;
            } else if (ctx.textWidth(line + " · " + part) <= room) {
               line = line + " · " + part;
            } else {
               body.append(line).append("\n");
               line = part;
            }
         }

         this.hintTipBody = body.append(line == null ? "" : line).toString();
         return this.hintTipBody;
      } else {
         this.hintTipBody = text;
         return this.hintTipBody;
      }
   }

   private int drawChip(UiCanvas c, UiContext ctx, PreviewPanel.Chip chip, String text, int top) {
      if (text != null && !text.isEmpty()) {
         chip.layOut(ctx, text, Math.max(0, this.vw - 8 - 8), 3);
         return this.drawLaidOutChip(c, ctx, chip, text, top, false);
      } else {
         return top;
      }
   }

   private int drawNoteChip(UiCanvas c, UiContext ctx, PreviewPanel.Chip chip, String full, String shortForm, int top) {
      if (full != null && !full.isEmpty()) {
         int room = Math.max(0, this.vw - 8 - 8);
         if (ctx.textWidth(full) > room && shortForm != null && !shortForm.isEmpty()) {
            chip.layOut(ctx, shortForm, Math.max(0, room - Sprites.INFO.w() - 3), 1);
            return this.drawLaidOutChip(c, ctx, chip, full, top, true);
         } else {
            chip.layOut(ctx, full, room, 1);
            return this.drawLaidOutChip(c, ctx, chip, full, top, false);
         }
      } else {
         return top;
      }
   }

   private int drawLaidOutChip(UiCanvas c, UiContext ctx, PreviewPanel.Chip chip, String full, int top, boolean icon) {
      int cx = this.vx + 4;
      int iconW = icon ? Sprites.INFO.w() + 3 : 0;
      int cw = iconW + chip.width + 8;
      int ch = 11 + (chip.count - 1) * 10;
      Paint.roundRect(c, cx, top, cw, ch, 1, Theme.mulAlpha(-14016487, 0.9F));
      if (icon) {
         Sprites.draw(c, Sprites.INFO, cx + 4, top + (ch - Sprites.INFO.h()) / 2, -14502);
      }

      for (int i = 0; i < chip.count; i++) {
         c.text(chip.lines[i], cx + 4 + iconW, top + 2 + i * 10, -4018534, false);
      }

      if (ctx.mouseOver(cx, top, cw, ch)) {
         this.chipHovered = true;
         if (icon || chip.cut) {
            ctx.requestTooltip(chip, null, full, cx, top, cw, ch);
         }
      }

      return top + ch + 3;
   }

   private void viewportCursor(UiContext ctx, int ox, int oy) {
      if (this.pressing && this.orbiting) {
         ctx.requestCursor(UiCursor.MOVE);
      } else if (ctx.mouseOver(this.vx, this.vy, this.vw, this.vh)) {
         if (this.hookHovered) {
            ctx.requestCursor(UiCursor.POINTER);
         } else {
            if (this.scene.simulates() && this.scene.bodyAt(ctx.mouseX() + ox, ctx.mouseY() + oy) != null) {
               ctx.requestCursor(UiCursor.POINTER);
            }
         }
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.isVisible() || !this.contains(mx, my)) {
         return false;
      }

      if (this.collapsed) {
         if (button == 0) {
            ctx.playClick();
            this.toggleCollapsed(ctx);
         }

         return true;
      } else {
         if (!this.compact) {
            for (Widget tool : this.focusables) {
               if (tool.isVisible() && tool.mouseDown(mx, my, button, ctx)) {
                  return true;
               }
            }
         }

         if (button == 0 && this.insideViewport(mx, my)) {
            this.pressing = true;
            this.orbiting = false;
            this.pressOnHook = this.hookHovered;
            this.lastX = mx;
            this.lastY = my;
            ctx.capture(this, button, mx, my);
            return true;
         } else {
            return true;
         }
      }
   }

   @Override
   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      if (!this.pressing) {
         return false;
      }

      if (!this.orbiting && ctx.pointer().movedBeyond(mx, my, 3.0F)) {
         this.orbiting = true;
         this.noteInteraction(ctx);
         this.scene.camera().orbit(mx - ctx.pointer().pressX(), my - ctx.pointer().pressY(), ctx.now());
      } else if (this.orbiting) {
         this.scene.camera().orbit(mx - this.lastX, my - this.lastY, ctx.now());
      }

      this.lastX = mx;
      this.lastY = my;
      return true;
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      if (!this.pressing) {
         return false;
      }

      this.pressing = false;
      if (this.orbiting) {
         this.orbiting = false;
         return true;
      }

      long wall = ctx.platform().millis();
      if (this.lastClickMs != Long.MIN_VALUE
         && wall - this.lastClickMs <= 350L
         && Math.abs(mx - this.lastClickX) <= 4.0
         && Math.abs(my - this.lastClickY) <= 4.0) {
         this.lastClickMs = Long.MIN_VALUE;
         this.resetView(ctx);
         return true;
      }

      this.lastClickMs = wall;
      this.lastClickX = mx;
      this.lastClickY = my;
      if (this.pressOnHook && this.hookHovered) {
         ctx.playClick();
         if (this.onOpenAddons != null) {
            this.onOpenAddons.run();
         }

         return true;
      } else {
         this.scene.camera().noteInput(ctx.now());
         int ox = ctx.originX();
         int oy = ctx.originY();
         PreviewBody body = this.scene.bodyAt(mx + ox, my + oy);
         if (body == null) {
            return true;
         }

         if (this.scene.push(body, mx + ox, my + oy, this.currentConfig())) {
            ctx.play(body.kind().pushSound(), this.jitter());
            this.noteInteraction(ctx);
            if (body.kind() == PreviewBody.Kind.SIGN) {
               this.signLine = PreviewSignQuotes.pick(this.signRandom, this.signLine, true);
               this.showSignLine(ctx);
            }
         } else {
            this.noPhysicsHintUntil = ctx.now() + 2500L;
         }

         return true;
      }
   }

   @Override
   public boolean scroll(double mx, double my, double dx, double dy, UiContext ctx) {
      if (this.isVisible() && !this.collapsed && this.insideViewport(mx, my)) {
         this.scene.camera().zoomBy(dy, ctx.now());
         this.noteInteraction(ctx);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void pointerCancelled(UiContext ctx) {
      this.pressing = false;
      this.orbiting = false;
   }

   private void showSignLine(UiContext ctx) {
      this.scene.setSignText(this.signLine, ctx.textWidth(this.signLine));
   }

   private boolean insideViewport(double mx, double my) {
      return mx >= this.vx && my >= this.vy && mx < this.vx + this.vw && my < this.vy + this.vh;
   }

   private void noteInteraction(UiContext ctx) {
      if (this.store != null && !this.store.previewHintDismissed()) {
         this.store.setPreviewHintDismissed(true);
      }

      if (this.hintAlpha.target() > 0.0F) {
         this.hintAlpha.retarget(0.0F, ctx.now(), ctx.reducedMotion() ? 0.0F : 400.0F, Easing.LINEAR);
      }
   }

   private float jitter() {
      return (this.nextJitter() * 2.0F - 1.0F) * 0.1F;
   }

   private float nextJitter() {
      int s = this.jitterSeed;
      s ^= s << 13;
      s ^= s >>> 17;
      s ^= s << 5;
      this.jitterSeed = s;
      return (s >>> 8) / 1.6777216E7F;
   }

   private float nextRandom() {
      int s = this.flickerSeed;
      s ^= s << 13;
      s ^= s >>> 17;
      s ^= s << 5;
      this.flickerSeed = s;
      return (s >>> 8) / 1.6777216E7F;
   }

   private void toggleNight(UiContext ctx) {
      this.setNight(!this.night);
      ctx.play(this.night ? UiSound.TOGGLE_ON : UiSound.TOGGLE_OFF);
   }

   private void toggleRoof(UiContext ctx) {
      this.setRoof(!this.roof);
      ctx.play(this.roof ? UiSound.TOGGLE_ON : UiSound.TOGGLE_OFF);
   }

   private void runAction(UiContext ctx) {
      if (this.actionIsBlast) {
         if (!this.blast(ctx)) {
            ctx.play(UiSound.DISABLED);
         }
      } else {
         ctx.playClick();
         this.gust();
      }
   }

   private void resetViewAction(UiContext ctx) {
      ctx.playClick();
      this.resetView(ctx);
   }

   private void toggleCollapsed(UiContext ctx) {
      this.setCollapsed(!this.collapsed);
      this.syncCollapseIcon(ctx);
      if (this.onCollapseToggle != null) {
         this.onCollapseToggle.run();
      }
   }

   private void syncCollapseIcon(UiContext ctx) {
      if (this.chevronShowsCollapsed != this.collapsed) {
         this.chevronShowsCollapsed = this.collapsed;
         this.collapseButton
            .setIcon(this.collapsed ? Sprites.CHEVRON_LEFT : Sprites.CHEVRON_DOWN, "gui.swinginglanterns.preview." + (this.collapsed ? "show" : "hide"), ctx);
      }
   }

   @Override
   public String narration(UiContext ctx) {
      return this.title;
   }

   private interface Action {
      void run(UiContext var1);
   }

   static final class Chip {
      final String[] lines = new String[3];
      int count;
      int width;
      boolean cut;
      private String text;
      private int room = -1;
      private int maxLines = 3;
      private int epoch = Integer.MIN_VALUE;

      void layOut(UiContext ctx, String text, int room, int maxLines) {
         int most = Math.max(1, Math.min(3, maxLines));
         if (text != this.text || room != this.room || most != this.maxLines || this.epoch != ctx.textEpoch()) {
            this.text = text;
            this.room = room;
            this.maxLines = most;
            this.epoch = ctx.textEpoch();
            List<String> wrapped = ctx.wrap(text, Math.max(1, room));
            this.count = Math.max(1, Math.min(most, wrapped.size()));

            for (int i = 0; i < this.count; i++) {
               this.lines[i] = i < wrapped.size() ? wrapped.get(i) : "";
            }

            this.cut = wrapped.size() > this.count;
            if (this.cut) {
               this.lines[this.count - 1] = ctx.trim(String.join(" ", wrapped.subList(this.count - 1, wrapped.size())), room);
            }

            this.width = 0;

            for (int i = 0; i < this.count; i++) {
               this.width = Math.max(this.width, ctx.textWidth(this.lines[i]));
            }
         }
      }
   }

   public enum Page {
      QUICK,
      SWING,
      WEATHER,
      PHYSICS,
      PERFORMANCE,
      ADDONS,
      OTHER;
   }

   private final class SkyControl extends Widget {
      private static final float SLIDE_MS = 140.0F;
      private final Sprites.Sprite[] icons = new Sprites.Sprite[]{Sprites.SUN, Sprites.RAIN, Sprites.STORM, Sprites.SNOW};
      private final UiStateStore.Sky[] skies = UiStateStore.Sky.values();
      private final String[] names = new String[4];
      private final Tween slide = new Tween(-1.0F);
      private int hoverSegment = -1;
      private int pressedSegment = -1;

      void translate(UiContext ctx) {
         for (int i = 0; i < 4; i++) {
            this.names[i] = ctx.tr(PreviewPanel.skyKey(this.skies[i]));
         }
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
         int selected = PreviewPanel.this.sky.ordinal();
         if (this.slide.target() != selected) {
            if (this.slide.target() < 0.0F) {
               this.slide.snap(selected);
            } else {
               this.slide.retarget(selected, ctx.now(), ctx.reducedMotion() ? 0.0F : 140.0F, Easing.OUT_CUBIC);
            }
         }

         int segment = this.w / 4;
         this.hoverSegment = -1;
         if (this.isHovered()) {
            double local = ctx.mouseX() - this.x;
            this.hoverSegment = Math.max(0, Math.min(3, (int)(local / Math.max(1, segment))));
         }

         Paint.roundPanel(c, this.x, this.y, this.w, this.h, 2, -12964830, -12899037);
         if (this.hoverSegment >= 0 && this.hoverSegment != selected) {
            c.fill(
               this.x + 1 + this.hoverSegment * segment,
               this.y + 1,
               this.x + (this.hoverSegment + 1) * segment - (this.hoverSegment == 3 ? 1 : 0),
               this.y + this.h - 1,
               -14016487
            );
         }

         int hx = this.x + Math.round(this.slide.value(ctx.now()) * segment);
         Paint.roundRect(c, hx + 1, this.y + 1, segment - 1 - (hx + segment >= this.x + this.w ? 1 : 0), this.h - 2, 1, -1467874);

         for (int i = 0; i < 4; i++) {
            Sprites.Sprite icon = this.icons[i];
            int tint = i == selected ? -13953531 : (i == this.hoverSegment ? -529187 : -4018534);
            Sprites.draw(c, icon, this.x + i * segment + (segment - icon.w()) / 2, this.y + (this.h - icon.h()) / 2, tint);
         }

         if (this.showsFocusRing(ctx)) {
            Paint.focusRing(c, this.x, this.y, this.w, this.h, 2);
         }

         if (this.isHovered()) {
            ctx.requestCursor(UiCursor.POINTER);
         }
      }

      @Override
      protected void offerTooltip(UiContext ctx) {
         int index = this.hoverSegment >= 0 ? this.hoverSegment : PreviewPanel.this.sky.ordinal();
         int segment = this.w / 4;
         String name = this.names[index];
         if (name != null) {
            ctx.requestTooltip(this.icons[index], name, null, this.x + index * segment, this.y, segment, this.h, !this.isHovered());
         }
      }

      @Override
      public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
         if (button == 0 && this.contains(mx, my)) {
            this.pressedSegment = Math.max(0, Math.min(3, (int)((mx - this.x) / Math.max(1, this.w / 4))));
            ctx.capture(this, button, mx, my);
            ctx.focus().focus(this, false);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
         return this.pressedSegment >= 0;
      }

      @Override
      public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
         if (this.pressedSegment < 0) {
            return false;
         }

         int segment = this.pressedSegment;
         this.pressedSegment = -1;
         if (this.contains(mx, my)) {
            this.select(segment, ctx);
         }

         return true;
      }

      @Override
      public boolean key(int key, int mods, UiContext ctx) {
         if (this.isFocused() && !UiKeys.ctrl(mods)) {
            int current = PreviewPanel.this.sky.ordinal();

            int next = switch (key) {
               case 262 -> Math.min(3, current + 1);
               case 263 -> Math.max(0, current - 1);
               default -> -1;
               case 268 -> 0;
               case 269 -> 3;
            };
            if (next < 0) {
               return false;
            }

            this.select(next, ctx);
            return true;
         } else {
            return false;
         }
      }

      private void select(int index, UiContext ctx) {
         if (this.skies[index] != PreviewPanel.this.sky) {
            PreviewPanel.this.setSky(this.skies[index]);
            ctx.narrate(this.names[index]);
         }

         ctx.playClick();
      }

      @Override
      public void pointerCancelled(UiContext ctx) {
         this.pressedSegment = -1;
      }

      @Override
      public String narration(UiContext ctx) {
         return this.names[PreviewPanel.this.sky.ordinal()];
      }
   }

   private final class ToolButton extends Widget {
      private Sprites.Sprite icon;
      private String tooltipKey;
      private final boolean toggle;
      private final PreviewPanel.Action action;
      boolean on;
      boolean showLabel;
      private float hover;
      private float press;
      private boolean held;

      ToolButton(Sprites.Sprite icon, String tooltipKey, boolean toggle, PreviewPanel.Action action) {
         this.icon = icon;
         this.tooltipKey = tooltipKey;
         this.toggle = toggle;
         this.action = action;
      }

      void setIcon(Sprites.Sprite icon, String tooltipKey, UiContext ctx) {
         this.icon = icon;
         this.tooltipKey = tooltipKey;
         this.translate(ctx);
      }

      void translate(UiContext ctx) {
         this.setTooltip(ctx.tr(this.tooltipKey), null);
      }

      private boolean bare() {
         return this == PreviewPanel.this.collapseButton;
      }

      @Override
      public void tick(float dtMs) {
         float target = this.isHovered() && this.isEnabled() ? 1.0F : 0.0F;
         if (this.hover != target) {
            this.hover = Easing.approach(this.hover, target, dtMs, 30.0F);
         }

         if (!this.held && this.press > 0.0F) {
            this.press = Math.max(0.0F, this.press - dtMs / 80.0F);
         }
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
         boolean enabled = this.isEnabled();
         if (!enabled) {
            c.pushAlpha(0.45F);
         }

         int dy = this.press > 0.0F ? 1 : 0;
         if (this.bare()) {
            int tint = Theme.lerpArgb(-8031649, -529187, this.hover);
            Sprites.draw(c, this.icon, this.x + (this.w - this.icon.w()) / 2, this.y + (this.h - this.icon.h()) / 2 + dy, tint);
         } else {
            int fill = Theme.lerpArgb(-14016487, -12964830, this.hover);
            if (this.press > 0.0F) {
               fill = Theme.darken(fill, 0.1F * this.press);
            }

            Paint.roundPanel(c, this.x, this.y + dy, this.w, this.h - dy, 2, fill, this.on ? -1467874 : -12899037);
            int tint = this.on ? -14502 : Theme.lerpArgb(-4018534, -529187, this.hover);
            int ix = this.showLabel ? this.x + 3 : this.x + (this.w - this.icon.w()) / 2;
            int iy = this.y + (this.h - this.icon.h()) / 2 + dy;
            Sprites.draw(c, this.icon, ix, iy, tint);
            if (this.showLabel) {
               String label = PreviewPanel.this.actionIsBlast ? PreviewPanel.this.blastLabel : PreviewPanel.this.gustLabel;
               String shown = ctx.trim(label, Math.max(0, this.w - this.icon.w() - 7));
               c.text(shown, ix + this.icon.w() + 2, this.y + (this.h - 9) / 2 + 1 + dy, tint, false);
            }
         }

         if (!enabled) {
            c.popAlpha();
         }

         if (this.showsFocusRing(ctx)) {
            Paint.focusRing(c, this.x, this.y, this.w, this.h, 2);
         }

         if (this.isHovered()) {
            ctx.requestCursor(enabled ? UiCursor.POINTER : UiCursor.NOT_ALLOWED);
         }
      }

      @Override
      public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
         if (button != 0 || !this.contains(mx, my)) {
            return false;
         } else if (!this.isEnabled()) {
            ctx.play(UiSound.DISABLED);
            return true;
         } else {
            this.held = true;
            this.press = 1.0F;
            ctx.capture(this, button, mx, my);
            ctx.focus().focus(this, false);
            return true;
         }
      }

      @Override
      public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
         return this.held;
      }

      @Override
      public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
         if (!this.held) {
            return false;
         }

         this.held = false;
         if (this.contains(mx, my) && this.isEnabled()) {
            this.action.run(ctx);
         }

         return true;
      }

      @Override
      public boolean key(int key, int mods, UiContext ctx) {
         if (!this.isFocused() || !UiKeys.activate(key) || UiKeys.ctrl(mods)) {
            return false;
         } else if (!this.isEnabled()) {
            ctx.play(UiSound.DISABLED);
            return true;
         } else {
            this.press = 1.0F;
            this.action.run(ctx);
            return true;
         }
      }

      @Override
      public void pointerCancelled(UiContext ctx) {
         this.held = false;
      }

      @Override
      public String narration(UiContext ctx) {
         String name = this.tooltipTitle();
         return this.toggle && name != null ? name + " · " + ctx.tr(this.on ? "options.on" : "options.off") : name;
      }
   }
}

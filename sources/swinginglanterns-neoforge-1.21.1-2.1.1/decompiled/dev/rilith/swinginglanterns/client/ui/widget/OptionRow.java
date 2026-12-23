package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.layout.RowLayout;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import java.util.Arrays;
import java.util.List;

public class OptionRow extends Widget {
   public static final OptionRow.Model ALWAYS = new OptionRow.Model() {};
   public static final String SHOW_KEY = "gui.swinginglanterns.needs.show";
   public static final String RESET_KEY = "gui.swinginglanterns.row.reset";
   public static final String DEFAULT_KEY = "gui.swinginglanterns.row.default";
   public static final int BADGE_LINE_H = 12;
   private static final int BADGE_AFTER_LABEL = 0;
   private static final int BADGE_ON_CONTROL_LINE = 1;
   private static final int BADGE_OWN_LINE = 2;
   public static final int PAD_X = 8;
   public static final int PAD_TOP = 6;
   public static final int LABEL_GAP = 6;
   public static final int DESC_TOP = 18;
   public static final int STACKED_CONTROL_TOP = 19;
   public static final int STACKED_DESC_GAP = 3;
   public static final int LINE_ADVANCE = 10;
   private static final int STANDARD_CONTROL_H = 12;
   private static final int SLIDER_MIN_W = 88;
   private static final int SLIDER_MAX_W = 170;
   private static final float SLIDER_SHARE = 0.4F;
   private static final int BADGE_GAP = 4;
   private static final int GLYPH_GAP = 4;
   private static final int GLYPH = 8;
   private static final int LOCK_GAP = 4;
   private static final int SHOW_GAP = 6;
   private static final int UNSAVED_BAR_W = 2;
   private static final int UNSAVED_BAR_INSET = 3;
   private static final float FLASH_ALPHA = 0.3F;
   private static final float GLOW_ALPHA = 0.25F;
   private final String labelKey;
   private final String descriptionKey;
   private String helpKey;
   private final Widget control;
   private OptionRow.Model model;
   private Badge badge;
   private final Object resetOwner = new Object();
   private String label = "";
   private String description = "";
   private String help;
   private String showWord = "";
   private int epoch = Integer.MIN_VALUE;
   private String resetTooltip;
   private String resetFor;
   private int resetEpoch = Integer.MIN_VALUE;
   private int maxLines = 1;
   private int controlWidthOverride;
   private int layoutEpoch = Integer.MIN_VALUE;
   private boolean laidOut;
   private boolean stacked;
   private boolean valueOnLabelLine;
   private int badgeRow = 0;
   private int controlW;
   private int controlH = 12;
   private int valueW;
   private int lines;
   private String[] descShown = new String[0];
   private boolean descCut;
   private String tooltipBody;
   private boolean enabled = true;
   private float hover;
   private boolean rowHeld;
   private boolean glyphShown;
   private int glyphX;
   private int glyphY;
   private boolean showShown;
   private int showX;
   private int showY;
   private int showW;
   private long flashStart = Long.MIN_VALUE;
   private long glowStart = Long.MIN_VALUE;
   private String highlight;
   private final OptionRow.MatchSpans labelMatches = new OptionRow.MatchSpans();
   private OptionRow.MatchSpans[] descMatches = new OptionRow.MatchSpans[0];
   private String labelSnippetFor;
   private int labelSnippetRoom = -1;
   private int labelSnippetEpoch = Integer.MIN_VALUE;

   public OptionRow(String labelKey, String descriptionKey, Widget control, OptionRow.Model model) {
      if (control == null) {
         throw new NullPointerException("control");
      }

      this.labelKey = labelKey;
      this.descriptionKey = descriptionKey;
      this.control = control;
      this.model = model == null ? ALWAYS : model;
      control.setFocusable(false);
      this.setFocusable(true);
   }

   public static int sliderWidth(int contentWidth) {
      return Math.max(88, Math.min(170, Math.round(contentWidth * 0.4F)));
   }

   public static int sideBySideHeight(int lines) {
      return 25 + 10 * lines;
   }

   public static int stackedHeight(int lines) {
      return 41 + 10 * lines;
   }

   public static int descriptionLines(int screenHeight) {
      return screenHeight < 270 ? 1 : 2;
   }

   public Widget control() {
      return this.control;
   }

   public OptionRow.Model model() {
      return this.model;
   }

   public void setModel(OptionRow.Model model) {
      this.model = model == null ? ALWAYS : model;
   }

   public void setHelpKey(String helpKey) {
      this.helpKey = helpKey;
      this.epoch = Integer.MIN_VALUE;
      this.layoutEpoch = Integer.MIN_VALUE;
   }

   public void setBadge(Badge badge) {
      this.badge = badge;
      this.layoutEpoch = Integer.MIN_VALUE;
   }

   public Badge badge() {
      return this.badge;
   }

   public void setHighlight(String query) {
      String q = query != null && !query.isBlank() ? query : null;
      if (q == null ? this.highlight != null : !q.equals(this.highlight)) {
         this.highlight = q;
         this.labelMatches.forget();

         for (OptionRow.MatchSpans spans : this.descMatches) {
            spans.forget();
         }

         this.labelSnippetFor = null;
         this.layoutEpoch = Integer.MIN_VALUE;
      }
   }

   private String labelShowingMatch(UiContext ctx, String trimmed, int room) {
      if (!trimmed.equals(this.label) && !showsLine(trimmed, this.highlight)) {
         if (this.labelSnippetFor == null || this.labelSnippetRoom != room || this.labelSnippetEpoch != ctx.textEpoch()) {
            String snippet = snippet(ctx, this.label, this.highlight, room);
            this.labelSnippetFor = snippet != null ? snippet : trimmed;
            this.labelSnippetRoom = room;
            this.labelSnippetEpoch = ctx.textEpoch();
         }

         return this.labelSnippetFor;
      } else {
         return trimmed;
      }
   }

   private static boolean shows(String[] shown, String query) {
      for (String line : shown) {
         if (showsLine(line, query)) {
            return true;
         }
      }

      return false;
   }

   private static boolean showsLine(String line, String query) {
      if (line == null) {
         return false;
      }

      int end = line.endsWith("...") ? line.length() - "...".length() : line.length();
      int n = query.length();

      for (int i = 0; n > 0 && i + n <= end; i++) {
         if (line.regionMatches(true, i, query, 0, n)) {
            return true;
         }
      }

      return false;
   }

   static String snippet(UiContext ctx, String text, String query, int width) {
      int at = indexOfIgnoreCase(text, query, 0);
      if (at < 0) {
         return null;
      }

      String dots = "...";
      int end = at + query.length();
      int start = text.lastIndexOf(32, Math.max(0, at - 1)) + 1;
      if (start > at) {
         start = at;
      }

      if (ctx.textWidth(dots + text.substring(start, end) + dots) > width) {
         start = at;
         if (ctx.textWidth(dots + text.substring(start, end) + dots) > width) {
            return null;
         }
      }

      while (start > 0) {
         int previous = text.lastIndexOf(32, Math.max(0, start - 2)) + 1;
         if (previous >= start || ctx.textWidth(dots + text.substring(previous, end) + dots) > width) {
            break;
         }

         start = previous;
      }

      String rest = text.substring(start).trim();
      return start == 0 ? ctx.trim(rest, width) : ctx.trim(dots + rest, width);
   }

   private static int indexOfIgnoreCase(String text, String query, int from) {
      int n = query.length();

      for (int i = Math.max(0, from); n > 0 && i + n <= text.length(); i++) {
         if (text.regionMatches(true, i, query, 0, n)) {
            return i;
         }
      }

      return -1;
   }

   public String highlight() {
      return this.highlight;
   }

   public void setControlWidth(int width) {
      this.controlWidthOverride = Math.max(0, width);
      this.layoutEpoch = Integer.MIN_VALUE;
   }

   public void setRollDelay(float delayMs) {
      if (this.control instanceof SliderControl slider) {
         slider.setRollDelay(delayMs);
      }
   }

   public boolean isStacked() {
      return this.stacked;
   }

   public boolean isEditing() {
      return this.control instanceof SliderControl slider && slider.isEditing();
   }

   public int descriptionLineCount() {
      return this.lines;
   }

   public boolean descriptionCut() {
      return this.descCut;
   }

   @Override
   public int textBottom() {
      if (this.lines > 0) {
         return this.y + this.descTop() + (this.lines - 1) * 10 + 9;
      } else {
         return this.stacked ? this.y + 19 + this.badgeLineHeight() + this.controlH : this.y + 6 + 9;
      }
   }

   public String label(UiContext ctx) {
      this.translate(ctx);
      return this.label;
   }

   public int layout(UiContext ctx, int x, int y, int width, int maxDescriptionLines) {
      this.translate(ctx);
      this.maxLines = Math.max(0, maxDescriptionLines);
      int c = Math.max(0, width);
      int inner = c - 16;
      this.controlW = this.controlWidth(ctx, c);
      this.controlH = this.controlHeight();
      int textW = ctx.textWidth(this.label);
      int badgeW = this.badge != null && this.badge.isVisible() ? this.badge.preferredWidth(ctx) : 0;
      int labelW = textW + (badgeW > 0 ? 4 + badgeW : 0);
      this.valueW = this.control instanceof SliderControl slider ? slider.valueWidth(ctx) : 0;
      this.stacked = RowLayout.stacks(labelW, c, this.controlW) || this.control instanceof SliderControl && this.controlW - this.valueW < 32;
      this.valueOnLabelLine = this.stacked && this.valueW > 0 && textW + 6 + this.valueW <= inner;
      this.badgeRow = 0;
      if (this.stacked && badgeW > 0 && textW + 4 + badgeW > inner - (this.valueOnLabelLine ? this.valueW + 6 : 0)) {
         this.badgeRow = this.control instanceof ToggleSwitch && badgeW <= inner - this.controlW - 6 ? 1 : 2;
      }

      int descWidth = Math.max(1, c - 16);
      List<String> wrapped = this.description.isEmpty() ? List.of() : ctx.wrap(this.description, descWidth);
      this.lines = Math.min(this.maxLines, wrapped.size());
      this.descCut = wrapped.size() > this.lines && this.lines > 0;
      this.descShown = new String[this.lines];

      for (int i = 0; i < this.lines; i++) {
         this.descShown[i] = wrapped.get(i);
      }

      if (this.descCut) {
         String rest = String.join(" ", wrapped.subList(this.lines - 1, wrapped.size()));
         this.descShown[this.lines - 1] = ctx.trim(rest, descWidth);
         if (this.highlight != null && !shows(this.descShown, this.highlight)) {
            String snippet = snippet(ctx, this.description, this.highlight, descWidth);
            if (snippet != null) {
               this.descShown[this.lines - 1] = snippet;
            }
         }
      }

      this.descMatches = new OptionRow.MatchSpans[this.lines];

      for (int i = 0; i < this.lines; i++) {
         this.descMatches[i] = new OptionRow.MatchSpans();
      }

      this.labelMatches.forget();
      String def = this.model.defaultText();
      String defaultLine = def == null ? null : ctx.tr("gui.swinginglanterns.row.default", def);
      this.tooltipBody = join(join(this.descCut ? this.description : null, this.help), defaultLine);
      int height = this.stacked ? stackedHeight(this.lines) + (this.controlH - 12) + this.badgeLineHeight() : sideBySideHeight(this.lines);
      this.laidOut = true;
      this.layoutEpoch = ctx.textEpoch();
      this.setBounds(x, y, c, height);
      return height;
   }

   public void flash(UiContext ctx) {
      this.flashStart = ctx.now();
   }

   public void glow(UiContext ctx, float delayMs) {
      this.glowStart = ctx.now() + (long)Math.max(0.0F, delayMs);
   }

   @Override
   protected void onBoundsChanged() {
      this.placeControl();
   }

   @Override
   protected void onFocusChanged(boolean focused) {
      this.control.setFocused(focused);
   }

   @Override
   public boolean wantsTextInput() {
      return this.control.wantsTextInput();
   }

   @Override
   public void tick(float dtMs) {
      float target = this.isHovered() ? 1.0F : 0.0F;
      if (this.hover != target) {
         this.hover = Easing.approach(this.hover, target, dtMs, 30.0F);
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.translate(ctx);
      if (this.laidOut && this.layoutEpoch != ctx.textEpoch()) {
         this.layout(ctx, this.x, this.y, this.w, this.maxLines);
      }

      this.syncState();
      long now = ctx.now();
      if (this.hover > 0.0F) {
         Paint.roundRect(c, this.x, this.y, this.w, this.h, 2, Theme.mulAlpha(-1289084903, this.hover));
      }

      float wash = this.wash(now);
      if (wash > 0.0F) {
         Paint.roundRect(c, this.x, this.y, this.w, this.h, 2, Theme.withAlpha(-1467874, wash));
      }

      if (this.model.unsaved()) {
         c.fill(this.x, this.y + 3, this.x + 2, this.y + this.h - 3, -1467874);
      }

      this.glyphShown = this.isHovered() && this.enabled && !this.model.atDefault();
      int lx = this.x + 8;
      boolean badgeShown = this.badge != null && this.badge.isVisible();
      boolean badgeAfterLabel = badgeShown && this.badgeRow == 0;
      int labelRoom = this.labelRoom() - (badgeAfterLabel ? 4 + this.badge.preferredWidth(ctx) : 0) - (this.glyphShown ? 12 : 0);
      String shownLabel = ctx.trim(this.label, Math.max(0, labelRoom));
      if (this.highlight != null) {
         shownLabel = this.labelShowingMatch(ctx, shownLabel, Math.max(0, labelRoom));
         this.labelMatches.draw(c, ctx, shownLabel, this.highlight, lx, this.y + 6);
      }

      c.text(shownLabel, lx, this.y + 6, this.enabled ? -529187 : -8031649, false);
      int after = lx + ctx.textWidth(shownLabel);
      if (badgeShown) {
         int bw = this.badge.preferredWidth(ctx);
         int bx;
         int by;
         if (badgeAfterLabel) {
            bx = after + 4;
            by = this.y + 6 + 0;
            after = bx + bw;
         } else if (this.badgeRow == 1) {
            bx = lx;
            by = this.y + 19 + (this.controlH - 10) / 2;
         } else {
            bx = lx;
            by = this.y + 19 + 1 - 1;
            bw = Math.min(bw, this.w - 16);
         }

         if (this.badge.x() != bx || this.badge.y() != by || this.badge.width() != bw) {
            this.badge.setBounds(bx, by, bw, 10);
         }

         this.badge.draw(c, ctx);
      }

      boolean overGlyph = false;
      if (this.glyphShown) {
         this.glyphX = after + 4;
         this.glyphY = this.y + 6;
         overGlyph = this.inGlyph(ctx.mouseX(), ctx.mouseY());
         Sprites.draw(c, Sprites.RESET, this.glyphX, this.glyphY, overGlyph ? -14502 : -4018534);
      }

      this.drawDescription(c, ctx);
      if (!overGlyph && (!this.showShown || !this.inShow(ctx.mouseX(), ctx.mouseY()))) {
         if (this.isHovered() && this.control instanceof ToggleSwitch) {
            ctx.requestCursor(this.enabled ? UiCursor.POINTER : UiCursor.NOT_ALLOWED);
         }
      } else {
         ctx.requestCursor(UiCursor.POINTER);
      }

      this.control.draw(c, ctx);
   }

   private void drawDescription(UiCanvas c, UiContext ctx) {
      int dx = this.x + 8;
      int dy = this.y + this.descTop();
      String reason = this.enabled ? null : this.model.reason();
      this.showShown = false;
      if (reason != null) {
         Sprites.draw(c, Sprites.LOCK, dx, dy, -8031649);
         int rx = dx + 8 + 4;
         boolean show = this.model.canShowReason();
         int showWidth = show ? ctx.textWidth(this.showWord) : 0;
         int room = this.x + this.w - 8 - rx - (show ? 6 + showWidth : 0);
         String shownReason = ctx.trim(reason, Math.max(0, room));
         c.text(shownReason, rx, dy, -8031649, false);
         if (show) {
            this.showShown = true;
            this.showX = rx + ctx.textWidth(shownReason) + 6;
            this.showY = dy;
            this.showW = showWidth;
            boolean over = this.inShow(ctx.mouseX(), ctx.mouseY());
            int colour = over ? -14502 : -1467874;
            c.text(this.showWord, this.showX, this.showY, colour, false);
            c.fill(this.showX, this.showY + 9 - 1, this.showX + this.showW, this.showY + 9, colour);
         }
      } else {
         int colour = this.enabled ? -4018534 : -8031649;

         for (int i = 0; i < this.descShown.length; i++) {
            if (this.highlight != null && i < this.descMatches.length) {
               this.descMatches[i].draw(c, ctx, this.descShown[i], this.highlight, dx, dy + i * 10);
            }

            c.text(this.descShown[i], dx, dy + i * 10, colour, false);
         }
      }
   }

   @Override
   protected void offerTooltip(UiContext ctx) {
      if (this.glyphShown && this.isHovered() && this.inGlyph(ctx.mouseX(), ctx.mouseY())) {
         String text = this.resetTooltip(ctx);
         if (text != null) {
            ctx.requestTooltip(this.resetOwner, text, null, this.glyphX - 1, this.glyphY - 1, 10, 10);
         }
      } else {
         if (this.tooltipBody != null) {
            ctx.requestTooltip(this, this.label, this.tooltipBody, this.x, this.y, this.w, this.h, !this.isHovered());
         }
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.contains(mx, my)) {
         return false;
      }

      this.syncState();
      if (this.isFocusable()) {
         ctx.focus().focus(this, false);
      }

      if (this.control.mouseDown(mx, my, button, ctx)) {
         return true;
      }

      if (button == 1 && this.control instanceof SliderControl && this.control.contains(mx, my)) {
         this.reset(ctx);
         return true;
      }

      if (button != 0) {
         return true;
      }

      if (this.glyphShown && this.inGlyph(mx, my)) {
         this.reset(ctx);
         return true;
      }

      if (this.showShown && !this.enabled && this.inShow(mx, my)) {
         ctx.playClick();
         this.model.showReason();
         return true;
      }

      if (this.control instanceof ToggleSwitch) {
         this.rowHeld = true;
         ctx.capture(this, button, mx, my);
      }

      return true;
   }

   @Override
   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      return this.rowHeld;
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      if (!this.rowHeld) {
         return false;
      }

      this.rowHeld = false;
      if (this.contains(mx, my) && this.control instanceof ToggleSwitch toggle) {
         toggle.toggle(ctx);
      }

      return true;
   }

   @Override
   public void pointerCancelled(UiContext ctx) {
      this.rowHeld = false;
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      this.syncState();
      if (this.control.key(key, mods, ctx)) {
         return true;
      } else if ((key == 259 || key == 261) && !UiKeys.ctrl(mods) && this.enabled && !this.model.atDefault()) {
         this.reset(ctx);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean charTyped(int codepoint, UiContext ctx) {
      return this.control.charTyped(codepoint, ctx);
   }

   @Override
   public String narration(UiContext ctx) {
      this.translate(ctx);
      this.syncState();
      StringBuilder s = new StringBuilder(this.label);
      String value = this.control.narration(ctx);
      if (value != null && !value.isEmpty()) {
         s.append(", ").append(value);
      }

      String reason = this.enabled ? null : this.model.reason();
      String tail = reason != null ? reason : this.description;
      if (tail != null && !tail.isEmpty()) {
         s.append(", ").append(tail);
      }

      return s.toString();
   }

   private void reset(UiContext ctx) {
      if (this.enabled && !this.model.atDefault()) {
         this.model.resetToDefault();
         ctx.playClick();
      }
   }

   private void syncState() {
      this.enabled = this.model.enabled();
      if (this.control.isEnabled() != this.enabled) {
         this.control.setEnabled(this.enabled);
      }
   }

   private void translate(UiContext ctx) {
      if (this.epoch != ctx.textEpoch()) {
         this.label = this.labelKey == null ? "" : ctx.tr(this.labelKey);
         this.description = this.descriptionKey == null ? "" : ctx.tr(this.descriptionKey);
         this.help = this.helpKey != null && ctx.platform().has(this.helpKey) ? ctx.tr(this.helpKey) : null;
         this.showWord = ctx.tr("gui.swinginglanterns.needs.show");
         this.epoch = ctx.textEpoch();
      }
   }

   private String resetTooltip(UiContext ctx) {
      String def = this.model.defaultText();
      if (def == null) {
         return null;
      }

      if (this.resetEpoch != ctx.textEpoch() || !def.equals(this.resetFor)) {
         this.resetTooltip = ctx.tr("gui.swinginglanterns.row.reset", def);
         this.resetFor = def;
         this.resetEpoch = ctx.textEpoch();
      }

      return this.resetTooltip;
   }

   private int controlWidth(UiContext ctx, int c) {
      if (this.controlWidthOverride > 0) {
         return this.controlWidthOverride;
      } else if (this.control instanceof SliderControl) {
         return sliderWidth(c);
      } else if (this.control instanceof ToggleSwitch toggle) {
         return Math.max(48, toggle.preferredWidth(ctx));
      } else {
         return this.control instanceof SegmentedControl segments ? Math.min(segments.preferredWidth(ctx), c / 2) : this.control.width();
      }
   }

   private int controlHeight() {
      if (this.control instanceof SliderControl) {
         return 12;
      } else if (this.control instanceof ToggleSwitch) {
         return 12;
      } else if (this.control instanceof SegmentedControl) {
         return 16;
      } else {
         return this.control.height() > 0 ? this.control.height() : 12;
      }
   }

   private int descTop() {
      return this.stacked ? 19 + this.badgeLineHeight() + this.controlH + 3 : 18;
   }

   private int badgeLineHeight() {
      return this.stacked && this.badgeRow == 2 && this.badge != null && this.badge.isVisible() ? 12 : 0;
   }

   private static String join(String first, String second) {
      if (first == null) {
         return second;
      } else {
         return second == null ? first : first + "\n" + second;
      }
   }

   private int labelRoom() {
      return !this.stacked ? this.control.x() - 6 - (this.x + 8) : this.w - 16 - (this.valueOnLabelLine ? this.valueW + 6 : 0);
   }

   private void placeControl() {
      if (this.laidOut) {
         SliderControl slider = this.control instanceof SliderControl s ? s : null;
         if (!this.stacked) {
            int cy = this.y + 6 + (9 - this.controlH) / 2;
            this.control.setBounds(this.x + this.w - 8 - this.controlW, cy, this.controlW, this.controlH);
            if (slider != null) {
               slider.clearValueArea();
            }
         } else {
            int cy = this.y + 19 + this.badgeLineHeight();
            if (this.control instanceof ToggleSwitch) {
               this.control.setBounds(this.x + this.w - 8 - this.controlW, cy, this.controlW, this.controlH);
            } else {
               this.control.setBounds(this.x + 8, cy, this.w - 16, this.controlH);
            }

            if (slider != null) {
               if (this.valueOnLabelLine) {
                  int area = 12;
                  slider.setValueArea(this.x + this.w - 8 - this.valueW, this.y + 6 - (area - 8) / 2, this.valueW, area);
               } else {
                  slider.clearValueArea();
               }
            }
         }
      }
   }

   private boolean inGlyph(double mx, double my) {
      return mx >= this.glyphX - 1 && mx < this.glyphX + 8 + 1 && my >= this.glyphY - 1 && my < this.glyphY + 8 + 1;
   }

   private boolean inShow(double mx, double my) {
      return mx >= this.showX - 1 && mx < this.showX + this.showW + 1 && my >= this.showY - 1 && my < this.showY + 9 + 1;
   }

   private float wash(long now) {
      float a = 0.0F;
      if (this.flashStart != Long.MIN_VALUE) {
         long t = now - this.flashStart;
         if (t >= 0L && t < 600L) {
            float p = (float)(t % 300L) / 300.0F;
            a = 0.3F * (float)Math.sin(Math.PI * p);
         } else if (t >= 0L) {
            this.flashStart = Long.MIN_VALUE;
         }
      }

      if (this.glowStart != Long.MIN_VALUE) {
         long t = now - this.glowStart;
         if (t >= 0L && t < 500L) {
            a = Math.max(a, 0.25F * (1.0F - (float)t / 500.0F));
         } else if (t >= 0L) {
            this.glowStart = Long.MIN_VALUE;
         }
      }

      return a;
   }

   private static final class MatchSpans {
      private String forText;
      private String forQuery;
      private int[] spans = new int[4];
      private int count;

      void forget() {
         this.forText = null;
         this.forQuery = null;
         this.count = 0;
      }

      void draw(UiCanvas c, UiContext ctx, String text, String query, int x, int y) {
         if (text != null && !text.isEmpty()) {
            if (!text.equals(this.forText) || !query.equals(this.forQuery)) {
               this.find(ctx, text, query);
            }

            for (int i = 0; i < this.count; i++) {
               c.fill(x + this.spans[2 * i] - 1, y - 1, x + this.spans[2 * i + 1], y + 9, 1525258782);
            }
         }
      }

      private void find(UiContext ctx, String text, String query) {
         this.forText = text;
         this.forQuery = query;
         this.count = 0;
         int n = query.length();
         int end = text.endsWith("...") ? text.length() - 3 : text.length();
         int i = 0;

         while (n > 0 && i + n <= end) {
            if (text.regionMatches(true, i, query, 0, n)) {
               if (2 * this.count + 2 > this.spans.length) {
                  this.spans = Arrays.copyOf(this.spans, this.spans.length * 2);
               }

               this.spans[2 * this.count] = ctx.textWidth(text.substring(0, i));
               this.spans[2 * this.count + 1] = ctx.textWidth(text.substring(0, i + n));
               this.count++;
               i += n;
            } else {
               i++;
            }
         }
      }
   }

   public interface Model {
      default boolean enabled() {
         return true;
      }

      default String reason() {
         return null;
      }

      default boolean canShowReason() {
         return false;
      }

      default void showReason() {
      }

      default boolean unsaved() {
         return false;
      }

      default boolean atDefault() {
         return true;
      }

      default void resetToDefault() {
      }

      default String defaultText() {
         return null;
      }
   }
}

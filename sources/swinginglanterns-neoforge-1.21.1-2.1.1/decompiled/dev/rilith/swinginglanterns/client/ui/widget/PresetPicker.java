package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.core.Rect;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.layout.RowLayout;
import dev.rilith.swinginglanterns.client.ui.schema.Translator;
import dev.rilith.swinginglanterns.client.ui.schema.ValueFormat;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.option.ConfigField;
import dev.rilith.swinginglanterns.config.preset.Preset;
import dev.rilith.swinginglanterns.config.preset.PresetFamily;
import dev.rilith.swinginglanterns.config.preset.PresetMatch;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class PresetPicker extends Widget {
   public static final int CAPTION_H = 12;
   public static final int CARD_H = 30;
   public static final int CARD_H_SMALL = 24;
   public static final int BOTTOM_GAP = 4;
   public static final String KEY_SHOW = "gui.swinginglanterns.needs.show";
   private static final int PIP_W = 4;
   private static final int PIP_H = 3;
   private static final int PIP_GAP = 2;
   private static final int CORNER_GLYPH_INSET = 2;
   private static final int LINK_GAP = 4;
   private static final int RULE_GAP = 6;
   private static final int FLASH_ALPHA = 96;
   private static final float DISABLED_ALPHA = 0.45F;
   private static final String OPTION_PREFIX = "option.swinginglanterns.";
   private static final int NONE = -1;
   private static final int CAPTION = -2;
   private static final int BACK = -3;
   private static final int SHOW = -4;
   private final PresetFamily family;
   private final Supplier<LanternConfig> config;
   private final List<Preset> presets;
   private final int count;
   private final int pipSlots;
   private Consumer<Preset> onApply;
   private Consumer<Preset> onHoverPreview;
   private Consumer<ConfigField> onJumpToDiff;
   private PresetPicker.DiffText diffText;
   private boolean compact;
   private String disabledReason;
   private Runnable onShowReason;
   private final int[] cardX;
   private final int[] cardY;
   private final int[] cardW;
   private int cardH = 30;
   private RowLayout.PresetGrid grid = RowLayout.PresetGrid.ONE_ROW;
   private PresetMatch match;
   private int selectedIndex = -1;
   private int baseIndex;
   private int mismatchMask;
   private int hoverIndex = -1;
   private int hoverTarget = -1;
   private int pressed = -1;
   private int trackedCard = -1;
   private int suppressedCard = -1;
   private float hoverMs;
   private Preset previewing;
   private final float[] flash;
   private float shakeMs = -1.0F;
   private int shakeCard = -1;
   private int epoch = Integer.MIN_VALUE;
   private int labelEpoch = Integer.MIN_VALUE;
   private String familyName = "";
   private String familyLabel = "";
   private int familyLabelWidth;
   private final String[] names;
   private final String[] descriptions;
   private int widestName;
   private String caption = "";
   private int captionSelected = Integer.MIN_VALUE;
   private int captionBase = Integer.MIN_VALUE;
   private int captionCount = Integer.MIN_VALUE;
   private int captionHover = Integer.MIN_VALUE;
   private String backText = "";
   private int backBase = Integer.MIN_VALUE;
   private String showText = "";
   private String diffBody;
   private int diffEpoch = Integer.MIN_VALUE;
   private PresetMatch diffMatch;
   private final float[] diffValues;
   private int captionX0;
   private int captionX1;
   private int backX0;
   private int backX1;
   private int showX0;
   private int showX1;

   public PresetPicker(PresetFamily family, Supplier<LanternConfig> config) {
      this.family = Objects.requireNonNull(family, "family");
      this.config = Objects.requireNonNull(config, "config");
      this.presets = family.presets();
      this.count = this.presets.size();
      int slots = 0;
      int settings = 0;

      for (Preset preset : this.presets) {
         slots = Math.max(slots, preset.pips());
         settings = Math.max(settings, preset.settings().size());
      }

      this.pipSlots = slots;
      this.cardX = new int[this.count];
      this.cardY = new int[this.count];
      this.cardW = new int[this.count];
      this.flash = new float[this.count];
      this.names = new String[this.count];
      this.descriptions = new String[this.count];
      this.diffValues = new float[Math.max(1, settings)];
      this.setFocusable(true);
   }

   public static int heightFor(boolean compact) {
      return heightFor(compact, 1);
   }

   public static int heightFor(boolean compact, int rows) {
      return RowLayout.presetRowHeight(compact ? 24 : 30, rows);
   }

   public int layout(UiContext ctx, int x, int y, int width, boolean compact) {
      this.compact = compact;
      this.translate(ctx);
      RowLayout.PresetGrid wanted = RowLayout.presetGrid(Math.max(0, width), this.count, this.widestName, 2);
      this.setBounds(x, y, width, heightFor(compact, wanted.rows()));
      return this.h;
   }

   public RowLayout.PresetGrid grid() {
      return this.grid;
   }

   public PresetPicker onApply(Consumer<Preset> onApply) {
      this.onApply = onApply;
      return this;
   }

   public PresetPicker onHoverPreview(Consumer<Preset> onHoverPreview) {
      this.onHoverPreview = onHoverPreview;
      return this;
   }

   public PresetPicker onJumpToDiff(Consumer<ConfigField> onJumpToDiff) {
      this.onJumpToDiff = onJumpToDiff;
      return this;
   }

   public PresetPicker diffText(PresetPicker.DiffText diffText) {
      this.diffText = diffText;
      this.diffEpoch = Integer.MIN_VALUE;
      return this;
   }

   public void setCompact(boolean compact) {
      if (this.compact != compact) {
         this.compact = compact;
         this.layoutCards();
      }
   }

   public boolean compact() {
      return this.compact;
   }

   public void setDisabledReason(String reason, Runnable onShow) {
      this.disabledReason = reason;
      this.onShowReason = onShow;
      this.setEnabled(reason == null);
   }

   @Override
   public void setEnabled(boolean enabled) {
      super.setEnabled(enabled);
      if (!enabled) {
         this.cancelHoverPreview();
      }
   }

   @Override
   public void setVisible(boolean visible) {
      super.setVisible(visible);
      if (!visible) {
         this.cancelHoverPreview();
         this.hoverIndex = -1;
         this.hoverTarget = -1;
      }
   }

   public PresetFamily family() {
      return this.family;
   }

   public PresetMatch match() {
      return this.match;
   }

   public String captionText() {
      return this.caption;
   }

   public String backToText() {
      return this.match != null && this.match.custom() ? this.backText : "";
   }

   public Preset previewing() {
      return this.previewing;
   }

   public boolean pipsOnly() {
      return !this.grid.names();
   }

   public int rows() {
      return this.grid.rows();
   }

   public int hoveredCard() {
      return this.hoverIndex;
   }

   public Rect cardBounds(int index) {
      return new Rect(this.cardX[index], this.cardY[index], this.cardW[index], this.cardH);
   }

   public void cancelHoverPreview() {
      if (this.previewing != null) {
         this.previewing = null;
         if (this.onHoverPreview != null) {
            this.onHoverPreview.accept(null);
         }
      }
   }

   @Override
   protected void onNotDrawn() {
      this.hoverIndex = -1;
      this.hoverTarget = -1;
      this.trackedCard = -1;
      this.hoverMs = 0.0F;
      this.cancelHoverPreview();
   }

   @Override
   protected void onBoundsChanged() {
      this.layoutCards();
   }

   private void layoutCards() {
      this.cardH = this.compact ? 24 : 30;
      int maxRows = this.h >= heightFor(this.compact, 2) ? 2 : 1;
      this.grid = this.epoch == Integer.MIN_VALUE ? RowLayout.PresetGrid.ONE_ROW : RowLayout.presetGrid(this.w, this.count, this.widestName, maxRows);

      for (int i = 0; i < this.count; i++) {
         Rect card = RowLayout.presetCard(this.w, this.count, i, this.cardH, this.grid);
         this.cardX[i] = this.x + card.x();
         this.cardY[i] = this.y + 12 + card.y();
         this.cardW[i] = card.w();
      }

      this.captionSelected = Integer.MIN_VALUE;
   }

   @Override
   public void tick(float dtMs) {
      for (int i = 0; i < this.count; i++) {
         if (this.flash[i] > 0.0F) {
            this.flash[i] = Math.max(0.0F, this.flash[i] - dtMs / 300.0F);
         }
      }

      if (this.shakeMs >= 0.0F) {
         this.shakeMs += dtMs;
         if (this.shakeMs >= 150.0F) {
            this.shakeMs = -1.0F;
            this.shakeCard = -1;
         }
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.refreshText(c, ctx);
      LanternConfig cfg = this.config.get();
      this.refreshMatch(cfg);
      this.trackHover(ctx);
      this.refreshCaption(ctx);
      boolean enabled = this.isEnabled();
      this.drawCaptionLine(c, ctx, enabled);
      if (!enabled) {
         c.pushAlpha(0.45F);
      }

      for (int i = 0; i < this.count; i++) {
         this.drawCard(c, ctx, i, enabled);
      }

      if (!enabled) {
         c.popAlpha();
      }

      if (this.showsFocusRing(ctx)) {
         int i = this.cursorIndex();
         Paint.focusRing(c, this.cardX[i], this.cardY[i] - this.lift(i), this.cardW[i], this.cardH, 2);
      }

      this.requestPointer(ctx, enabled);
   }

   private void refreshText(UiCanvas c, UiContext ctx) {
      this.translate(ctx);
      if (this.labelEpoch != this.epoch) {
         this.labelEpoch = this.epoch;
         this.familyLabelWidth = Paint.trackedWidth(c, this.familyLabel, 1);
      }
   }

   private void translate(UiContext ctx) {
      if (this.epoch != ctx.textEpoch()) {
         this.epoch = ctx.textEpoch();
         this.familyName = ctx.tr(this.family.langKey());
         this.familyLabel = this.familyName.toUpperCase(Locale.ROOT);
         this.widestName = 0;

         for (int i = 0; i < this.count; i++) {
            this.names[i] = ctx.tr(this.presets.get(i).langKey());
            this.descriptions[i] = ctx.tr(this.presets.get(i).descriptionKey());
            this.widestName = Math.max(this.widestName, ctx.textWidth(this.names[i]));
         }

         this.showText = ctx.tr("gui.swinginglanterns.needs.show");
         this.captionSelected = Integer.MIN_VALUE;
         this.backBase = Integer.MIN_VALUE;
         this.diffEpoch = Integer.MIN_VALUE;
         if (this.diffText == null) {
            this.diffText = PresetPicker.DiffText.basic(ctx.platform());
         }

         this.layoutCards();
      }
   }

   private void refreshMatch(LanternConfig cfg) {
      Preset selected = this.family.selected(cfg);
      if (selected != null) {
         if (this.match == null || this.match.selected() != selected) {
            this.match = this.family.match(cfg);
         }

         this.selectedIndex = this.indexOf(selected);
         this.baseIndex = this.selectedIndex;
         this.mismatchMask = 0;
      } else {
         Preset base = this.family.nearest(cfg);
         int mask = mismatchMask(base, cfg);
         if (this.match == null || this.match.exact() || this.match.base() != base || mask != this.mismatchMask) {
            this.match = this.family.match(cfg);
         }

         this.mismatchMask = mask;
         this.selectedIndex = -1;
         this.baseIndex = this.indexOf(this.match.base());
      }
   }

   private static int mismatchMask(Preset base, LanternConfig cfg) {
      int mask = 0;
      List<Preset.Setting> settings = base.settings();

      for (int i = 0; i < settings.size() && i < 31; i++) {
         if (!settings.get(i).matches(cfg)) {
            mask |= 1 << i;
         }
      }

      return mask;
   }

   private int indexOf(Preset preset) {
      for (int i = 0; i < this.count; i++) {
         if (this.presets.get(i) == preset) {
            return i;
         }
      }

      return 0;
   }

   private void trackHover(UiContext ctx) {
      this.hoverIndex = -1;
      this.hoverTarget = -1;

      for (int i = 0; i < this.count; i++) {
         if (ctx.mouseOver(this.cardX[i], this.cardY[i], this.cardW[i], this.cardH)) {
            this.hoverIndex = i;
            this.hoverTarget = i;
            break;
         }
      }

      if (this.hoverIndex == -1) {
         if (this.match != null && this.match.custom() && this.isEnabled()) {
            if (ctx.mouseOver(this.backX0, this.y, this.backX1 - this.backX0, 12)) {
               this.hoverTarget = -3;
            } else if (ctx.mouseOver(this.captionX0, this.y, this.captionX1 - this.captionX0, 12)) {
               this.hoverTarget = -2;
            }
         } else if (!this.isEnabled() && this.onShowReason != null && ctx.mouseOver(this.showX0, this.y, this.showX1 - this.showX0, 12)) {
            this.hoverTarget = -4;
         }
      }

      int target = this.isEnabled() ? this.hoverIndex : -1;
      if (target != this.trackedCard) {
         this.trackedCard = target;
         this.hoverMs = 0.0F;
         this.cancelHoverPreview();
         if (target != this.suppressedCard) {
            this.suppressedCard = -1;
         }
      } else if (target != -1 && this.previewing == null && target != this.suppressedCard) {
         this.hoverMs = this.hoverMs + ctx.dt();
         if (this.hoverMs >= 150.0F) {
            this.previewing = this.presets.get(target);
            if (this.onHoverPreview != null) {
               this.onHoverPreview.accept(this.previewing);
            }
         }
      }
   }

   private void refreshCaption(UiContext ctx) {
      int hoverName = !this.grid.names() && this.hoverIndex != -1 ? this.hoverIndex : -1;
      int changes = this.match.changeCount();
      if (this.captionSelected != this.selectedIndex || this.captionBase != this.baseIndex || this.captionCount != changes || this.captionHover != hoverName) {
         this.captionSelected = this.selectedIndex;
         this.captionBase = this.baseIndex;
         this.captionCount = changes;
         this.captionHover = hoverName;
         if (hoverName != -1) {
            this.caption = ctx.tr("preset.swinginglanterns.caption", this.familyName, this.names[hoverName]);
         } else if (this.selectedIndex != -1) {
            this.caption = ctx.tr("preset.swinginglanterns.caption", this.familyName, this.names[this.selectedIndex]);
         } else if (changes == 1) {
            this.caption = ctx.tr("preset.swinginglanterns.custom.based.one", this.names[this.baseIndex]);
         } else {
            this.caption = ctx.tr("preset.swinginglanterns.custom.based", this.names[this.baseIndex], changes);
         }

         if (this.backBase != this.baseIndex) {
            this.backBase = this.baseIndex;
            this.backText = ctx.tr("preset.swinginglanterns.back_to", this.names[this.baseIndex]);
         }
      }
   }

   private int cursorIndex() {
      return this.selectedIndex != -1 ? this.selectedIndex : this.baseIndex;
   }

   private int lift(int i) {
      return (i != this.hoverIndex || !this.isEnabled() || this.pressed == i) && !(this.flash[i] > 0.0F) ? 0 : 1;
   }

   private void drawCaptionLine(UiCanvas c, UiContext ctx, boolean enabled) {
      int textY = this.y + 1;
      Paint.trackedText(c, this.familyLabel, this.x, textY, -8031649, 1, false);
      int labelEnd = this.x + this.familyLabelWidth;
      int right = this.x + this.w;
      this.captionX0 = this.captionX1 = this.backX0 = this.backX1 = this.showX0 = this.showX1 = right;
      int partStart;
      if (!enabled && this.disabledReason != null) {
         int showW = this.onShowReason != null ? ctx.textWidth(this.showText) : 0;
         int room = Math.max(0, right - labelEnd - 6 - Sprites.LOCK.w() - 4 - (showW > 0 ? showW + 4 : 0));
         String reason = ctx.trim(this.disabledReason, room);
         int reasonW = ctx.textWidth(reason);
         int at = right - (showW > 0 ? showW + 4 : 0) - reasonW;
         c.text(reason, at, textY, -8031649, false);
         Sprites.draw(c, Sprites.LOCK, at - 4 - Sprites.LOCK.w(), textY, -8031649);
         partStart = at - 4 - Sprites.LOCK.w();
         if (showW > 0) {
            this.showX0 = right - showW;
            this.showX1 = right;
            drawLink(c, ctx, this.showText, this.showX0, textY, this.hoverTarget == -4);
         }
      } else if (this.match.custom()) {
         int backW = ctx.textWidth(this.backText);
         int room = Math.max(0, right - labelEnd - 6);
         String back = backW > room ? ctx.trim(this.backText, room) : this.backText;
         backW = ctx.textWidth(back);
         String shown = ctx.trim(this.caption, Math.max(0, room - backW - 4));
         int shownW = ctx.textWidth(shown);
         this.backX0 = right - backW;
         this.backX1 = right;
         this.captionX1 = this.backX0 - (shownW > 0 ? 4 : 0);
         this.captionX0 = this.captionX1 - shownW;
         c.text(shown, this.captionX0, textY, this.hoverTarget == -2 ? -529187 : -4018534, false);
         drawLink(c, ctx, back, this.backX0, textY, this.hoverTarget == -3);
         partStart = this.captionX0;
      } else {
         String shown = ctx.trim(this.caption, Math.max(0, right - labelEnd - 6));
         int shownW = ctx.textWidth(shown);
         c.text(shown, right - shownW, textY, -4018534, false);
         partStart = right - shownW;
      }

      int ruleX0 = labelEnd + 6;
      int ruleX1 = partStart - 6;
      if (ruleX1 - ruleX0 >= 4) {
         Paint.hairlineH(c, ruleX0, ruleX1, this.y + 5, -12899037);
      }
   }

   private static void drawLink(UiCanvas c, UiContext ctx, String text, int x, int textY, boolean hot) {
      int colour = hot ? -14502 : -1467874;
      c.text(text, x, textY, colour, false);
      Paint.hairlineH(c, x, x + ctx.textWidth(text), textY + 9, colour);
   }

   private void drawCard(UiCanvas c, UiContext ctx, int i, boolean enabled) {
      boolean selected = i == this.selectedIndex;
      boolean base = this.selectedIndex == -1 && i == this.baseIndex;
      boolean hovered = enabled && i == this.hoverIndex;
      boolean held = enabled && this.pressed == i && hovered;
      int cx = this.cardX[i] + (i == this.shakeCard ? this.shakeOffset() : 0);
      int cy = this.cardY[i] - this.lift(i);
      int cw = this.cardW[i];
      int radius = 2;
      int fill = held ? -12964830 : (selected ? -12965354 : -14016487);
      if (hovered && !held) {
         Paint.dropShadow(c, cx, cy, cw, this.cardH, radius, 1610612736);
      }

      if (base) {
         Paint.roundRect(c, cx + 1, cy + 1, cw - 2, this.cardH - 2, radius - 1, fill);
         Paint.dashedOutline(c, cx, cy, cw, this.cardH, radius, -1467874);
      } else {
         int border = selected ? -14502 : (hovered ? -4691438 : -12899037);
         Paint.roundPanel(c, cx, cy, cw, this.cardH, radius, fill, border);
      }

      if (this.flash[i] > 0.0F) {
         Paint.roundRect(c, cx + 1, cy + 1, cw - 2, this.cardH - 2, radius - 1, Theme.withAlpha(-1467874, Math.round(96.0F * this.flash[i])));
      }

      int nameLeft = cx + cw / 2;
      int nameRight = nameLeft;
      if (this.grid.names()) {
         String name = ctx.trim(this.names[i], Math.max(0, cw - 8));
         int nameW = ctx.textWidth(name);
         nameLeft = cx + (cw - nameW) / 2;
         nameRight = nameLeft + nameW;
         c.text(name, nameLeft, cy + (this.compact ? 5 : 6), selected ? -14502 : -529187, false);
      }

      this.drawPips(c, i, cx, cy, cw);
      if (!this.compact) {
         int glyphY = cy + 2;
         if (this.presets.get(i) == this.family.defaultPreset() && cx + 2 + Sprites.STAR.w() < nameLeft) {
            Sprites.draw(c, Sprites.STAR, cx + 2, glyphY, -999876);
         }

         int checkX = cx + cw - 2 - Sprites.CHECK.w();
         if (selected && checkX > nameRight) {
            Sprites.draw(c, Sprites.CHECK, checkX, glyphY, -14502);
         }
      }
   }

   private void drawPips(UiCanvas c, int i, int cx, int cy, int cw) {
      if (this.pipSlots != 0) {
         int total = this.pipSlots * 4 + (this.pipSlots - 1) * 2;
         int px = cx + (cw - total) / 2;
         int py = !this.grid.names() ? cy + (this.cardH - 3) / 2 : cy + (this.compact ? 16 : 19);
         int on = this.presets.get(i).pips();

         for (int k = 0; k < this.pipSlots; k++) {
            int at = px + k * 6;
            c.fill(at, py, at + 4, py + 3, k < on ? -1467874 : -11912660);
         }
      }
   }

   private void requestPointer(UiContext ctx, boolean enabled) {
      if (this.hoverIndex != -1) {
         ctx.requestCursor(enabled ? UiCursor.POINTER : UiCursor.NOT_ALLOWED);
      } else if (this.hoverTarget == -2 || this.hoverTarget == -3 || this.hoverTarget == -4) {
         ctx.requestCursor(UiCursor.POINTER);
      }
   }

   private int shakeOffset() {
      if (this.shakeMs < 0.0F) {
         return 0;
      }

      float p = this.shakeMs / 150.0F;
      return Math.round((float)Math.sin(p * 4.0 * Math.PI) * 2.0F * (1.0F - p));
   }

   @Override
   protected void offerTooltip(UiContext ctx) {
      if (this.hoverIndex != -1) {
         ctx.requestTooltip(
            this.presets.get(this.hoverIndex),
            this.names[this.hoverIndex],
            this.descriptions[this.hoverIndex],
            this.cardX[this.hoverIndex],
            this.cardY[this.hoverIndex],
            this.cardW[this.hoverIndex],
            this.cardH,
            false
         );
      } else if (this.hoverTarget == -2) {
         String body = this.diffBody(ctx);
         if (body != null) {
            ctx.requestTooltip(this.family, null, body, this.captionX0, this.y, this.captionX1 - this.captionX0, 12, false);
         }
      } else if (this.showsFocusRing(ctx)) {
         int i = this.cursorIndex();
         ctx.requestTooltip(this.presets.get(i), this.names[i], this.descriptions[i], this.cardX[i], this.cardY[i], this.cardW[i], this.cardH, true);
      }
   }

   private String diffBody(UiContext ctx) {
      if (this.match != null && !this.match.exact()) {
         LanternConfig cfg = this.config.get();
         List<Preset.Setting> differences = this.match.differences();
         boolean stale = this.diffEpoch != this.epoch || this.diffMatch != this.match;

         for (int i = 0; i < differences.size() && i < this.diffValues.length; i++) {
            float value = valueKey(differences.get(i).field(), cfg);
            if (Float.compare(value, this.diffValues[i]) != 0) {
               this.diffValues[i] = value;
               stale = true;
            }
         }

         if (!stale && this.diffBody != null) {
            return this.diffBody;
         }

         this.diffEpoch = this.epoch;
         this.diffMatch = this.match;
         StringBuilder body = new StringBuilder();
         String baseName = this.names[this.baseIndex];

         for (int i = 0; i < differences.size(); i++) {
            Preset.Setting setting = differences.get(i);
            ConfigField field = setting.field();
            String now = field.isNumeric() ? this.diffText.value(field, field.getNumber(cfg), null) : this.diffText.value(field, Float.NaN, field.getEnum(cfg));
            String preset = this.diffText.value(field, setting.number(), setting.choice());
            if (i > 0) {
               body.append('\n');
            }

            body.append(ctx.tr("preset.swinginglanterns.custom.diff", this.diffText.label(field), now, baseName, preset));
         }

         this.diffBody = body.toString();
         return this.diffBody;
      } else {
         return null;
      }
   }

   private static float valueKey(ConfigField field, LanternConfig cfg) {
      if (field.isNumeric()) {
         return field.getNumber(cfg);
      }

      Enum<?> value = field.getEnum(cfg);
      return value == null ? -1.0F : value.ordinal();
   }

   @Override
   public String narration(UiContext ctx) {
      if (this.match == null) {
         return this.familyName;
      } else {
         return this.match.exact() ? this.caption : ctx.tr("preset.swinginglanterns.caption", this.familyName, this.caption);
      }
   }

   private int targetAt(double mx, double my) {
      if (my >= this.y + 12) {
         for (int i = 0; i < this.count; i++) {
            if (mx >= this.cardX[i] && mx < this.cardX[i] + this.cardW[i] && my >= this.cardY[i] && my < this.cardY[i] + this.cardH) {
               return i;
            }
         }

         return -1;
      } else {
         if (my >= this.y && my < this.y + 12) {
            if (this.match != null && this.match.custom() && this.isEnabled()) {
               if (mx >= this.backX0 && mx < this.backX1) {
                  return -3;
               }

               if (mx >= this.captionX0 && mx < this.captionX1) {
                  return -2;
               }
            } else if (!this.isEnabled() && this.onShowReason != null && mx >= this.showX0 && mx < this.showX1) {
               return -4;
            }
         }

         return -1;
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (button == 0 && this.contains(mx, my)) {
         int target = this.targetAt(mx, my);
         if (target == -1) {
            return false;
         }

         if (!this.isEnabled() && target >= 0) {
            this.shakeMs = 0.0F;
            this.shakeCard = target;
            ctx.play(UiSound.DISABLED);
            return true;
         }

         this.pressed = target;
         ctx.capture(this, button, mx, my);
         if (this.isFocusable() && target >= 0) {
            ctx.focus().focus(this, false);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      return this.pressed != -1;
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      if (this.pressed != -1 && button == 0) {
         int was = this.pressed;
         this.pressed = -1;
         if (this.targetAt(mx, my) == was) {
            this.activate(was, ctx);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void pointerCancelled(UiContext ctx) {
      this.pressed = -1;
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (this.isFocused() && !UiKeys.ctrl(mods) && this.match != null) {
         int cursor = this.cursorIndex();
         if (key == 263 || key == 262) {
            int next = Math.max(0, Math.min(this.count - 1, cursor + (key == 263 ? -1 : 1)));
            if (next != cursor || this.selectedIndex == -1) {
               this.apply(next, ctx);
            }

            return true;
         } else if (UiKeys.activate(key)) {
            this.apply(cursor, ctx);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void activate(int target, UiContext ctx) {
      if (target >= 0) {
         this.apply(target, ctx);
      } else if (target == -3) {
         this.apply(this.baseIndex, ctx);
      } else if (target == -2) {
         if (this.match != null && this.match.custom() && !this.match.differences().isEmpty() && this.onJumpToDiff != null) {
            ctx.playClick();
            this.onJumpToDiff.accept(this.match.differences().get(0).field());
         }
      } else if (target == -4 && this.onShowReason != null) {
         ctx.playClick();
         this.onShowReason.run();
      }
   }

   private void apply(int index, UiContext ctx) {
      if (this.isEnabled()) {
         this.cancelHoverPreview();
         this.suppressedCard = index;
         this.flash[index] = 1.0F;
         ctx.play(UiSound.PRESET_APPLIED);
         if (this.onApply != null) {
            this.onApply.accept(this.presets.get(index));
         }
      }
   }

   static int decimalsOf(ConfigField field) {
      float step = field.isNumeric() ? field.step() : 0.0F;
      return step <= 0.0F ? 2 : Math.max(0, new BigDecimal(Float.toString(step)).stripTrailingZeros().scale());
   }

   public interface DiffText {
      String label(ConfigField var1);

      String value(ConfigField var1, float var2, Enum<?> var3);

      static PresetPicker.DiffText basic(Translator tr) {
         Objects.requireNonNull(tr, "tr");
         return new PresetPicker.DiffText() {
            @Override
            public String label(ConfigField field) {
               return tr.tr("option.swinginglanterns." + field.id());
            }

            @Override
            public String value(ConfigField field, float number, Enum<?> choice) {
               return choice != null
                  ? tr.tr("option.swinginglanterns." + field.id() + "." + choice.name().toLowerCase(Locale.ROOT))
                  : ValueFormat.number(number, PresetPicker.decimalsOf(field), ValueFormat.decimalSeparator(tr));
            }
         };
      }
   }
}

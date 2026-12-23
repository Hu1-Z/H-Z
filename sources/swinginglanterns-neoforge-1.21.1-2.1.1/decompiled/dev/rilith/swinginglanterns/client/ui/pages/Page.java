package dev.rilith.swinginglanterns.client.ui.pages;

import dev.rilith.swinginglanterns.client.ui.addons.AddonCatalog;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.core.Rect;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.input.FocusChain;
import dev.rilith.swinginglanterns.client.ui.layout.ScreenLayout;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewPanel;
import dev.rilith.swinginglanterns.client.ui.schema.AddonSchema;
import dev.rilith.swinginglanterns.client.ui.schema.Binding;
import dev.rilith.swinginglanterns.client.ui.schema.ConfigBinding;
import dev.rilith.swinginglanterns.client.ui.schema.EnableRule;
import dev.rilith.swinginglanterns.client.ui.schema.OptionSpec;
import dev.rilith.swinginglanterns.client.ui.schema.PageId;
import dev.rilith.swinginglanterns.client.ui.schema.SectionSpec;
import dev.rilith.swinginglanterns.client.ui.schema.SettingsSchema;
import dev.rilith.swinginglanterns.client.ui.schema.ValueFormat;
import dev.rilith.swinginglanterns.client.ui.state.EditSession;
import dev.rilith.swinginglanterns.client.ui.state.UiStateStore;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.widget.AddonCard;
import dev.rilith.swinginglanterns.client.ui.widget.Badge;
import dev.rilith.swinginglanterns.client.ui.widget.Disclosure;
import dev.rilith.swinginglanterns.client.ui.widget.GetAddonCard;
import dev.rilith.swinginglanterns.client.ui.widget.OptionRow;
import dev.rilith.swinginglanterns.client.ui.widget.PresetPicker;
import dev.rilith.swinginglanterns.client.ui.widget.PromoStrip;
import dev.rilith.swinginglanterns.client.ui.widget.ScrollView;
import dev.rilith.swinginglanterns.client.ui.widget.SegmentedControl;
import dev.rilith.swinginglanterns.client.ui.widget.SliderControl;
import dev.rilith.swinginglanterns.client.ui.widget.StopSlider;
import dev.rilith.swinginglanterns.client.ui.widget.ToggleSwitch;
import dev.rilith.swinginglanterns.client.ui.widget.UiButton;
import dev.rilith.swinginglanterns.client.ui.widget.UiContext;
import dev.rilith.swinginglanterns.client.ui.widget.Widget;
import dev.rilith.swinginglanterns.config.option.ConfigField;
import dev.rilith.swinginglanterns.config.preset.Preset;
import dev.rilith.swinginglanterns.config.preset.PresetFamily;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public abstract class Page {
   public static final int LIST_PAD_TOP = 2;
   public static final int LIST_PAD_BOTTOM = 8;
   public static final int SCROLLBAR_ROOM = 6;
   public static final String KEY_RESET_PAGE = "gui.swinginglanterns.reset_page";
   private static final int TITLE_UNDERLINE_W = 24;
   private static final int TITLE_UNDERLINE_H = 2;
   private static final int RESET_GAP = 8;
   protected final Page.Host host;
   protected final PageId id;
   protected final ScrollView scroll = new ScrollView();
   private final UiButton resetButton;
   private final List<OptionRow> rows = new ArrayList<>();
   private final List<OptionSpec> rowSpecs = new ArrayList<>();
   private final List<Page.RowModel> rowModels = new ArrayList<>();
   protected final List<Widget> focusTargets = new ArrayList<>();
   private final List<Widget> listStops = new ArrayList<>();
   private final List<PresetPicker> pickers = new ArrayList<>();
   private final List<SectionSpec> pickerSections = new ArrayList<>();
   private final List<EnableRule.Reason> pickerReasons = new ArrayList<>();
   private final List<Integer> pickerEpochs = new ArrayList<>();
   private float[] rollValues = new float[0];
   private boolean built;
   private boolean laidOut;
   private boolean stale;
   private ScreenLayout layout;
   private int textEpoch = Integer.MIN_VALUE;
   private String title = "";
   private String description = "";
   private String[] descriptionShown = new String[0];
   private String resetLabel = "";
   private int titleX;
   private int titleY;
   private int titleW;
   private float titleScale = 1.0F;
   private int underlineY;
   private Runnable onReset;
   private int cursor;
   static final String KEY_SERVER_YES = "gui.swinginglanterns.server.yes";
   static final String KEY_SERVER_NO = "gui.swinginglanterns.server.no";
   static final String KEY_RESTART = "gui.swinginglanterns.badge.restart";

   protected Page(Page.Host host, PageId id, boolean resettable) {
      this.host = Objects.requireNonNull(host, "host");
      this.id = id;
      this.resetButton = resettable
         ? UiButton.of(UiButton.Variant.DANGER_GHOST, "gui.swinginglanterns.reset_page", this::resetClicked).icon(Sprites.RESET)
         : null;
      this.scroll.setFadeColour(-300083695);
   }

   public PageId id() {
      return this.id;
   }

   public ScrollView scrollView() {
      return this.scroll;
   }

   public UiButton resetButton() {
      return this.resetButton;
   }

   public PreviewPanel.Page previewPage() {
      return this.id == null ? PreviewPanel.Page.OTHER : PreviewPanel.Page.valueOf(this.id.name());
   }

   protected String titleKey() {
      return this.id.titleKey();
   }

   protected String descriptionKey() {
      return this.id.descKey();
   }

   public void setOnReset(Runnable onReset) {
      this.onReset = onReset;
   }

   private void resetClicked() {
      if (this.onReset != null) {
         this.onReset.run();
      }
   }

   protected abstract void build(UiContext var1);

   protected abstract void layoutContent(UiContext var1, ScreenLayout var2, int var3, int var4, int var5);

   public final void layout(UiContext ctx, ScreenLayout screen) {
      if (!this.built) {
         this.built = true;
         this.build(ctx);
      }

      int anchor = this.laidOut ? this.scroll.anchorIndex() : -1;
      int offset = this.laidOut ? this.scroll.anchorOffset() : 0;
      this.layout = screen;
      this.layoutHeader(ctx, screen);
      Rect viewport = screen.scrollViewport();
      this.scroll.setBounds(viewport.x() + 1, viewport.y(), Math.max(0, viewport.w() - 2), Math.max(0, viewport.h() - 1));
      this.scroll.clearChildren();
      this.scroll.setStacked(this.stacked(), 2, 8);
      this.cursor = this.scroll.y() + 2;
      this.layoutContent(ctx, screen, this.scroll.x(), this.cursor, Math.max(0, this.scroll.width() - 6));
      this.scroll.layoutChildren();
      if (this.laidOut && anchor >= 0) {
         this.scroll.restoreAnchor(anchor, offset);
      } else {
         this.scroll.scrollTo(this.scroll.scrollTarget(), false);
      }

      this.laidOut = true;
      this.stale = false;
      this.textEpoch = ctx.textEpoch();
   }

   public boolean needsLayout(ScreenLayout screen) {
      return !this.laidOut || this.stale || this.layout != screen;
   }

   public boolean laidOut() {
      return this.laidOut;
   }

   public ScreenLayout screenLayout() {
      return this.layout;
   }

   protected final int add(Widget child) {
      int top = this.cursor;
      if (child.y() != top) {
         child.setBounds(child.x(), top, child.width(), child.height());
      }

      this.scroll.addChild(child);
      if (child.isVisible()) {
         this.cursor = this.cursor + child.height();
      }

      return top;
   }

   protected boolean stacked() {
      return true;
   }

   protected final void place(Widget child) {
      this.scroll.addChild(child);
   }

   protected final void advance(int dy) {
      this.cursor = this.cursor + Math.max(0, dy);
   }

   protected final int nextTop() {
      return this.cursor;
   }

   public void onShow(UiContext ctx) {
   }

   public void onHide(UiContext ctx) {
      for (int i = 0; i < this.pickers.size(); i++) {
         this.pickers.get(i).cancelHoverPreview();
      }
   }

   public void slowTick(UiPlatform platform) {
      boolean changed = false;

      for (int i = 0; i < this.rowModels.size(); i++) {
         changed |= this.rowModels.get(i).pollBadge(platform);
      }

      if (changed && this.laidOut) {
         this.stale = true;
         this.host.pageChanged(this);
      }
   }

   public void render(UiCanvas c, UiContext ctx) {
      if (this.layout != null) {
         if (this.textEpoch != ctx.textEpoch()) {
            this.layout(ctx, this.layout);
         }

         this.syncPickers(ctx);
         this.beforeRender(ctx);
         this.renderHeader(c, ctx);
         this.scroll.draw(c, ctx);
      }
   }

   protected void beforeRender(UiContext ctx) {
   }

   private void layoutHeader(UiContext ctx, ScreenLayout screen) {
      this.title = ctx.tr(this.titleKey());
      String descKey = this.descriptionKey();
      this.description = descKey == null ? "" : ctx.tr(descKey);
      Rect band = screen.pageTitle();
      this.titleScale = Math.max(1.0F, screen.titleScale());
      int textH = Math.round(9.0F * this.titleScale);
      this.titleX = band.x();
      this.titleY = band.y() + Math.max(0, Math.min(2, band.h() - textH - 2));
      this.underlineY = Math.min(this.titleY + textH, band.bottom() - 2);
      int room = band.w();
      if (this.resetButton != null) {
         this.resetLabel = ctx.tr("gui.swinginglanterns.reset_page");
         this.resetButton.labelKey("gui.swinginglanterns.reset_page").icon(Sprites.RESET);
         this.resetButton.setTooltip(null, null);
         int full = this.resetButton.preferredWidth(ctx);
         int titleWidth = Math.round(ctx.textWidth(this.title) * this.titleScale);
         int bw = full;
         if (titleWidth + 8 + full > band.w()) {
            this.resetButton.label("");
            this.resetButton.setTooltip(this.resetLabel, null);
            bw = this.resetButton.preferredWidth(ctx);
         }

         bw = Math.min(bw, Math.max(0, band.w()));
         this.resetButton.setBounds(band.right() - bw, band.y(), bw, band.h());
         this.resetButton.setVisible(!band.isEmpty());
         room = Math.max(0, band.w() - bw - 8);
      }

      this.titleW = Math.max(0, room);
      int lines = screen.pageDescriptionLines();
      this.descriptionShown = new String[0];
      if (lines > 0 && !this.description.isEmpty()) {
         int width = Math.max(1, screen.pageDescriptionLine(0).w());
         List<String> wrapped = ctx.wrap(this.description, width);
         int shown = Math.min(lines, wrapped.size());
         this.descriptionShown = new String[shown];

         for (int i = 0; i < shown; i++) {
            this.descriptionShown[i] = wrapped.get(i);
         }

         if (wrapped.size() > shown && shown > 0) {
            this.descriptionShown[shown - 1] = ctx.trim(String.join(" ", wrapped.subList(shown - 1, wrapped.size())), width);
         }
      }
   }

   private void renderHeader(UiCanvas c, UiContext ctx) {
      if (!this.layout.pageTitle().isEmpty()) {
         String shown = ctx.trim(this.title, Math.max(0, (int)(this.titleW / this.titleScale)));
         if (this.titleScale > 1.0F) {
            c.push();
            c.translate(this.titleX, this.titleY);
            c.scale(this.titleScale);
            c.text(shown, 0, 0, -1467874, true);
            c.pop();
         } else {
            c.text(shown, this.titleX, this.titleY, -1467874, true);
         }

         c.fill(this.titleX, this.underlineY, this.titleX + Math.min(24, this.titleW), this.underlineY + 2, -1467874);

         for (int i = 0; i < this.descriptionShown.length; i++) {
            Rect line = this.layout.pageDescriptionLine(i);
            c.text(this.descriptionShown[i], line.x(), line.y(), -4018534, false);
         }

         if (this.resetButton != null && this.resetButton.isVisible()) {
            this.resetButton.setEnabled(this.resettable());
            this.resetButton.draw(c, ctx);
         }
      }
   }

   protected boolean resettable() {
      return true;
   }

   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      return this.resetButton != null && this.resetButton.isVisible() && this.resetButton.mouseDown(mx, my, button, ctx)
         ? true
         : this.scroll.mouseDown(mx, my, button, ctx);
   }

   public boolean scroll(double mx, double my, double dx, double dy, UiContext ctx) {
      return this.scroll.scroll(mx, my, dx, dy, ctx);
   }

   public boolean contains(double mx, double my) {
      return this.layout != null && this.layout.content().contains(mx, my);
   }

   public void addFocusTargets(FocusChain chain) {
      if (this.resetButton != null) {
         chain.add(this.resetButton);
      }

      int from = chain.size();

      for (int i = 0; i < this.focusTargets.size(); i++) {
         Widget target = this.focusTargets.get(i);
         if (target instanceof PromoStrip strip) {
            strip.addFocusTargets(chain);
         } else if (target instanceof AddonCard card) {
            card.addFocusTargets(chain);
         } else if (target instanceof GetAddonCard card) {
            card.addFocusTargets(chain);
         } else {
            chain.add(target);
         }
      }

      this.listStops.clear();
      List<Widget> order = chain.order();

      for (int i = from; i < order.size(); i++) {
         this.listStops.add(order.get(i));
      }
   }

   public boolean ownsListWidget(Widget widget) {
      return widget != null && this.listStops.contains(widget);
   }

   public Widget firstListStop() {
      for (int i = 0; i < this.listStops.size(); i++) {
         if (this.listStops.get(i).isFocusable()) {
            return this.listStops.get(i);
         }
      }

      return null;
   }

   public Widget adjacentListStop(Widget from, int direction) {
      int index = this.listStops.indexOf(from);
      if (index >= 0 && direction != 0) {
         int step = direction < 0 ? -1 : 1;

         for (int i = index + step; i >= 0 && i < this.listStops.size(); i += step) {
            if (this.listStops.get(i).isFocusable()) {
               return this.listStops.get(i);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public void ensureVisible(Widget widget) {
      this.scroll.ensureVisible(widget);
   }

   public OptionRow rowFor(OptionSpec option) {
      int index = this.rowSpecs.indexOf(option);
      return index < 0 ? null : this.rows.get(index);
   }

   protected final void forgetRows() {
      this.rows.clear();
      this.rowSpecs.clear();
      this.rowModels.clear();
      this.pickers.clear();
      this.pickerSections.clear();
      this.pickerReasons.clear();
      this.pickerEpochs.clear();
      this.focusTargets.clear();
   }

   public List<OptionRow> rows() {
      return Collections.unmodifiableList(this.rows);
   }

   public List<OptionSpec> rowSpecs() {
      return Collections.unmodifiableList(this.rowSpecs);
   }

   public List<PresetPicker> pickers() {
      return Collections.unmodifiableList(this.pickers);
   }

   public boolean reveal(OptionSpec option, UiContext ctx) {
      OptionRow row = this.rowFor(option);
      if (row == null) {
         return false;
      }

      Disclosure fold = this.foldOf(row);
      if (fold != null && !fold.isOpen()) {
         fold.setOpen(true, null);
         this.host.store().setFoldOpen(this.id.foldKey(), true);
         this.scroll.layoutChildren();
      }

      this.scroll.ensureVisible(row);
      row.flash(ctx);
      return true;
   }

   protected Disclosure foldOf(Widget row) {
      return null;
   }

   public boolean hoveredRowHiddenFromPreview() {
      for (int i = 0; i < this.rows.size(); i++) {
         OptionRow row = this.rows.get(i);
         if (row.isHovered() && row.isVisible()) {
            return !this.rowSpecs.get(i).preview().shown();
         }
      }

      return false;
   }

   public void prepareRoll() {
      if (this.rollValues.length != this.rows.size()) {
         this.rollValues = new float[this.rows.size()];
      }

      int top = this.scroll.y() + this.scroll.scrollY();
      int bottom = top + this.scroll.height();
      int visible = 0;

      for (int i = 0; i < this.rows.size(); i++) {
         OptionRow row = this.rows.get(i);
         this.rollValues[i] = valueKey(this.rowSpecs.get(i).binding());
         boolean onScreen = row.isVisible() && row.bottom() > top && row.y() < bottom;
         row.setRollDelay(onScreen ? visible++ * 25.0F : 0.0F);
      }
   }

   public void glowChanged(UiContext ctx) {
      if (this.rollValues.length == this.rows.size()) {
         int top = this.scroll.y() + this.scroll.scrollY();
         int bottom = top + this.scroll.height();
         int visible = 0;

         for (int i = 0; i < this.rows.size(); i++) {
            OptionRow row = this.rows.get(i);
            boolean onScreen = row.isVisible() && row.bottom() > top && row.y() < bottom;
            if (Float.compare(this.rollValues[i], valueKey(this.rowSpecs.get(i).binding())) != 0 && onScreen) {
               row.glow(ctx, visible * 25.0F);
            }

            if (onScreen) {
               visible++;
            }
         }
      }
   }

   private static float valueKey(Binding binding) {
      return switch (binding.kind()) {
         case NUMBER -> binding.getNumber();
         case TOGGLE -> binding.getBoolean() ? 1.0F : 0.0F;
         case CHOICE -> {
            Enum<?> choice = binding.getChoice();
            yield choice == null ? -1.0F : choice.ordinal();
         }
      };
   }

   protected OptionRow makeRow(OptionSpec spec) {
      Widget control = this.makeControl(spec);
      Page.RowModel model = new Page.RowModel(spec, this.host);
      OptionRow row = new OptionRow(spec.labelKey(), spec.descKey(), control, model);
      if (spec.helpKey() != null) {
         row.setHelpKey(spec.helpKey());
      }

      Badge badge = model.makeBadge();
      if (badge != null) {
         row.setBadge(badge);
         model.pollBadge(this.host.ctx().platform());
      }

      this.rows.add(row);
      this.rowSpecs.add(spec);
      this.rowModels.add(model);
      return row;
   }

   protected Widget makeControl(OptionSpec spec) {
      Binding binding = spec.binding();

      return switch (spec.control()) {
         case TOGGLE -> new ToggleSwitch(new Page.ToggleModel(spec, this.host));
         case SEGMENTED -> new SegmentedControl(new Page.ChoiceModel(spec, this.host));
         case STOP_SLIDER -> spec.stops() == OptionSpec.Stops.WEATHER_FADE
            ? new StopSlider(
               StopSlider.weatherFade(
                  binding::getNumber,
                  value -> this.host.session().setNumber(spec, (float)value, this.host.via()),
                  () -> this.host.session().beginGesture(spec),
                  committed -> endGesture(this.host.session(), committed)
               )
            )
            : new SliderControl(new Page.SliderModel(spec, this.host));
         case SLIDER -> new SliderControl(new Page.SliderModel(spec, this.host));
      };
   }

   private static void endGesture(EditSession session, boolean committed) {
      if (committed) {
         session.endGesture();
      } else {
         session.cancelGesture();
      }
   }

   protected PresetPicker makePicker(SectionSpec section) {
      PresetFamily family = section.family();
      PresetPicker picker = new PresetPicker(family, ConfigBinding::config);
      picker.onApply(this.host::applyPreset)
         .onHoverPreview(this.host::hoverPreset)
         .onJumpToDiff(field -> this.host.showOption(field.id()))
         .diffText(new Page.SchemaDiffText(this.host));
      this.pickers.add(picker);
      this.pickerSections.add(section);
      this.pickerReasons.add(null);
      this.pickerEpochs.add(0);
      return picker;
   }

   protected final void addPicker(UiContext ctx, PresetPicker picker, ScreenLayout screen, int x, int width) {
      layoutPicker(ctx, picker, screen, x, this.nextTop(), width);
      this.add(picker);
      this.focusTargets.add(picker);
   }

   protected static void layoutPicker(UiContext ctx, PresetPicker picker, ScreenLayout screen, int x, int y, int width) {
      boolean compact = screen.presetCardHeight() < 30;
      picker.layout(ctx, x + 8, y, Math.max(0, width - 16), compact);
   }

   private void syncPickers(UiContext ctx) {
      for (int i = 0; i < this.pickers.size(); i++) {
         EnableRule rule = this.pickerSections.get(i).enableRule();
         if (!rule.always()) {
            EnableRule.Reason reason = rule.reason();
            int epoch = reason == null ? 0 : ctx.textEpoch();
            if (reason != this.pickerReasons.get(i) || epoch != this.pickerEpochs.get(i)) {
               this.pickerReasons.set(i, reason);
               this.pickerEpochs.set(i, epoch);
               PresetPicker picker = this.pickers.get(i);
               if (reason == null) {
                  picker.setDisabledReason(null, null);
               } else {
                  String option = reason.showOptionId();
                  picker.setDisabledReason(reason.text(ctx.platform()), option == null ? null : () -> this.host.showOption(option));
               }
            }
         }
      }
   }

   protected final Page.SectionHeader addHeader(String titleKey, int x, int width, boolean pinned) {
      Page.SectionHeader header = new Page.SectionHeader(titleKey);
      header.setBounds(x, this.nextTop(), width, 24);
      this.add(header);
      if (pinned) {
         this.scroll.addPinnedHeader(header);
      }

      return header;
   }

   protected final Page.Spacer addSpacer(int x, int width, int height) {
      Page.Spacer spacer = new Page.Spacer();
      spacer.setBounds(x, this.nextTop(), width, Math.max(0, height));
      this.add(spacer);
      return spacer;
   }

   protected final void addRow(OptionRow row, UiContext ctx, int x, int width) {
      row.layout(ctx, x, this.nextTop(), width, this.screenLayout().descriptionLines());
      this.add(row);
      this.focusTargets.add(row);
   }

   static final class ChoiceModel implements SegmentedControl.Model {
      private final OptionSpec spec;
      private final Page.Host host;

      ChoiceModel(OptionSpec spec, Page.Host host) {
         this.spec = spec;
         this.host = host;
      }

      @Override
      public int count() {
         return this.spec.choices().size();
      }

      @Override
      public int selected() {
         return this.spec.choices().indexOf(this.spec.binding().getChoice());
      }

      @Override
      public void select(int index) {
         if (index >= 0 && index < this.spec.choices().size()) {
            this.host.session().setChoice(this.spec, this.spec.choices().get(index), this.host.via());
         }
      }

      @Override
      public String labelKey(int index) {
         return this.spec.choiceKeys().get(index);
      }
   }

   public interface Host {
      UiContext ctx();

      EditSession session();

      SettingsSchema schema();

      AddonSchema addonSchema();

      AddonCatalog catalog();

      UiStateStore store();

      PreviewPanel preview();

      EditSession.Via via();

      boolean compact();

      void showOption(String var1);

      void applyPreset(Preset var1);

      void hoverPreset(Preset var1);

      void resetOption(OptionSpec var1);

      void resetAddon(List<String> var1);

      void openAddonsPage(String var1);

      void openLink(String var1);

      void toggleDemo(OfficialAddon var1);

      void pageChanged(Page var1);
   }

   static final class RowModel implements OptionRow.Model {
      private final OptionSpec spec;
      private final Page.Host host;
      private EnableRule.Reason reasonFor;
      private int reasonEpoch = Integer.MIN_VALUE;
      private String reasonText;
      private int defaultEpoch = Integer.MIN_VALUE;
      private String defaultText;
      private Badge badge;

      RowModel(OptionSpec spec, Page.Host host) {
         this.spec = spec;
         this.host = host;
      }

      @Override
      public boolean enabled() {
         return this.spec.enabled();
      }

      @Override
      public String reason() {
         EnableRule.Reason reason = this.spec.disabledReason();
         if (reason == null) {
            return null;
         }

         UiContext ctx = this.host.ctx();
         if (reason != this.reasonFor || this.reasonEpoch != ctx.textEpoch()) {
            this.reasonFor = reason;
            this.reasonEpoch = ctx.textEpoch();
            this.reasonText = reason.text(ctx.platform());
         }

         return this.reasonText;
      }

      @Override
      public boolean canShowReason() {
         EnableRule.Reason reason = this.spec.disabledReason();
         return reason != null && reason.showOptionId() != null;
      }

      @Override
      public void showReason() {
         EnableRule.Reason reason = this.spec.disabledReason();
         if (reason != null && reason.showOptionId() != null) {
            this.host.showOption(reason.showOptionId());
         }
      }

      @Override
      public boolean unsaved() {
         return this.host.session().isUnsaved(this.spec);
      }

      @Override
      public boolean atDefault() {
         return this.host.session().isAtDefault(this.spec);
      }

      @Override
      public void resetToDefault() {
         this.host.resetOption(this.spec);
      }

      @Override
      public String defaultText() {
         UiContext ctx = this.host.ctx();
         if (this.defaultEpoch != ctx.textEpoch()) {
            this.defaultEpoch = ctx.textEpoch();
            this.defaultText = format(this.spec, ctx.platform());
         }

         return this.defaultText;
      }

      private static String format(OptionSpec spec, UiPlatform platform) {
         Binding binding = spec.binding();

         return switch (spec.control()) {
            case TOGGLE -> platform.tr(binding.defaultBoolean() ? "options.on" : "options.off");
            case SEGMENTED -> {
               int index = spec.choices().indexOf(binding.defaultChoice());
               yield index < 0 ? null : platform.tr(spec.choiceKeys().get(index));
            }
            case STOP_SLIDER, SLIDER -> spec.formatValue(binding.defaultNumber(), ValueFormat.decimalSeparator(platform), platform);
         };
      }

      Badge makeBadge() {
         switch (this.spec.badge()) {
            case LANTERN_SERVER:
            case ADDON_SERVER:
               this.badge = new Badge(Badge.Variant.SERVER_YES, "gui.swinginglanterns.server.yes");
               break;
            case RESTART:
               this.badge = new Badge(Badge.Variant.RESTART, "gui.swinginglanterns.badge.restart");
               break;
            default:
               this.badge = null;
         }

         return this.badge;
      }

      boolean pollBadge(UiPlatform platform) {
         if (this.badge == null) {
            return false;
         }

         boolean was = this.badge.isVisible();
         switch (this.spec.badge()) {
            case LANTERN_SERVER:
               this.show(platform.inWorld() ? platform.lanternPassThroughStatus() : null);
               break;
            case ADDON_SERVER:
               this.show(platform.inWorld() && this.spec.binding().getBoolean() ? platform.addonPassThroughStatus(this.spec.addonTypeId()) : null);
               break;
            case RESTART:
               this.badge.setVisible(this.spec.restartBadgeShown());
               break;
            default:
               this.badge.setVisible(false);
         }

         return was != this.badge.isVisible();
      }

      private void show(Boolean status) {
         if (status == null) {
            this.badge.setVisible(false);
         } else {
            this.badge.setVisible(true);
            Badge.Variant variant = status ? Badge.Variant.SERVER_YES : Badge.Variant.SERVER_NO;
            if (this.badge.variant() != variant) {
               this.badge.setVariant(variant);
               this.badge.setKey(status ? "gui.swinginglanterns.server.yes" : "gui.swinginglanterns.server.no");
            }
         }
      }
   }

   static final class SchemaDiffText implements PresetPicker.DiffText {
      private final Page.Host host;

      SchemaDiffText(Page.Host host) {
         this.host = host;
      }

      @Override
      public String label(ConfigField field) {
         OptionSpec spec = this.host.schema().option(field);
         UiPlatform platform = this.host.ctx().platform();
         return spec != null ? platform.tr(spec.labelKey()) : PresetPicker.DiffText.basic(platform).label(field);
      }

      @Override
      public String value(ConfigField field, float number, Enum<?> choice) {
         OptionSpec spec = this.host.schema().option(field);
         UiPlatform platform = this.host.ctx().platform();
         if (spec == null) {
            return PresetPicker.DiffText.basic(platform).value(field, number, choice);
         } else if (choice != null) {
            int index = spec.choices().indexOf(choice);
            return index < 0 ? choice.name() : platform.tr(spec.choiceKeys().get(index));
         } else {
            return spec.control() != OptionSpec.Control.SLIDER && spec.control() != OptionSpec.Control.STOP_SLIDER
               ? PresetPicker.DiffText.basic(platform).value(field, number, null)
               : spec.formatValue(number, ValueFormat.decimalSeparator(platform), platform);
         }
      }
   }

   public static final class SectionHeader extends Widget {
      public static final int HEIGHT = 24;
      private static final int RULE_GAP = 6;
      private static final int MIN_RULE = 8;
      static final String CAPTION_DOT = " · ";
      private final String key;
      private final String literal;
      private String captionKey;
      private String shown = "";
      private String caption = "";
      private int epoch = Integer.MIN_VALUE;
      private String captionShown;
      private int captionRoomFor = -1;
      private int captionEpochFor = Integer.MIN_VALUE;

      public SectionHeader(String key) {
         this(key, null);
      }

      private SectionHeader(String key, String literal) {
         this.key = key;
         this.literal = literal;
      }

      public static Page.SectionHeader literal(String text) {
         return new Page.SectionHeader(null, text);
      }

      public void setCaptionKey(String captionKey) {
         this.captionKey = captionKey;
         this.epoch = Integer.MIN_VALUE;
         this.captionShown = null;
      }

      public String text(UiContext ctx) {
         this.translate(ctx);
         return this.shown;
      }

      private void translate(UiContext ctx) {
         if (this.epoch != ctx.textEpoch()) {
            String text = this.literal != null ? this.literal : (this.key == null ? "" : ctx.tr(this.key));
            this.shown = text.toUpperCase(Locale.ROOT);
            this.caption = this.captionKey == null ? "" : ctx.tr(this.captionKey);
            this.epoch = ctx.textEpoch();
         }
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
         this.translate(ctx);
         if (!this.shown.isEmpty() || !this.caption.isEmpty()) {
            int tx = this.x + 8;
            int ty = this.y + 8 + 3 + 1;
            int right = this.x + this.w - 8;
            int titleRoom = Math.max(0, right - tx);
            int titleW = Paint.trackedWidth(c, this.shown, 1);
            int drawnW = titleW <= titleRoom ? Paint.trackedText(c, this.shown, tx, ty, -8031649, 1, false) : 0;
            if (drawnW == 0 && titleRoom > 0) {
               String cut = ctx.trim(this.shown, titleRoom);
               c.text(cut, tx, ty, -8031649, false);
               drawnW = ctx.textWidth(cut);
            }

            int captionRoom = Math.max(0, right - tx - drawnW - 12 - 8);
            String shownCaption = this.caption.isEmpty() ? "" : this.fitCaption(ctx, captionRoom);
            int captionW = ctx.textWidth(shownCaption);
            int ruleX0 = tx + drawnW + 6;
            int ruleX1 = right - (captionW > 0 ? captionW + 6 : 0);
            if (ruleX1 > ruleX0) {
               Paint.hairlineH(c, ruleX0, ruleX1, ty + 4, -12899037);
            }

            if (!shownCaption.isEmpty()) {
               c.text(shownCaption, right - ctx.textWidth(shownCaption), ty, -4018534, false);
            }
         }
      }

      private String fitCaption(UiContext ctx, int room) {
         if (this.captionShown == null || this.captionRoomFor != room || this.captionEpochFor != ctx.textEpoch()) {
            this.captionShown = fitAtDots(ctx, this.caption, room);
            this.captionRoomFor = room;
            this.captionEpochFor = ctx.textEpoch();
         }

         return this.captionShown;
      }

      static String fitAtDots(UiContext ctx, String caption, int room) {
         if (ctx.textWidth(caption) <= room) {
            return caption;
         }

         String shown = "";
         int from = 0;

         while (true) {
            int dot = caption.indexOf(" · ", from);
            if (dot < 0) {
               return shown;
            }

            String part = caption.substring(0, dot);
            if (ctx.textWidth(part) > room) {
               return shown;
            }

            shown = part;
            from = dot + " · ".length();
         }
      }
   }

   static final class SliderModel implements SliderControl.Model {
      private final OptionSpec spec;
      private final Binding binding;
      private final Page.Host host;

      SliderModel(OptionSpec spec, Page.Host host) {
         this.spec = spec;
         this.binding = spec.binding();
         this.host = host;
      }

      @Override
      public float get() {
         return this.binding.getNumber();
      }

      @Override
      public void set(float value) {
         this.host.session().setNumber(this.spec, value, this.host.via());
      }

      @Override
      public float min() {
         return this.spec.min();
      }

      @Override
      public float max() {
         return this.spec.max();
      }

      @Override
      public float step() {
         return this.spec.step();
      }

      @Override
      public float defaultValue() {
         return this.binding.defaultNumber();
      }

      @Override
      public ValueFormat format() {
         return this.spec.format();
      }

      @Override
      public float snap(float value) {
         return this.binding.snap(value);
      }

      @Override
      public boolean atDefault() {
         return this.binding.isDefault();
      }

      @Override
      public void beginGesture() {
         this.host.session().beginGesture(this.spec);
      }

      @Override
      public void endGesture(boolean committed) {
         Page.endGesture(this.host.session(), committed);
      }
   }

   public static final class Spacer extends Widget {
      @Override
      public int textBottom() {
         return this.y;
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
      }
   }

   public static final class TextLine extends Widget {
      private static final int PAD_Y = 6;
      private final String key;
      private final Object arg;
      private List<String> lines = List.of();
      private boolean centred;

      public TextLine(String key, Object arg) {
         this.key = key;
         this.arg = arg;
      }

      public Page.TextLine centred(boolean centred) {
         this.centred = centred;
         return this;
      }

      public String text() {
         return this.lines.isEmpty() ? "" : String.join(" ", this.lines);
      }

      public int layout(UiContext ctx, int x, int y, int width) {
         String text = this.arg == null ? ctx.tr(this.key) : ctx.tr(this.key, this.arg);
         this.lines = ctx.wrap(text, Math.max(1, width - 16));
         int height = 12 + this.lines.size() * 10 - 1;
         this.setBounds(x, y, width, height);
         return height;
      }

      @Override
      public int textBottom() {
         return this.lines.isEmpty() ? this.y : this.y + 6 + (this.lines.size() - 1) * 10 + 9;
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
         for (int i = 0; i < this.lines.size(); i++) {
            String line = this.lines.get(i);
            int lx = this.centred ? this.x + (this.w - ctx.textWidth(line)) / 2 : this.x + 8;
            c.text(line, lx, this.y + 6 + i * 10, -8031649, false);
         }
      }
   }

   public static final class TipCard extends Widget {
      private static final int PAD = 6;
      private static final int MARGIN_Y = 4;
      private final String key;
      private List<String> lines = List.of();

      public TipCard(String key) {
         this.key = key;
      }

      public int layout(UiContext ctx, int x, int y, int width) {
         int inner = Math.max(1, width - 16 - 12 - 8 - 4);
         this.lines = ctx.wrap(ctx.tr(this.key), inner);
         int height = 20 + Math.max(1, this.lines.size()) * 10 - 1;
         this.setBounds(x, y, width, height);
         return height;
      }

      @Override
      public int textBottom() {
         return this.y + 4 + 6 + (Math.max(1, this.lines.size()) - 1) * 10 + 9;
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
         int cx = this.x + 8;
         int cy = this.y + 4;
         int cw = this.w - 16;
         int ch = this.h - 8;
         Paint.roundRect(c, cx, cy, cw, ch, 2, 870947358);
         c.fill(cx, cy + 2, cx + 2, cy + ch - 2, -1467874);
         Sprites.draw(c, Sprites.INFO, cx + 6, cy + 6, -14502);
         int tx = cx + 6 + 8 + 4;

         for (int i = 0; i < this.lines.size(); i++) {
            c.text(this.lines.get(i), tx, cy + 6 + i * 10, -4018534, false);
         }
      }
   }

   static final class ToggleModel implements ToggleSwitch.Model {
      private final OptionSpec spec;
      private final Page.Host host;

      ToggleModel(OptionSpec spec, Page.Host host) {
         this.spec = spec;
         this.host = host;
      }

      @Override
      public boolean get() {
         return this.spec.binding().getBoolean();
      }

      @Override
      public void set(boolean on) {
         this.host.session().setBoolean(this.spec, on, this.host.via());
      }
   }
}

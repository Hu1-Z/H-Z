package dev.rilith.swinginglanterns.client.ui;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.ui.addons.AddonCatalog;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Embers;
import dev.rilith.swinginglanterns.client.ui.anim.Tween;
import dev.rilith.swinginglanterns.client.ui.core.Rect;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiInput;
import dev.rilith.swinginglanterns.client.ui.core.UiItem;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.core.UiTexture;
import dev.rilith.swinginglanterns.client.ui.input.FocusChain;
import dev.rilith.swinginglanterns.client.ui.input.PointerCapture;
import dev.rilith.swinginglanterns.client.ui.layout.ScreenLayout;
import dev.rilith.swinginglanterns.client.ui.pages.AddonsPage;
import dev.rilith.swinginglanterns.client.ui.pages.OptionsPage;
import dev.rilith.swinginglanterns.client.ui.pages.Page;
import dev.rilith.swinginglanterns.client.ui.pages.QuickSetupPage;
import dev.rilith.swinginglanterns.client.ui.pages.SearchResultsPage;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewFrame;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewPanel;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewScene;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewWind;
import dev.rilith.swinginglanterns.client.ui.schema.AddonSchema;
import dev.rilith.swinginglanterns.client.ui.schema.ConfigBinding;
import dev.rilith.swinginglanterns.client.ui.schema.OptionSpec;
import dev.rilith.swinginglanterns.client.ui.schema.PageId;
import dev.rilith.swinginglanterns.client.ui.schema.SettingsSchema;
import dev.rilith.swinginglanterns.client.ui.state.EditSession;
import dev.rilith.swinginglanterns.client.ui.state.UiStateStore;
import dev.rilith.swinginglanterns.client.ui.state.UndoStack;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import dev.rilith.swinginglanterns.client.ui.widget.HeaderLanterns;
import dev.rilith.swinginglanterns.client.ui.widget.ModalLayer;
import dev.rilith.swinginglanterns.client.ui.widget.NavBar;
import dev.rilith.swinginglanterns.client.ui.widget.OptionRow;
import dev.rilith.swinginglanterns.client.ui.widget.SearchField;
import dev.rilith.swinginglanterns.client.ui.widget.SliderControl;
import dev.rilith.swinginglanterns.client.ui.widget.Toasts;
import dev.rilith.swinginglanterns.client.ui.widget.TooltipLayer;
import dev.rilith.swinginglanterns.client.ui.widget.UiButton;
import dev.rilith.swinginglanterns.client.ui.widget.UiContext;
import dev.rilith.swinginglanterns.client.ui.widget.Widget;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.preset.Preset;
import dev.rilith.swinginglanterns.config.preset.PresetFamily;
import dev.rilith.swinginglanterns.config.preset.Presets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;

public final class SettingsApp implements UiInput {
   public static final String KEY_DONE = "gui.swinginglanterns.done";
   public static final String KEY_CANCEL = "gui.swinginglanterns.cancel";
   public static final String KEY_CANCEL_CONFIRM = "gui.swinginglanterns.cancel.confirm";
   public static final String KEY_CANCEL_CONFIRM_ONE = "gui.swinginglanterns.cancel.confirm.one";
   public static final String KEY_UNDO = "gui.swinginglanterns.undo";
   public static final String KEY_UNDO_STEP = "gui.swinginglanterns.undo.step";
   public static final String KEY_REDO = "gui.swinginglanterns.redo";
   public static final String KEY_REDO_STEP = "gui.swinginglanterns.redo.step";
   public static final String KEY_STATUS_CLEAN = "gui.swinginglanterns.status.clean";
   public static final String KEY_STATUS_DIRTY = "gui.swinginglanterns.status.dirty";
   public static final String KEY_STATUS_DIRTY_ONE = "gui.swinginglanterns.status.dirty.one";
   public static final String KEY_RESET_PAGE_TITLE = "gui.swinginglanterns.reset.page.title";
   public static final String KEY_RESET_PAGE_BODY = "gui.swinginglanterns.reset.page.body";
   public static final String KEY_RESET_ALL_TITLE = "gui.swinginglanterns.reset.all.title";
   public static final String KEY_RESET_ALL_BODY = "gui.swinginglanterns.reset.all.body";
   public static final String KEY_TOAST_RESET = "gui.swinginglanterns.toast.reset";
   public static final String KEY_TOAST_UNDO = "gui.swinginglanterns.toast.undo";
   public static final String KEY_TOAST_PRESET = "gui.swinginglanterns.toast.preset";
   public static final String KEY_TOAST_SAVED = "gui.swinginglanterns.toast.saved";
   public static final String KEY_TOAST_SAVE_FAILED = "gui.swinginglanterns.toast.save_failed";
   public static final String KEY_TOO_SMALL = "gui.swinginglanterns.too_small";
   public static final String KEY_ERROR = "gui.swinginglanterns.error";
   public static final String KEY_PREVIEW_SHOW = "gui.swinginglanterns.preview.show";
   public static final String KEY_PREVIEW_HIDE = "gui.swinginglanterns.preview.hide";
   public static final long PEEK_MS = 2000L;
   public static final int BADGE_POLL_TICKS = 20;
   private static final int ERROR_CARD_W = 220;
   private static final int CARD_PAD = 8;
   private static final int STATUS_DOT = 4;
   private static final int STATUS_DOT_GAP = 4;
   private static final float LOGO_GLOW_LO = 0.18F;
   private static final float LOGO_GLOW_HI = 0.32F;
   private static final int LOGO_DROP_PX = 6;
   private static final int NARROW_FOOTER_W = 480;
   private static final int NARROW_FOOTER_PAD_X = 4;
   private final UiPlatform platform;
   private final UiContext ctx;
   private final UiStateStore store;
   private final SettingsSchema schema;
   private final AddonSchema addonSchema;
   private final AddonCatalog catalog;
   private final EditSession session;
   private final SettingsApp.Host host = new SettingsApp.Host();
   private final SettingsApp.GuardedCanvas guard = new SettingsApp.GuardedCanvas();
   private final EnumMap<PageId, Page> pages = new EnumMap<>(PageId.class);
   private final List<PageId> pageOrder;
   private final SearchResultsPage searchPage;
   private Page current;
   private PageId currentId;
   private boolean searchActive;
   private final NavBar nav;
   private final SearchField search = new SearchField();
   private final UiButton eye;
   private final HeaderLanterns lanterns;
   private final PreviewPanel preview;
   private final UiButton undo;
   private final UiButton redo;
   private final UiButton cancel;
   private final UiButton done;
   private final UiButton smallDone;
   private final UiButton errorDone;
   private final ModalLayer modal = new ModalLayer();
   private final Toasts toasts = new Toasts();
   private final TooltipLayer tooltip = new TooltipLayer();
   private final Embers embers = new Embers(99538857);
   private int width = -1;
   private int height = -1;
   private int guiScale = -1;
   private boolean layoutDirty = true;
   private boolean contentDirty;
   private int layoutEpoch = Integer.MIN_VALUE;
   private ScreenLayout layout;
   private boolean collapsed;
   private boolean stripPinned;
   private final String versionText;
   private String pendingFocusAddon;
   private EditSession.Via via = EditSession.Via.POINTER;
   private boolean finished;
   private boolean openingChild;
   private boolean crashed;
   private Throwable failure;
   private boolean introStarted;
   private long peekUntil = Long.MIN_VALUE;
   private int seenRevision;
   private int ticks;
   private final LanternConfig scratch = new LanternConfig();
   private UndoStack.Entry toastStep;
   private boolean cancelArmed;
   private long cancelArmedAt;
   private final Tween cancelWiden = new Tween(0.0F);
   private int cancelLabelCount = -1;
   private int cancelLabelEpoch = Integer.MIN_VALUE;
   private int cancelBaseX;
   private int cancelBaseW;
   private int cancelRestW;
   private int cancelRestPad = -1;
   private int cancelRestEpoch = Integer.MIN_VALUE;
   private int chromeEpoch = Integer.MIN_VALUE;
   private String statusText = "";
   private int statusCount = -1;
   private int statusEpoch = Integer.MIN_VALUE;
   private UndoStack.Label undoTipFor;
   private UndoStack.Label redoTipFor;
   private int tipEpoch = Integer.MIN_VALUE;
   private boolean undoTipSet;
   private boolean redoTipSet;
   private List<String> smallLines = List.of();
   private List<String> errorLines = List.of();
   private int eyeTipPinned = -1;
   private int eyeTipEpoch = Integer.MIN_VALUE;
   private int errorEpoch = Integer.MIN_VALUE;
   private final Tween logoDrop = new Tween(1.0F);
   private final Tween slide = new Tween(1.0F);
   private int slideDirection = 1;
   private float logoFlicker = 1.0F;
   private long nextFlickerMs;
   private int flickerSeed = 795556893;

   public SettingsApp(UiPlatform platform, PageId initialPage, UiStateStore store) {
      this(platform, initialPage, store, SettingsApp.Environment.live());
   }

   public SettingsApp(UiPlatform platform, PageId initialPage, UiStateStore store, SettingsApp.Environment environment) {
      this.platform = Objects.requireNonNull(platform, "platform");
      SettingsApp.Environment env = environment != null ? environment : SettingsApp.Environment.live();
      this.ctx = new UiContext(platform);
      this.store = store != null ? store : UiStateStore.atDefaultPath();
      this.store.load();
      this.schema = env.schema != null ? env.schema : SettingsSchema.standard();
      this.addonSchema = env.addons != null ? env.addons : AddonSchema.forRegistered();
      this.catalog = (env.catalog != null ? env.catalog : AddonCatalog::live).get();
      this.session = new EditSession(platform, this.schema, this.addonSchema, env.saver);
      this.versionText = env.versionText;
      this.seenRevision = this.session.revision();
      this.preview = new PreviewPanel(this.store, ConfigBinding::config, env.scene != null ? env.scene : new PreviewScene(), env.signRandom);
      this.preview.setOnCollapseToggle(() -> {
         this.collapsed = this.preview.collapsed();
         this.layoutDirty = true;
      });
      this.preview.setOnOpenAddons(() -> this.host.openAddonsPage(null));
      final boolean offersAddons = this.schema.features().addonsUi();
      this.preview.setPromotion(offersAddons);
      List<PageId> order = new ArrayList<>(this.schema.pages());
      if (!offersAddons && !this.catalog.anyInstalled()) {
         order.remove(PageId.ADDONS);
      }

      this.pageOrder = List.copyOf(order);
      List<NavBar.Item> items = new ArrayList<>();

      for (PageId id : this.pageOrder) {
         Page page = id == PageId.QUICK ? new QuickSetupPage(this.host) : (id == PageId.ADDONS ? new AddonsPage(this.host) : new OptionsPage(this.host, id));
         page.setOnReset(this::askResetPage);
         this.pages.put(id, page);
         items.add(new NavBar.Item(id.id(), id.titleKey(), id.icon()));
      }

      this.searchPage = new SearchResultsPage(this.host);
      this.nav = new NavBar(items, (index, item) -> this.switchTo(this.pageOrder.get(index), true));
      this.nav.setReselectListener((index, item) -> {
         if (this.searchActive) {
            this.ctx.playClick();
            this.switchTo(this.pageOrder.get(index), true);
         }
      });
      this.nav
         .setStatus(
            new NavBar.Status() {
               @Override
               public boolean unsaved(int index) {
                  return SettingsApp.this.session.dirtyCount(SettingsApp.this.pageOrder.get(index)) > 0;
               }

               @Override
               public boolean attention(int index) {
                  return SettingsApp.this.pageOrder.get(index) == PageId.ADDONS
                     && offersAddons
                     && SettingsApp.this.catalog.anyOfficialMissing()
                     && !SettingsApp.this.store.addonsSeen();
               }
            }
         );
      this.nav.setResetAll(this::askResetAll);
      this.search.setListener(this::searchChanged);
      this.eye = UiButton.icon(Sprites.EYE, this::toggleStrip);
      this.lanterns = new HeaderLanterns(new SettingsApp.HeaderWind());
      this.undo = UiButton.icon(Sprites.UNDO, this::undo);
      this.redo = UiButton.icon(Sprites.REDO, this::redo);
      this.cancel = UiButton.of(UiButton.Variant.SECONDARY, "gui.swinginglanterns.cancel", this::cancelClicked);
      this.done = UiButton.of(UiButton.Variant.PRIMARY, "gui.swinginglanterns.done", this::done);
      this.smallDone = UiButton.of(UiButton.Variant.PRIMARY, "gui.swinginglanterns.done", this::done);
      this.errorDone = UiButton.of(UiButton.Variant.PRIMARY, "gui.swinginglanterns.done", this::closeAfterError);
      this.ctx.focus().setListener(this::focusChanged);
      PageId start = initialPage != null && this.pages.containsKey(initialPage) ? initialPage : this.pageOrder.get(0);
      this.currentId = start;
      this.current = this.pages.get(start);
      this.nav.select(this.pageOrder.indexOf(start));
      this.preview.setPage(this.current.previewPage());
      if (start == PageId.ADDONS) {
         this.store.markAddonsSeen();
      }
   }

   public static SettingsApp forPage(UiPlatform platform, String pageId, UiStateStore store) {
      return new SettingsApp(platform, PageId.byId(pageId), store);
   }

   public void onInit() {
      this.openingChild = false;
      this.layoutDirty = true;
   }

   public boolean isOpeningChild() {
      return this.openingChild;
   }

   public void markOpeningChild() {
      this.openingChild = true;
   }

   public boolean wantsTextInput() {
      if (!this.crashed && !this.finished) {
         Widget focused = this.ctx.focus().focused();
         return focused != null && focused.isVisible() && focused.wantsTextInput();
      } else {
         return false;
      }
   }

   public boolean onClose() {
      if (this.finished) {
         return true;
      }

      try {
         return this.saveAndFinish();
      } catch (RuntimeException | LinkageError failure) {
         this.crash(failure);
         return true;
      }
   }

   public void onRemoved() {
      this.onRemoved(this.openingChild);
   }

   public void onRemoved(boolean openingChild) {
      if (!openingChild && !this.openingChild) {
         if (!this.finished) {
            try {
               this.finished = true;
               this.session.finish();
               EditSession.SaveResult result = this.session.save();
               if (!result.ok()) {
                  SwingingLanterns.LOGGER.warn("Swinging Lanterns settings could not be saved when the screen closed");
               }
            } catch (RuntimeException | LinkageError failure) {
               SwingingLanterns.LOGGER.error("Swinging Lanterns settings could not be saved when the screen closed", failure);
            }

            this.store.save();
         }

         try {
            this.preview.scene().release();
         } catch (RuntimeException | LinkageError var3) {
         }
      }
   }

   public boolean isFinished() {
      return this.finished;
   }

   public void resetToDefaults() {
      this.session.beginEvent();

      try {
         this.current.prepareRoll();
         this.session.resetEverything();
      } finally {
         this.session.endEvent();
      }
   }

   public void undoChanges() {
      this.session.beginEvent();

      try {
         this.current.prepareRoll();
         this.session.revertToOpened();
      } finally {
         this.session.endEvent();
      }
   }

   public void cyclePage() {
      this.cyclePage(1);
   }

   public boolean openPage(String pageId) {
      PageId id = PageId.byId(pageId);
      if (id != null && this.pages.containsKey(id)) {
         this.switchTo(id, false);
         return true;
      } else {
         return false;
      }
   }

   public void focusAddon(String modId) {
      if (this.layout != null && !this.layoutDirty && !this.layout.tooSmall()) {
         this.pendingFocusAddon = null;
         this.host.openAddonsPage(modId);
      } else {
         this.pendingFocusAddon = modId;
         this.host.openAddonsPage(null);
      }
   }

   public EditSession session() {
      return this.session;
   }

   public UiContext context() {
      return this.ctx;
   }

   public UiStateStore store() {
      return this.store;
   }

   public ScreenLayout screenLayout() {
      return this.layout;
   }

   public PageId currentPageId() {
      return this.currentId;
   }

   public Page currentPage() {
      return this.current;
   }

   public Page page(PageId id) {
      return this.pages.get(id);
   }

   public SearchResultsPage searchPage() {
      return this.searchPage;
   }

   public boolean searching() {
      return this.searchActive;
   }

   public NavBar nav() {
      return this.nav;
   }

   public SearchField searchField() {
      return this.search;
   }

   public UiButton eyeButton() {
      return this.eye;
   }

   public PreviewPanel preview() {
      return this.preview;
   }

   public ModalLayer modal() {
      return this.modal;
   }

   public Toasts toasts() {
      return this.toasts;
   }

   public UiButton undoButton() {
      return this.undo;
   }

   public UiButton redoButton() {
      return this.redo;
   }

   public UiButton cancelButton() {
      return this.cancel;
   }

   public UiButton doneButton() {
      return this.done;
   }

   public UiButton tooSmallDoneButton() {
      return this.smallDone;
   }

   public UiButton errorDoneButton() {
      return this.errorDone;
   }

   public HeaderLanterns headerLanterns() {
      return this.lanterns;
   }

   public boolean crashed() {
      return this.crashed;
   }

   public Throwable failure() {
      return this.failure;
   }

   public boolean cancelArmed() {
      return this.cancelArmed;
   }

   public boolean stripPinned() {
      return this.stripPinned;
   }

   public boolean previewShown() {
      return this.layout != null && !this.layout.tooSmall() ? this.layout.previewMode() != ScreenLayout.Preview.PEEK || this.peeking() : false;
   }

   @Override
   public void layout(int width, int height) {
      this.width = width;
      this.height = height;
      this.layoutDirty = true;
   }

   @Override
   public void render(UiCanvas canvas, int mouseX, int mouseY) {
      this.guard.begin(canvas);
      boolean threw = false;

      try {
         this.renderFrame(this.guard, mouseX, mouseY);
      } catch (RuntimeException | LinkageError failure) {
         threw = true;
         this.crash(failure);
         this.guard.unwind();

         try {
            this.ctx.beginFrame(this.guard, mouseX, mouseY);
            this.renderError(this.guard);
            this.ctx.endFrame(this.guard);
         } catch (RuntimeException | LinkageError again) {
            this.guard.unwind();
         }
      } finally {
         this.guard.end(threw);
      }
   }

   public int unbalancedFrames() {
      return this.guard.unbalancedFrames();
   }

   @Override
   public void tick() {
      try {
         this.session.tick();
         if (this.crashed) {
            return;
         }

         this.preview.gameTick();
         if (++this.ticks % 20 == 0) {
            for (Page page : this.pages.values()) {
               page.slowTick(this.platform);
            }

            if (this.searchActive) {
               this.searchPage.slowTick(this.platform);
            }
         }
      } catch (RuntimeException | LinkageError failure) {
         this.crash(failure);
      }
   }

   @Override
   public boolean mouseDown(double x, double y, int button) {
      this.ctx.beginEvent(x, y, true);
      this.via = EditSession.Via.POINTER;
      this.session.beginEvent();

      try {
         return this.routeMouseDown(x, y, button);
      } catch (RuntimeException | LinkageError failure) {
         this.crash(failure);
         return true;
      } finally {
         this.endEvent();
      }
   }

   @Override
   public boolean mouseUp(double x, double y, int button) {
      this.ctx.beginEvent(x, y, false);
      this.via = EditSession.Via.POINTER;
      this.session.beginEvent();

      try {
         PointerCapture pointer = this.ctx.pointer();
         if (!pointer.active()) {
            return false;
         }

         Widget owner = pointer.owner();
         int ox = (int)Math.round(x - pointer.localX(x));
         int oy = (int)Math.round(y - pointer.localY(y));
         this.ctx.pushOrigin(ox, oy);

         boolean used;
         try {
            used = owner.mouseUp(pointer.localX(x), pointer.localY(y), button, this.ctx);
         } finally {
            this.ctx.popOrigin();
         }

         if (pointer.owner() == owner) {
            pointer.end();
         }

         return used;
      } catch (RuntimeException | LinkageError failure) {
         this.crash(failure);
         return true;
      } finally {
         this.endEvent();
      }
   }

   @Override
   public boolean mouseDrag(double x, double y, int button, double dx, double dy) {
      this.ctx.beginEvent(x, y, false);
      this.via = EditSession.Via.POINTER;
      this.session.beginEvent();

      try {
         PointerCapture pointer = this.ctx.pointer();
         if (!pointer.active()) {
            return false;
         }

         Widget owner = pointer.owner();
         this.ctx.pushOrigin((int)Math.round(x - pointer.localX(x)), (int)Math.round(y - pointer.localY(y)));

         try {
            return owner.mouseDrag(pointer.localX(x), pointer.localY(y), button, dx, dy, this.ctx);
         } finally {
            this.ctx.popOrigin();
         }
      } catch (RuntimeException | LinkageError failure) {
         this.crash(failure);
         return true;
      } finally {
         this.endEvent();
      }
   }

   @Override
   public boolean scroll(double x, double y, double dx, double dy) {
      this.ctx.beginEvent(x, y, false);

      try {
         if (this.crashed || this.layout == null || this.layout.tooSmall()) {
            return false;
         } else if (this.modal.isOpen()) {
            return this.modal.scroll(x, y, dx, dy, this.ctx);
         } else {
            return this.previewShown() && this.preview.scroll(x, y, dx, dy, this.ctx) ? true : this.current.scroll(x, y, dx, dy, this.ctx);
         }
      } catch (RuntimeException | LinkageError failure) {
         this.crash(failure);
         return true;
      }
   }

   @Override
   public boolean key(int key, int mods) {
      this.ctx.beginKeyEvent();
      this.via = EditSession.Via.KEYBOARD;
      this.session.beginEvent();

      try {
         return this.routeKey(key, mods);
      } catch (RuntimeException | LinkageError failure) {
         this.crash(failure);
         return true;
      } finally {
         this.endEvent();
         this.via = EditSession.Via.POINTER;
      }
   }

   @Override
   public boolean charTyped(int codepoint) {
      this.ctx.beginKeyEvent();
      this.via = EditSession.Via.KEYBOARD;
      this.session.beginEvent();

      try {
         if (this.crashed || this.layout == null || this.layout.tooSmall()) {
            return false;
         } else if (this.modal.isOpen()) {
            return this.modal.charTyped(codepoint, this.ctx);
         } else {
            Widget focused = this.ctx.focus().focused();
            if (focused != null && focused.isVisible() && focused.charTyped(codepoint, this.ctx)) {
               return true;
            } else if (!this.ctx.focus().textInputFocused() && SearchField.isSlashShortcut(codepoint)) {
               this.focusSearch();
               return true;
            } else {
               return false;
            }
         }
      } catch (RuntimeException | LinkageError failure) {
         this.crash(failure);
         return true;
      } finally {
         this.endEvent();
         this.via = EditSession.Via.POINTER;
      }
   }

   private void endEvent() {
      try {
         this.session.endEvent();
         this.dropStaleToastStep();
      } catch (RuntimeException | LinkageError failure) {
         this.crash(failure);
      }

      if (this.contentDirty && this.layout != null && !this.layoutDirty && !this.crashed) {
         this.relayoutContent();
      }
   }

   private boolean routeMouseDown(double x, double y, int button) {
      if (this.crashed) {
         return this.errorDone.mouseDown(x, y, button, this.ctx);
      } else if (this.layout == null) {
         return false;
      } else if (this.layout.tooSmall()) {
         return this.smallDone.mouseDown(x, y, button, this.ctx);
      } else if (this.modal.isOpen()) {
         return this.modal.mouseDown(x, y, button, this.ctx);
      } else {
         this.blurTextInputOnMiss(x, y);
         if (this.toasts.mouseDown(x, y, button, this.ctx)) {
            return true;
         } else if (this.search.mouseDown(x, y, button, this.ctx)) {
            return true;
         } else if (this.eye.isVisible() && this.eye.mouseDown(x, y, button, this.ctx)) {
            return true;
         } else if (button == 0 && this.layout.logo().contains(x, y)) {
            this.preview.gust();
            this.ctx.play(UiSound.LOGO);
            return true;
         } else if (this.lanterns.isVisible() && this.lanterns.mouseDown(x, y, button, this.ctx)) {
            return true;
         } else if (this.nav.mouseDown(x, y, button, this.ctx)) {
            return true;
         } else if (this.previewShown() && this.preview.mouseDown(x, y, button, this.ctx)) {
            return true;
         } else if (this.current.mouseDown(x, y, button, this.ctx)) {
            return true;
         } else if (this.undo.mouseDown(x, y, button, this.ctx) || this.redo.mouseDown(x, y, button, this.ctx)) {
            return true;
         } else {
            return this.cancel.isVisible() && this.cancel.mouseDown(x, y, button, this.ctx) ? true : this.done.mouseDown(x, y, button, this.ctx);
         }
      }
   }

   private void blurTextInputOnMiss(double x, double y) {
      Widget focused = this.ctx.focus().focused();
      if (focused != null && focused.wantsTextInput()) {
         boolean inList = this.current.scrollView().contains(x, y);
         boolean onSearch = focused == this.search && this.search.contains(x, y);
         if (!inList && !onSearch) {
            this.ctx.focus().blur();
         }
      }
   }

   private boolean routeKey(int key, int mods) {
      if (this.crashed) {
         if (key == 256 || UiKeys.activate(key)) {
            this.closeAfterError();
         }

         return true;
      } else if (this.layout != null && this.layout.tooSmall()) {
         if (key == 256 || UiKeys.enter(key)) {
            this.done();
         }

         return true;
      } else {
         if (this.modal.isOpen()) {
            return this.modal.key(key, mods, this.ctx);
         }

         if (key == 256) {
            this.escape();
            return true;
         }

         FocusChain focus = this.ctx.focus();
         Widget focused = focus.focused();
         if (focused == this.search && this.searchActive && key == 264) {
            Widget first = this.current.firstListStop();
            if (first != null) {
               focus.focus(first, true);
            }

            return true;
         } else {
            if (focused != null && focused.isVisible() && focused.key(key, mods, this.ctx)) {
               return true;
            }

            if (focus.handleKey(key, mods)) {
               return true;
            }

            boolean ctrl = UiKeys.ctrl(mods);
            if (ctrl) {
               if (key == 90) {
                  if (UiKeys.shift(mods)) {
                     this.redo();
                  } else {
                     this.undo();
                  }

                  return true;
               } else if (key == 89) {
                  this.redo();
                  return true;
               } else if (key == 83) {
                  this.saveNow();
                  return true;
               } else if (key == 258) {
                  this.cyclePage(UiKeys.shift(mods) ? -1 : 1);
                  return true;
               } else if (SearchField.isFocusShortcut(key, mods)) {
                  this.focusSearch();
                  return true;
               } else {
                  return false;
               }
            } else if (key != 266 && key != 267) {
               if ((key == 265 || key == 264) && focused != null && this.current.ownsListWidget(focused)) {
                  Widget next = this.current.adjacentListStop(focused, key == 265 ? -1 : 1);
                  if (next != null) {
                     focus.focus(next, true);
                  }

                  return true;
               } else {
                  if (UiKeys.alt(mods) || focus.textInputFocused()) {
                     return false;
                  }

                  if (key == 71) {
                     this.preview.gust();
                     return true;
                  }

                  if (key != 80) {
                     return false;
                  }

                  if (this.layout != null && this.layout.compact()) {
                     this.toggleStrip();
                  } else {
                     this.preview.setCollapsed(!this.preview.collapsed());
                     this.collapsed = this.preview.collapsed();
                     this.layoutDirty = true;
                  }

                  return true;
               }
            } else {
               return this.current.scrollView().key(key, mods, this.ctx);
            }
         }
      }
   }

   private void escape() {
      Widget focused = this.ctx.focus().focused();
      if (focused instanceof OptionRow row && row.isEditing()) {
         row.key(256, 0, this.ctx);
      } else if (focused instanceof SliderControl slider && slider.isEditing()) {
         slider.key(256, 0, this.ctx);
      } else {
         PointerCapture pointer = this.ctx.pointer();
         if (pointer.active() && pointer.owner() instanceof SliderControl) {
            pointer.cancel(this.ctx);
         } else if (!this.search.escape(this.ctx)) {
            if (this.stripPinned && this.layout != null && this.layout.compact()) {
               this.stripPinned = false;
               this.layoutDirty = true;
            } else {
               this.done();
            }
         }
      }
   }

   private void done() {
      if (!this.finished) {
         if (this.saveAndFinish()) {
            this.platform.close();
         }
      }
   }

   private boolean saveAndFinish() {
      this.session.finish();
      EditSession.SaveResult result = this.session.save();
      this.store.save();
      if (!result.ok()) {
         this.showToast(this.ctx.tr("gui.swinginglanterns.toast.save_failed"));
         return false;
      } else {
         this.finished = true;
         return true;
      }
   }

   private void saveNow() {
      EditSession.SaveResult result = this.session.save();
      this.store.save();
      this.showToast(this.ctx.tr(result.ok() ? "gui.swinginglanterns.toast.saved" : "gui.swinginglanterns.toast.save_failed"));
   }

   private void saveBeforeChild() {
      EditSession.SaveResult result = this.session.save();
      this.store.save();
      if (!result.ok()) {
         this.showToast(this.ctx.tr("gui.swinginglanterns.toast.save_failed"));
      }
   }

   private void cancelClicked() {
      if (this.session.isDirty()) {
         long now = this.platform.millis();
         if (this.cancelArmed && now - this.cancelArmedAt <= 3000L) {
            this.finished = true;
            this.session.discard();
            this.store.save();
            this.platform.close();
         } else {
            this.cancelArmed = true;
            this.cancelArmedAt = now;
            this.cancelLabelCount = -1;
            this.cancelWiden.retarget(1.0F, this.ctx.now(), this.ctx.reducedMotion() ? 0.0F : 120.0F, Easing.OUT_CUBIC);
         }
      }
   }

   private void disarmCancel() {
      if (this.cancelArmed) {
         this.cancelArmed = false;
         this.cancelLabelCount = -1;
         this.cancelWiden.retarget(0.0F, this.ctx.now(), this.ctx.reducedMotion() ? 0.0F : 120.0F, Easing.OUT_CUBIC);
      }
   }

   private void undo() {
      if (this.session.canUndo()) {
         this.current.prepareRoll();
         this.session.undo();
      }
   }

   private void redo() {
      if (this.session.canRedo()) {
         this.current.prepareRoll();
         this.session.redo();
      }
   }

   private void askResetPage() {
      if (this.current.id() != null) {
         PageId id = this.current.id();
         this.host.hoverPreset(null);
         this.modal
            .open(
               this.ctx,
               this.ctx.tr("gui.swinginglanterns.reset.page.title", this.ctx.tr(id.titleKey())),
               this.ctx.tr("gui.swinginglanterns.reset.page.body"),
               () -> {
                  this.current.prepareRoll();
                  if (this.session.resetPage(id)) {
                     this.current.glowChanged(this.ctx);
                     this.toastWithUndo(this.ctx.tr("gui.swinginglanterns.toast.reset"));
                  }
               }
            );
      }
   }

   private void askResetAll() {
      this.host.hoverPreset(null);
      this.modal.open(this.ctx, this.ctx.tr("gui.swinginglanterns.reset.all.title"), this.ctx.tr("gui.swinginglanterns.reset.all.body"), () -> {
         this.current.prepareRoll();
         if (this.session.resetEverything()) {
            this.current.glowChanged(this.ctx);
            this.toastWithUndo(this.ctx.tr("gui.swinginglanterns.toast.reset"));
         }
      });
   }

   private void toastWithUndo(String message) {
      this.toastStep = this.session.latestStep();
      this.toasts.show(message, this.ctx.tr("gui.swinginglanterns.toast.undo"), this::undoToastStep);
   }

   private void showToast(String message) {
      this.toastStep = null;
      this.toasts.show(message);
   }

   private void undoToastStep() {
      UndoStack.Entry step = this.toastStep;
      this.toastStep = null;
      if (this.session.isLatestStep(step)) {
         this.undo();
      }
   }

   private void dropStaleToastStep() {
      if (this.toastStep != null && !this.session.isLatestStep(this.toastStep)) {
         this.toastStep = null;
         if (this.toasts.actionLabel() != null) {
            this.toasts.dismiss();
         }
      }
   }

   private void toggleStrip() {
      this.stripPinned = !this.stripPinned;
      this.layoutDirty = true;
      this.ctx.playClick();
   }

   private void focusSearch() {
      this.ctx.focus().focus(this.search, true);
      this.search.key(70, 2, this.ctx);
   }

   private void cyclePage(int direction) {
      int index = this.pageOrder.indexOf(this.currentId);
      int next = Math.floorMod(index + direction, this.pageOrder.size());
      this.switchTo(this.pageOrder.get(next), false);
   }

   private void switchTo(PageId id, boolean fromNav) {
      Page next = this.pages.get(id);
      if (next != null) {
         if (this.searchActive) {
            this.searchActive = false;
            this.search.setText("", false, this.ctx);
         } else if (next == this.current) {
            return;
         }

         int direction = this.pageOrder.indexOf(id) >= this.pageOrder.indexOf(this.currentId) ? 1 : -1;
         this.current.onHide(this.ctx);
         this.preview.clearHoverPreview(this.ctx);
         this.currentId = id;
         this.current = next;
         if (!fromNav) {
            this.nav.select(this.pageOrder.indexOf(id));
         }

         if (this.layout != null && !this.layout.tooSmall() && next.needsLayout(this.layout)) {
            next.layout(this.ctx, this.layout);
         }

         next.onShow(this.ctx);
         this.preview.setPage(next.previewPage());
         if (id == PageId.ADDONS) {
            this.store.markAddonsSeen();
         }

         this.startSlide(direction);
         this.rebuildFocus();
      }
   }

   private void startSlide(int direction) {
      this.slideDirection = direction;
      if (this.ctx.reducedMotion()) {
         this.slide.snap(1.0F);
      } else {
         this.slide.start(0.0F, 1.0F, this.ctx.now(), 160.0F, Easing.OUT_CUBIC);
      }
   }

   private void searchChanged(String query) {
      boolean empty = query == null || query.trim().isEmpty();
      if (empty) {
         if (this.searchActive) {
            this.searchActive = false;
            this.searchPage.onHide(this.ctx);
            this.current = this.pages.get(this.currentId);
            if (this.layout != null && !this.layout.tooSmall() && this.current.needsLayout(this.layout)) {
               this.current.layout(this.ctx, this.layout);
            }

            this.current.onShow(this.ctx);
            this.preview.setPage(this.current.previewPage());
            this.rebuildFocus();
         }
      } else {
         this.searchPage.setQuery(query, this.ctx);
         if (!this.searchActive) {
            this.current.onHide(this.ctx);
            this.preview.clearHoverPreview(this.ctx);
            this.searchActive = true;
            this.current = this.searchPage;
            this.searchPage.onShow(this.ctx);
            this.preview.setPage(PreviewPanel.Page.OTHER);
         }

         if (this.layout != null && !this.layout.tooSmall()) {
            this.searchPage.scrollView().scrollTo(0.0F, false);
            this.searchPage.layout(this.ctx, this.layout);
         }

         this.rebuildFocus();
      }
   }

   private void closeAfterError() {
      if (!this.finished) {
         this.finished = true;

         try {
            this.session.finish();
            this.session.save();
         } catch (RuntimeException | LinkageError failure) {
            SwingingLanterns.LOGGER.error("Swinging Lanterns settings could not be saved after the screen's error", failure);
         }

         this.store.save();
      }

      this.platform.close();
   }

   private void crash(Throwable failure) {
      if (!this.crashed) {
         this.crashed = true;
         this.failure = failure;
         SwingingLanterns.LOGGER.error("The Swinging Lanterns settings screen hit an error; showing the safe panel", failure);
      }

      try {
         this.modal.close();
         this.ctx.pointer().end();
         FocusChain focus = this.ctx.focus();
         focus.release();
         focus.clear();
         focus.add(this.errorDone);
         focus.validate();
      } catch (RuntimeException | LinkageError var3) {
      }
   }

   private void doLayout(UiCanvas c) {
      this.width = c.width();
      this.height = c.height();
      this.guiScale = c.guiScale();
      int flags = (this.schema.features().physics() ? 1 : 0) | (this.collapsed ? 2 : 0) | (this.stripPinned ? 4 : 0);
      int versionW = this.versionText.isEmpty() ? 0 : this.ctx.textWidth(this.versionText);
      this.layout = ScreenLayout.compute(this.width, this.height, this.guiScale, 1, flags, this.pageOrder.size(), versionW);
      this.layoutDirty = false;
      this.contentDirty = false;
      this.layoutEpoch = this.ctx.textEpoch();
      this.embers.setArea(this.width, this.height);
      this.modal.setBounds(0, 0, this.width, this.height);
      if (this.layout.tooSmall()) {
         this.modal.close();
         this.smallDone.setBounds(this.layout.tooSmallDone());
         this.smallLines = this.ctx.wrap(this.ctx.tr("gui.swinginglanterns.too_small"), Math.max(1, this.layout.tooSmallText().w()));
         this.rebuildFocus();
      } else {
         this.search.setCompact(this.layout.searchMode() == ScreenLayout.Search.ICON);
         this.placeSearch();
         Rect eyeRect = this.layout.eye();
         this.eye.setVisible(!eyeRect.isEmpty());
         this.eye.setBounds(eyeRect);
         Rect band = this.layout.headerLanterns();
         this.lanterns.setVisible(this.layout.headerLanternCount() > 0);
         this.lanterns.setBounds(band.x(), Math.min(0, this.layout.headerHeight() - 34), Math.min(96, band.w()), 34);
         this.nav.setRail(this.layout.navMode() == ScreenLayout.Nav.RAIL);
         this.nav.setBounds(this.layout.nav());
         this.placePreview(-1.0);
         this.undo.setBounds(this.layout.undo());
         this.redo.setBounds(this.layout.redo());
         int footerPad = this.width < 480 ? 4 : 8;
         this.cancel.padX(footerPad);
         this.done.padX(footerPad);
         this.done.setBounds(this.layout.done());
         Rect cancelRect = this.layout.cancel();
         this.cancelBaseX = cancelRect.x();
         this.cancelBaseW = cancelRect.w();
         this.cancel.setBounds(cancelRect);
         this.cancelLabelCount = -1;
         this.toasts.setBounds(this.layout.content());
         this.current.layout(this.ctx, this.layout);
         this.rebuildFocus();
         if (this.pendingFocusAddon != null) {
            String modId = this.pendingFocusAddon;
            this.pendingFocusAddon = null;
            if (this.currentId == PageId.ADDONS && !this.searchActive) {
               this.host.openAddonsPage(modId);
            }
         }
      }
   }

   private void relayoutContent() {
      this.contentDirty = false;
      this.current.layout(this.ctx, this.layout);
      this.rebuildFocus();
   }

   private void placeSearch() {
      Rect r = this.layout.searchMode() == ScreenLayout.Search.ICON && this.search.isExpanded() ? this.layout.searchExpanded() : this.layout.search();
      if (this.search.x() != r.x() || this.search.y() != r.y() || this.search.width() != r.w() || this.search.height() != r.h()) {
         this.search.setBounds(r);
      }
   }

   private void placePreview(double pointerY) {
      Rect r = switch (this.layout.previewMode()) {
         case COLUMN -> {
            this.preview.setCompact(false);
            this.preview.setCollapsed(false);
            yield this.layout.previewColumn();
         }
         case HANDLE -> {
            this.preview.setCompact(false);
            this.preview.setCollapsed(true);
            yield this.layout.previewHandle();
         }
         case STRIP -> {
            this.preview.setCompact(true);
            this.preview.setCollapsed(false);
            yield this.layout.strip();
         }
         default -> {
            this.preview.setCompact(true);
            this.preview.setCollapsed(false);
            yield this.layout.peekFor(pointerY < 0.0 ? this.layout.scrollViewport().bottom() : pointerY);
         }
      };
      if (this.preview.x() != r.x() || this.preview.y() != r.y() || this.preview.width() != r.w() || this.preview.height() != r.h()) {
         this.preview.setBounds(r);
      }
   }

   private boolean peeking() {
      return this.session.gestureActive() || this.peekUntil != Long.MIN_VALUE && this.ctx.now() < this.peekUntil;
   }

   private void rebuildFocus() {
      FocusChain focus = this.ctx.focus();
      if (!focus.isTrapped()) {
         focus.clear();
         if (this.crashed) {
            focus.add(this.errorDone);
         } else {
            if (this.layout == null) {
               return;
            }

            if (this.layout.tooSmall()) {
               focus.add(this.smallDone);
            } else {
               focus.add(this.search);
               if (this.eye.isVisible()) {
                  focus.add(this.eye);
               }

               focus.add(this.nav);
               focus.add(this.nav.resetAllButton());
               this.current.addFocusTargets(focus);
               if (this.previewShown() && !this.preview.compact()) {
                  List<Widget> tools = this.preview.focusables();

                  for (int i = 0; i < tools.size(); i++) {
                     focus.add(tools.get(i));
                  }
               }

               focus.add(this.undo);
               focus.add(this.redo);
               focus.add(this.cancel);
               focus.add(this.done);
            }
         }

         focus.validate();
      }
   }

   private void focusChanged(Widget previous, Widget now, boolean byKeyboard) {
      if (now != null && byKeyboard) {
         if (this.current.ownsListWidget(now)) {
            this.current.ensureVisible(now);
         }

         this.ctx.narrate(now.narration(this.ctx));
      }
   }

   private void renderFrame(UiCanvas c, int mouseX, int mouseY) {
      this.ctx.beginFrame(c, mouseX, mouseY);
      if (this.crashed) {
         this.renderError(c);
         this.ctx.endFrame(c);
      } else {
         if (this.layoutDirty
            || this.layout == null
            || c.width() != this.width
            || c.height() != this.height
            || c.guiScale() != this.guiScale
            || this.layoutEpoch != this.ctx.textEpoch()) {
            this.doLayout(c);
         } else if (this.contentDirty) {
            this.relayoutContent();
         }

         if (!this.introStarted) {
            this.introStarted = true;
            if (!this.ctx.reducedMotion()) {
               this.logoDrop.start(0.0F, 1.0F, this.ctx.now(), 420.0F, Easing.OUT_BACK);
               this.nav.playIntro(this.ctx);
            }
         }

         this.drawBackground(c);
         if (this.layout.tooSmall()) {
            this.renderTooSmall(c);
            this.drawOverlay(c, false);
            this.ctx.endFrame(c);
         } else {
            this.embers.setEnabled(this.ctx.extrasRun() && this.layout.embers() > 0);
            this.embers.step(this.ctx.dt());
            c.pushClip(0, 0, this.width, this.height);
            this.embers.render(c);
            c.popClip();
            boolean blocked = this.modal.isOpen();
            this.ctx.setHoverBlocked(blocked);
            Rect navRect = this.layout.nav();
            Rect content = this.layout.content();
            Paint.roundPanel(c, navRect.x(), navRect.y(), navRect.w(), navRect.h(), 3, -300083695, -12899037);
            Paint.roundPanel(c, content.x(), content.y(), content.w(), content.h(), 3, -300083695, -12899037);
            this.nav.draw(c, this.ctx);
            this.drawContent(c);
            if (this.session.revision() != this.seenRevision) {
               this.seenRevision = this.session.revision();
               this.peekUntil = this.ctx.now() + 2000L;
               this.dropStaleToastStep();
            }

            if (this.layout.previewMode() == ScreenLayout.Preview.PEEK) {
               this.placePreview(this.ctx.screenMouseY());
            }

            if (this.previewShown()) {
               this.preview.setNotVisibleHint(this.current.hoveredRowHiddenFromPreview());
               if (this.preview.compact()) {
                  Paint.dropShadow(c, this.preview.x(), this.preview.y(), this.preview.width(), this.preview.height(), 3);
               }

               this.preview.draw(c, this.ctx);
            }

            this.drawHeader(c);
            this.drawFooter(c);
            this.drawOverlay(c, blocked);
            this.ctx.endFrame(c);
         }
      }
   }

   private void drawBackground(UiCanvas c) {
      boolean world = this.platform.inWorld();
      c.gradientV(0, 0, this.width, this.height, world ? -938209525 : -267120885, world ? -670431483 : -133560571);
   }

   private void drawContent(UiCanvas c) {
      long now = this.ctx.now();
      boolean sliding = this.slide.running(now);
      if (!sliding) {
         this.current.render(c, this.ctx);
      } else {
         float t = this.slide.value(now);
         int dx = Math.round((1.0F - t) * 10.0F * this.slideDirection);
         Rect content = this.layout.content();
         c.pushClip(content.x(), content.y(), content.right(), content.bottom());
         c.push();
         c.translate(dx, 0.0F);
         this.ctx.pushOrigin(dx, 0);
         c.pushAlpha(t);

         try {
            this.current.render(c, this.ctx);
         } finally {
            c.popAlpha();
            this.ctx.popOrigin();
            c.pop();
            c.popClip();
         }
      }
   }

   private void drawHeader(UiCanvas c) {
      Rect header = this.layout.header();
      long now = this.ctx.now();
      c.pushClip(header.x(), header.y(), header.right(), header.bottom());
      Rect logo = this.layout.logo();
      Sprites.Logo asset = this.layout.logoAsset();
      boolean ambient = this.ctx.ambientMotion();
      if (ambient) {
         if (now >= this.nextFlickerMs) {
            this.logoFlicker = 1.0F + 0.04F * (this.nextRandom() * 2.0F - 1.0F);
            this.nextFlickerMs = now + 90L + (long)(this.nextRandom() * 110.0F);
         }
      } else {
         this.logoFlicker = 1.0F;
      }

      float breath = ambient ? Easing.wave01(now, 4500.0F) : 0.5F;
      float glow = (0.18F + 0.13999999F * breath) * this.logoFlicker;
      int gx = logo.x() - 16;
      int gy = logo.y() - 10;
      Sprites.drawWhole(c, Sprites.GLOW, gx, gy, logo.w() + 32, logo.h() + 20, Theme.withAlpha(1442820935, glow));
      int drop = Math.round((1.0F - this.logoDrop.value(now)) * -6.0F);
      Sprites.drawWhole(c, asset.texture(), logo.x(), logo.y() + drop, logo.w(), logo.h(), -1);
      if (this.ctx.mouseOver(logo.x(), logo.y(), logo.w(), logo.h())) {
         this.ctx.requestCursor(UiCursor.POINTER);
      }

      Rect version = this.layout.version();
      if (!version.isEmpty() && !this.versionText.isEmpty()) {
         c.text(this.ctx.trim(this.versionText, version.w()), version.x(), version.y(), -8031649, false);
      }

      if (this.lanterns.isVisible()) {
         this.lanterns.draw(c, this.ctx);
      }

      c.popClip();
      this.placeSearch();
      this.search.draw(c, this.ctx);
      if (this.eye.isVisible()) {
         if (this.eyeTipPinned != (this.stripPinned ? 1 : 0) || this.eyeTipEpoch != this.ctx.textEpoch()) {
            this.eyeTipPinned = this.stripPinned ? 1 : 0;
            this.eyeTipEpoch = this.ctx.textEpoch();
            this.eye.icon(this.stripPinned ? Sprites.EYE_OFF : Sprites.EYE);
            this.eye.setTooltip(this.ctx.tr(this.stripPinned ? "gui.swinginglanterns.preview.hide" : "gui.swinginglanterns.preview.show"), null);
         }

         this.eye.draw(c, this.ctx);
      }
   }

   private void drawFooter(UiCanvas c) {
      this.translateChrome();
      boolean dirty = this.session.isDirty();
      this.undo.setEnabled(this.session.canUndo());
      this.redo.setEnabled(this.session.canRedo());
      this.refreshHistoryTooltips();
      this.undo.draw(c, this.ctx);
      this.redo.draw(c, this.ctx);
      long wall = this.platform.millis();
      if (this.cancelArmed && (!dirty || wall - this.cancelArmedAt > 3000L)) {
         this.disarmCancel();
      }

      int count = dirty ? this.session.dirtyCount() : 0;
      this.cancel.setVisible(dirty);
      int cancelLeft = this.cancelBaseX;
      if (dirty) {
         if (this.cancelLabelCount != (this.cancelArmed ? count : 0) || this.cancelLabelEpoch != this.ctx.textEpoch()) {
            this.cancelLabelCount = this.cancelArmed ? count : 0;
            this.cancelLabelEpoch = this.ctx.textEpoch();
            if (this.cancelArmed) {
               this.cancel
                  .label(count == 1 ? this.ctx.tr("gui.swinginglanterns.cancel.confirm.one") : this.ctx.tr("gui.swinginglanterns.cancel.confirm", count));
               this.cancel.setVariant(UiButton.Variant.DANGER_CONFIRM);
            } else {
               this.cancel.labelKey("gui.swinginglanterns.cancel");
               this.cancel.setVariant(UiButton.Variant.SECONDARY);
            }
         }

         float widen = this.cancelWiden.value(this.ctx.now());
         Rect status = this.layout.status();
         int maxW = Math.max(this.cancelBaseW, this.cancelBaseX + this.cancelBaseW - status.x());
         int restW = Math.min(maxW, Math.max(this.cancelBaseW, this.cancelRestWidth()));
         int wanted = Math.max(restW, this.cancel.preferredWidth(this.ctx));
         int cw = Math.round(Easing.lerp(restW, Math.min(wanted, maxW), widen));
         int cx = this.cancelBaseX + this.cancelBaseW - cw;
         if (this.cancel.x() != cx || this.cancel.width() != cw) {
            this.cancel.setBounds(cx, this.cancel.y(), cw, this.cancel.height());
         }

         this.cancel.draw(c, this.ctx);
         cancelLeft = cx;
      }

      this.drawStatus(c, dirty, count, cancelLeft);
      this.done.glow(dirty);
      this.done.draw(c, this.ctx);
   }

   private int cancelRestWidth() {
      if (this.cancelRestEpoch != this.ctx.textEpoch() || this.cancelRestPad != this.cancel.padX()) {
         this.cancelRestEpoch = this.ctx.textEpoch();
         this.cancelRestPad = this.cancel.padX();
         this.cancelRestW = 2 * this.cancelRestPad + this.ctx.textWidth(this.ctx.tr("gui.swinginglanterns.cancel"));
      }

      return this.cancelRestW;
   }

   private void drawStatus(UiCanvas c, boolean dirty, int count, int cancelLeft) {
      Rect status = this.layout.status();
      int room = Math.max(0, Math.min(status.right(), cancelLeft - 6) - status.x());
      if (room > 0) {
         boolean text = this.layout.footerStatusText();
         if (this.statusCount != count || this.statusEpoch != this.ctx.textEpoch()) {
            this.statusCount = count;
            this.statusEpoch = this.ctx.textEpoch();
            if (!dirty) {
               this.statusText = text ? this.ctx.tr("gui.swinginglanterns.status.clean") : "";
            } else if (text) {
               this.statusText = count == 1 ? this.ctx.tr("gui.swinginglanterns.status.dirty.one") : this.ctx.tr("gui.swinginglanterns.status.dirty", count);
            } else {
               this.statusText = Integer.toString(count);
            }
         }

         int ty = status.y();
         int tx = status.x();
         if (dirty) {
            float a = this.ctx.ambientMotion() ? Easing.pulse(this.ctx.now(), 1.2F, 0.6F, 1.0F) : 1.0F;
            Paint.dot(c, tx, ty + 2, 4, Theme.mulAlpha(-1467874, a));
            tx += 8;
            room -= 8;
         }

         if (room > 0 && !this.statusText.isEmpty()) {
            c.text(this.ctx.trim(this.statusText, room), tx, ty, dirty ? -4018534 : -8031649, false);
         }
      }
   }

   private void refreshHistoryTooltips() {
      UndoStack.Label undoLabel = this.session.undoLabel();
      UndoStack.Label redoLabel = this.session.redoLabel();
      boolean epoch = this.tipEpoch != this.ctx.textEpoch();
      if (epoch || undoLabel != this.undoTipFor || !this.undoTipSet) {
         this.undoTipFor = undoLabel;
         this.undoTipSet = true;
         this.undo
            .setTooltip(
               this.ctx.tr("gui.swinginglanterns.undo"),
               undoLabel == null ? null : this.ctx.tr("gui.swinginglanterns.undo.step", undoLabel.text(this.platform))
            );
      }

      if (epoch || redoLabel != this.redoTipFor || !this.redoTipSet) {
         this.redoTipFor = redoLabel;
         this.redoTipSet = true;
         this.redo
            .setTooltip(
               this.ctx.tr("gui.swinginglanterns.redo"),
               redoLabel == null ? null : this.ctx.tr("gui.swinginglanterns.redo.step", redoLabel.text(this.platform))
            );
      }

      this.tipEpoch = this.ctx.textEpoch();
   }

   private void translateChrome() {
      if (this.chromeEpoch != this.ctx.textEpoch()) {
         this.chromeEpoch = this.ctx.textEpoch();
         this.cancelLabelCount = -1;
      }
   }

   private void drawOverlay(UiCanvas c, boolean blocked) {
      c.beginOverlay();
      this.ctx.setHoverBlocked(blocked);
      this.toasts.draw(c, this.ctx);
      this.ctx.setHoverBlocked(false);
      if (this.modal.isOpen()) {
         this.modal.draw(c, this.ctx);
      }

      this.tooltip.render(c, this.ctx);
      c.endOverlay();
   }

   private void renderTooSmall(UiCanvas c) {
      Rect card = this.layout.tooSmallCard();
      Paint.roundPanel(c, card.x(), card.y(), card.w(), card.h(), 3, -300083695, -10730187);
      Rect text = this.layout.tooSmallText();
      int lines = Math.min(this.layout.tooSmallTextLines(), this.smallLines.size());

      for (int i = 0; i < lines; i++) {
         String line = i == lines - 1 && this.smallLines.size() > lines
            ? this.ctx.trim(String.join(" ", this.smallLines.subList(i, this.smallLines.size())), text.w())
            : this.smallLines.get(i);
         c.text(line, text.x() + (text.w() - this.ctx.textWidth(line)) / 2, text.y() + i * 10, -529187, false);
      }

      this.smallDone.draw(c, this.ctx);
   }

   private void renderError(UiCanvas c) {
      int w = c.width();
      int h = c.height();
      c.gradientV(0, 0, w, h, -267120885, -133560571);
      int cw = Math.max(0, Math.min(220, w - 16));
      if (this.errorEpoch != this.ctx.textEpoch() || this.errorLines.isEmpty()) {
         this.errorEpoch = this.ctx.textEpoch();
         this.errorLines = this.ctx.wrap(this.ctx.tr("gui.swinginglanterns.error"), Math.max(1, cw - 16));
      }

      int bh = h < 270 ? 16 : 20;
      int ch = Math.min(h, 8 + this.errorLines.size() * 10 + 6 + bh + 8);
      int cx = (w - cw) / 2;
      int cy = Math.max(0, (h - ch) / 2);
      Paint.roundPanel(c, cx, cy, cw, ch, 3, -300083695, -7460322);

      for (int i = 0; i < this.errorLines.size(); i++) {
         String line = this.errorLines.get(i);
         c.text(line, cx + (cw - this.ctx.textWidth(line)) / 2, cy + 8 + i * 10, -529187, false);
      }

      int dw = Math.min(80, Math.max(0, cw - 16));
      this.errorDone.setBounds(cx + (cw - dw) / 2, cy + ch - 8 - bh, dw, bh);
      this.errorDone.draw(c, this.ctx);
   }

   private float nextRandom() {
      int s = this.flickerSeed;
      s ^= s << 13;
      s ^= s >>> 17;
      s ^= s << 5;
      this.flickerSeed = s;
      return (s >>> 8) / 1.6777216E7F;
   }

   public static final class Environment {
      private SettingsSchema schema;
      private AddonSchema addons;
      private Supplier<AddonCatalog> catalog;
      private EditSession.Saver saver = EditSession.Saver.FILES;
      private PreviewScene scene;
      private IntUnaryOperator signRandom;
      private String versionText = "";

      public static SettingsApp.Environment live() {
         return new SettingsApp.Environment();
      }

      public SettingsApp.Environment schema(SettingsSchema schema) {
         this.schema = schema;
         return this;
      }

      public SettingsApp.Environment addons(AddonSchema addons) {
         this.addons = addons;
         return this;
      }

      public SettingsApp.Environment catalog(Supplier<AddonCatalog> catalog) {
         this.catalog = catalog;
         return this;
      }

      public SettingsApp.Environment saver(EditSession.Saver saver) {
         this.saver = Objects.requireNonNull(saver, "saver");
         return this;
      }

      public SettingsApp.Environment scene(PreviewScene scene) {
         this.scene = scene;
         return this;
      }

      public SettingsApp.Environment signRandom(IntUnaryOperator signRandom) {
         this.signRandom = signRandom;
         return this;
      }

      public SettingsApp.Environment versionText(String versionText) {
         this.versionText = versionText == null ? "" : versionText;
         return this;
      }
   }

   private static final class GuardedCanvas implements UiCanvas {
      private UiCanvas c;
      private int poses;
      private int clips;
      private int alphas;
      private int overlays;
      private int swallowed;
      private int unbalancedFrames;
      private boolean unbalancedLogged;

      void begin(UiCanvas canvas) {
         this.c = canvas;
         this.poses = 0;
         this.clips = 0;
         this.alphas = 0;
         this.overlays = 0;
         this.swallowed = 0;
      }

      void end(boolean threw) {
         if (!threw && (this.poses > 0 || this.clips > 0 || this.alphas > 0 || this.overlays > 0 || this.swallowed > 0)) {
            this.unbalancedFrames++;
            if (!this.unbalancedLogged) {
               this.unbalancedLogged = true;
               SwingingLanterns.LOGGER
                  .warn(
                     "The Swinging Lanterns settings screen drew an unbalanced frame (open: {} pose, {} clip, {} alpha, {} overlay; {} extra pops)",
                     new Object[]{this.poses, this.clips, this.alphas, this.overlays, this.swallowed}
                  );
            }
         }

         this.unwind();
      }

      int unbalancedFrames() {
         return this.unbalancedFrames;
      }

      void unwind() {
         if (this.c != null) {
            while (this.overlays > 0) {
               this.overlays--;
               this.c.endOverlay();
            }

            while (this.alphas > 0) {
               this.alphas--;
               this.c.popAlpha();
            }

            while (this.clips > 0) {
               this.clips--;
               this.c.popClip();
            }

            while (this.poses > 0) {
               this.poses--;
               this.c.pop();
            }
         }
      }

      @Override
      public int width() {
         return this.c.width();
      }

      @Override
      public int height() {
         return this.c.height();
      }

      @Override
      public int guiScale() {
         return this.c.guiScale();
      }

      @Override
      public float physicalScale() {
         return this.c.physicalScale();
      }

      @Override
      public boolean supportsZoom() {
         return this.c.supportsZoom();
      }

      @Override
      public void fill(int x0, int y0, int x1, int y1, int argb) {
         this.c.fill(x0, y0, x1, y1, argb);
      }

      @Override
      public void gradientV(int x0, int y0, int x1, int y1, int argbTop, int argbBottom) {
         this.c.gradientV(x0, y0, x1, y1, argbTop, argbBottom);
      }

      @Override
      public int textWidth(String s) {
         return this.c.textWidth(s);
      }

      @Override
      public int lineHeight() {
         return this.c.lineHeight();
      }

      @Override
      public String trim(String s, int maxWidth) {
         return this.c.trim(s, maxWidth);
      }

      @Override
      public List<String> wrap(String s, int maxWidth) {
         return this.c.wrap(s, maxWidth);
      }

      @Override
      public void text(String s, int x, int y, int argb, boolean shadow) {
         this.c.text(s, x, y, argb, shadow);
      }

      @Override
      public void blit(UiTexture t, int x, int y, int w, int h, float u, float v, int regionW, int regionH, int argb) {
         this.c.blit(t, x, y, w, h, u, v, regionW, regionH, argb);
      }

      @Override
      public void item(UiItem item, int x, int y) {
         this.c.item(item, x, y);
      }

      @Override
      public void pushClip(int x0, int y0, int x1, int y1) {
         this.c.pushClip(x0, y0, x1, y1);
         this.clips++;
      }

      @Override
      public void popClip() {
         if (this.clips > 0) {
            this.clips--;
            this.c.popClip();
         } else {
            this.swallowed++;
         }
      }

      @Override
      public void push() {
         this.c.push();
         this.poses++;
      }

      @Override
      public void pop() {
         if (this.poses > 0) {
            this.poses--;
            this.c.pop();
         } else {
            this.swallowed++;
         }
      }

      @Override
      public void translate(float dx, float dy) {
         this.c.translate(dx, dy);
      }

      @Override
      public void scale(float s) {
         this.c.scale(s);
      }

      @Override
      public void pushAlpha(float a) {
         this.c.pushAlpha(a);
         this.alphas++;
      }

      @Override
      public void popAlpha() {
         if (this.alphas > 0) {
            this.alphas--;
            this.c.popAlpha();
         } else {
            this.swallowed++;
         }
      }

      @Override
      public void batch(Runnable sameLayerFills) {
         this.c.batch(sameLayerFills);
      }

      @Override
      public void beginOverlay() {
         this.c.beginOverlay();
         this.overlays++;
      }

      @Override
      public void endOverlay() {
         if (this.overlays > 0) {
            this.overlays--;
            this.c.endOverlay();
         } else {
            this.swallowed++;
         }
      }

      @Override
      public void cursor(UiCursor cursor) {
         this.c.cursor(cursor);
      }

      @Override
      public void preview(PreviewFrame frame, int x0, int y0, int x1, int y1) {
         this.c.preview(frame, x0, y0, x1, y1);
      }
   }

   private final class HeaderWind implements HeaderLanterns.WindSample {
      private final PreviewWind.Sway[] sways = new PreviewWind.Sway[]{new PreviewWind.Sway(), new PreviewWind.Sway(), new PreviewWind.Sway()};

      @Override
      public float swayDegrees(int lantern, long nowMs) {
         PreviewWind.Sway sway = this.sways[lantern];
         SettingsApp.this.preview.scene().wind().sway(sway, ConfigBinding.config(), nowMs / 50.0, 1, 1.0, 1.0, lantern * 2.1F, 0.0F, 0.0, true);
         return sway.tiltX;
      }
   }

   private final class Host implements Page.Host {
      @Override
      public UiContext ctx() {
         return SettingsApp.this.ctx;
      }

      @Override
      public EditSession session() {
         return SettingsApp.this.session;
      }

      @Override
      public SettingsSchema schema() {
         return SettingsApp.this.schema;
      }

      @Override
      public AddonSchema addonSchema() {
         return SettingsApp.this.addonSchema;
      }

      @Override
      public AddonCatalog catalog() {
         return SettingsApp.this.catalog;
      }

      @Override
      public UiStateStore store() {
         return SettingsApp.this.store;
      }

      @Override
      public PreviewPanel preview() {
         return SettingsApp.this.preview;
      }

      @Override
      public EditSession.Via via() {
         return SettingsApp.this.via;
      }

      @Override
      public boolean compact() {
         return SettingsApp.this.layout != null && SettingsApp.this.layout.compact();
      }

      @Override
      public void showOption(String optionId) {
         OptionSpec option = SettingsApp.this.schema.option(optionId);
         if (option == null || !SettingsApp.this.schema.shows(option)) {
            option = SettingsApp.this.addonSchema.option(optionId);
         }

         if (option != null) {
            if (SettingsApp.this.current.rowFor(option) == null || SettingsApp.this.searchActive) {
               SettingsApp.this.switchTo(option.page(), false);
            }

            if (SettingsApp.this.current.needsLayout(SettingsApp.this.layout) && SettingsApp.this.layout != null && !SettingsApp.this.layout.tooSmall()) {
               SettingsApp.this.current.layout(SettingsApp.this.ctx, SettingsApp.this.layout);
            }

            SettingsApp.this.current.reveal(option, SettingsApp.this.ctx);
         }
      }

      @Override
      public void applyPreset(Preset preset) {
         SettingsApp.this.preview.clearHoverPreview(SettingsApp.this.ctx);
         SettingsApp.this.current.prepareRoll();
         boolean changed = SettingsApp.this.session.applyPreset(preset);
         SettingsApp.this.current.glowChanged(SettingsApp.this.ctx);
         PresetFamily family = Presets.family(preset.familyId());
         String familyName = family != null ? SettingsApp.this.ctx.tr(family.langKey()) : preset.familyId();
         String message = SettingsApp.this.ctx.tr("gui.swinginglanterns.toast.preset", familyName, SettingsApp.this.ctx.tr(preset.langKey()));
         if (changed) {
            SettingsApp.this.toastWithUndo(message);
         } else {
            SettingsApp.this.showToast(message);
         }

         if (family == Presets.WIND) {
            SettingsApp.this.preview.gust();
         } else if (family == Presets.WEIGHT) {
            SettingsApp.this.preview.testPush(SettingsApp.this.ctx);
         }
      }

      @Override
      public void hoverPreset(Preset preset) {
         if (preset == null) {
            SettingsApp.this.preview.clearHoverPreview(SettingsApp.this.ctx);
         } else {
            SettingsApp.this.scratch.copyFrom(ConfigBinding.config());
            preset.applyTo(SettingsApp.this.scratch);
            SettingsApp.this.preview.setHoverPreview(SettingsApp.this.scratch, SettingsApp.this.ctx.tr(preset.langKey()), SettingsApp.this.ctx);
         }
      }

      @Override
      public void resetOption(OptionSpec option) {
         SettingsApp.this.current.prepareRoll();
         SettingsApp.this.session.resetOption(option);
      }

      @Override
      public void resetAddon(List<String> typeIds) {
         SettingsApp.this.current.prepareRoll();
         if (SettingsApp.this.session.resetAddonTypes(typeIds)) {
            SettingsApp.this.toastWithUndo(SettingsApp.this.ctx.tr("gui.swinginglanterns.toast.reset"));
         }
      }

      @Override
      public void openAddonsPage(String modId) {
         SettingsApp.this.switchTo(PageId.ADDONS, false);
         if (modId != null && SettingsApp.this.current instanceof AddonsPage addons) {
            if (SettingsApp.this.current.needsLayout(SettingsApp.this.layout) && SettingsApp.this.layout != null && !SettingsApp.this.layout.tooSmall()) {
               SettingsApp.this.current.layout(SettingsApp.this.ctx, SettingsApp.this.layout);
            }

            addons.focusAddon(modId, SettingsApp.this.ctx);
         }
      }

      @Override
      public void openLink(String httpsUrl) {
         if (httpsUrl != null && !httpsUrl.isEmpty()) {
            SettingsApp.this.saveBeforeChild();
            SettingsApp.this.openingChild = true;
            SettingsApp.this.platform.openLink(httpsUrl);
         }
      }

      @Override
      public void toggleDemo(OfficialAddon addon) {
         if (addon != null && SettingsApp.this.preview.demo() != addon) {
            SettingsApp.this.preview.setDemo(addon);
            if (SettingsApp.this.layout != null && SettingsApp.this.layout.compact() && !SettingsApp.this.stripPinned) {
               SettingsApp.this.stripPinned = true;
               SettingsApp.this.layoutDirty = true;
            }
         } else {
            SettingsApp.this.preview.setDemo(null);
         }
      }

      @Override
      public void pageChanged(Page page) {
         if (page == SettingsApp.this.current) {
            SettingsApp.this.contentDirty = true;
         }
      }
   }
}

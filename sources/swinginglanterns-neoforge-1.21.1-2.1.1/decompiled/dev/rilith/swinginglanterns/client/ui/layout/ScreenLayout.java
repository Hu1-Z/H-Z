package dev.rilith.swinginglanterns.client.ui.layout;

import dev.rilith.swinginglanterns.client.ui.core.Rect;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import java.util.Arrays;
import java.util.function.BiConsumer;

public final class ScreenLayout {
   public static final int PHYSICS_BUILD = 1;
   public static final int PREVIEW_COLLAPSED = 2;
   public static final int STRIP_PINNED = 4;
   private static final int HEADER_INSET = 4;
   private static final int VERSION_GAP = 4;
   private static final int LANTERNS_GAP = 8;
   private static final int LANTERNS_MIN_W = 64;
   private static final int UNDO_REDO_GAP = 3;
   private static final int STATUS_GAP = 6;
   private static final int NAV_INSET = 2;
   private static final int NAV_TOP = 4;
   private static final int NAV_ITEM_GAP = 2;
   private static final int NAV_ITEM_MIN = 16;
   private static final int PAGE_PAD_X = 8;
   private static final int STRIP_INSET = 4;
   private static final int PEEK_INSET_X = 8;
   private static final int PEEK_INSET_Y = 4;
   private static final int TOO_SMALL_CARD_W = 220;
   private static final int TOO_SMALL_PAD = 8;
   private static final int TOO_SMALL_LINES = 3;
   private final int width;
   private final int height;
   private final int guiScale;
   private final int zoom;
   private final float physicalScale;
   private final int flags;
   private final boolean tooSmall;
   private final int margin;
   private final int gap;
   private final int headerHeight;
   private final int footerHeight;
   private final int buttonHeight;
   private final int iconButtonSize;
   private final int descriptionLines;
   private final int presetCardHeight;
   private final int embers;
   private final float titleScale;
   private final boolean footerStatusText;
   private final Sprites.Logo logoAsset;
   private final Rect frame;
   private final Rect header;
   private final Rect logo;
   private final Rect version;
   private final Rect headerLanterns;
   private final int headerLanternCount;
   private final ScreenLayout.Search searchMode;
   private final Rect search;
   private final Rect searchExpanded;
   private final Rect eye;
   private final ScreenLayout.Nav navMode;
   private final Rect nav;
   private final Rect[] navItems;
   private final Rect resetAll;
   private final Rect content;
   private final Rect pageHeader;
   private final Rect pageTitle;
   private final Rect[] pageDescription;
   private final Rect scrollViewport;
   private final ScreenLayout.Preview previewMode;
   private final Rect previewColumn;
   private final Rect previewTitle;
   private final Rect previewViewport;
   private final Rect previewToolbar;
   private final Rect previewHandle;
   private final boolean toolbarLabels;
   private final boolean toolbarResetView;
   private final Rect strip;
   private final Rect peekTop;
   private final Rect peekBottom;
   private final Rect footer;
   private final Rect undo;
   private final Rect redo;
   private final Rect status;
   private final Rect cancel;
   private final Rect done;
   private final Rect tooSmallCard;
   private final Rect tooSmallText;
   private final Rect tooSmallDone;
   private final int tooSmallTextLines;

   public static ScreenLayout compute(int width, int height, int guiScale, int zoom, int flags) {
      int pages = (flags & 1) != 0 ? 6 : 5;
      return new ScreenLayout(width, height, guiScale, zoom, flags, pages, 0);
   }

   public static ScreenLayout compute(int width, int height, int guiScale, int zoom, int flags, int navItems, int versionTextWidth) {
      return new ScreenLayout(width, height, guiScale, zoom, flags, navItems, versionTextWidth);
   }

   private ScreenLayout(int width, int height, int guiScale, int zoom, int flags, int navCount, int versionTextWidth) {
      int w = Math.max(0, width);
      int h = Math.max(0, height);
      int scale = Math.max(1, guiScale);
      int z = Math.max(1, zoom);
      float physical = (float)scale * z;
      boolean physics = (flags & 1) != 0;
      boolean collapsed = (flags & 2) != 0;
      boolean pinned = (flags & 4) != 0;
      boolean compact = w < 400;
      int items = Math.max(0, navCount);
      this.width = w;
      this.height = h;
      this.guiScale = scale;
      this.zoom = z;
      this.physicalScale = physical;
      this.flags = flags;
      this.tooSmall = Breakpoints.tooSmall(w, h);
      this.margin = Breakpoints.margin(w);
      this.gap = Breakpoints.gap(w);
      this.headerHeight = Breakpoints.headerHeight(h);
      this.footerHeight = Breakpoints.footerHeight(h);
      this.buttonHeight = Breakpoints.buttonHeight(h);
      this.iconButtonSize = Breakpoints.iconButtonSize(h);
      this.descriptionLines = Breakpoints.descriptionLines(w, h);
      this.presetCardHeight = Breakpoints.presetCardHeight(h);
      this.embers = Breakpoints.embers(w);
      this.titleScale = Breakpoints.headingScale(h, physical);
      this.footerStatusText = Breakpoints.footerStatusText(w);
      this.logoAsset = Sprites.logo(w, h, physical, physics);
      this.previewMode = compact
         ? (pinned ? ScreenLayout.Preview.STRIP : ScreenLayout.Preview.PEEK)
         : (collapsed ? ScreenLayout.Preview.HANDLE : ScreenLayout.Preview.COLUMN);
      this.searchMode = Breakpoints.searchFieldWidth(w) > 0 ? ScreenLayout.Search.FIELD : ScreenLayout.Search.ICON;
      int navWidth = Breakpoints.navWidth(w);
      this.navMode = Breakpoints.sidebar(navWidth) ? ScreenLayout.Nav.SIDEBAR : ScreenLayout.Nav.RAIL;
      Rect frameR = Rect.EMPTY;
      Rect headerR = Rect.EMPTY;
      Rect logoR = Rect.EMPTY;
      Rect versionR = Rect.EMPTY;
      Rect lanternsR = Rect.EMPTY;
      int lanternCount = 0;
      Rect searchR = Rect.EMPTY;
      Rect searchWideR = Rect.EMPTY;
      Rect eyeR = Rect.EMPTY;
      Rect navR = Rect.EMPTY;
      Rect[] navItemsR = new Rect[items];
      Rect resetAllR = Rect.EMPTY;
      Rect contentR = Rect.EMPTY;
      Rect pageHeaderR = Rect.EMPTY;
      Rect pageTitleR = Rect.EMPTY;
      Rect[] pageDescriptionR = new Rect[this.tooSmall ? 0 : Breakpoints.pageDescriptionLines(w, h)];
      Rect scrollR = Rect.EMPTY;
      Rect columnR = Rect.EMPTY;
      Rect previewTitleR = Rect.EMPTY;
      Rect viewportR = Rect.EMPTY;
      Rect toolbarR = Rect.EMPTY;
      Rect handleR = Rect.EMPTY;
      Rect stripR = Rect.EMPTY;
      Rect peekTopR = Rect.EMPTY;
      Rect peekBottomR = Rect.EMPTY;
      Rect footerR = Rect.EMPTY;
      Rect undoR = Rect.EMPTY;
      Rect redoR = Rect.EMPTY;
      Rect statusR = Rect.EMPTY;
      Rect cancelR = Rect.EMPTY;
      Rect doneR = Rect.EMPTY;
      Rect cardR = Rect.EMPTY;
      Rect cardTextR = Rect.EMPTY;
      Rect cardDoneR = Rect.EMPTY;
      int cardLines = 0;
      Arrays.fill(navItemsR, Rect.EMPTY);
      if (this.tooSmall) {
         int cw = Math.max(0, Math.min(220, w - 2 * this.margin));
         int full = 43 + this.buttonHeight + 8;
         int ch = Math.max(0, Math.min(full, h - 2 * this.margin));
         cardR = new Rect((w - cw) / 2, (h - ch) / 2, cw, ch);
         int bh = Math.min(this.buttonHeight, ch);
         int pad = ch >= this.buttonHeight + 16 ? 8 : (ch - bh) / 2;
         int dw = Math.max(0, Math.min(Breakpoints.doneWidth(w), cw - 16));
         cardDoneR = new Rect(cardR.x() + (cw - dw) / 2, cardR.bottom() - pad - bh, dw, bh);
         int textTop = cardR.y() + pad;
         cardTextR = new Rect(cardR.x() + 8, textTop, cw - 16, cardDoneR.y() - 6 - textTop);
         cardLines = Math.min(3, (cardTextR.h() + 1) / 10);
      } else {
         int contentW;
         int previewW;
         int extra;
         if (compact) {
            contentW = w - 2 * this.margin - navWidth - this.gap;
            previewW = 0;
            extra = 0;
         } else {
            int shared = w - 2 * this.margin - navWidth - this.gap - this.gap;
            if (collapsed) {
               previewW = 14;
               contentW = Math.min(440, shared - previewW);
            } else {
               previewW = Breakpoints.previewWidth(shared);
               contentW = shared - previewW;
               if (contentW > 440) {
                  contentW = 440;
                  previewW = Math.min(420, shared - 440);
               }
            }

            extra = Math.max(0, shared - contentW - previewW);
         }

         int left = this.margin + extra / 2;
         int right = w - this.margin - (extra - extra / 2);
         int bodyTop = this.headerHeight;
         int bodyH = Math.max(0, h - this.headerHeight - this.footerHeight);
         frameR = new Rect(left, 0, right - left, h);
         headerR = new Rect(left, 0, right - left, this.headerHeight);
         int innerL = left + 4;
         int innerR = right - 4;
         logoR = new Rect(innerL, (this.headerHeight - this.logoAsset.height()) / 2, this.logoAsset.width(), this.logoAsset.height());
         int controlY = (this.headerHeight - 16) / 2;
         int searchRight = innerR;
         if (Breakpoints.eyeButton(w)) {
            eyeR = new Rect(innerR - 16, controlY, 16, 16);
            searchRight = eyeR.x() - 4;
         }

         int fieldW = Breakpoints.searchFieldWidth(w);
         if (fieldW > 0) {
            searchR = new Rect(searchRight - fieldW, controlY, fieldW, 16);
         } else {
            searchR = new Rect(searchRight - 16, controlY, 16, 16);
            int x0 = Math.max(innerL, searchR.right() - 180);
            searchWideR = new Rect(x0, controlY, searchR.right() - x0, 16);
         }

         if (Breakpoints.headerLanterns(w) > 0) {
            int limit = searchR.x() - 8;
            int vx = logoR.right() + 4;
            int vw = Math.max(0, Math.min(versionTextWidth, limit - vx));
            versionR = new Rect(vx, logoR.bottom() - 9, vw, 9);
            int lx = (vw > 0 ? versionR.right() : logoR.right()) + 8;
            lanternsR = new Rect(lx, 0, limit - lx, this.headerHeight);
            lanternCount = lanternsR.w() >= 64 ? Breakpoints.headerLanterns(w) : 0;
            if (lanternCount == 0) {
               lanternsR = Rect.EMPTY;
            }
         }

         navR = new Rect(left, bodyTop, navWidth, bodyH);
         int resetH = Math.min(this.buttonHeight, Math.max(0, bodyH - 4));
         resetAllR = new Rect(navR.x() + 2, navR.bottom() - 2 - resetH, navWidth - 4, resetH);
         layoutNavItems(navItemsR, navR, resetAllR, this.navMode == ScreenLayout.Nav.SIDEBAR ? 22 : 20);
         int cx = navR.right() + this.gap;
         contentR = new Rect(cx, bodyTop, contentW, bodyH);
         int pageH = Math.min(bodyH, Breakpoints.pageHeaderHeight(w, h));
         pageHeaderR = new Rect(cx, bodyTop, contentW, pageH);
         int titleH = Math.min(pageH, Breakpoints.pageTitleHeight(h));
         pageTitleR = new Rect(cx + 8, bodyTop, contentW - 16, titleH);

         for (int i = 0; i < pageDescriptionR.length; i++) {
            pageDescriptionR[i] = new Rect(cx + 8, bodyTop + titleH + 1 + i * 10, contentW - 16, 9);
         }

         int listTop = bodyTop + pageH;
         int bodyBottom = bodyTop + bodyH;
         if (compact && pinned) {
            int sh = Math.min(Breakpoints.stripHeight(h), Math.max(0, bodyBottom - listTop));
            stripR = new Rect(cx + 4, listTop, contentW - 8, sh);
            listTop = Math.min(bodyBottom, listTop + sh + 4);
         }

         scrollR = new Rect(cx, listTop, contentW, bodyBottom - listTop);
         if (compact) {
            int pw = Math.max(0, Math.min(96, scrollR.w() - 16));
            int ph = Math.max(0, Math.min(72, scrollR.h() - 8));
            int px = scrollR.right() - 8 - pw;
            peekTopR = new Rect(px, scrollR.y() + 4, pw, ph);
            peekBottomR = new Rect(px, scrollR.bottom() - 4 - ph, pw, ph);
         }

         if (!compact) {
            columnR = new Rect(contentR.right() + this.gap, bodyTop, previewW, bodyH);
            if (collapsed) {
               handleR = columnR;
            } else {
               ScreenLayout.PreviewChrome chrome = previewChrome(columnR.x(), columnR.y(), columnR.w(), columnR.h());
               previewTitleR = chrome.title();
               viewportR = chrome.viewport();
               toolbarR = chrome.toolbar();
            }
         }

         int fy = h - this.footerHeight;
         footerR = new Rect(left, fy, right - left, this.footerHeight);
         int iy = fy + (this.footerHeight - this.iconButtonSize) / 2;
         undoR = new Rect(left, iy, this.iconButtonSize, this.iconButtonSize);
         redoR = new Rect(undoR.right() + 3, iy, this.iconButtonSize, this.iconButtonSize);
         int by = fy + (this.footerHeight - this.buttonHeight) / 2;
         int dw = Breakpoints.doneWidth(w);
         int cw = Breakpoints.cancelWidth(w);
         doneR = new Rect(right - dw, by, dw, this.buttonHeight);
         cancelR = new Rect(doneR.x() - this.gap - cw, by, cw, this.buttonHeight);
         int sx = redoR.right() + 6;
         statusR = new Rect(sx, fy + (this.footerHeight - 9 + 1) / 2, cancelR.x() - 6 - sx, 9);
      }

      this.frame = frameR;
      this.header = headerR;
      this.logo = logoR;
      this.version = versionR;
      this.headerLanterns = lanternsR;
      this.headerLanternCount = lanternCount;
      this.search = searchR;
      this.searchExpanded = searchWideR;
      this.eye = eyeR;
      this.nav = navR;
      this.navItems = navItemsR;
      this.resetAll = resetAllR;
      this.content = contentR;
      this.pageHeader = pageHeaderR;
      this.pageTitle = pageTitleR;
      this.pageDescription = pageDescriptionR;
      this.scrollViewport = scrollR;
      this.previewColumn = columnR;
      this.previewTitle = previewTitleR;
      this.previewViewport = viewportR;
      this.previewToolbar = toolbarR;
      this.previewHandle = handleR;
      this.toolbarLabels = !viewportR.isEmpty() && columnR.w() >= 170;
      this.toolbarResetView = !viewportR.isEmpty() && columnR.w() >= 150;
      this.strip = stripR;
      this.peekTop = peekTopR;
      this.peekBottom = peekBottomR;
      this.footer = footerR;
      this.undo = undoR;
      this.redo = redoR;
      this.status = statusR;
      this.cancel = cancelR;
      this.done = doneR;
      this.tooSmallCard = cardR;
      this.tooSmallText = cardTextR;
      this.tooSmallDone = cardDoneR;
      this.tooSmallTextLines = cardLines;
   }

   private static void layoutNavItems(Rect[] out, Rect nav, Rect reset, int itemH) {
      int n = out.length;
      if (n != 0 && !nav.isEmpty()) {
         int top = 4;
         int itemGap = 2;
         int h = itemH;
         int span = reset.y() - 4 - (nav.y() + top);
         if (n * h + (n - 1) * itemGap > span) {
            top = 2;
            span = Math.max(0, reset.y() - 2 - (nav.y() + top));
            h = (span - (n - 1) * itemGap) / n;
            if (h < 16) {
               itemGap = 0;
               h = span / n;
            }

            h = Math.max(0, Math.min(itemH, h));
         }

         int x = nav.x() + 2;
         int iw = nav.w() - 4;

         for (int i = 0; i < n; i++) {
            out[i] = new Rect(x, nav.y() + top + i * (h + itemGap), iw, h);
         }
      }
   }

   public Rect peekFor(double pointerY) {
      return pointerY < this.scrollViewport.y() + this.scrollViewport.h() / 2.0 ? this.peekBottom : this.peekTop;
   }

   public void visitRects(BiConsumer<String, Rect> visitor) {
      visitor.accept("frame", this.frame);
      visitor.accept("header", this.header);
      visitor.accept("logo", this.logo);
      visitor.accept("version", this.version);
      visitor.accept("headerLanterns", this.headerLanterns);
      visitor.accept("search", this.search);
      visitor.accept("searchExpanded", this.searchExpanded);
      visitor.accept("eye", this.eye);
      visitor.accept("nav", this.nav);

      for (int i = 0; i < this.navItems.length; i++) {
         visitor.accept("navItem." + i, this.navItems[i]);
      }

      visitor.accept("resetAll", this.resetAll);
      visitor.accept("content", this.content);
      visitor.accept("pageHeader", this.pageHeader);
      visitor.accept("pageTitle", this.pageTitle);

      for (int i = 0; i < this.pageDescription.length; i++) {
         visitor.accept("pageDescription." + i, this.pageDescription[i]);
      }

      visitor.accept("scrollViewport", this.scrollViewport);
      visitor.accept("previewColumn", this.previewColumn);
      visitor.accept("previewTitle", this.previewTitle);
      visitor.accept("previewViewport", this.previewViewport);
      visitor.accept("previewToolbar", this.previewToolbar);
      visitor.accept("previewHandle", this.previewHandle);
      visitor.accept("strip", this.strip);
      visitor.accept("peekTop", this.peekTop);
      visitor.accept("peekBottom", this.peekBottom);
      visitor.accept("footer", this.footer);
      visitor.accept("undo", this.undo);
      visitor.accept("redo", this.redo);
      visitor.accept("status", this.status);
      visitor.accept("cancel", this.cancel);
      visitor.accept("done", this.done);
      visitor.accept("tooSmallCard", this.tooSmallCard);
      visitor.accept("tooSmallText", this.tooSmallText);
      visitor.accept("tooSmallDone", this.tooSmallDone);
   }

   @Override
   public String toString() {
      return "ScreenLayout["
         + this.width
         + "x"
         + this.height
         + " gui "
         + this.guiScale
         + " zoom "
         + this.zoom
         + (
            this.tooSmall
               ? " too small"
               : " " + this.navMode + " " + this.nav.w() + ", C " + this.content.w() + ", " + this.previewMode + " " + this.previewColumn.w()
         )
         + "]";
   }

   public int width() {
      return this.width;
   }

   public int height() {
      return this.height;
   }

   public int guiScale() {
      return this.guiScale;
   }

   public int zoom() {
      return this.zoom;
   }

   public float physicalScale() {
      return this.physicalScale;
   }

   public int flags() {
      return this.flags;
   }

   public boolean tooSmall() {
      return this.tooSmall;
   }

   public boolean compact() {
      return this.width < 400;
   }

   public int margin() {
      return this.margin;
   }

   public int gap() {
      return this.gap;
   }

   public int headerHeight() {
      return this.headerHeight;
   }

   public int footerHeight() {
      return this.footerHeight;
   }

   public int buttonHeight() {
      return this.buttonHeight;
   }

   public int iconButtonSize() {
      return this.iconButtonSize;
   }

   public ScreenLayout.Nav navMode() {
      return this.navMode;
   }

   public boolean navLabels() {
      return this.navMode == ScreenLayout.Nav.SIDEBAR;
   }

   public ScreenLayout.Search searchMode() {
      return this.searchMode;
   }

   public ScreenLayout.Preview previewMode() {
      return this.previewMode;
   }

   public int descriptionLines() {
      return this.descriptionLines;
   }

   public int pageDescriptionLines() {
      return this.pageDescription.length;
   }

   public int presetCardHeight() {
      return this.presetCardHeight;
   }

   public int embers() {
      return this.embers;
   }

   public float titleScale() {
      return this.titleScale;
   }

   public boolean footerStatusText() {
      return this.footerStatusText;
   }

   public Sprites.Logo logoAsset() {
      return this.logoAsset;
   }

   public boolean fullLogo() {
      return this.logoAsset.full();
   }

   public int headerLanternCount() {
      return this.headerLanternCount;
   }

   public boolean toolbarLabels() {
      return this.toolbarLabels;
   }

   public boolean toolbarResetView() {
      return this.toolbarResetView;
   }

   public Rect frame() {
      return this.frame;
   }

   public Rect header() {
      return this.header;
   }

   public Rect logo() {
      return this.logo;
   }

   public Rect version() {
      return this.version;
   }

   public Rect headerLanterns() {
      return this.headerLanterns;
   }

   public Rect search() {
      return this.search;
   }

   public Rect searchExpanded() {
      return this.searchExpanded;
   }

   public Rect eye() {
      return this.eye;
   }

   public Rect nav() {
      return this.nav;
   }

   public int navItemCount() {
      return this.navItems.length;
   }

   public Rect navItem(int index) {
      return this.navItems[index];
   }

   public Rect resetAll() {
      return this.resetAll;
   }

   public Rect content() {
      return this.content;
   }

   public Rect pageHeader() {
      return this.pageHeader;
   }

   public Rect pageTitle() {
      return this.pageTitle;
   }

   public Rect pageDescriptionLine(int index) {
      return this.pageDescription[index];
   }

   public Rect scrollViewport() {
      return this.scrollViewport;
   }

   public Rect previewColumn() {
      return this.previewColumn;
   }

   public Rect previewTitle() {
      return this.previewTitle;
   }

   public Rect previewViewport() {
      return this.previewViewport;
   }

   public Rect previewToolbar() {
      return this.previewToolbar;
   }

   public static ScreenLayout.PreviewChrome previewChrome(int x, int y, int w, int h) {
      int innerX = x + 3;
      int innerW = Breakpoints.previewInnerWidth(w);
      int toolbarH = Breakpoints.previewToolbarHeight(w);
      int vh = Breakpoints.viewportHeight(h, w);
      int interior = Math.max(0, h - 2);
      int group = 20 + vh + toolbarH;
      int top = y + 1 + Math.max(0, interior - group) / 2;
      Rect title = new Rect(innerX, top, innerW, 12);
      Rect viewport = new Rect(innerX, title.bottom() + 4, innerW, vh);
      Rect toolbar = new Rect(innerX, viewport.bottom() + 4, innerW, toolbarH);
      return new ScreenLayout.PreviewChrome(title, viewport, toolbar, Breakpoints.previewToolbarRows(w));
   }

   public Rect previewHandle() {
      return this.previewHandle;
   }

   public Rect strip() {
      return this.strip;
   }

   public Rect peekTop() {
      return this.peekTop;
   }

   public Rect peekBottom() {
      return this.peekBottom;
   }

   public Rect footer() {
      return this.footer;
   }

   public Rect undo() {
      return this.undo;
   }

   public Rect redo() {
      return this.redo;
   }

   public Rect status() {
      return this.status;
   }

   public Rect cancel() {
      return this.cancel;
   }

   public Rect done() {
      return this.done;
   }

   public Rect tooSmallCard() {
      return this.tooSmallCard;
   }

   public Rect tooSmallText() {
      return this.tooSmallText;
   }

   public int tooSmallTextLines() {
      return this.tooSmallTextLines;
   }

   public Rect tooSmallDone() {
      return this.tooSmallDone;
   }

   public enum Nav {
      SIDEBAR,
      RAIL;
   }

   public enum Preview {
      COLUMN,
      HANDLE,
      PEEK,
      STRIP;
   }

   public record PreviewChrome(Rect title, Rect viewport, Rect toolbar, int toolbarRows) {
   }

   public enum Search {
      FIELD,
      ICON;
   }
}

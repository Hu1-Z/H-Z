package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiItem;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.core.UiTexture;
import dev.rilith.swinginglanterns.client.ui.input.FocusChain;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class PromoStrip extends Widget {
   public static final String KEY_TITLE = "addon.swinginglanterns.promo.title";
   public static final String KEY_BODY = "addon.swinginglanterns.promo.body";
   public static final String KEY_OPEN = "addon.swinginglanterns.promo.open";
   public static final String KEY_HIDE = "addon.swinginglanterns.promo.hide";
   public static final String KEY_SUMMARY = "addon.swinginglanterns.installed_summary";
   public static final String KEY_INSTALLED = "addon.swinginglanterns.installed";
   public static final String KEY_NOT_INSTALLED = "addon.swinginglanterns.not_installed";
   public static final int TILE_H = 28;
   private static final int TITLE_H = 12;
   private static final int BODY_H = 12;
   private static final int TILE_GAP = 6;
   private static final int BOTTOM_GAP = 4;
   private static final int LINK_GAP = 8;
   private static final int BODY_MAX_LINES = 2;
   private static final int LINKS_ROW_GAP = 4;
   private static final int TILE_ICON = 20;
   private static final int TILE_TEXT_X = 28;
   private static final int MARK_SPACE = 14;
   private static final int MARK_PAD = 4;
   private static final float MISSING_ALPHA = 0.5F;
   private final List<OfficialAddon> addons;
   private final PromoStrip.Tile[] tiles;
   private final PromoStrip.TextLink seeAll;
   private final UiButton hide;
   private Consumer<OfficialAddon> onOpenAddon;
   private Runnable onSeeAll;
   private Runnable onHide;
   private int textEpoch = Integer.MIN_VALUE;
   private String title = "";
   private String body = "";
   private String installedText = "";
   private String missingText = "";
   private boolean allInstalled;
   private boolean linksOnTitleLine = true;
   private final String[] bodyLines = new String[2];
   private int bodyCount;

   public PromoStrip(List<OfficialAddon> addons) {
      this.addons = List.copyOf(addons);
      this.tiles = new PromoStrip.Tile[this.addons.size()];

      for (int i = 0; i < this.tiles.length; i++) {
         this.tiles[i] = new PromoStrip.Tile(this.addons.get(i));
      }

      this.seeAll = new PromoStrip.TextLink("addon.swinginglanterns.promo.open", this::seeAllClicked);
      this.hide = UiButton.of(UiButton.Variant.GHOST, "addon.swinginglanterns.promo.hide", this::hideClicked);
   }

   public PromoStrip onOpenAddon(Consumer<OfficialAddon> onOpenAddon) {
      this.onOpenAddon = onOpenAddon;
      return this;
   }

   public PromoStrip onSeeAll(Runnable onSeeAll) {
      this.onSeeAll = onSeeAll;
      return this;
   }

   public PromoStrip onHide(Runnable onHide) {
      this.onHide = onHide;
      return this;
   }

   public void setInstalled(Predicate<String> installedModId) {
      boolean all = true;

      for (PromoStrip.Tile tile : this.tiles) {
         tile.installed = installedModId.test(tile.addon.modId());
         all &= tile.installed;
      }

      this.allInstalled = all;
      this.textEpoch = Integer.MIN_VALUE;
   }

   public boolean allInstalled() {
      return this.allInstalled;
   }

   public boolean installed(int tile) {
      return this.tiles[tile].installed;
   }

   public int tileCount() {
      return this.tiles.length;
   }

   public Widget tile(int index) {
      return this.tiles[index];
   }

   public Widget seeAllLink() {
      return this.seeAll;
   }

   public UiButton hideButton() {
      return this.hide;
   }

   public String titleText() {
      return this.title;
   }

   public void addFocusTargets(FocusChain chain) {
      if (this.linksOnTitleLine) {
         chain.add(this.seeAll);
         chain.add(this.hide);
      }

      for (PromoStrip.Tile tile : this.tiles) {
         chain.add(tile);
      }

      if (!this.linksOnTitleLine) {
         chain.add(this.seeAll);
         chain.add(this.hide);
      }
   }

   public boolean linksOnTitleLine() {
      return this.linksOnTitleLine;
   }

   public int layout(UiContext ctx, int x, int y, int width) {
      this.refreshText(ctx);
      int right = x + width;
      boolean promo = !this.allInstalled;
      this.seeAll.setVisible(promo);
      this.hide.setVisible(promo);
      int hideW = this.hide.preferredWidth(ctx);
      int linkW = this.seeAll.preferredWidth(ctx);
      int linksW = linkW + 8 - 8 + hideW;
      this.linksOnTitleLine = promo && ctx.textWidth(this.title) + 8 + linksW <= width;
      if (promo && this.linksOnTitleLine) {
         this.hide.setBounds(right - hideW, y - 4, hideW, 16);
         this.seeAll.setBounds(right - linksW, y, linkW, 12);
      }

      this.bodyCount = 0;
      if (promo) {
         List<String> wrapped = ctx.wrap(this.body, Math.max(1, width));
         this.bodyCount = Math.min(2, wrapped.size());

         for (int i = 0; i < this.bodyCount; i++) {
            this.bodyLines[i] = wrapped.get(i);
         }

         if (wrapped.size() > this.bodyCount) {
            this.bodyLines[this.bodyCount - 1] = ctx.trim(String.join(" ", wrapped.subList(this.bodyCount - 1, wrapped.size())), width);
         }
      }

      int tilesY = y + 12 + (promo ? 2 + this.bodyCount * 10 : 0) + 2;
      int count = this.tiles.length;
      int usable = Math.max(0, width - 6 * (count - 1));
      int base = count == 0 ? 0 : usable / count;
      int extra = usable - base * count;
      int at = x;

      for (int i = 0; i < count; i++) {
         int tw = base + (i >= count - extra ? 1 : 0);
         this.tiles[i].setBounds(at, tilesY, tw, 28);
         at += tw + 6;
      }

      int bottom = tilesY + 28;
      if (promo && !this.linksOnTitleLine) {
         int rowY = bottom + 4;
         this.hide.setBounds(right - hideW, rowY, hideW, 16);
         this.seeAll.setBounds(x, rowY + 4 - 1, Math.min(linkW, width), 12);
         bottom = rowY + 16;
      }

      this.setBounds(x, y, width, bottom + 4 - y);
      return this.h;
   }

   private void refreshText(UiContext ctx) {
      if (this.textEpoch != ctx.textEpoch()) {
         this.textEpoch = ctx.textEpoch();
         this.title = ctx.tr(this.allInstalled ? "addon.swinginglanterns.installed_summary" : "addon.swinginglanterns.promo.title");
         this.body = ctx.tr("addon.swinginglanterns.promo.body");
         this.installedText = ctx.tr("addon.swinginglanterns.installed");
         this.missingText = ctx.tr("addon.swinginglanterns.not_installed");

         for (PromoStrip.Tile tile : this.tiles) {
            tile.name = ctx.tr(tile.addon.key("name"));
         }
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      if (this.textEpoch != ctx.textEpoch()) {
         this.layout(ctx, this.x, this.y, this.w);
      }

      int right = this.x + this.w;
      int titleRoom = (this.linksOnTitleLine ? this.seeAll.x() - 8 : right) - this.x;
      c.text(ctx.trim(this.title, Math.max(0, titleRoom)), this.x, this.y + 1, -529187, false);
      if (!this.allInstalled) {
         for (int i = 0; i < this.bodyCount; i++) {
            c.text(this.bodyLines[i], this.x, this.y + 12 + 1 + i * 10, -4018534, false);
         }

         this.seeAll.draw(c, ctx);
         this.hide.draw(c, ctx);
      }

      this.fitTiles(ctx);

      for (PromoStrip.Tile tile : this.tiles) {
         tile.draw(c, ctx);
      }
   }

   private void fitTiles(UiContext ctx) {
      boolean anyOnIcon = false;
      boolean allStatus = true;

      for (PromoStrip.Tile tile : this.tiles) {
         tile.fit(ctx);
         anyOnIcon |= tile.fitMarkOnIcon;
         allStatus &= tile.fitStatusShown;
      }

      for (PromoStrip.Tile tile : this.tiles) {
         tile.markOnIcon = tile.fitMarkOnIcon || anyOnIcon;
         tile.statusShown = tile.fitStatusShown && allStatus;
      }
   }

   public boolean markOnIcon(int index) {
      return this.tiles[index].markOnIcon;
   }

   public boolean statusShown(int index) {
      return this.tiles[index].statusShown;
   }

   private void seeAllClicked() {
      if (this.onSeeAll != null) {
         this.onSeeAll.run();
      }
   }

   private void hideClicked() {
      if (this.onHide != null) {
         this.onHide.run();
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.isVisible()) {
         return false;
      }

      if (!this.seeAll.mouseDown(mx, my, button, ctx) && !this.hide.mouseDown(mx, my, button, ctx)) {
         for (PromoStrip.Tile tile : this.tiles) {
            if (tile.mouseDown(mx, my, button, ctx)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      if (!this.seeAll.mouseUp(mx, my, button, ctx) && !this.hide.mouseUp(mx, my, button, ctx)) {
         for (PromoStrip.Tile tile : this.tiles) {
            if (tile.mouseUp(mx, my, button, ctx)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static final class TextLink extends Widget {
      private final String key;
      private final Runnable onClick;
      private String label = "";
      private int epoch = Integer.MIN_VALUE;
      private boolean held;

      TextLink(String key, Runnable onClick) {
         this.key = key;
         this.onClick = onClick;
         this.setFocusable(true);
      }

      private String label(UiContext ctx) {
         if (this.epoch != ctx.textEpoch()) {
            this.epoch = ctx.textEpoch();
            this.label = ctx.tr(this.key);
         }

         return this.label;
      }

      int preferredWidth(UiContext ctx) {
         return ctx.textWidth(this.label(ctx));
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
         String text = ctx.trim(this.label(ctx), this.w);
         boolean hot = this.isHovered() || this.showsFocusRing(ctx);
         int colour = hot ? -14502 : -1467874;
         c.text(text, this.x, this.y + 1, colour, false);
         if (hot) {
            Paint.hairlineH(c, this.x, this.x + ctx.textWidth(text), this.y + 1 + 9, colour);
         }

         if (this.isHovered()) {
            ctx.requestCursor(UiCursor.POINTER);
         }
      }

      private void activate(UiContext ctx) {
         ctx.play(UiSound.CLICK);
         this.onClick.run();
      }

      @Override
      public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
         if (button == 0 && this.contains(mx, my)) {
            this.held = true;
            ctx.capture(this, button, mx, my);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
         if (this.held && button == 0) {
            this.held = false;
            if (this.contains(mx, my)) {
               this.activate(ctx);
            }

            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
         return this.held;
      }

      @Override
      public void pointerCancelled(UiContext ctx) {
         this.held = false;
      }

      @Override
      public boolean key(int key, int mods, UiContext ctx) {
         if (this.isFocused() && UiKeys.activate(key) && !UiKeys.ctrl(mods)) {
            this.activate(ctx);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public String narration(UiContext ctx) {
         return this.label(ctx);
      }
   }

   private final class Tile extends Widget {
      private final OfficialAddon addon;
      private boolean installed;
      private String name = "";
      private float hover;
      private boolean held;
      private boolean iconResolved;
      private UiTexture icon;
      private UiItem item;
      private String[] nameLines = new String[0];
      private boolean fitMarkOnIcon;
      private boolean fitStatusShown;
      private boolean markOnIcon;
      private boolean statusShown;
      private int fitWidth = -1;
      private int fitEpoch = Integer.MIN_VALUE;

      Tile(OfficialAddon addon) {
         this.addon = Objects.requireNonNull(addon, "addon");
         this.setFocusable(true);
      }

      private void fit(UiContext ctx) {
         if (this.fitWidth != this.w || this.fitEpoch != ctx.textEpoch()) {
            this.fitWidth = this.w;
            this.fitEpoch = ctx.textEpoch();
            int room = Math.max(1, this.w - 28 - 14);
            int wide = Math.max(1, this.w - 28 - 4);
            String whole = this.name.trim().replaceAll(" +", " ");
            this.fitMarkOnIcon = false;
            this.fitStatusShown = ctx.textWidth(whole) <= room;
            if (this.fitStatusShown) {
               this.nameLines = new String[]{whole};
            } else {
               List<String> lines = this.wholeWords(ctx, whole, room);
               if (lines == null) {
                  lines = this.wholeWords(ctx, whole, wide);
                  this.fitMarkOnIcon = lines != null;
               }

               String rest = whole;

               while (lines == null && rest.indexOf(32) > 0) {
                  rest = rest.substring(rest.indexOf(32) + 1);
                  if (ctx.textWidth(rest) <= room) {
                     lines = List.of(rest);
                     this.fitMarkOnIcon = false;
                  } else {
                     lines = this.wholeWords(ctx, rest, wide);
                     this.fitMarkOnIcon = lines != null;
                  }
               }

               if (lines == null) {
                  List<String> broken = ctx.wrap(whole, wide);
                  int count = Math.min(2, broken.size());
                  lines = new ArrayList<>(count);

                  for (int i = 0; i < count; i++) {
                     lines.add(ctx.trim(broken.get(i), wide));
                  }

                  this.fitMarkOnIcon = true;
               }

               this.nameLines = lines.toArray(new String[0]);
            }
         }
      }

      private List<String> wholeWords(UiContext ctx, String text, int width) {
         List<String> lines = ctx.wrap(text, width);
         return lines.size() <= 2 && String.join(" ", lines).equals(text) ? lines : null;
      }

      @Override
      public void tick(float dtMs) {
         float target = !this.isHovered() && !this.isFocused() ? 0.0F : 1.0F;
         if (this.hover != target) {
            this.hover = Easing.approach(this.hover, target, dtMs, 30.0F);
         }
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
         if (!this.iconResolved) {
            this.iconResolved = true;
            UiTexture bundled = Sprites.addonIcon(this.addon);
            this.icon = ctx.platform().textureExists(bundled) ? bundled : null;
            this.item = UiItem.of(this.addon.fallbackItems());
         }

         int radius = 2;
         int fill = Theme.lerpArgb(-14016487, -12964830, this.held ? 1.0F : this.hover * 0.5F);
         int border = Theme.lerpArgb(-12899037, -4691438, this.hover);
         Paint.roundPanel(c, this.x, this.y, this.w, this.h, radius, fill, border);
         float contentAlpha = this.installed ? 1.0F : Easing.lerp(0.5F, 1.0F, this.hover);
         boolean dimmed = contentAlpha < 1.0F;
         if (dimmed) {
            c.pushAlpha(contentAlpha);
         }

         int iy = this.y + (this.h - 20) / 2;
         if (this.icon != null) {
            Sprites.drawWhole(c, this.icon, this.x + 4, iy, 20, 20, -1);
         } else {
            c.item(this.item, this.x + 6, this.y + (this.h - 16) / 2);
         }

         for (int i = 0; i < this.nameLines.length; i++) {
            c.text(this.nameLines[i], this.x + 28, this.y + 5 + i * 10, -529187, false);
         }

         if (this.statusShown) {
            int room = Math.max(0, this.w - 28 - 14);
            c.text(
               ctx.trim(this.installed ? PromoStrip.this.installedText : PromoStrip.this.missingText, room),
               this.x + 28,
               this.y + 15,
               this.installed ? -3740018 : -8031649,
               false
            );
         }

         if (dimmed) {
            c.popAlpha();
         }

         int markX = this.markOnIcon ? this.x + 4 + 20 - Sprites.CHECK.w() + 2 : this.x + this.w - 4 - Sprites.CHECK.w();
         int markY = this.markOnIcon ? this.y + 2 : this.y + 4;
         Sprites.draw(c, this.installed ? Sprites.CHECK : Sprites.PLUS, markX, markY, this.installed ? -6567090 : -1467874);
         if (this.showsFocusRing(ctx)) {
            Paint.focusRing(c, this.x, this.y, this.w, this.h, radius);
         }

         if (this.isHovered()) {
            ctx.requestCursor(UiCursor.POINTER);
         }
      }

      @Override
      protected void offerTooltip(UiContext ctx) {
         ctx.requestTooltip(
            this, this.name, this.installed ? PromoStrip.this.installedText : PromoStrip.this.missingText, this.x, this.y, this.w, this.h, !this.isHovered()
         );
      }

      private void activate(UiContext ctx) {
         ctx.play(UiSound.CLICK);
         if (PromoStrip.this.onOpenAddon != null) {
            PromoStrip.this.onOpenAddon.accept(this.addon);
         }
      }

      @Override
      public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
         if (button == 0 && this.contains(mx, my)) {
            this.held = true;
            ctx.capture(this, button, mx, my);
            ctx.focus().focus(this, false);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
         return this.held;
      }

      @Override
      public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
         if (this.held && button == 0) {
            this.held = false;
            if (this.contains(mx, my)) {
               this.activate(ctx);
            }

            return true;
         } else {
            return false;
         }
      }

      @Override
      public void pointerCancelled(UiContext ctx) {
         this.held = false;
      }

      @Override
      public boolean key(int key, int mods, UiContext ctx) {
         if (this.isFocused() && UiKeys.activate(key) && !UiKeys.ctrl(mods)) {
            this.activate(ctx);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public String narration(UiContext ctx) {
         return this.name;
      }
   }
}

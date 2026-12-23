package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddons;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiItem;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.core.UiTexture;
import dev.rilith.swinginglanterns.client.ui.input.FocusChain;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class AddonCard extends Widget {
   public static final String KEY_INSTALLED = "addon.swinginglanterns.installed";
   public static final String KEY_OFF = "addon.swinginglanterns.off";
   public static final String KEY_IDLE = "addon.swinginglanterns.idle";
   public static final String KEY_IDLE_DESC = "addon.swinginglanterns.idle.desc";
   public static final String KEY_IDLE_AMENDMENTS = "addon.swinginglanterns.idle.amendments";
   public static final String KEY_UPDATE = "addon.swinginglanterns.update";
   public static final String KEY_UPDATE_DESC = "addon.swinginglanterns.update.desc";
   public static final String KEY_UPDATE_ACTION = "addon.swinginglanterns.update.action";
   public static final String KEY_RESET_CARD = "addon.swinginglanterns.reset_card";
   public static final String MODMENU_NAME_PREFIX = "modmenu.nameTranslation.";
   public static final int ICON = 32;
   public static final int ICON_SMALL = 24;
   private static final int PAD = 6;
   private static final int ACCENT_W = 2;
   private static final int ACCENT_INSET = 4;
   private static final int TEXT_GAP = 6;
   private static final int NAME_Y = 8;
   private static final int SUBTITLE_GAP = 12;
   private static final int BADGE_GAP = 4;
   private static final int CONTROL_RIGHT = 8;
   private static final int CONTROL_Y = 9;
   private static final int ROW_INSET = 2;
   private static final int SUB_HEADER_H = 14;
   private static final int STORE_ROW_H = 18;
   private static final int STORE_GAP = 4;
   private static final int BOTTOM_PAD = 4;
   private static final int FOOTER_H = 20;
   private final String modId;
   private final OfficialAddon official;
   private AddonCard.State state = AddonCard.State.INSTALLED;
   private String typeId;
   private String nameOverride;
   private String subtitle;
   private int requiredApi;
   private int currentApi;
   private boolean compact;
   private UiItem fallbackItem;
   private Widget headerControl;
   private int controlW;
   private int controlH;
   private final List<Widget> rowWidgets = new ArrayList<>();
   private final List<String> rowHeaders = new ArrayList<>();
   private final List<Integer> rowHeights = new ArrayList<>();
   private final Badge badge = new Badge(Badge.Variant.INSTALLED, "addon.swinginglanterns.installed");
   private final UiButton reset;
   private final UiButton modrinth;
   private final UiButton curseforge;
   private Optional<String> modrinthUrl = Optional.empty();
   private Optional<String> curseforgeUrl = Optional.empty();
   private Runnable onReset;
   private Consumer<String> onOpenLink;
   private Consumer<String> onHover;
   private boolean wasHovered;
   private UiContext eventCtx;
   private int textEpoch = Integer.MIN_VALUE;
   private String name = "";
   private String message;
   private String updateAction = "";
   private List<String> messageLines = List.of();
   private boolean iconResolved;
   private UiTexture iconTexture;
   private UiItem iconItem;
   private int iconSize = 32;
   private int textX;
   private int headerH;
   private int messageY;
   private int storeRowY = -1;
   private boolean badgeBelow;

   public AddonCard(String modId) {
      this.modId = Objects.requireNonNull(modId, "modId");
      this.official = OfficialAddons.byModId(modId).orElse(null);
      this.reset = UiButton.icon(Sprites.RESET, this::resetClicked);
      this.modrinth = new UiButton(UiButton.Variant.MODRINTH, () -> this.openLink(this.modrinthUrl)).label("Modrinth");
      this.curseforge = new UiButton(UiButton.Variant.CURSEFORGE, () -> this.openLink(this.curseforgeUrl)).label("CurseForge");
      this.reset.setVisible(false);
      this.modrinth.setVisible(false);
      this.curseforge.setVisible(false);
   }

   public String modId() {
      return this.modId;
   }

   public OfficialAddon official() {
      return this.official;
   }

   public AddonCard.State state() {
      return this.state;
   }

   public void setState(AddonCard.State state) {
      this.state = Objects.requireNonNull(state, "state");
      this.textEpoch = Integer.MIN_VALUE;
   }

   public void setTypeId(String typeId) {
      this.typeId = typeId;
   }

   public void setName(String name) {
      this.nameOverride = name;
      this.textEpoch = Integer.MIN_VALUE;
   }

   public void setSubtitle(String subtitle) {
      this.subtitle = subtitle;
   }

   public void setUpdateNeeded(int requiredApi, int currentApi) {
      this.requiredApi = requiredApi;
      this.currentApi = currentApi;
      this.setState(AddonCard.State.UPDATE_NEEDED);
   }

   public void setCompact(boolean compact) {
      this.compact = compact;
   }

   public void setFallbackItem(UiItem item) {
      this.fallbackItem = item;
      this.iconResolved = false;
   }

   public void setHeaderControl(Widget control, int width, int height) {
      this.headerControl = control;
      this.controlW = width;
      this.controlH = height;
   }

   public void addRow(Widget row, int height) {
      this.rowWidgets.add(Objects.requireNonNull(row, "row"));
      this.rowHeaders.add(null);
      this.rowHeights.add(height);
   }

   public void addSubHeader(String text) {
      this.rowWidgets.add(null);
      this.rowHeaders.add(text == null ? "" : text);
      this.rowHeights.add(14);
   }

   public void clearRows() {
      this.rowWidgets.clear();
      this.rowHeaders.clear();
      this.rowHeights.clear();
   }

   public AddonCard onReset(Runnable onReset) {
      this.onReset = onReset;
      return this;
   }

   public void setStoreLinks(Optional<String> modrinthUrl, Optional<String> curseforgeUrl) {
      this.modrinthUrl = modrinthUrl == null ? Optional.empty() : modrinthUrl;
      this.curseforgeUrl = curseforgeUrl == null ? Optional.empty() : curseforgeUrl;
   }

   public AddonCard onOpenLink(Consumer<String> onOpenLink) {
      this.onOpenLink = onOpenLink;
      return this;
   }

   public AddonCard onHover(Consumer<String> onHover) {
      this.onHover = onHover;
      return this;
   }

   public Badge badge() {
      return this.badge;
   }

   public UiButton resetButton() {
      return this.reset;
   }

   public UiButton modrinthButton() {
      return this.modrinth;
   }

   public UiButton curseforgeButton() {
      return this.curseforge;
   }

   public String shownName() {
      return this.name;
   }

   public static String displayName(UiPlatform platform, String modId) {
      String modMenu = "modmenu.nameTranslation." + modId;
      if (platform.has(modMenu)) {
         return platform.tr(modMenu);
      }

      Optional<OfficialAddon> addon = OfficialAddons.byModId(modId);
      return addon.isPresent() && platform.has(addon.get().key("name")) ? platform.tr(addon.get().key("name")) : modId;
   }

   public void addFocusTargets(FocusChain chain) {
      if (this.headerControl != null && this.showsControl()) {
         chain.add(this.headerControl);
      }

      if (this.state == AddonCard.State.INSTALLED) {
         for (Widget row : this.rowWidgets) {
            if (row != null) {
               chain.add(row);
            }
         }
      }

      chain.add(this.modrinth);
      chain.add(this.curseforge);
      chain.add(this.reset);
   }

   public int layout(UiContext ctx, int x, int y, int width) {
      this.refreshText(ctx);
      this.iconSize = this.compact ? 24 : 32;
      this.textX = x + 6 + this.iconSize + 6;
      int right = x + width;
      int bottom = y + 6 + this.iconSize + 2;
      this.badgeBelow = ctx.textWidth(this.name) + 4 + this.badge.preferredWidth(ctx) > this.nameRoom(right);
      boolean secondLine = this.subtitle != null && !this.subtitle.isEmpty() || this.badgeBelow;
      int lineY = y + 8 + 12 + (secondLine ? 10 : 0);
      this.messageY = lineY;
      this.messageLines = this.message == null ? List.of() : ctx.wrap(this.message, Math.max(1, right - 6 - this.textX));
      if (!this.messageLines.isEmpty()) {
         bottom = Math.max(bottom, this.messageY + this.messageLines.size() * 10 + 2);
      }

      if (this.headerControl != null) {
         this.headerControl.setVisible(this.showsControl());
         this.headerControl.setBounds(right - 8 - this.controlW, y + 9, this.controlW, this.controlH);
      }

      this.storeRowY = -1;
      boolean stores = this.state == AddonCard.State.UPDATE_NEEDED;
      this.modrinth.setVisible(stores && this.modrinthUrl.isPresent());
      this.curseforge.setVisible(stores && this.curseforgeUrl.isPresent());
      if (stores) {
         this.storeRowY = bottom + 2;
         int at = right - 8;
         if (this.curseforge.isVisible()) {
            int cw = this.curseforge.preferredWidth(ctx);
            at -= cw;
            this.curseforge.setBounds(at, this.storeRowY, cw, 18);
            at -= 4;
         }

         if (this.modrinth.isVisible()) {
            int mw = this.modrinth.preferredWidth(ctx);
            at -= mw;
            this.modrinth.setBounds(at, this.storeRowY, mw, 18);
         }

         bottom = this.storeRowY + 18 + 4;
      }

      this.headerH = bottom - y;
      boolean rowsShown = this.state == AddonCard.State.INSTALLED;

      for (int i = 0; i < this.rowWidgets.size(); i++) {
         Widget row = this.rowWidgets.get(i);
         int rowH = this.rowHeights.get(i);
         if (row != null) {
            row.setVisible(rowsShown);
            if (rowsShown) {
               row.setBounds(x + 2, bottom, width - 4, rowH);
            }
         }

         if (rowsShown) {
            bottom += rowH;
         }
      }

      this.reset.setVisible(rowsShown && this.onReset != null);
      if (this.reset.isVisible()) {
         int size = 16;
         this.reset.setBounds(right - 6 - size, bottom, size, size);
         this.reset.setTooltip(ctx.tr("addon.swinginglanterns.reset_card"), null);
         bottom += 20;
      }

      bottom += 4;
      this.setBounds(x, y, width, bottom - y);
      return this.h;
   }

   private boolean showsControl() {
      return this.state == AddonCard.State.INSTALLED || this.state == AddonCard.State.OFF;
   }

   @Override
   protected void onNotDrawn() {
      for (int i = 0; i < this.rowWidgets.size(); i++) {
         Widget row = this.rowWidgets.get(i);
         if (row != null) {
            row.notDrawn();
         }
      }

      if (this.wasHovered) {
         this.wasHovered = false;
         if (this.onHover != null) {
            this.onHover.accept(null);
         }
      }
   }

   private int nameRoom(int right) {
      return right - this.textX - (this.headerControl != null && this.showsControl() ? this.controlW + 8 + 4 : 6);
   }

   public boolean badgeBelowName() {
      return this.badgeBelow;
   }

   private void refreshText(UiContext ctx) {
      if (this.textEpoch != ctx.textEpoch()) {
         this.textEpoch = ctx.textEpoch();
         UiPlatform platform = ctx.platform();
         this.name = this.nameOverride != null ? this.nameOverride : displayName(platform, this.modId);
         switch (this.state) {
            case INSTALLED:
               this.badge.setVariant(Badge.Variant.INSTALLED);
               this.badge.setKey("addon.swinginglanterns.installed");
               this.message = null;
               break;
            case OFF:
               this.badge.setVariant(Badge.Variant.OFF);
               this.badge.setKey("addon.swinginglanterns.off");
               this.message = null;
               break;
            case IDLE:
               this.badge.setVariant(Badge.Variant.IDLE);
               this.badge.setKey("addon.swinginglanterns.idle");
               this.message = ctx.tr(
                  OfficialAddons.SIGNS.modId().equals(this.modId) ? "addon.swinginglanterns.idle.amendments" : "addon.swinginglanterns.idle.desc"
               );
               break;
            case UPDATE_NEEDED:
               this.badge.setVariant(Badge.Variant.UPDATE_NEEDED);
               this.badge.setKey("addon.swinginglanterns.update");
               this.message = ctx.tr("addon.swinginglanterns.update.desc", this.requiredApi, this.currentApi);
         }

         this.updateAction = ctx.tr("addon.swinginglanterns.update.action");
      }
   }

   private void resolveIcon(UiPlatform platform) {
      if (!this.iconResolved) {
         this.iconResolved = true;
         UiTexture candidate = this.official != null ? Sprites.addonIcon(this.official) : Sprites.modIcon(this.modId);
         this.iconTexture = platform.textureExists(candidate) ? candidate : null;
         if (this.fallbackItem != null) {
            this.iconItem = this.fallbackItem;
         } else if (this.official != null) {
            this.iconItem = UiItem.of(this.official.fallbackItems());
         } else {
            this.iconItem = UiItem.LANTERN;
         }
      }
   }

   private int accentColour() {
      return switch (this.state) {
         case INSTALLED -> -6567090;
         case OFF, IDLE -> -8031649;
         case UPDATE_NEEDED -> -1748163;
      };
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.eventCtx = ctx;
      if (this.textEpoch != ctx.textEpoch()) {
         this.layout(ctx, this.x, this.y, this.w);
      }

      this.resolveIcon(ctx.platform());
      boolean hovered = this.isHovered();
      if (hovered != this.wasHovered) {
         this.wasHovered = hovered;
         if (this.onHover != null) {
            this.onHover.accept(hovered ? this.typeId : null);
         }
      }

      Paint.roundPanel(c, this.x, this.y, this.w, this.h, 3, -300083695, hovered ? -10730187 : -12899037);
      c.fill(this.x, this.y + 4, this.x + 2, this.y + this.h - 4, this.accentColour());
      this.drawIcon(c, this.x + 6, this.y + 6);
      int right = this.x + this.w;
      int nameRoom = this.nameRoom(right);
      int badgeW = this.badge.preferredWidth(ctx);
      int nameY = this.y + 8;
      int subtitleX = this.textX;
      if (this.badgeBelow) {
         c.text(ctx.trim(this.name, Math.max(0, nameRoom)), this.textX, nameY, -529187, false);
         this.badge.setBounds(this.textX, nameY + 12 - 1, Math.min(badgeW, Math.max(0, nameRoom)), 10);
         subtitleX = this.textX + badgeW + 4;
      } else {
         String shownName = ctx.trim(this.name, Math.max(0, nameRoom - badgeW - 4));
         c.text(shownName, this.textX, nameY, -529187, false);
         this.badge.setBounds(this.textX + ctx.textWidth(shownName) + 4, nameY - 1, badgeW, 10);
      }

      this.badge.draw(c, ctx);
      if (this.subtitle != null && !this.subtitle.isEmpty()) {
         int room = this.textX + nameRoom - subtitleX;
         if (room > 0) {
            c.text(ctx.trim(this.subtitle, room), subtitleX, nameY + 12, -4018534, false);
         }
      }

      for (int i = 0; i < this.messageLines.size(); i++) {
         c.text(this.messageLines.get(i), this.textX, this.messageY + i * 10, -4018534, false);
      }

      if (this.storeRowY >= 0) {
         int leftOf = this.modrinth.isVisible() ? this.modrinth.x() : (this.curseforge.isVisible() ? this.curseforge.x() : right - 6);
         String action = ctx.trim(this.updateAction, Math.max(0, leftOf - 4 - this.textX));
         c.text(action, this.textX, this.storeRowY + 4 + 1, -8031649, false);
         this.modrinth.draw(c, ctx);
         this.curseforge.draw(c, ctx);
      }

      if (this.headerControl != null) {
         this.headerControl.draw(c, ctx);
      }

      if (this.state == AddonCard.State.INSTALLED) {
         int rowY = this.y + this.headerH;

         for (int i = 0; i < this.rowWidgets.size(); i++) {
            Widget row = this.rowWidgets.get(i);
            if (row != null) {
               row.draw(c, ctx);
            } else {
               String header = this.rowHeaders.get(i);
               c.text(ctx.trim(header, Math.max(0, this.w - 24)), this.x + 2 + 8, rowY + 3, -8031649, false);
            }

            rowY += this.rowHeights.get(i);
         }
      }

      this.reset.draw(c, ctx);
   }

   private void drawIcon(UiCanvas c, int ix, int iy) {
      if (this.iconTexture != null) {
         Sprites.drawWhole(c, this.iconTexture, ix, iy, this.iconSize, this.iconSize, -1);
      } else {
         Paint.roundRect(c, ix, iy, this.iconSize, this.iconSize, 3, -15528437);
         if (this.iconItem != null) {
            int off = (this.iconSize - 16) / 2;
            c.item(this.iconItem, ix + off, iy + off);
         }
      }
   }

   private void resetClicked() {
      if (this.onReset != null) {
         this.onReset.run();
      }
   }

   private void openLink(Optional<String> url) {
      if (!url.isEmpty()) {
         if (this.onOpenLink != null) {
            this.onOpenLink.accept(url.get());
         } else if (this.eventCtx != null) {
            this.eventCtx.platform().openLink(url.get());
         }
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      this.eventCtx = ctx;
      if (!this.contains(mx, my)) {
         return false;
      }

      if (this.headerControl != null && this.headerControl.isVisible() && this.headerControl.mouseDown(mx, my, button, ctx)) {
         return true;
      }

      if (this.state == AddonCard.State.INSTALLED) {
         for (Widget row : this.rowWidgets) {
            if (row != null && row.isVisible() && row.mouseDown(mx, my, button, ctx)) {
               return true;
            }
         }
      }

      return this.modrinth.mouseDown(mx, my, button, ctx) || this.curseforge.mouseDown(mx, my, button, ctx) || this.reset.mouseDown(mx, my, button, ctx);
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      this.eventCtx = ctx;
      if (this.headerControl != null && this.headerControl.mouseUp(mx, my, button, ctx)) {
         return true;
      }

      for (Widget row : this.rowWidgets) {
         if (row != null && row.mouseUp(mx, my, button, ctx)) {
            return true;
         }
      }

      return this.modrinth.mouseUp(mx, my, button, ctx) || this.curseforge.mouseUp(mx, my, button, ctx) || this.reset.mouseUp(mx, my, button, ctx);
   }

   @Override
   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      if (this.headerControl != null && this.headerControl.mouseDrag(mx, my, button, dx, dy, ctx)) {
         return true;
      }

      for (Widget row : this.rowWidgets) {
         if (row != null && row.mouseDrag(mx, my, button, dx, dy, ctx)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void setVisible(boolean visible) {
      super.setVisible(visible);
      if (!visible && this.wasHovered) {
         this.wasHovered = false;
         if (this.onHover != null) {
            this.onHover.accept(null);
         }
      }
   }

   @Override
   public String narration(UiContext ctx) {
      return this.name;
   }

   public enum State {
      INSTALLED,
      OFF,
      IDLE,
      UPDATE_NEEDED;
   }
}

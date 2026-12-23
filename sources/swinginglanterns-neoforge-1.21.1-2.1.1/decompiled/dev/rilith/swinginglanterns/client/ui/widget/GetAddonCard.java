package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.addons.StoreLinks;
import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiItem;
import dev.rilith.swinginglanterns.client.ui.core.UiTexture;
import dev.rilith.swinginglanterns.client.ui.input.FocusChain;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class GetAddonCard extends Widget {
   public static final String KEY_FREE_BADGE = "addon.swinginglanterns.free_badge";
   public static final String KEY_COMING_SOON = "addon.swinginglanterns.coming_soon";
   public static final String KEY_TRY = "addon.swinginglanterns.try";
   public static final String KEY_TRY_STOP = "addon.swinginglanterns.try.stop";
   public static final String KEY_GET_HINT = "addon.swinginglanterns.get_hint";
   public static final int ICON = 40;
   private static final int PAD = 6;
   private static final int ACCENT_W = 2;
   private static final int ACCENT_INSET = 4;
   private static final int TEXT_GAP = 6;
   private static final int TITLE_Y = 8;
   private static final int BADGE_GAP = 4;
   private static final int PITCH_GAP = 12;
   private static final int BULLET_GAP = 3;
   private static final int BULLET_TEXT_X = 7;
   private static final int SECTION_GAP = 4;
   private static final int BUTTON_H = 18;
   private static final int BUTTON_GAP = 4;
   private static final int RIGHT_PAD = 8;
   private static final int GLOW_SPREAD = 8;
   private static final float BOB_PX = 1.5F;
   private static final float[] SHIMMER = new float[]{0.12F, 0.25F, 0.4F, 0.5F, 0.4F, 0.25F, 0.12F};
   private static final int FEATURES = 3;
   private final OfficialAddon addon;
   private final Optional<String> modrinthUrl;
   private final Optional<String> curseforgeUrl;
   private final UiButton tryButton;
   private final UiButton modrinth;
   private final UiButton curseforge;
   private final Badge free = new Badge(Badge.Variant.FREE, "addon.swinginglanterns.free_badge");
   private final Badge comingSoon = new Badge(Badge.Variant.MUTED, "addon.swinginglanterns.coming_soon");
   private Consumer<OfficialAddon> onTry;
   private Consumer<String> onOpenLink;
   private boolean demoActive;
   private UiContext eventCtx;
   private int textEpoch = Integer.MIN_VALUE;
   private String name = "";
   private String pitch = "";
   private final String[] features = new String[3];
   private String hint;
   private List<String> pitchLines = List.of();
   private final List<List<String>> featureLines = new ArrayList<>(List.of(List.of(), List.of(), List.of()));
   private final int[] featureTops = new int[3];
   private List<String> hintLines = List.of();
   private boolean iconResolved;
   private UiTexture iconTexture;
   private UiItem iconItem;
   private int textX;
   private int pitchY;
   private int bulletsY;
   private int buttonsY;
   private int hintY;
   private long shimmerStart = Long.MIN_VALUE;

   public GetAddonCard(OfficialAddon addon, Optional<String> modrinthUrl, Optional<String> curseforgeUrl) {
      this.addon = Objects.requireNonNull(addon, "addon");
      this.modrinthUrl = modrinthUrl == null ? Optional.empty() : modrinthUrl;
      this.curseforgeUrl = curseforgeUrl == null ? Optional.empty() : curseforgeUrl;
      this.tryButton = UiButton.of(UiButton.Variant.SECONDARY, "addon.swinginglanterns.try", this::tryClicked).icon(Sprites.EYE);
      this.modrinth = new UiButton(UiButton.Variant.MODRINTH, () -> this.open(this.modrinthUrl)).label("Modrinth");
      this.curseforge = new UiButton(UiButton.Variant.CURSEFORGE, () -> this.open(this.curseforgeUrl)).label("CurseForge");
      this.modrinth.setVisible(this.modrinthUrl.isPresent());
      this.curseforge.setVisible(this.curseforgeUrl.isPresent());
      this.tryButton.setVisible(true);
   }

   public static GetAddonCard forCatalogue(OfficialAddon addon, String mcVersion, String loaderName) {
      return new GetAddonCard(addon, StoreLinks.modrinth(addon, mcVersion, loaderName), StoreLinks.curseforge(addon));
   }

   public OfficialAddon addon() {
      return this.addon;
   }

   public GetAddonCard onTry(Consumer<OfficialAddon> onTry) {
      this.onTry = onTry;
      return this;
   }

   public GetAddonCard onOpenLink(Consumer<String> onOpenLink) {
      this.onOpenLink = onOpenLink;
      return this;
   }

   public void setDemoActive(boolean active) {
      if (this.demoActive != active) {
         this.demoActive = active;
         this.tryButton.labelKey(active ? "addon.swinginglanterns.try.stop" : "addon.swinginglanterns.try").icon(active ? Sprites.CLOSE : Sprites.EYE);
      }
   }

   public boolean demoActive() {
      return this.demoActive;
   }

   public boolean comingSoon() {
      return this.modrinthUrl.isEmpty() && this.curseforgeUrl.isEmpty();
   }

   public void startShimmer(UiContext ctx) {
      if (ctx.ambientMotion()) {
         this.shimmerStart = ctx.now();
      }
   }

   public UiButton tryButton() {
      return this.tryButton;
   }

   public UiButton modrinthButton() {
      return this.modrinth;
   }

   public UiButton curseforgeButton() {
      return this.curseforge;
   }

   public String hintText() {
      return this.hint;
   }

   public void addFocusTargets(FocusChain chain) {
      chain.add(this.tryButton);
      chain.add(this.modrinth);
      chain.add(this.curseforge);
   }

   public int layout(UiContext ctx, int x, int y, int width) {
      this.refreshText(ctx);
      int right = x + width;
      this.textX = x + 6 + 40 + 6;
      int textW = Math.max(1, right - 8 - this.textX);
      this.pitchY = y + 8 + 12;
      this.pitchLines = ctx.wrap(this.pitch, textW);
      this.bulletsY = this.pitchY + this.pitchLines.size() * 10 + 4;
      int bulletRoom = Math.max(1, right - 8 - this.textX - 7);
      int bulletLines = 0;

      for (int i = 0; i < 3; i++) {
         List<String> lines = ctx.wrap(this.features[i], bulletRoom);
         this.featureLines.set(i, lines);
         this.featureTops[i] = bulletLines;
         bulletLines += Math.max(1, lines.size());
      }

      int textBottom = this.bulletsY + bulletLines * 10;
      this.buttonsY = Math.max(y + 6 + 40, textBottom) + 4;
      int tryW = this.tryButton.isVisible() ? Math.max(this.tryButton.preferredWidth(ctx), this.widestTryLabel(ctx)) : 0;
      this.tryButton.setBounds(x + 6, this.buttonsY, tryW, 18);
      int mw = this.modrinth.isVisible() ? this.modrinth.preferredWidth(ctx) : 0;
      int cw = this.curseforge.isVisible() ? this.curseforge.preferredWidth(ctx) : 0;
      int storesW = mw + cw + (mw > 0 && cw > 0 ? 4 : 0);
      if (this.comingSoon()) {
         storesW = this.comingSoon.preferredWidth(ctx);
      }

      int storesY = this.buttonsY;
      int left = x + 6 + (tryW > 0 ? tryW + 4 : 0);
      if (left + storesW > right - 8) {
         storesY = this.buttonsY + 18 + 4;
      }

      int at = right - 8;
      if (this.comingSoon()) {
         this.comingSoon.setBounds(at - storesW, storesY + 4, storesW, 10);
      }

      if (cw > 0) {
         at -= cw;
         this.curseforge.setBounds(at, storesY, cw, 18);
         at -= 4;
      }

      if (mw > 0) {
         at -= mw;
         this.modrinth.setBounds(at, storesY, mw, 18);
      }

      boolean anyRow = tryW > 0 || storesW > 0;
      int bottom = anyRow ? Math.max(this.buttonsY, storesY) + 18 : this.buttonsY - 4;
      this.hintY = bottom + 4;
      this.hintLines = this.hint == null ? List.of() : ctx.wrap(this.hint, Math.max(1, width - 6 - 8));
      bottom = this.hintLines.isEmpty() ? bottom + 6 : this.hintY + this.hintLines.size() * 10 + 6 - 2;
      this.setBounds(x, y, width, bottom - y);
      return this.h;
   }

   private int widestTryLabel(UiContext ctx) {
      int widest = Math.max(ctx.textWidth(ctx.tr("addon.swinginglanterns.try")), ctx.textWidth(ctx.tr("addon.swinginglanterns.try.stop")));
      return widest + Sprites.EYE.w() + 4 + 16;
   }

   private void refreshText(UiContext ctx) {
      if (this.textEpoch != ctx.textEpoch()) {
         this.textEpoch = ctx.textEpoch();
         this.name = ctx.tr(this.addon.key("name"));
         this.pitch = ctx.tr(this.addon.key("pitch"));

         for (int i = 0; i < 3; i++) {
            this.features[i] = ctx.tr(this.addon.key("f" + (i + 1)));
         }

         String loader = loaderDisplayName(ctx.platform().loaderName());
         String version = ctx.platform().minecraftVersion();
         this.hint = !this.comingSoon() && loader != null && version != null && !version.isEmpty()
            ? ctx.tr("addon.swinginglanterns.get_hint", loader, version)
            : null;
      }
   }

   public static String loaderDisplayName(String loaderName) {
      if (loaderName == null) {
         return null;
      }

      return switch (loaderName.toLowerCase(Locale.ROOT)) {
         case "fabric" -> "Fabric";
         case "neoforge" -> "NeoForge";
         case "forge" -> "Forge";
         default -> null;
      };
   }

   private void resolveIcon(UiContext ctx) {
      if (!this.iconResolved) {
         this.iconResolved = true;
         UiTexture bundled = Sprites.addonIcon(this.addon);
         this.iconTexture = ctx.platform().textureExists(bundled) ? bundled : null;
         this.iconItem = UiItem.of(this.addon.fallbackItems());
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.eventCtx = ctx;
      if (this.textEpoch != ctx.textEpoch()) {
         this.layout(ctx, this.x, this.y, this.w);
      }

      this.resolveIcon(ctx);
      Paint.roundPanel(c, this.x, this.y, this.w, this.h, 3, -300083695, this.isHovered() ? -10730187 : -12899037);
      c.fill(this.x, this.y + 4, this.x + 2, this.y + this.h - 4, -1467874);
      boolean ambient = ctx.ambientMotion();
      int bob = ambient ? Math.round((Easing.wave01(ctx.now(), 2400.0F) * 2.0F - 1.0F) * 1.5F) : 0;
      int ix = this.x + 6;
      int iy = this.y + 6 + bob;
      Sprites.drawWhole(c, Sprites.GLOW, ix - 8, iy - 8, 56, 56, 1442820935);
      if (this.iconTexture != null) {
         Sprites.drawWhole(c, this.iconTexture, ix, iy, 40, 40, -1);
      } else {
         Paint.roundRect(c, ix, iy, 40, 40, 3, -15528437);
         c.item(this.iconItem, ix + 12, iy + 12);
      }

      int right = this.x + this.w;
      int freeW = this.free.preferredWidth(ctx);
      String shownName = ctx.trim(this.name, Math.max(0, right - 8 - this.textX - freeW - 4));
      int nameW = ctx.textWidth(shownName);
      int titleY = this.y + 8;
      c.text(shownName, this.textX, titleY, -529187, false);
      this.free.setBounds(this.textX + nameW + 4, titleY - 1, freeW, 10);
      this.free.draw(c, ctx);
      this.drawShimmer(c, ctx, this.textX, titleY, nameW);

      for (int i = 0; i < this.pitchLines.size(); i++) {
         c.text(this.pitchLines.get(i), this.textX, this.pitchY + i * 10, -4018534, false);
      }

      for (int i = 0; i < 3; i++) {
         int ly = this.bulletsY + this.featureTops[i] * 10;
         Sprites.draw(c, Sprites.DIAMOND, this.textX, ly + 3, -1467874);
         List<String> lines = this.featureLines.get(i);

         for (int j = 0; j < lines.size(); j++) {
            c.text(lines.get(j), this.textX + 7, ly + j * 10, -4018534, false);
         }
      }

      this.tryButton.draw(c, ctx);
      if (this.demoActive && this.tryButton.isVisible()) {
         Paint.roundBorder(
            c,
            this.tryButton.x(),
            this.tryButton.y() + this.tryButton.pressOffset(),
            this.tryButton.width(),
            this.tryButton.height() - this.tryButton.pressOffset(),
            2,
            -1467874
         );
      }

      this.modrinth.draw(c, ctx);
      this.curseforge.draw(c, ctx);
      if (this.comingSoon()) {
         this.comingSoon.draw(c, ctx);
      }

      for (int i = 0; i < this.hintLines.size(); i++) {
         c.text(this.hintLines.get(i), this.x + 6, this.hintY + i * 10, -8031649, false);
      }
   }

   private void drawShimmer(UiCanvas c, UiContext ctx, int tx, int ty, int titleW) {
      if (this.shimmerStart != Long.MIN_VALUE) {
         long elapsed = ctx.now() - this.shimmerStart;
         if (ctx.ambientMotion() && !((float)elapsed >= 600.0F) && elapsed >= 0L) {
            float t = Easing.IN_OUT_SINE.apply((float)elapsed / 600.0F);
            int band = SHIMMER.length;
            int start = tx - band + Math.round(t * (titleW + band));
            c.pushClip(tx, ty - 1, tx + titleW, ty + 9);

            for (int i = 0; i < band; i++) {
               int col = start + i;
               c.fill(col, ty - 1, col + 1, ty + 9, Theme.withAlpha(-14502, SHIMMER[i]));
            }

            c.popClip();
         } else {
            this.shimmerStart = elapsed < 0L ? this.shimmerStart : Long.MIN_VALUE;
         }
      }
   }

   private void tryClicked() {
      if (this.onTry != null) {
         this.onTry.accept(this.addon);
      }
   }

   private void open(Optional<String> url) {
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
      return !this.contains(mx, my)
         ? false
         : this.tryButton.mouseDown(mx, my, button, ctx) || this.modrinth.mouseDown(mx, my, button, ctx) || this.curseforge.mouseDown(mx, my, button, ctx);
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      this.eventCtx = ctx;
      return this.tryButton.mouseUp(mx, my, button, ctx) || this.modrinth.mouseUp(mx, my, button, ctx) || this.curseforge.mouseUp(mx, my, button, ctx);
   }

   @Override
   public String narration(UiContext ctx) {
      return this.name;
   }
}

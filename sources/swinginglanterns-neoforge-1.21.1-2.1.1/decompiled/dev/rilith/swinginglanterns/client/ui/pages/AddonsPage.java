package dev.rilith.swinginglanterns.client.ui.pages;

import dev.rilith.swinginglanterns.client.ui.addons.AddonCatalog;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.addons.StoreLinks;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.layout.ScreenLayout;
import dev.rilith.swinginglanterns.client.ui.schema.AddonSchema;
import dev.rilith.swinginglanterns.client.ui.schema.OptionSpec;
import dev.rilith.swinginglanterns.client.ui.schema.PageId;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import dev.rilith.swinginglanterns.client.ui.widget.AddonCard;
import dev.rilith.swinginglanterns.client.ui.widget.GetAddonCard;
import dev.rilith.swinginglanterns.client.ui.widget.OptionRow;
import dev.rilith.swinginglanterns.client.ui.widget.ToggleSwitch;
import dev.rilith.swinginglanterns.client.ui.widget.UiContext;
import dev.rilith.swinginglanterns.client.ui.widget.Widget;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class AddonsPage extends Page {
   public static final String KEY_SECTION_INSTALLED = "addon.swinginglanterns.section.installed";
   public static final String KEY_SECTION_GET = "addon.swinginglanterns.section.get";
   public static final String KEY_FREE = "addon.swinginglanterns.free";
   public static final String KEY_ALL_INSTALLED = "addon.swinginglanterns.all_installed";
   private static final String TYPE_NAME_PREFIX = "swingingtype.";
   public static final int TWO_COLUMNS_FROM = 400;
   private static final int CARD_GAP = 6;
   private static final int CARD_INSET = 8;
   private static boolean shimmered;
   private final List<AddonCard> installed = new ArrayList<>();
   private final List<ToggleSwitch> headerSwitches = new ArrayList<>();
   private final List<OptionSpec> headerSpecs = new ArrayList<>();
   private final List<List<String>> cardTypes = new ArrayList<>();
   private final List<List<OptionRow>> cardRows = new ArrayList<>();
   private final List<GetAddonCard> getCards = new ArrayList<>();
   private final AddonsPage.Pulse pulse = new AddonsPage.Pulse();
   private String focusedAddon;
   private Page.SectionHeader installedHeader;
   private Page.SectionHeader getHeader;
   private Page.TextLine allInstalled;
   private boolean offers = true;

   public AddonsPage(Page.Host host) {
      super(host, PageId.ADDONS, true);
   }

   @Override
   protected boolean stacked() {
      return false;
   }

   @Override
   protected void build(UiContext ctx) {
      AddonCatalog builtFor = this.host.catalog();
      UiPlatform platform = ctx.platform();
      AddonSchema schema = this.host.addonSchema();

      for (AddonCatalog.Card entry : builtFor.officialCards()) {
         if (entry.installed()) {
            this.buildInstalled(entry, schema, platform);
         }
      }

      for (AddonCatalog.Card entry : builtFor.thirdPartyCards()) {
         this.buildInstalled(entry, schema, platform);
      }

      this.offers = this.host.schema().features().addonsUi();

      for (AddonCatalog.Card entry : builtFor.officialCards()) {
         if (this.offers && !entry.installed()) {
            OfficialAddon addon = entry.official();
            GetAddonCard card = GetAddonCard.forCatalogue(addon, platform.minecraftVersion(), platform.loaderName())
               .onTry(this.host::toggleDemo)
               .onOpenLink(this.host::openLink);
            this.getCards.add(card);
         }
      }

      this.installedHeader = new Page.SectionHeader("addon.swinginglanterns.section.installed");
      this.getHeader = new Page.SectionHeader("addon.swinginglanterns.section.get");
      this.getHeader.setCaptionKey("addon.swinginglanterns.free");
      this.allInstalled = new Page.TextLine("addon.swinginglanterns.all_installed", null).centred(true);
   }

   private void buildInstalled(AddonCatalog.Card entry, AddonSchema schema, UiPlatform platform) {
      AddonCard card = new AddonCard(entry.modId());
      List<String> types = entry.typeIds();
      List<OptionRow> rowsOfCard = new ArrayList<>();
      ToggleSwitch header = null;
      OptionSpec headerSpec = null;
      switch (entry.state()) {
         case IDLE:
            card.setState(AddonCard.State.IDLE);
            break;
         case UPDATE_NEEDED:
            card.setUpdateNeeded(entry.requiredApi(), 1);
            card.setStoreLinks(StoreLinks.swingingLanternsModrinth(platform.minecraftVersion(), platform.loaderName()), StoreLinks.swingingLanternsCurseforge());
            break;
         default:
            card.setState(AddonCard.State.INSTALLED);
            boolean single = types.size() == 1;

            for (String typeId : types) {
               AddonSchema.Card rows = schema.card(typeId);
               if (rows != null) {
                  if (single) {
                     headerSpec = rows.enabled();
                     header = (ToggleSwitch)this.makeControl(headerSpec);
                     String typeName = typeName(platform, typeId);
                     card.setSubtitle(typeName);
                  }

                  for (OptionSpec option : rows.options()) {
                     if (!single || option != rows.enabled()) {
                        rowsOfCard.add(this.makeRow(option));
                     }
                  }
               }
            }

            card.onReset(() -> this.host.resetAddon(types));
      }

      if (!types.isEmpty()) {
         card.setTypeId(types.get(0));
      }

      card.onHover(typeIdx -> this.host.preview().setFocusAddon(typeIdx));
      card.onOpenLink(this.host::openLink);
      this.installed.add(card);
      this.headerSwitches.add(header);
      this.headerSpecs.add(headerSpec);
      this.cardTypes.add(types);
      this.cardRows.add(rowsOfCard);
   }

   private static String typeName(UiPlatform platform, String typeId) {
      String key = "swingingtype." + typeId.replace(':', '.');
      return platform.has(key) ? platform.tr(key) : null;
   }

   @Override
   protected void layoutContent(UiContext ctx, ScreenLayout layout, int x, int top, int width) {
      this.focusTargets.clear();
      int lines = layout.descriptionLines();
      boolean small = layout.width() < 480;
      int cardX = x + 8;
      int cardW = Math.max(0, width - 16);
      if (!this.installed.isEmpty()) {
         this.installedHeader.setBounds(x, this.nextTop(), width, 24);
         this.addHere(this.installedHeader);

         for (int i = 0; i < this.installed.size(); i++) {
            AddonCard card = this.installed.get(i);
            this.syncState(i);
            card.setCompact(small);
            card.clearRows();
            ToggleSwitch header = this.headerSwitches.get(i);
            if (header != null) {
               card.setHeaderControl(header, Math.max(48, header.preferredWidth(ctx)), 12);
            }

            this.addCardRows(ctx, i, card, cardX, cardW, lines);
            card.layout(ctx, cardX, this.nextTop(), cardW);
            this.addHere(card);
            this.advance(6);
            this.focusTargets.add(card);
         }
      }

      if (!this.getCards.isEmpty()) {
         this.getHeader.setBounds(x, this.nextTop(), width, 24);
         this.addHere(this.getHeader);
         boolean two = width >= 400 && this.getCards.size() > 1;
         int columnW = two ? (cardW - 6) / 2 : cardW;

         for (int i = 0; i < this.getCards.size(); i += two ? 2 : 1) {
            GetAddonCard left = this.getCards.get(i);
            int rowTop = this.nextTop();
            int height = left.layout(ctx, cardX, rowTop, columnW);
            this.place(left);
            this.focusTargets.add(left);
            if (two && i + 1 < this.getCards.size()) {
               GetAddonCard right = this.getCards.get(i + 1);
               height = Math.max(height, right.layout(ctx, cardX + columnW + 6, rowTop, cardW - columnW - 6));
               this.place(right);
               this.focusTargets.add(right);
            }

            this.advance(height + 6);
         }
      } else if (this.offers) {
         this.allInstalled.layout(ctx, x, this.nextTop(), width);
         this.addHere(this.allInstalled);
      }

      this.pulse.follow(x, top);
      this.place(this.pulse);
   }

   private void addHere(Widget child) {
      if (child.y() != this.nextTop()) {
         child.setBounds(child.x(), this.nextTop(), child.width(), child.height());
      }

      this.place(child);
      this.advance(child.height());
   }

   private void addCardRows(UiContext ctx, int index, AddonCard card, int cardX, int cardW, int lines) {
      List<OptionRow> rowsOfCard = this.cardRows.get(index);
      List<String> types = this.cardTypes.get(index);
      boolean single = this.headerSwitches.get(index) != null;
      String lastType = null;

      for (OptionRow row : rowsOfCard) {
         OptionSpec spec = this.rowSpecs().get(this.rows().indexOf(row));
         if (!single && types.size() > 1 && !spec.addonTypeId().equals(lastType)) {
            lastType = spec.addonTypeId();
            String name = typeName(ctx.platform(), lastType);
            card.addSubHeader(name != null ? name : lastType.toUpperCase(Locale.ROOT));
         }

         int height = row.layout(ctx, cardX + 2, 0, Math.max(0, cardW - 4), lines);
         card.addRow(row, height);
      }
   }

   private boolean syncState(int index) {
      OptionSpec spec = this.headerSpecs.get(index);
      AddonCard card = this.installed.get(index);
      if (spec != null && card.state() != AddonCard.State.IDLE && card.state() != AddonCard.State.UPDATE_NEEDED) {
         AddonCard.State state = spec.binding().getBoolean() ? AddonCard.State.INSTALLED : AddonCard.State.OFF;
         if (card.state() != state) {
            card.setState(state);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   protected void beforeRender(UiContext ctx) {
      boolean changed = false;

      for (int i = 0; i < this.installed.size(); i++) {
         changed |= this.syncState(i);
      }

      OfficialAddon demo = this.host.preview().demo();

      for (int i = 0; i < this.getCards.size(); i++) {
         GetAddonCard card = this.getCards.get(i);
         boolean active = demo == card.addon();
         if (card.demoActive() != active) {
            card.setDemoActive(active);
         }
      }

      if (changed) {
         this.host.pageChanged(this);
      }
   }

   @Override
   public void onShow(UiContext ctx) {
      if (!shimmered) {
         shimmered = true;

         for (GetAddonCard card : this.getCards) {
            card.startShimmer(ctx);
         }
      }
   }

   @Override
   public void onHide(UiContext ctx) {
      super.onHide(ctx);
      if (this.host.preview().demo() != null) {
         this.host.preview().setDemo(null);
      }

      this.host.preview().setFocusAddon(null);
   }

   public List<AddonCard> installedCards() {
      return Collections.unmodifiableList(this.installed);
   }

   public List<GetAddonCard> getCards() {
      return Collections.unmodifiableList(this.getCards);
   }

   public Page.TextLine allInstalledLine() {
      return this.allInstalled;
   }

   public boolean everythingInstalled() {
      return this.offers && this.getCards.isEmpty();
   }

   public boolean offersAddons() {
      return this.offers;
   }

   public boolean focusAddon(String modId, UiContext ctx) {
      Widget target = this.cardOf(modId);
      if (target == null) {
         return false;
      }

      this.scroll.layoutChildren();
      this.scroll.scrollTo(target.y() - this.scroll.y() - 4, !ctx.reducedMotion());
      this.pulse.start(target, ctx);
      this.focusedAddon = modId;
      return true;
   }

   public String focusedAddon() {
      return this.focusedAddon;
   }

   private Widget cardOf(String modId) {
      for (AddonCard card : this.installed) {
         if (card.modId().equals(modId)) {
            return card;
         }
      }

      for (GetAddonCard card : this.getCards) {
         if (card.addon().modId().equals(modId)) {
            return card;
         }
      }

      return null;
   }

   @Override
   public boolean reveal(OptionSpec option, UiContext ctx) {
      if (super.reveal(option, ctx)) {
         return true;
      }

      for (int i = 0; i < this.headerSpecs.size(); i++) {
         if (this.headerSpecs.get(i) == option) {
            return this.focusAddon(this.installed.get(i).modId(), ctx);
         }
      }

      return false;
   }

   @Override
   protected boolean resettable() {
      return !this.host.addonSchema().isEmpty();
   }

   private static final class Pulse extends Widget {
      private static final float PULSE_MS = 300.0F;
      private Widget target;
      private long start = Long.MIN_VALUE;

      void start(Widget target, UiContext ctx) {
         this.target = target;
         this.start = ctx.now();
         this.follow(target.x(), target.y());
      }

      void follow(int x, int y) {
         if (this.target != null) {
            this.setBounds(this.target.x(), this.target.y(), this.target.width(), this.target.height());
         } else {
            this.setBounds(x, y, 0, 0);
         }
      }

      @Override
      public boolean contains(double mx, double my) {
         return false;
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
         if (this.target != null && this.start != Long.MIN_VALUE) {
            long t = ctx.now() - this.start;
            if (t >= 0L && t < 600L) {
               float p = (float)(t % 300L) / 300.0F;
               float a = (float)Math.sin(Math.PI * p);
               Paint.roundBorder(c, this.target.x() - 1, this.target.y() - 1, this.target.width() + 2, this.target.height() + 2, 4, Theme.mulAlpha(-14502, a));
               Paint.roundRect(c, this.target.x(), this.target.y(), this.target.width(), this.target.height(), 3, Theme.withAlpha(-1467874, 0.18F * a));
            } else {
               this.start = Long.MIN_VALUE;
            }
         }
      }
   }
}

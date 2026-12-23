package dev.rilith.swinginglanterns.client.ui.pages;

import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddons;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.layout.ScreenLayout;
import dev.rilith.swinginglanterns.client.ui.schema.AddonSchema;
import dev.rilith.swinginglanterns.client.ui.schema.OptionSpec;
import dev.rilith.swinginglanterns.client.ui.schema.PageId;
import dev.rilith.swinginglanterns.client.ui.schema.SectionSpec;
import dev.rilith.swinginglanterns.client.ui.widget.AddonCard;
import dev.rilith.swinginglanterns.client.ui.widget.OptionRow;
import dev.rilith.swinginglanterns.client.ui.widget.UiContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class SearchResultsPage extends Page {
   public static final String KEY_RESULTS = "gui.swinginglanterns.search.results";
   public static final String KEY_NONE = "gui.swinginglanterns.search.none";
   private static final String PATH = " › ";
   private String query = "";
   private String typed = "";
   private int resolvedEpoch = Integer.MIN_VALUE;
   private final List<OptionSpec> results = new ArrayList<>();
   private final List<String> groups = new ArrayList<>();
   private final List<OptionRow> resultRows = new ArrayList<>();
   private Page.TextLine none;

   public SearchResultsPage(Page.Host host) {
      super(host, null, false);
   }

   @Override
   protected String titleKey() {
      return "gui.swinginglanterns.search.results";
   }

   @Override
   protected String descriptionKey() {
      return null;
   }

   @Override
   protected void build(UiContext ctx) {
   }

   public String query() {
      return this.query;
   }

   public List<OptionSpec> results() {
      return Collections.unmodifiableList(this.results);
   }

   public boolean setQuery(String text, UiContext ctx) {
      String q = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
      if (q.equals(this.query) && !this.resultRows.isEmpty() && this.resolvedEpoch == ctx.textEpoch()) {
         return false;
      }

      this.query = q;
      this.typed = text == null ? "" : text.trim();
      this.resolve(ctx);
      return true;
   }

   private void resolve(UiContext ctx) {
      String q = this.query;
      this.resolvedEpoch = ctx.textEpoch();
      this.forgetRows();
      this.results.clear();
      this.groups.clear();
      this.resultRows.clear();
      UiPlatform platform = ctx.platform();
      if (!q.isEmpty()) {
         for (OptionSpec option : this.host.schema().options()) {
            if (matches(option, q, platform)) {
               this.results.add(option);
               this.groups.add(this.groupOf(option, platform));
            }
         }

         for (AddonSchema.Card card : this.addonCardsInPageOrder()) {
            for (OptionSpec option : card.options()) {
               if (matches(option, q, platform)) {
                  this.results.add(option);
                  this.groups.add(this.addonGroupOf(option, platform));
               }
            }
         }
      }

      for (OptionSpec option : this.results) {
         OptionRow row = this.makeRow(option);
         row.setHighlight(q);
         this.resultRows.add(row);
      }

      this.none = new Page.TextLine("gui.swinginglanterns.search.none", this.typed);
   }

   private List<AddonSchema.Card> addonCardsInPageOrder() {
      List<AddonSchema.Card> cards = this.host.addonSchema().cards();
      List<AddonSchema.Card> ordered = new ArrayList<>(cards.size());

      for (OfficialAddon addon : OfficialAddons.all()) {
         for (AddonSchema.Card card : cards) {
            if (card.modId().equals(addon.modId())) {
               ordered.add(card);
            }
         }
      }

      for (AddonSchema.Card card : cards) {
         if (!ordered.contains(card)) {
            ordered.add(card);
         }
      }

      return ordered;
   }

   public List<String> groups() {
      return Collections.unmodifiableList(this.groups);
   }

   static boolean matches(OptionSpec option, String query, UiPlatform platform) {
      if (platform.tr(option.labelKey()).toLowerCase(Locale.ROOT).contains(query)) {
         return true;
      }

      if (option.descKey() != null && platform.tr(option.descKey()).toLowerCase(Locale.ROOT).contains(query)) {
         return true;
      }

      for (String keyword : option.keywords()) {
         if (keyword.contains(query)) {
            return true;
         }
      }

      return false;
   }

   private String groupOf(OptionSpec option, UiPlatform platform) {
      String page = platform.tr(option.page().titleKey());
      SectionSpec section = this.host.schema().homeSection(option);
      return section != null && section.titleKey() != null ? page + " › " + platform.tr(section.titleKey()) : page;
   }

   private String addonGroupOf(OptionSpec option, UiPlatform platform) {
      String page = platform.tr(PageId.ADDONS.titleKey());
      String typeId = option.addonTypeId();

      for (AddonSchema.Card card : this.host.addonSchema().cards()) {
         if (card.typeId().equals(typeId)) {
            return page + " › " + AddonCard.displayName(platform, card.modId());
         }
      }

      return page;
   }

   @Override
   protected void layoutContent(UiContext ctx, ScreenLayout layout, int x, int top, int width) {
      if (!this.query.isEmpty() && this.resolvedEpoch != ctx.textEpoch()) {
         this.resolve(ctx);
      }

      this.focusTargets.clear();
      if (this.resultRows.isEmpty()) {
         if (this.none != null && !this.query.isEmpty()) {
            this.none.layout(ctx, x, this.nextTop(), width);
            this.add(this.none);
         }
      } else {
         String group = null;

         for (int i = 0; i < this.resultRows.size(); i++) {
            String g = this.groups.get(i);
            if (!g.equals(group)) {
               group = g;
               Page.SectionHeader header = Page.SectionHeader.literal(g);
               header.setBounds(x, this.nextTop(), width, 24);
               this.add(header);
               this.scroll.addPinnedHeader(header);
            }

            this.addRow(this.resultRows.get(i), ctx, x, width);
         }
      }
   }

   public Page.TextLine noResultsLine() {
      return this.none;
   }
}

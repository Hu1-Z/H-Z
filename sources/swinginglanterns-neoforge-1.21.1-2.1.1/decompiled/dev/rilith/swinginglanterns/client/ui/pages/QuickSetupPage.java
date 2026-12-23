package dev.rilith.swinginglanterns.client.ui.pages;

import dev.rilith.swinginglanterns.client.ui.addons.AddonCatalog;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddons;
import dev.rilith.swinginglanterns.client.ui.layout.ScreenLayout;
import dev.rilith.swinginglanterns.client.ui.schema.OptionSpec;
import dev.rilith.swinginglanterns.client.ui.schema.PageId;
import dev.rilith.swinginglanterns.client.ui.schema.SectionSpec;
import dev.rilith.swinginglanterns.client.ui.widget.OptionRow;
import dev.rilith.swinginglanterns.client.ui.widget.PresetPicker;
import dev.rilith.swinginglanterns.client.ui.widget.PromoStrip;
import dev.rilith.swinginglanterns.client.ui.widget.UiContext;
import dev.rilith.swinginglanterns.client.ui.widget.Widget;
import java.util.ArrayList;
import java.util.List;

public final class QuickSetupPage extends Page {
   public static final int STRIP_GAP = 11;
   private final List<Widget> blocks = new ArrayList<>();
   private final List<SectionSpec> blockSections = new ArrayList<>();
   private PromoStrip promo;

   public QuickSetupPage(Page.Host host) {
      super(host, PageId.QUICK, true);
   }

   @Override
   protected void build(UiContext ctx) {
      for (SectionSpec section : this.host.schema().sections(PageId.QUICK)) {
         switch (section.kind()) {
            case PRESETS:
               this.blocks.add(this.makePicker(section));
               this.blockSections.add(section);
               break;
            case OPTIONS:
               for (OptionSpec option : section.options()) {
                  this.blocks.add(this.makeRow(option));
                  this.blockSections.add(section);
               }
               break;
            case ADDON_STRIP:
               this.promo = new PromoStrip(OfficialAddons.all())
                  .onOpenAddon(addon -> this.host.openAddonsPage(addon.modId()))
                  .onSeeAll(() -> this.host.openAddonsPage(null))
                  .onHide(this::hidePromo);
               this.blocks.add(this.promo);
               this.blockSections.add(section);
         }
      }
   }

   public PromoStrip promoStrip() {
      return this.promo;
   }

   public boolean promoShown() {
      return this.promo != null && this.promo.isVisible();
   }

   @Override
   protected void layoutContent(UiContext ctx, ScreenLayout layout, int x, int top, int width) {
      this.focusTargets.clear();
      SectionSpec previous = null;

      for (int i = 0; i < this.blocks.size(); i++) {
         Widget block = this.blocks.get(i);
         SectionSpec section = this.blockSections.get(i);
         if (block instanceof PresetPicker picker) {
            this.addPicker(ctx, picker, layout, x, width);
         } else if (block instanceof OptionRow row) {
            if (section != previous && section.titleKey() != null) {
               this.addHeader(section.titleKey(), x, width, true);
            }

            this.addRow(row, ctx, x, width);
         } else if (block == this.promo) {
            this.layoutPromo(ctx, x, width);
         }

         previous = section;
      }
   }

   private void layoutPromo(UiContext ctx, int x, int width) {
      AddonCatalog catalog = this.host.catalog();
      this.promo.setInstalled(modId -> installed(catalog, modId));
      boolean shown = this.promo.allInstalled() || !this.host.store().promoDismissed();
      this.promo.setVisible(shown);
      if (shown) {
         Page.Spacer gap = this.addSpacer(x, width, 11);
         this.scroll.addSectionBreak(gap);
         int pad = 8;
         this.promo.layout(ctx, x + pad, this.nextTop(), Math.max(0, width - 2 * pad));
         this.add(this.promo);
         this.focusTargets.add(this.promo);
      }
   }

   private static boolean installed(AddonCatalog catalog, String modId) {
      for (AddonCatalog.Card card : catalog.officialCards()) {
         if (card.modId().equals(modId)) {
            return card.installed();
         }
      }

      return false;
   }

   private void hidePromo() {
      this.host.store().dismissPromo();
      this.host.pageChanged(this);
   }

   public Widget promoTile(OfficialAddon addon) {
      if (this.promo == null) {
         return null;
      }

      int index = OfficialAddons.all().indexOf(addon);
      return index < 0 ? null : this.promo.tile(index);
   }
}

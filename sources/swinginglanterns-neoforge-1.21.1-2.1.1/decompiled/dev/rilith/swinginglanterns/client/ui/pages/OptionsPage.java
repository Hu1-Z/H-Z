package dev.rilith.swinginglanterns.client.ui.pages;

import dev.rilith.swinginglanterns.client.ui.layout.ScreenLayout;
import dev.rilith.swinginglanterns.client.ui.schema.OptionSpec;
import dev.rilith.swinginglanterns.client.ui.schema.PageId;
import dev.rilith.swinginglanterns.client.ui.schema.SectionSpec;
import dev.rilith.swinginglanterns.client.ui.widget.Disclosure;
import dev.rilith.swinginglanterns.client.ui.widget.OptionRow;
import dev.rilith.swinginglanterns.client.ui.widget.PresetPicker;
import dev.rilith.swinginglanterns.client.ui.widget.UiContext;
import dev.rilith.swinginglanterns.client.ui.widget.Widget;
import java.util.ArrayList;
import java.util.List;

public final class OptionsPage extends Page {
   private final List<Widget> blocks = new ArrayList<>();
   private final List<SectionSpec> blockSections = new ArrayList<>();
   private final List<Widget> foldBlocks = new ArrayList<>();
   private final List<SectionSpec> foldSections = new ArrayList<>();
   private Disclosure fold;

   public OptionsPage(Page.Host host, PageId id) {
      super(host, id, true);
   }

   @Override
   protected void build(UiContext ctx) {
      for (SectionSpec section : this.host.schema().sections(this.id)) {
         List<Widget> into = section.advanced() ? this.foldBlocks : this.blocks;
         List<SectionSpec> sections = section.advanced() ? this.foldSections : this.blockSections;
         switch (section.kind()) {
            case PRESETS:
               into.add(this.makePicker(section));
               sections.add(section);
               break;
            case OPTIONS:
               for (OptionSpec option : section.options()) {
                  into.add(this.makeRow(option));
                  sections.add(section);
               }
               break;
            case TIP:
               into.add(new Page.TipCard(section.textKey()));
               sections.add(section);
         }
      }

      if (!this.foldBlocks.isEmpty()) {
         this.fold = new Disclosure();
         this.fold.setCount(this.host.schema().advancedCount(this.id));
         this.fold.setListener((disclosure, open) -> this.host.store().setFoldOpen(this.id.foldKey(), open));
      }
   }

   public Disclosure fold() {
      return this.fold;
   }

   @Override
   protected Disclosure foldOf(Widget row) {
      return this.fold != null && this.foldBlocks.contains(row) ? this.fold : null;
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
         } else if (block instanceof Page.TipCard tip) {
            tip.layout(ctx, x, this.nextTop(), width);
            this.add(tip);
         }

         previous = section;
      }

      if (this.fold != null) {
         this.layoutFold(ctx, layout, x, width);
      }
   }

   private void layoutFold(UiContext ctx, ScreenLayout layout, int x, int width) {
      this.fold.clear();
      this.fold.setBounds(x, this.nextTop(), width, 16);
      this.focusTargets.add(this.fold);
      int lines = layout.descriptionLines();
      SectionSpec previous = null;

      for (int i = 0; i < this.foldBlocks.size(); i++) {
         Widget block = this.foldBlocks.get(i);
         SectionSpec section = this.foldSections.get(i);
         if (section != previous && section.titleKey() != null) {
            Page.SectionHeader header = new Page.SectionHeader(section.titleKey());
            header.setBounds(x, 0, width, 24);
            this.fold.add(header);
            this.scroll.addPinnedHeader(header);
         }

         if (block instanceof OptionRow row) {
            row.layout(ctx, x, 0, width, lines);
            this.fold.add(row);
            this.focusTargets.add(row);
         } else if (block instanceof PresetPicker picker) {
            layoutPicker(ctx, picker, layout, x, 0, width);
            this.fold.add(picker);
            this.focusTargets.add(picker);
         }

         previous = section;
      }

      this.fold.setOpen(this.host.store().isFoldOpen(this.id.foldKey()), null);
      this.add(this.fold);
      this.scroll.addSectionBreak(this.fold);
   }
}

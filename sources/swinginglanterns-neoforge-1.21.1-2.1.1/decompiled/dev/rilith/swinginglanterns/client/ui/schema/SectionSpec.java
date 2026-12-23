package dev.rilith.swinginglanterns.client.ui.schema;

import dev.rilith.swinginglanterns.config.preset.PresetFamily;
import java.util.List;
import java.util.Objects;

public final class SectionSpec {
   public static final String TITLE_PREFIX = "section.swinginglanterns.";
   private final String id;
   private final PageId page;
   private final SectionSpec.Kind kind;
   private final boolean advanced;
   private final String titleKey;
   private final List<OptionSpec> options;
   private final PresetFamily family;
   private final String textKey;
   private final EnableRule enableRule;

   private SectionSpec(
      String id,
      PageId page,
      SectionSpec.Kind kind,
      boolean advanced,
      String titleKey,
      List<OptionSpec> options,
      PresetFamily family,
      String textKey,
      EnableRule enableRule
   ) {
      this.id = Objects.requireNonNull(id, "id");
      this.page = Objects.requireNonNull(page, "page");
      this.kind = kind;
      this.advanced = advanced;
      this.titleKey = titleKey;
      this.options = List.copyOf(options);
      this.family = family;
      this.textKey = textKey;
      this.enableRule = Objects.requireNonNull(enableRule, "enableRule");
   }

   static SectionSpec options(PageId page, String id, boolean advanced, boolean titled, List<OptionSpec> rows) {
      return new SectionSpec(
         id, page, SectionSpec.Kind.OPTIONS, advanced, titled ? "section.swinginglanterns." + id : null, rows, null, null, EnableRule.ALWAYS
      );
   }

   static SectionSpec presets(PageId page, PresetFamily family, EnableRule rule) {
      return new SectionSpec(family.id() + "_presets", page, SectionSpec.Kind.PRESETS, false, family.langKey(), List.of(), family, null, rule);
   }

   static SectionSpec tip(PageId page, String id, String textKey) {
      return new SectionSpec(id, page, SectionSpec.Kind.TIP, false, null, List.of(), null, textKey, EnableRule.ALWAYS);
   }

   static SectionSpec block(PageId page, String id, SectionSpec.Kind kind) {
      return new SectionSpec(id, page, kind, false, null, List.of(), null, null, EnableRule.ALWAYS);
   }

   public String id() {
      return this.id;
   }

   public PageId page() {
      return this.page;
   }

   public SectionSpec.Kind kind() {
      return this.kind;
   }

   public boolean advanced() {
      return this.advanced;
   }

   public String titleKey() {
      return this.titleKey;
   }

   public List<OptionSpec> options() {
      return this.options;
   }

   public boolean isMirror(OptionSpec option) {
      return option.page() != this.page;
   }

   public PresetFamily family() {
      return this.family;
   }

   public String textKey() {
      return this.textKey;
   }

   public EnableRule enableRule() {
      return this.enableRule;
   }

   @Override
   public String toString() {
      return this.page.id() + "/" + this.id;
   }

   public enum Kind {
      OPTIONS,
      PRESETS,
      TIP,
      ADDON_STRIP,
      ADDON_CARDS;
   }
}

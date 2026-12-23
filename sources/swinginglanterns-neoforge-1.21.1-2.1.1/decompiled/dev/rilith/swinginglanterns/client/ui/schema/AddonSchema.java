package dev.rilith.swinginglanterns.client.ui.schema;

import dev.rilith.swinginglanterns.config.option.ConfigField;
import dev.rilith.swinginglanterns.config.option.ConfigFields;
import dev.rilith.swinginglanterns.registry.AddonPassThrough;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

public final class AddonSchema {
   private final List<AddonSchema.Card> cards;
   private final List<OptionSpec> options;
   private final List<String> typeIds;

   private AddonSchema(List<AddonSchema.Card> cards) {
      this.cards = List.copyOf(cards);
      List<OptionSpec> rows = new ArrayList<>();
      List<String> ids = new ArrayList<>();

      for (AddonSchema.Card card : this.cards) {
         rows.addAll(card.options());
         ids.add(card.typeId());
      }

      this.options = List.copyOf(rows);
      this.typeIds = List.copyOf(ids);
   }

   public static AddonSchema forRegistered() {
      return of(AddonRegistry.registeredTypes(), AddonPassThrough::registered, SettingsSchema.Features.BUILD);
   }

   public static AddonSchema of(List<AddonRegistry.RegisteredType> types, Predicate<String> walkThrough, SettingsSchema.Features features) {
      Objects.requireNonNull(walkThrough, "walkThrough");
      Binding physicsSwitch = ConfigBinding.of(ConfigFields.PHYSICS_ENABLED);
      Set<String> seen = new LinkedHashSet<>();
      List<AddonSchema.Card> cards = new ArrayList<>();

      for (AddonRegistry.RegisteredType type : types) {
         if (seen.add(type.typeId())) {
            cards.add(card(type, walkThrough.test(type.typeId()), features, physicsSwitch));
         }
      }

      return new AddonSchema(cards);
   }

   private static AddonSchema.Card card(AddonRegistry.RegisteredType type, boolean walkThrough, SettingsSchema.Features features, Binding physicsSwitch) {
      String typeId = type.typeId();
      Binding swinging = AddonBinding.forType(typeId, AddonBinding.Field.ENABLED);
      EnableRule needsSwinging = EnableRule.needs(swinging);
      List<OptionSpec> rows = new ArrayList<>();
      OptionSpec enabled = OptionSpec.toggle(swinging)
         .at(PageId.ADDONS, typeId)
         .effect(OptionSpec.Effect.REBUILD_CHUNKS)
         .keywords("swing", "add-on", typeId)
         .build();
      rows.add(enabled);
      OptionSpec wind = OptionSpec.slider(AddonBinding.forType(typeId, AddonBinding.Field.WIND), ValueFormat.PERCENT)
         .range(0.0F, 2.0F)
         .step(0.05F)
         .at(PageId.ADDONS, typeId)
         .enabledWhen(needsSwinging)
         .keywords("wind (%)", "wind")
         .build();
      rows.add(wind);
      OptionSpec push = null;
      if (features.physics()) {
         push = OptionSpec.slider(AddonBinding.forType(typeId, AddonBinding.Field.PUSH), ValueFormat.PERCENT)
            .range(0.0F, 2.0F)
            .step(0.05F)
            .at(PageId.ADDONS, typeId)
            .gate(ConfigField.Gate.PHYSICS)
            .enabledWhen(needsSwinging.andNeeds(physicsSwitch))
            .preview(OptionSpec.Preview.PUSH)
            .keywords("push strength (%)", "push")
            .build();
         rows.add(push);
      }

      OptionSpec passThrough = null;
      if (walkThrough) {
         passThrough = OptionSpec.toggle(AddonBinding.forType(typeId, AddonBinding.Field.PASS_THROUGH))
            .at(PageId.ADDONS, typeId)
            .enabledWhen(needsSwinging)
            .preview(OptionSpec.Preview.NONE)
            .badge(OptionSpec.StatusBadge.ADDON_SERVER)
            .help()
            .keywords("players walk through", "pass-through", "collision")
            .build();
         rows.add(passThrough);
      }

      return new AddonSchema.Card(typeId, type.modId(), enabled, wind, push, passThrough, rows);
   }

   public List<AddonSchema.Card> cards() {
      return this.cards;
   }

   public AddonSchema.Card card(String typeId) {
      for (AddonSchema.Card card : this.cards) {
         if (card.typeId().equals(typeId)) {
            return card;
         }
      }

      return null;
   }

   public List<OptionSpec> options() {
      return this.options;
   }

   public OptionSpec option(String id) {
      for (OptionSpec option : this.options) {
         if (option.id().equals(id)) {
            return option;
         }
      }

      return null;
   }

   public List<String> typeIds() {
      return this.typeIds;
   }

   public boolean isEmpty() {
      return this.cards.isEmpty();
   }

   public Set<String> langKeys() {
      Set<String> keys = new LinkedHashSet<>();

      for (OptionSpec option : this.options) {
         SettingsSchema.addOptionKeys(keys, option);
      }

      return keys;
   }

   public record Card(String typeId, String modId, OptionSpec enabled, OptionSpec wind, OptionSpec push, OptionSpec passThrough, List<OptionSpec> options) {
      public Card {
         options = List.copyOf(options);
      }
   }
}

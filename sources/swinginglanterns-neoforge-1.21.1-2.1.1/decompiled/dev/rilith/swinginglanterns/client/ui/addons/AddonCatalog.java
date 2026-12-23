package dev.rilith.swinginglanterns.client.ui.addons;

import dev.rilith.swinginglanterns.config.AddonSettings;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public final class AddonCatalog {
   private final List<AddonCatalog.Card> officialCards;
   private final List<AddonCatalog.Card> thirdPartyCards;

   private AddonCatalog(List<AddonCatalog.Card> officialCards, List<AddonCatalog.Card> thirdPartyCards) {
      this.officialCards = Collections.unmodifiableList(officialCards);
      this.thirdPartyCards = Collections.unmodifiableList(thirdPartyCards);
   }

   public static AddonCatalog live() {
      return of(AddonRegistry.addonIds(), AddonRegistry.refusedAddons(), AddonRegistry.registeredTypes(), AddonSettings::enabled);
   }

   public static AddonCatalog of(Set<String> addonIds, Map<String, Integer> refused, List<AddonRegistry.RegisteredType> types, Predicate<String> switchedOn) {
      Map<String, List<String>> typesByMod = new LinkedHashMap<>();

      for (AddonRegistry.RegisteredType type : types) {
         typesByMod.computeIfAbsent(type.modId(), key -> new ArrayList<>()).add(type.typeId());
      }

      List<AddonCatalog.Card> official = new ArrayList<>();

      for (OfficialAddon addon : OfficialAddons.all()) {
         official.add(card(addon.modId(), addon, addonIds, refused, typesByMod, switchedOn));
      }

      List<AddonCatalog.Card> others = new ArrayList<>();

      for (String modId : typesByMod.keySet()) {
         if (OfficialAddons.byModId(modId).isEmpty()) {
            others.add(card(modId, null, addonIds, refused, typesByMod, switchedOn));
         }
      }

      for (String modId : sorted(addonIds)) {
         if (OfficialAddons.byModId(modId).isEmpty() && !typesByMod.containsKey(modId)) {
            others.add(card(modId, null, addonIds, refused, typesByMod, switchedOn));
         }
      }

      for (String modId : sorted(refused.keySet())) {
         if (OfficialAddons.byModId(modId).isEmpty() && !typesByMod.containsKey(modId) && !addonIds.contains(modId)) {
            others.add(card(modId, null, addonIds, refused, typesByMod, switchedOn));
         }
      }

      return new AddonCatalog(official, others);
   }

   private static AddonCatalog.Card card(
      String modId,
      OfficialAddon official,
      Set<String> addonIds,
      Map<String, Integer> refused,
      Map<String, List<String>> typesByMod,
      Predicate<String> switchedOn
   ) {
      List<String> typeIds = typesByMod.getOrDefault(modId, List.of());
      Integer required = refused.get(modId);
      if (required != null && !addonIds.contains(modId)) {
         return new AddonCatalog.Card(modId, official, AddonCatalog.State.UPDATE_NEEDED, typeIds, required);
      }

      if (!addonIds.contains(modId) && typeIds.isEmpty()) {
         return new AddonCatalog.Card(modId, official, AddonCatalog.State.NOT_INSTALLED, typeIds, 0);
      }

      if (typeIds.isEmpty()) {
         return new AddonCatalog.Card(modId, official, AddonCatalog.State.IDLE, typeIds, 0);
      }

      for (String typeId : typeIds) {
         if (on(switchedOn, typeId)) {
            return new AddonCatalog.Card(modId, official, AddonCatalog.State.ACTIVE, typeIds, 0);
         }
      }

      return new AddonCatalog.Card(modId, official, AddonCatalog.State.OFF, typeIds, 0);
   }

   private static boolean on(Predicate<String> switchedOn, String typeId) {
      try {
         return switchedOn.test(typeId);
      } catch (RuntimeException failure) {
         return false;
      }
   }

   private static List<String> sorted(Set<String> ids) {
      List<String> list = new ArrayList<>(ids);
      Collections.sort(list);
      return list;
   }

   public static boolean isMissing(OfficialAddon addon, Set<String> addonIds, Map<String, Integer> refused) {
      return !addonIds.contains(addon.modId()) && !refused.containsKey(addon.modId());
   }

   public List<AddonCatalog.Card> officialCards() {
      return this.officialCards;
   }

   public List<AddonCatalog.Card> thirdPartyCards() {
      return this.thirdPartyCards;
   }

   public AddonCatalog.Card card(OfficialAddon addon) {
      for (AddonCatalog.Card card : this.officialCards) {
         if (card.official() == addon) {
            return card;
         }
      }

      throw new IllegalArgumentException("not in the catalogue: " + addon.modId());
   }

   public int missingCount() {
      int missing = 0;

      for (AddonCatalog.Card card : this.officialCards) {
         if (card.state() == AddonCatalog.State.NOT_INSTALLED) {
            missing++;
         }
      }

      return missing;
   }

   public boolean anyOfficialMissing() {
      return this.missingCount() > 0;
   }

   public boolean anyInstalled() {
      if (!this.thirdPartyCards.isEmpty()) {
         return true;
      }

      for (AddonCatalog.Card card : this.officialCards) {
         if (card.installed()) {
            return true;
         }
      }

      return false;
   }

   public boolean allOfficialInstalled() {
      return this.missingCount() == 0;
   }

   public record Card(String modId, OfficialAddon official, AddonCatalog.State state, List<String> typeIds, int requiredApi) {
      public Card {
         typeIds = List.copyOf(typeIds);
      }

      public boolean isOfficial() {
         return this.official != null;
      }

      public boolean installed() {
         return this.state != AddonCatalog.State.NOT_INSTALLED;
      }
   }

   public enum State {
      ACTIVE,
      OFF,
      IDLE,
      UPDATE_NEEDED,
      NOT_INSTALLED;
   }
}

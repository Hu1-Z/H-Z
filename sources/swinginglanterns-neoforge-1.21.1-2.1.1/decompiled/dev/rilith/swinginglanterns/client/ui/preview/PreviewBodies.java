package dev.rilith.swinginglanterns.client.ui.preview;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.api.SwingBody;
import dev.rilith.swinginglanterns.api.SwingingType;
import dev.rilith.swinginglanterns.client.ui.addons.AddonCatalog;
import dev.rilith.swinginglanterns.client.ui.addons.DemoBodies;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddons;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.config.AddonSettings;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class PreviewBodies {
   public static final double SLOT_SPACING = 1.1;
   public static final int SLOT_LANTERN = 0;
   public static final int SLOT_BELL = 1;
   public static final int SLOT_SIGN = -1;
   public static final int SLOT_CHAIN = 2;
   public static final int SLOT_CUSTOM = -2;
   public static final int LANTERN_LINKS = 2;
   public static final int CHAIN_LINKS_ABOVE = 2;
   public static final PreviewBodies.Source LIVE = new PreviewBodies.LiveSource();

   private PreviewBodies() {
   }

   public static PreviewBodies.Result resolve(PreviewBodies.Source source, Map<PreviewBlock, Object> states, boolean boardIsBlockModel, String demoModId) {
      List<PreviewBodies.Spec> specs = new ArrayList<>(5);
      List<SwingingType<?>> watched = new ArrayList<>(4);
      List<Boolean> watchedOn = new ArrayList<>(4);
      List<String> shown = new ArrayList<>(4);
      specs.add(new PreviewBodies.Spec(PreviewBody.Kind.LANTERN, 0, LanternBodyProfile.HANGING, 2, null, null, false, null));
      Map<PreviewBlock, Object> map = states != null ? states : Map.of();
      Object bellState = map.get(PreviewBlock.BELL_FRAME);
      SwingingType<?> bell = bellState != null ? source.typeFor(bellState) : null;
      addTyped(source, specs, watched, watchedOn, shown, PreviewBody.Kind.BELL, 1, bell, bell != null ? source.bodyFor(bell, bellState) : null, 0);
      Object signState = map.get(PreviewBlock.SIGN_BOARD);
      SwingingType<?> sign = signState != null ? source.typeFor(signState) : null;
      addTyped(source, specs, watched, watchedOn, shown, PreviewBody.Kind.SIGN, -1, sign, sign != null ? source.bodyFor(sign, signState) : null, 0);
      Object chainState = map.get(PreviewBlock.CHAIN_LINK);
      SwingingType<?> chain = chainState != null && source.hasChainTypes() ? source.chainTypeFor(chainState) : null;
      addTyped(source, specs, watched, watchedOn, shown, PreviewBody.Kind.CHAIN, 2, chain, chain != null ? source.chainBodyFor(chain, chainState) : null, 2);
      addDemo(specs, demoModId, boardIsBlockModel);
      boolean customTaken = false;

      for (SwingingType<?> type : source.previewableTypes()) {
         String id = safeId(type);
         if (id != null && !shown.contains(id) && !OfficialAddons.byTypeId(id).isPresent()) {
            Object state = safePreviewState(type);
            if (state != null && source.typeFor(state) == type) {
               boolean on = source.switchedOn(type);
               watched.add(type);
               watchedOn.add(on);
               if (on && !customTaken) {
                  SwingBody body = source.bodyFor(type, state);
                  if (body != null) {
                     specs.add(new PreviewBodies.Spec(PreviewBody.Kind.CUSTOM, -2, scaled(source, id, body), 0, id, modIdOf(source, id), false, state));
                     shown.add(id);
                     customTaken = true;
                  }
               }
            }
         }
      }

      int hidden = 0;

      for (AddonRegistry.RegisteredType registered : source.registeredTypes()) {
         String id = registered.typeId();
         if (!shown.contains(id) && OfficialAddons.byTypeId(id).isEmpty() && source.typeSwitchedOn(id)) {
            hidden++;
         }
      }

      boolean missing = false;
      Set<String> ids = source.addonIds();
      Map<String, Integer> refused = source.refusedAddons();

      for (OfficialAddon addon : OfficialAddons.all()) {
         missing |= AddonCatalog.isMissing(addon, ids, refused);
      }

      boolean[] on = new boolean[watchedOn.size()];

      for (int i = 0; i < on.length; i++) {
         on[i] = watchedOn.get(i);
      }

      return new PreviewBodies.Result(List.copyOf(specs), List.copyOf(watched), on, hidden, missing);
   }

   private static void addTyped(
      PreviewBodies.Source source,
      List<PreviewBodies.Spec> specs,
      List<SwingingType<?>> watched,
      List<Boolean> watchedOn,
      List<String> shown,
      PreviewBody.Kind kind,
      int slot,
      SwingingType<?> type,
      SwingBody body,
      int links
   ) {
      if (type != null) {
         boolean on = source.switchedOn(type);
         watched.add(type);
         watchedOn.add(on);
         String id = safeId(type);
         if (on && body != null && id != null) {
            specs.add(new PreviewBodies.Spec(kind, slot, scaled(source, id, body), links, id, modIdOf(source, id), false, null));
            shown.add(id);
         }
      }
   }

   private static void addDemo(List<PreviewBodies.Spec> specs, String demoModId, boolean boardIsBlockModel) {
      if (demoModId != null && DemoBodies.available()) {
         OfficialAddon addon = OfficialAddons.byModId(demoModId).orElse(null);
         if (addon != null) {
            PreviewBody.Kind kind = addon == OfficialAddons.BELLS
               ? PreviewBody.Kind.BELL
               : (addon == OfficialAddons.SIGNS ? PreviewBody.Kind.SIGN : PreviewBody.Kind.CHAIN);

            for (PreviewBodies.Spec spec : specs) {
               if (spec.kind() == kind) {
                  return;
               }
            }

            SwingBody body = DemoBodies.forAddon(addon, boardIsBlockModel);
            int slot = kind == PreviewBody.Kind.BELL ? 1 : (kind == PreviewBody.Kind.SIGN ? -1 : 2);
            int links = kind == PreviewBody.Kind.CHAIN ? 2 : 0;
            specs.add(new PreviewBodies.Spec(kind, slot, LanternBodyProfile.fromSwingBody(body), links, addon.typeId(), addon.modId(), true, null));
         }
      }
   }

   static List<SwingingType<?>> thirdParty(List<SwingingType<?>> types) {
      List<SwingingType<?>> out = new ArrayList<>(types.size());

      for (SwingingType<?> type : types) {
         String id = safeId(type);
         if (id != null && OfficialAddons.byTypeId(id).isEmpty()) {
            out.add(type);
         }
      }

      return out;
   }

   private static LanternBodyProfile scaled(PreviewBodies.Source source, String typeId, SwingBody body) {
      return LanternBodyProfile.fromSwingBody(body).withPlayerScales(source.windScale(typeId), source.pushScale(typeId));
   }

   private static String modIdOf(PreviewBodies.Source source, String typeId) {
      for (AddonRegistry.RegisteredType registered : source.registeredTypes()) {
         if (registered.typeId().equals(typeId)) {
            return registered.modId();
         }
      }

      int colon = typeId.indexOf(58);
      return colon > 0 ? typeId.substring(0, colon) : typeId;
   }

   private static String safeId(SwingingType<?> type) {
      try {
         String id = type.id();
         return id != null && !id.isBlank() ? id : null;
      } catch (RuntimeException | LinkageError failure) {
         return null;
      }
   }

   private static Object safePreviewState(SwingingType<?> type) {
      try {
         return type.previewState();
      } catch (RuntimeException | LinkageError failure) {
         PreviewBodies.LiveSource.warnOnce(safeId(type), "giving its preview state", failure);
         return null;
      }
   }

   private static final class LiveSource implements PreviewBodies.Source {
      private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

      @Override
      public SwingingType<?> typeFor(Object state) {
         return AddonRegistry.typeFor(state);
      }

      @Override
      public SwingBody bodyFor(SwingingType<?> type, Object state) {
         return AddonRegistry.bodyFor(type, state);
      }

      @Override
      public boolean hasChainTypes() {
         return AddonRegistry.hasChainTypes();
      }

      @Override
      public SwingingType<?> chainTypeFor(Object state) {
         return AddonRegistry.chainTypeFor(state);
      }

      @Override
      public SwingBody chainBodyFor(SwingingType<?> type, Object state) {
         return AddonRegistry.chainBodyFor(type, state);
      }

      @Override
      public boolean switchedOn(SwingingType<?> type) {
         try {
            return type.enabled() && AddonSettings.enabled(type.id());
         } catch (RuntimeException | LinkageError failure) {
            warnOnce(PreviewBodies.safeId(type), "saying whether it is on", failure);
            return false;
         }
      }

      @Override
      public boolean typeSwitchedOn(String typeId) {
         SwingingType<?> type = byId(AddonRegistry.swingingTypes(), typeId);
         if (type == null) {
            type = byId(AddonRegistry.chainTypes(), typeId);
         }

         return type != null && this.switchedOn(type);
      }

      private static SwingingType<?> byId(List<SwingingType<?>> types, String typeId) {
         int i = 0;

         for (int n = types.size(); i < n; i++) {
            SwingingType<?> type = types.get(i);
            if (typeId.equals(PreviewBodies.safeId(type))) {
               return type;
            }
         }

         return null;
      }

      @Override
      public double windScale(String typeId) {
         return AddonSettings.get(typeId).windScale();
      }

      @Override
      public double pushScale(String typeId) {
         return AddonSettings.get(typeId).pushScale();
      }

      @Override
      public int settingsVersion() {
         return AddonSettings.version();
      }

      @Override
      public List<AddonRegistry.RegisteredType> registeredTypes() {
         return AddonRegistry.registeredTypes();
      }

      @Override
      public List<SwingingType<?>> previewableTypes() {
         return PreviewBodies.thirdParty(AddonRegistry.swingingTypes());
      }

      @Override
      public Set<String> addonIds() {
         return AddonRegistry.addonIds();
      }

      @Override
      public Map<String, Integer> refusedAddons() {
         return AddonRegistry.refusedAddons();
      }

      static void warnOnce(String typeId, String what, Throwable failure) {
         String key = typeId != null ? typeId : "?";
         if (WARNED.add(key + "|" + what)) {
            SwingingLanterns.LOGGER.warn("Swinging type {} failed {} for the settings preview; it is left out", new Object[]{key, what, failure});
         }
      }
   }

   public record Result(List<PreviewBodies.Spec> specs, List<SwingingType<?>> watched, boolean[] watchedOn, int hiddenTypes, boolean officialMissing) {
   }

   public interface Source {
      SwingingType<?> typeFor(Object var1);

      SwingBody bodyFor(SwingingType<?> var1, Object var2);

      boolean hasChainTypes();

      SwingingType<?> chainTypeFor(Object var1);

      SwingBody chainBodyFor(SwingingType<?> var1, Object var2);

      boolean switchedOn(SwingingType<?> var1);

      boolean typeSwitchedOn(String var1);

      double windScale(String var1);

      double pushScale(String var1);

      int settingsVersion();

      List<AddonRegistry.RegisteredType> registeredTypes();

      List<SwingingType<?>> previewableTypes();

      Set<String> addonIds();

      Map<String, Integer> refusedAddons();
   }

   public record Spec(PreviewBody.Kind kind, int slot, LanternBodyProfile profile, int links, String typeId, String modId, boolean demo, Object customState) {
   }
}

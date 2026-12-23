package dev.rilith.swinginglanterns.client.addon;

import dev.rilith.swinginglanterns.api.SwingBody;
import dev.rilith.swinginglanterns.api.SwingingType;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.config.AddonSettings;
import dev.rilith.swinginglanterns.registry.AddonPassThrough;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import dev.rilith.swinginglanterns.util.BlockStateFactsHolder;
import dev.rilith.swinginglanterns.util.StateFacts;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public final class AddonStateMemo {
   private static final Map<String, Map<SwingBody, AddonStateMemo.ScaledProfile>> PROFILES = new ConcurrentHashMap<>();
   private static final Map<String, Map<SwingBody, AddonStateMemo.ScaledProfile>> HUNG_PROFILES = new ConcurrentHashMap<>();
   private final long epoch;
   private final int settingsVersion;
   private final boolean typeKnown;
   private final SwingingType<?> type;
   private final SwingBody body;
   private final AddonStateMemo.ScaledProfile scaled;
   private final AddonStateMemo.ScaledProfile hung;
   private final boolean chainKnown;
   private final SwingingType<?> chainType;
   private final SwingBody chainBody;
   private final AddonStateMemo.ScaledProfile chainScaled;

   private AddonStateMemo(
      long epoch,
      int settingsVersion,
      boolean typeKnown,
      SwingingType<?> type,
      SwingBody body,
      AddonStateMemo.ScaledProfile scaled,
      AddonStateMemo.ScaledProfile hung,
      boolean chainKnown,
      SwingingType<?> chainType,
      SwingBody chainBody,
      AddonStateMemo.ScaledProfile chainScaled
   ) {
      this.epoch = epoch;
      this.settingsVersion = settingsVersion;
      this.typeKnown = typeKnown;
      this.type = type;
      this.body = body;
      this.scaled = scaled;
      this.hung = hung;
      this.chainKnown = chainKnown;
      this.chainType = chainType;
      this.chainBody = chainBody;
      this.chainScaled = chainScaled;
   }

   static AddonStateMemo of(Object state, boolean chainPart, Predicate<Object> registered) {
      long epoch = StateFacts.epoch();
      int settingsVersion = AddonSettings.version();
      BlockStateFactsHolder holder = state instanceof BlockStateFactsHolder keeper ? keeper : null;
      AddonStateMemo current = holder != null
            && holder.swinginglanterns$addonMemo() instanceof AddonStateMemo kept
            && kept.epoch == epoch
            && kept.settingsVersion == settingsVersion
         ? kept
         : null;
      if (current == null || (chainPart ? !current.chainKnown : !current.typeKnown)) {
         AddonStateMemo memo = chainPart ? withChainPart(state, current, epoch, settingsVersion) : withTypePart(state, current, epoch, settingsVersion);
         if (holder != null && registered.test(state)) {
            holder.swinginglanterns$setAddonMemo(memo);
         }

         return memo;
      } else {
         return current;
      }
   }

   private static AddonStateMemo withTypePart(Object state, AddonStateMemo current, long epoch, int settingsVersion) {
      SwingingType<?> type = AddonRegistry.typeFor(state);
      SwingBody body = type == null ? null : AddonRegistry.bodyFor(type, state);
      AddonStateMemo.ScaledProfile scaled = body == null ? null : scaledProfile(type, body, false);
      AddonStateMemo.ScaledProfile hung = body != null && body.hangsFromChains() ? scaledProfile(type, body, true) : null;
      return current != null && current.chainKnown
         ? new AddonStateMemo(epoch, settingsVersion, true, type, body, scaled, hung, true, current.chainType, current.chainBody, current.chainScaled)
         : new AddonStateMemo(epoch, settingsVersion, true, type, body, scaled, hung, false, null, null, null);
   }

   private static AddonStateMemo withChainPart(Object state, AddonStateMemo current, long epoch, int settingsVersion) {
      SwingingType<?> chainType = AddonRegistry.chainTypeFor(state);
      SwingBody chainBody = chainType == null ? null : AddonRegistry.chainBodyFor(chainType, state);
      AddonStateMemo.ScaledProfile chainScaled = chainBody == null ? null : scaledProfile(chainType, chainBody, false);
      return current != null && current.typeKnown
         ? new AddonStateMemo(epoch, settingsVersion, true, current.type, current.body, current.scaled, current.hung, true, chainType, chainBody, chainScaled)
         : new AddonStateMemo(epoch, settingsVersion, false, null, null, null, null, true, chainType, chainBody, chainScaled);
   }

   SwingingType<?> type() {
      return this.type;
   }

   boolean answersFor(SwingingType<?> asked) {
      return asked != null && asked == this.type && this.body != null;
   }

   SwingBody body() {
      return this.body;
   }

   LanternBodyProfile profile() {
      return chosen(this.type, this.scaled);
   }

   LanternBodyProfile hungProfile() {
      return chosen(this.type, this.hung);
   }

   SwingingType<?> chainType() {
      return this.chainType;
   }

   boolean answersForChain(SwingingType<?> asked) {
      return asked != null && asked == this.chainType && this.chainBody != null;
   }

   LanternBodyProfile chainProfile() {
      return chosen(this.chainType, this.chainScaled);
   }

   static LanternBodyProfile profileNow(SwingingType<?> type, SwingBody body, boolean hung) {
      return chosen(type, scaledProfile(type, body, hung));
   }

   static AddonStateMemo.ScaledProfile scaledProfile(SwingingType<?> type, SwingBody body, boolean hung) {
      if (body == null) {
         return null;
      }

      int settingsVersion = AddonSettings.version();
      Map<String, Map<SwingBody, AddonStateMemo.ScaledProfile>> profiles = hung ? HUNG_PROFILES : PROFILES;
      Map<SwingBody, AddonStateMemo.ScaledProfile> forType = profiles.get(type.id());
      if (forType == null) {
         forType = profiles.computeIfAbsent(type.id(), id -> new ConcurrentHashMap<>());
      }

      AddonStateMemo.ScaledProfile cached = forType.get(body);
      if (cached == null || cached.settingsVersion() != settingsVersion) {
         AddonSettings.Entry settings = AddonSettings.get(type.id());
         LanternBodyProfile base = hung ? LanternBodyProfile.chainHungFrom(body) : LanternBodyProfile.fromSwingBody(body);
         LanternBodyProfile scaled = base.withPlayerScales(settings.windScale(), settings.pushScale());
         cached = new AddonStateMemo.ScaledProfile(settingsVersion, scaled, scaled.walkedThrough());
         forType.put(body, cached);
      }

      return cached;
   }

   private static LanternBodyProfile chosen(SwingingType<?> type, AddonStateMemo.ScaledProfile scaled) {
      if (scaled == null) {
         return null;
      } else {
         return AddonPassThrough.letsPlayersThroughType(type.id(), true) ? scaled.walkedThrough() : scaled.profile();
      }
   }

   record ScaledProfile(int settingsVersion, LanternBodyProfile profile, LanternBodyProfile walkedThrough) {
   }
}

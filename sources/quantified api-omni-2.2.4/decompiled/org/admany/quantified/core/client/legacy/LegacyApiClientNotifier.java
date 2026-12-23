package org.admany.quantified.core.client.legacy;

import org.admany.quantified.core.compat.LegacyApiRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LegacyApiClientNotifier {
   private static final Logger LOGGER = LoggerFactory.getLogger(LegacyApiClientNotifier.class);
   private static boolean initialized;

   private LegacyApiClientNotifier() {
   }

   public static void initialize(Logger logger) {
      if (!initialized) {
         initialized = true;
         Logger target = logger != null ? logger : LOGGER;
         if (!LegacyApiRegistry.hasLegacyMods()) {
            target.debug("Quantified API legacy warning notifier initialized; no v1.x integrations detected.");
         } else {
            target.warn(
               "Quantified API v{} detected {} mod(s) using the legacy v1.x integration path (latest v1 release was {}). V1 compatibility will use fallback behavior; update these mods to the V2 API: {}",
               new Object[]{
                  "2",
                  LegacyApiRegistry.legacyMods().size(),
                  "1.4.4",
                  LegacyApiRegistry.legacyMods().stream().map(record -> record.modId() + "[" + record.binding() + ": " + record.reason() + "]").toList()
               }
            );
         }
      }
   }
}

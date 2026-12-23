package dev.rilith.swinginglanterns.api;

public interface SwingingLanternsAddon {
   String modId();

   int requiredApiVersion();

   default void registerCommon(CommonRegistrar registrar) {
   }

   default void registerClient(ClientRegistrar registrar) {
   }
}

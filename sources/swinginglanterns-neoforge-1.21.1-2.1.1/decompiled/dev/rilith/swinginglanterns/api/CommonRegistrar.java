package dev.rilith.swinginglanterns.api;

import java.util.function.Predicate;

public interface CommonRegistrar {
   String modId();

   void serverAction(String var1, ServerActionHandler var2);

   void playerPassThrough(String var1, Predicate<Object> var2);

   void playerPassThroughHangingChains(String var1);
}

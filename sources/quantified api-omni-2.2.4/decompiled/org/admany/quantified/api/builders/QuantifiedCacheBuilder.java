package org.admany.quantified.api.builders;

import java.time.Duration;
import java.util.function.Supplier;

public interface QuantifiedCacheBuilder {
   QuantifiedCacheBuilder ttl(Duration var1);

   QuantifiedCacheBuilder maxSize(long var1);

   QuantifiedCacheBuilder compression(boolean var1);

   QuantifiedCacheBuilder persistence(boolean var1);

   <T> T get(String var1, Supplier<T> var2);

   <T> void put(String var1, T var2);

   boolean contains(String var1);

   void remove(String var1);

   void clear();

   void invalidatePattern(String var1);
}

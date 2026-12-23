package net.lionarius.skinrestorer.config.provider;

public final class MojangProviderConfig extends BuiltInProviderConfig {
   private static final CacheConfig DEFAULT_CACHE_VALUE = new CacheConfig(true, 60L);

   public MojangProviderConfig() {
      super("mojang", DEFAULT_CACHE_VALUE);
   }

   @Override
   public void gsonPostProcess() {
      super.validate("mojang", DEFAULT_CACHE_VALUE);
   }
}

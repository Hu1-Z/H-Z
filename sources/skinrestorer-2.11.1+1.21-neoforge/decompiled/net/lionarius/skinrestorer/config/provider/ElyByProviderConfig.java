package net.lionarius.skinrestorer.config.provider;

public final class ElyByProviderConfig extends BuiltInProviderConfig {
   private static final CacheConfig DEFAULT_CACHE_VALUE = new CacheConfig(true, 60L);

   public ElyByProviderConfig() {
      super("ely.by", DEFAULT_CACHE_VALUE);
   }

   @Override
   public void gsonPostProcess() {
      super.validate("ely.by", DEFAULT_CACHE_VALUE);
   }
}

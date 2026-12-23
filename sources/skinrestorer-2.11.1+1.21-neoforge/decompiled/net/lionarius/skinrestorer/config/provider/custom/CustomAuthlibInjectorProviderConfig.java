package net.lionarius.skinrestorer.config.provider.custom;

import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.skin.provider.SkinProvider;
import net.lionarius.skinrestorer.skin.provider.SkinSigner;
import net.lionarius.skinrestorer.skin.provider.custom.CustomAuthlibInjectorSkinProvider;
import net.lionarius.skinrestorer.util.Result;

public final class CustomAuthlibInjectorProviderConfig extends CustomProviderConfig {
   public static final CustomProviderType TYPE = CustomProviderType.AUTHLIB_INJECTOR;
   private String baseUrl = "";

   public CustomAuthlibInjectorProviderConfig() {
      super(TYPE);
   }

   public String baseUrl() {
      return this.baseUrl;
   }

   @Override
   public Result<SkinProvider, String> createSkinProvider(SkinSigner skinSigner) {
      return this.baseUrl.isEmpty() ? Result.error("baseUrl is not configured") : Result.success(new CustomAuthlibInjectorSkinProvider(this.name, skinSigner));
   }

   @Override
   public void gsonPostProcess() {
      super.gsonPostProcess();
      this.type = TYPE;
      if (this.baseUrl == null) {
         SkinRestorer.LOGGER.warn("Custom provider baseUrl is null, defaulting to an empty string");
         this.baseUrl = "";
      }

      this.baseUrl = this.baseUrl.trim();
   }
}

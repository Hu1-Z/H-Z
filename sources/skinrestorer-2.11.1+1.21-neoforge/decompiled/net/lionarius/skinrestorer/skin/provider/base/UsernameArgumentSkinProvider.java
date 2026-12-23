package net.lionarius.skinrestorer.skin.provider.base;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.skin.SkinVariant;
import net.lionarius.skinrestorer.skin.provider.SkinProviderParameterType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.StringUtil;

public abstract class UsernameArgumentSkinProvider<K> extends AbstractSkinProvider<K> {
   @Override
   public SkinProviderParameterType getParameterType() {
      return SkinProviderParameterType.USERNAME;
   }

   @Override
   public String getArgumentName() {
      return "username";
   }

   @Override
   public boolean hasVariantSupport() {
      return false;
   }

   @Override
   protected void validate(String argument, SkinVariant variant) throws Exception {
      super.validate(argument, variant);
      if (!StringUtil.isValidPlayerName(argument)) {
         throw new IllegalArgumentException("invalid username");
      }
   }

   @Override
   public Collection<String> getArgumentSuggestions() {
      MinecraftServer server = SkinRestorer.getMinecraftServer();
      return server == null ? Collections.emptyList() : Arrays.asList(server.getPlayerNames());
   }
}

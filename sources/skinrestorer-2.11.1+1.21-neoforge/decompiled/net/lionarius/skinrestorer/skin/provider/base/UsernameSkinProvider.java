package net.lionarius.skinrestorer.skin.provider.base;

import java.util.Locale;
import net.lionarius.skinrestorer.skin.SkinVariant;

public abstract class UsernameSkinProvider extends UsernameArgumentSkinProvider<String> {
   protected String getCacheKey(String argument, SkinVariant variant) {
      return argument.toLowerCase(Locale.ROOT);
   }
}

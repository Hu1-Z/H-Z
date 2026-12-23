package net.lionarius.skinrestorer.skin.provider;

import com.google.common.collect.ImmutableSet;
import com.mojang.authlib.properties.Property;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import net.lionarius.skinrestorer.mineskin.MineskinService;
import net.lionarius.skinrestorer.skin.SkinVariant;
import net.lionarius.skinrestorer.skin.provider.builtin.CollectionSkinProvider;
import net.lionarius.skinrestorer.skin.provider.builtin.ElyBySkinProvider;
import net.lionarius.skinrestorer.skin.provider.builtin.EmptySkinProvider;
import net.lionarius.skinrestorer.skin.provider.builtin.MineskinSkinProvider;
import net.lionarius.skinrestorer.skin.provider.builtin.MojangSkinProvider;
import net.lionarius.skinrestorer.skin.provider.builtin.SkinShuffleSkinProvider;
import net.lionarius.skinrestorer.util.Result;

public interface SkinProvider {
   EmptySkinProvider EMPTY = new EmptySkinProvider();
   MojangSkinProvider MOJANG = new MojangSkinProvider();
   ElyBySkinProvider ELY_BY = new ElyBySkinProvider();
   MineskinSkinProvider MINESKIN = new MineskinSkinProvider(MineskinService.INSTANCE);
   CollectionSkinProvider COLLECTION = new CollectionSkinProvider(MineskinService.INSTANCE);
   SkinShuffleSkinProvider SKIN_SHUFFLE = new SkinShuffleSkinProvider();
   Set<String> BUILTIN_PROVIDER_NAMES = ImmutableSet.of(
      EMPTY.getProviderName(),
      MOJANG.getProviderName(),
      ELY_BY.getProviderName(),
      MINESKIN.getProviderName(),
      COLLECTION.getProviderName(),
      SKIN_SHUFFLE.getProviderName(),
      new String[0]
   );

   String getProviderName();

   SkinProviderParameterType getParameterType();

   String getArgumentName();

   boolean hasVariantSupport();

   default boolean isRefreshable() {
      return true;
   }

   default Collection<String> getArgumentSuggestions() {
      return Collections.emptyList();
   }

   Result<Optional<Property>, Exception> fetchSkin(String var1, SkinVariant var2);

   default void reload() {
   }
}

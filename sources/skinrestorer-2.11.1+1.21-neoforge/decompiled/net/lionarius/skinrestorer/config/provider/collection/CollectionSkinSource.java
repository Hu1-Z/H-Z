package net.lionarius.skinrestorer.config.provider.collection;

import java.net.URI;
import net.lionarius.skinrestorer.skin.SkinVariant;
import org.jetbrains.annotations.Nullable;

public interface CollectionSkinSource {
   @Nullable
   URI uri();

   SkinVariant variant();

   @Nullable
   String name();
}

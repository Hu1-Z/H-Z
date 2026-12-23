package net.lionarius.skinrestorer.skin.provider;

import com.mojang.authlib.properties.Property;
import java.net.URI;
import java.util.Optional;
import net.lionarius.skinrestorer.skin.SkinVariant;

public interface SkinSigner {
   Optional<Property> signSkin(URI var1, SkinVariant var2) throws Exception;

   Optional<Property> signSkin(Property var1) throws Exception;
}

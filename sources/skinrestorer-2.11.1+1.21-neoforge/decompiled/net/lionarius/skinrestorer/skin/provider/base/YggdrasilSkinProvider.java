package net.lionarius.skinrestorer.skin.provider.base;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.response.MinecraftProfilePropertiesResponse;
import com.mojang.util.UndashedUuid;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import net.lionarius.skinrestorer.util.JsonUtils;
import net.lionarius.skinrestorer.util.WebUtils;

public abstract class YggdrasilSkinProvider extends ProfileSkinProvider {
   protected abstract URI baseSessionServerUrl();

   protected abstract URI baseServicesServerUrl();

   @Override
   protected UUID lookupUuid(String username) throws Exception {
      return this.getProfile(username).getId();
   }

   @Override
   protected GameProfile fetchProfileWithProperties(UUID uuid) throws IOException {
      HttpRequest request = HttpRequest.newBuilder()
         .uri(this.baseSessionServerUrl().resolve("/session/minecraft/profile/").resolve(UndashedUuid.toString(uuid) + "?unsigned=false"))
         .GET()
         .build();
      HttpResponse<String> response = WebUtils.executeRequest(request);
      WebUtils.throwOnClientErrors(response);
      if (response.statusCode() != 200) {
         throw new IllegalArgumentException("no profile with uuid " + uuid);
      } else {
         return JsonUtils.fromJson(response.body(), MinecraftProfilePropertiesResponse.class).toProfile();
      }
   }

   protected GameProfile getProfile(String name) throws IOException {
      HttpRequest request = HttpRequest.newBuilder()
         .uri(this.baseServicesServerUrl().resolve("/minecraft/profile/lookup/name/").resolve(WebUtils.urlEncode(name)))
         .GET()
         .build();
      HttpResponse<String> response = WebUtils.executeRequest(request);
      WebUtils.throwOnClientErrors(response);
      if (response.statusCode() != 200) {
         throw new IllegalArgumentException("no profile with name " + name);
      } else {
         return JsonUtils.fromJson(response.body(), GameProfile.class);
      }
   }
}

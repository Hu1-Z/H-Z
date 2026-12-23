package tocraft.craftedcore.platform;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.SocketException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.channels.UnresolvedAddressException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;
import tocraft.craftedcore.CraftedCore;
import tocraft.craftedcore.CraftedCoreConfig;
import tocraft.craftedcore.gui.TextureCache;
import tocraft.craftedcore.util.NetUtils;

public record PlayerProfile(@NotNull String name, @NotNull UUID id, @Nullable URL skin, boolean isSlim, @Nullable URL cape) {
   private static final Map<String, UUID> NAME_TO_UUID_CACHE = new ConcurrentHashMap<>();
   private static final Map<UUID, PlayerProfile> UUID_TO_PROFILE_CACHE = new ConcurrentHashMap<>();
   private static final Path CACHE_DIR = CraftedCore.CACHE_DIR.resolve("player_profiles");
   private static final Path CACHE_PROFILES_DIR = CACHE_DIR.resolve("profiles");
   private static final Path CACHE_SKINS_DIR = CACHE_DIR.resolve("skins");
   private static final Path CACHE_CAPES_DIR = CACHE_DIR.resolve("capes");
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   @Internal
   public static void mkdirs() {
      CACHE_DIR.toFile().mkdirs();
      CACHE_PROFILES_DIR.toFile().mkdirs();
      CACHE_SKINS_DIR.toFile().mkdirs();
      CACHE_CAPES_DIR.toFile().mkdirs();
   }

   @Internal
   public static void initialize() {
      try {
         loadAll();
      } catch (IOException e) {
         CraftedCore.LOGGER.error("Caught an exception.", e);
      }
   }

   @Internal
   public static void clearCache() {
      NAME_TO_UUID_CACHE.clear();
      UUID_TO_PROFILE_CACHE.clear();
      CraftedCore.forceDeleteFile(CACHE_DIR.toFile());
   }

   @Nullable
   public static PlayerProfile getCachedProfile(UUID id) {
      return UUID_TO_PROFILE_CACHE.get(id);
   }

   @Nullable
   public static UUID getCachedId(String name) {
      return NAME_TO_UUID_CACHE.get(name);
   }

   @Nullable
   public static PlayerProfile getCachedProfile(String name) {
      UUID id = getCachedId(name);
      return id != null ? UUID_TO_PROFILE_CACHE.get(id) : null;
   }

   @Nullable
   public static UUID getUUID(@NotNull String name) {
      if (CraftedCoreConfig.INSTANCE.autoUpdateCache) {
         UUID cached = NAME_TO_UUID_CACHE.get(name);
         if (cached != null) {
            CompletableFuture.runAsync(() -> _getUUID(name));
            return cached;
         }
      }

      return NAME_TO_UUID_CACHE.computeIfAbsent(name, key -> _getUUID(name));
   }

   @Internal
   @Nullable
   private static UUID _getUUID(@NotNull String name) {
      try {
         JsonElement response = NetUtils.getJsonResponse(GSON, new URI("https://api.mojang.com/users/profiles/minecraft/" + name).toURL());
         if (response == null) {
            return null;
         }

         JsonObject lookup = response.getAsJsonObject();
         return stringToUUID(lookup.get("id").getAsString());
      } catch (URISyntaxException | IOException | UnresolvedAddressException e) {
         if (!(e instanceof UnresolvedAddressException) && !(e instanceof SocketException) && !(e instanceof UnknownHostException)) {
            CraftedCore.LOGGER.error("Caught an exception.", e);
         } else {
            CraftedCore.reportMissingInternet(e);
         }

         return null;
      }
   }

   @Nullable
   public static PlayerProfile ofName(@NotNull String name) {
      UUID uuid = getUUID(name);
      return uuid != null ? ofId(uuid) : null;
   }

   @Nullable
   public static PlayerProfile ofId(@NotNull UUID uuid) {
      if (CraftedCoreConfig.INSTANCE.autoUpdateCache) {
         PlayerProfile cached = UUID_TO_PROFILE_CACHE.get(uuid);
         if (cached != null) {
            CompletableFuture.runAsync(() -> _ofId(uuid));
            return cached;
         }
      }

      return UUID_TO_PROFILE_CACHE.computeIfAbsent(uuid, key -> _ofId(uuid));
   }

   @Internal
   @Nullable
   private static PlayerProfile _ofId(@NotNull UUID uuid) {
      JsonObject profile;
      try {
         JsonElement response = NetUtils.getJsonResponse(
            GSON, new URI("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid.toString().replace("-", "")).toURL()
         );
         if (response == null) {
            return null;
         }

         profile = response.getAsJsonObject();
      } catch (URISyntaxException | IOException | UnresolvedAddressException e) {
         CraftedCore.LOGGER.error("Caught an exception.", e);
         return null;
      }

      JsonArray properties = profile.get("properties").getAsJsonArray();
      JsonObject textures = null;

      for (JsonElement property : properties) {
         if (property.isJsonObject()) {
            JsonObject propertyObject = property.getAsJsonObject();
            if (Objects.equals(propertyObject.get("name").getAsString(), "textures")) {
               String decodedProperties = new String(Base64.getDecoder().decode(propertyObject.get("value").getAsString()), StandardCharsets.UTF_8);
               JsonObject jsonProperties = ((JsonElement)GSON.fromJson(decodedProperties, JsonElement.class)).getAsJsonObject();
               textures = jsonProperties.get("textures").getAsJsonObject();
               break;
            }
         }
      }

      String name = profile.get("name").getAsString();
      URL skin = null;
      boolean isSlim = false;
      URL cape = null;
      if (textures != null) {
         if (textures.has("SKIN")) {
            JsonObject skinJson = textures.get("SKIN").getAsJsonObject();

            try {
               skin = new URI(skinJson.get("url").getAsString()).toURL();
            } catch (MalformedURLException | URISyntaxException e) {
               CraftedCore.LOGGER.error("Caught an exception.", e);
               return null;
            }

            if (skinJson.has("metadata")) {
               JsonObject metadata = skinJson.get("metadata").getAsJsonObject();
               if (metadata.has("model")) {
                  isSlim = Objects.equals(metadata.get("model").getAsString(), "slim");
               }
            }
         }

         if (textures.has("CAPE")) {
            try {
               cape = new URI(textures.get("CAPE").getAsJsonObject().get("url").getAsString()).toURL();
            } catch (MalformedURLException | URISyntaxException e) {
               CraftedCore.LOGGER.error("Caught an exception.", e);
               return null;
            }
         }
      }

      PlayerProfile playerProfile = new PlayerProfile(name, uuid, skin, isSlim, cape);

      try {
         playerProfile.save();
      } catch (IOException e) {
         CraftedCore.LOGGER.error("Caught an exception.", e);
      }

      return playerProfile;
   }

   private static UUID stringToUUID(String input) throws IllegalArgumentException {
      try {
         return UUID.fromString(input);
      } catch (IllegalArgumentException e) {
         return UUID.fromString(input.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));
      }
   }

   @Nullable
   public ResourceLocation getSkinId() {
      return this.skin != null ? TextureCache.getTextureId("craftedcore", "entity", "custom_skin_", "png", this.skin) : null;
   }

   @Nullable
   public ResourceLocation getCapeId() {
      return this.cape != null ? TextureCache.getTextureId("craftedcore", "entity", "custom_cape_", "png", this.cape) : null;
   }

   @Internal
   public JsonObject toJson() {
      return GSON.toJsonTree(this).getAsJsonObject();
   }

   @Internal
   public static PlayerProfile ofJson(JsonObject json) {
      return (PlayerProfile)GSON.fromJson(json, PlayerProfile.class);
   }

   @Internal
   public void save() throws IOException {
      mkdirs();
      JsonObject json = this.toJson();
      if (this.skin != null) {
         Path cachedSkin = CACHE_SKINS_DIR.resolve(this.id + ".png");

         try (InputStream is = this.skin.openStream()) {
            Files.write(cachedSkin, is.readAllBytes());
         }

         json.addProperty("skin", cachedSkin.toFile().toURI().toURL().toString());
      }

      if (this.cape != null) {
         Path cachedCape = CACHE_CAPES_DIR.resolve(this.id + ".png");

         try (InputStream is = this.cape.openStream()) {
            Files.write(cachedCape, is.readAllBytes());
         }

         json.addProperty("cape", cachedCape.toFile().toURI().toURL().toString());
      }

      Files.writeString(CACHE_PROFILES_DIR.resolve(this.id() + ".json"), GSON.toJson(json));
   }

   @Internal
   public static PlayerProfile load(UUID id) throws IOException {
      mkdirs();
      String s = Files.readString(CACHE_PROFILES_DIR.resolve(id + ".json"));
      JsonObject json = (JsonObject)GSON.fromJson(s, JsonObject.class);
      return ofJson(json);
   }

   public static void loadAll() throws IOException {
      mkdirs();

      try (Stream<Path> stream = Files.list(CACHE_PROFILES_DIR)) {
         for (Path path : stream.toArray(Path[]::new)) {
            if (path.toString().endsWith(".json")) {
               String s = Files.readString(path);
               JsonObject json = (JsonObject)GSON.fromJson(s, JsonObject.class);
               PlayerProfile profile = ofJson(json);
               NAME_TO_UUID_CACHE.put(profile.name, profile.id);
               UUID_TO_PROFILE_CACHE.put(profile.id, profile);
            } else {
               System.out.println(path);
            }
         }
      }
   }
}

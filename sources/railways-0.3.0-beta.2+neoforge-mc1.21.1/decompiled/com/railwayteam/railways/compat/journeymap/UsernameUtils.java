package com.railwayteam.railways.compat.journeymap;

import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;

public enum UsernameUtils {
   INSTANCE;

   private final HashMap<UUID, String> uuidNameMap = new HashMap<>();
   private final Set<UUID> tried = new HashSet<>();
   private static final String url = "https://sessionserver.mojang.com/session/minecraft/profile/";

   public String getName(UUID uuid) {
      if (uuid == null) {
         return "Unknown";
      }

      if (!this.uuidNameMap.containsKey(uuid)) {
         if (Minecraft.getInstance().getUser().getProfileId().equals(uuid)) {
            this.uuidNameMap.put(uuid, Minecraft.getInstance().getUser().getName());
            return this.uuidNameMap.get(uuid);
         }

         if (!this.tried.contains(uuid)) {
            CompletableFuture.runAsync(
               () -> {
                  HttpClient client = HttpClient.newHttpClient();
                  HttpRequest request = HttpRequest.newBuilder(
                        URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid.toString().replace("-", ""))
                     )
                     .GET()
                     .build();

                  try {
                     String body = client.send(request, BodyHandlers.ofString()).body();
                     this.uuidNameMap.put(uuid, JsonParser.parseString(body).getAsJsonObject().get("name").getAsString());
                  } catch (Exception var5) {
                  }
               }
            );
            this.tried.add(uuid);
         }

         return "Unknown Player";
      } else {
         return this.uuidNameMap.get(uuid);
      }
   }
}
